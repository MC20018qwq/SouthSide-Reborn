package dev.southside.netease.skin;

import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import java.io.IOException;
import java.util.Locale;
import java.util.List;
import java.util.Map;
import java.util.concurrent.*;
import java.util.function.Supplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.client.util.SkinTextures;

/** Signed NetEase skins for embedded NEL connections, independent of the upstream protocol version. */
public final class NelSkins {
    private static final Map<Integer, Session> SESSIONS = new ConcurrentHashMap<>();
    private static final long SUCCESS_TTL = TimeUnit.MINUTES.toMillis(10);
    private static final long RETRY_TTL = TimeUnit.MINUTES.toMillis(1);

    private NelSkins() { }

    private static final class Workers {
        static final ThreadPoolExecutor LOOKUPS = executor(4, 256, "NEL-skin-lookup-");
        static final Map<String, CompletableFuture<SignedSkin>> GENERATIONS = new ConcurrentHashMap<>();
    }

    public static void register(int port, String gameId, String ownName, String userId, String token) {
        Session current = SESSIONS.get(port);
        if (current != null && current.gameId.equals(gameId) && current.ownName.equals(ownName) && current.userId.equals(userId)) {
            current.credentials = new NeteaseSkinLookup.Credentials(userId, token);
            return;
        }
        SESSIONS.put(port, new Session(port, gameId, ownName, userId, token));
    }

    public static void unregister(int port) { SESSIONS.remove(port); }

    public static boolean ownsConnection(java.net.SocketAddress address) {
        return address instanceof java.net.InetSocketAddress socket && socket.getAddress() != null
                && socket.getAddress().isLoopbackAddress() && SESSIONS.containsKey(socket.getPort());
    }

    public static void refresh(int port, String userId, String token) {
        Session session = SESSIONS.get(port);
        if (session != null) session.credentials = token == null ? null : new NeteaseSkinLookup.Credentials(userId, token);
    }

    /** Null means this is not an embedded NEL connection; leave vanilla and other mods untouched. */
    public static Supplier<SkinTextures> texturesSupplier(GameProfile profile) {
        Session session = activeSession();
        if (session == null || profile.getName() == null || !profile.getName().matches("[A-Za-z0-9_]{1,16}")) return null;
        MinecraftClient client = MinecraftClient.getInstance();
        Supplier<SkinTextures> fallback = profile.getProperties().containsKey("textures")
                ? verifiedSupplier(profile, !client.uuidEquals(profile.getId()))
                : () -> DefaultSkinHelper.getSkinTextures(profile);
        var originalTextures = List.copyOf(profile.getProperties().get("textures"));
        return new Supplier<>() {
            private Supplier<SkinTextures> textures = fallback;
            private CompletableFuture<SignedSkin> observed;

            @Override public SkinTextures get() {
                if (activeSession() != session) return fallback.get();
                CompletableFuture<SignedSkin> future = session.lookup(profile.getName()).future;
                if (future != observed) {
                    observed = future;
                    future.whenComplete((skin, failure) -> {
                        if (failure != null) return;
                        client.execute(() -> {
                            if (observed != future || activeSession() != session) return;
                            // Update the existing profile, replacing any previous textures property once.
                            // A new supplier avoids PlayerListEntry's memoized old/default texture.
                            profile.getProperties().removeAll("textures");
                            if (skin == null) {
                                profile.getProperties().putAll("textures", originalTextures);
                                textures = fallback;
                            } else {
                                profile.getProperties().put("textures", skin.property());
                                textures = verifiedSupplier(profile, true);
                            }
                        });
                    });
                }
                return textures.get();
            }
        };
    }

    private static Supplier<SkinTextures> verifiedSupplier(GameProfile profile, boolean requireSigned) {
        var supplier = MinecraftClient.getInstance().getSkinProvider().getSkinTexturesSupplier(profile);
        SkinTextures fallback = DefaultSkinHelper.getSkinTextures(profile);
        return () -> {
            SkinTextures textures = supplier.get();
            return requireSigned && !textures.secure() ? fallback : textures;
        };
    }

    private static Session activeSession() {
        if (SESSIONS.isEmpty()) return null;
        var client = MinecraftClient.getInstance();
        var server = client.getCurrentServerEntry();
        if (server == null || client.isInSingleplayer()) return null;
        ServerAddress address = ServerAddress.parse(server.address);
        String host = address.getAddress();
        if (!host.equals("127.0.0.1") && !host.equalsIgnoreCase("localhost") && !host.equals("::1") && !host.equals("[::1]")) return null;
        return SESSIONS.get(address.getPort());
    }

    private static ThreadPoolExecutor executor(int threads, int capacity, String name) {
        return new ThreadPoolExecutor(threads, threads, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(capacity),
                Thread.ofPlatform().daemon().name(name, 0).factory(), new ThreadPoolExecutor.AbortPolicy());
    }

    private static final class Lookup {
        final CompletableFuture<SignedSkin> future = new CompletableFuture<>();
        volatile long expiresAt = Long.MAX_VALUE;
    }

    private static final Lookup NO_LOOKUP = new Lookup();
    static { NO_LOOKUP.future.complete(null); }

    private static final class Session {
        final int port;
        final String gameId, ownName, userId;
        final ConcurrentHashMap<String, Lookup> players = new ConcurrentHashMap<>();
        volatile NeteaseSkinLookup.Credentials credentials;

        Session(int port, String gameId, String ownName, String userId, String token) {
            this.port = port; this.gameId = gameId; this.ownName = ownName; this.userId = userId;
            credentials = new NeteaseSkinLookup.Credentials(userId, token);
        }

        boolean active() { return SESSIONS.get(port) == this && credentials != null; }

        Lookup lookup(String name) {
            String key = name.toLowerCase(Locale.ROOT);
            long now = System.currentTimeMillis();
            if (players.size() >= 4096) {
                players.entrySet().removeIf(entry -> entry.getValue().expiresAt < now);
                if (players.size() >= 4096 && !players.containsKey(key)) return NO_LOOKUP;
            }
            return players.compute(key, (ignored, existing) -> {
                if (existing != null && existing.expiresAt > now) return existing;
                Lookup result = new Lookup();
                try {
                    Workers.LOOKUPS.execute(() -> {
                        try {
                            if (!active()) throw new CancellationException();
                            NeteaseSkinLookup.Skin skin = NeteaseSkinLookup.find(credentials, gameId, ownName, name);
                            if (skin == null) { finish(result, null, null, name); return; }
                            generate(skin).whenComplete((generated, error) -> {
                                if (error == null) Southside.LOGGER.debug("NEL skin resolved for {} (skin {}, model {})", name, skin.id(), skin.mode());
                                finish(result, generated, error, name);
                            });
                        } catch (Exception error) {
                            if (error instanceof InterruptedException) Thread.currentThread().interrupt();
                            finish(result, null, error, name);
                        }
                    });
                } catch (RejectedExecutionException busy) { finish(result, null, busy, name); }
                return result;
            });
        }

        private CompletableFuture<SignedSkin> generate(NeteaseSkinLookup.Skin skin) {
            String key = skin.id() + "-" + skin.mode();
            CompletableFuture<SignedSkin> future = new CompletableFuture<>();
            CompletableFuture<SignedSkin> existing = Workers.GENERATIONS.putIfAbsent(key, future);
            if (existing != null) return existing;
            future.whenComplete((value, failure) -> {
                if (failure == null) Workers.GENERATIONS.remove(key, future);
                else CompletableFuture.delayedExecutor(1, TimeUnit.MINUTES).execute(() -> Workers.GENERATIONS.remove(key, future));
            });
            NelSkinServer.resolve(skin.id(), skin.mode(), () -> CompletableFuture.supplyAsync(() -> {
                try {
                    if (!active()) throw new CancellationException();
                    return NeteaseSkinLookup.downloadUrl(credentials, skin.id());
                } catch (Exception error) { throw new CompletionException(error); }
            }, Workers.LOOKUPS), this::active).whenComplete((value, error) -> {
                if (error == null) future.complete(value);
                else future.completeExceptionally(error);
            });
            return future;
        }

        private void finish(Lookup result, SignedSkin skin, Throwable failure, String name) {
            while ((failure instanceof CompletionException || failure instanceof ExecutionException) && failure.getCause() != null)
                failure = failure.getCause();
            result.expiresAt = System.currentTimeMillis() + (failure == null ? SUCCESS_TTL : RETRY_TTL);
            if (failure != null && active() && !(failure instanceof CancellationException) && !(failure instanceof RejectedExecutionException)) {
                // Never print session tokens, response bodies, or signed properties.
                Southside.LOGGER.warn("NEL skin for {} is unavailable ({}); retrying later", name,
                        failure instanceof IOException ? failure.getMessage() : failure.getClass().getSimpleName());
            }
            if (failure == null) result.future.complete(skin);
            else result.future.completeExceptionally(failure);
        }
    }
}
