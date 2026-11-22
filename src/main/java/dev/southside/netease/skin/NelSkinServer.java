package dev.southside.netease.skin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import wtf.southside.WebsocketClient;

/** Request/reply over the existing authenticated native WSS transport. No new endpoint or local disk cache. */
public final class NelSkinServer {
    private static final Map<String, CompletableFuture<JsonObject>> PENDING = new ConcurrentHashMap<>();
    private NelSkinServer() { }

    static CompletableFuture<SignedSkin> resolve(String id, int mode, Supplier<CompletableFuture<URI>> source, BooleanSupplier active) {
        long deadline = System.currentTimeMillis() + 180000;
        return query(id, mode, null).thenCompose(response -> resolveResponse(id, mode, response, source, active, deadline));
    }

    private static CompletableFuture<SignedSkin> resolveResponse(String id, int mode, JsonObject response,
            Supplier<CompletableFuture<URI>> source, BooleanSupplier active, long deadline) {
        if (!active.getAsBoolean()) return CompletableFuture.failedFuture(new CancellationException("NEL session closed"));
        if (System.currentTimeMillis() >= deadline) return CompletableFuture.failedFuture(new IOException("Shared skin is queued; retry later"));
        try {
            return switch (response.get("status").getAsString()) {
                case "ready" -> {
                    SignedSkin skin = SignedSkin.read(response);
                    if (skin.mode() != mode) throw new IOException("Shared skin model does not match");
                    yield CompletableFuture.completedFuture(skin);
                }
                case "missing" -> source.get().thenCompose(url -> query(id, mode, url)).thenCompose(next ->
                        resolveResponse(id, mode, next, source, active, deadline));
                case "pending" -> {
                    int seconds = response.has("retryAfter") ? response.get("retryAfter").getAsInt() : 15;
                    yield CompletableFuture.supplyAsync(() -> {
                        if (!active.getAsBoolean()) throw new CancellationException("NEL session closed");
                        return true;
                    }, CompletableFuture.delayedExecutor(Math.max(5, Math.min(60, seconds)), TimeUnit.SECONDS))
                            .thenCompose(ignored -> query(id, mode, null))
                            .thenCompose(next -> resolveResponse(id, mode, next, source, active, deadline));
                }
                default -> CompletableFuture.failedFuture(new IOException("Shared skin service is unavailable; retry later"));
            };
        } catch (Exception error) { return CompletableFuture.failedFuture(error); }
    }

    private static CompletableFuture<JsonObject> query(String id, int mode, URI source) {
        if (!wtf.southside.WebsocketClient.getInstance().hasAccess(dev.southside.auth.ClientAccess.SKINS))
            return CompletableFuture.failedFuture(new IOException("Southside signed access is unavailable; sign in or wait for reconnection"));
        if (PENDING.size() >= 256) return CompletableFuture.failedFuture(new IOException("Too many pending skin requests"));
        String request = UUID.randomUUID().toString();
        JsonObject packet = new JsonObject();
        packet.addProperty("rid", request); packet.addProperty("skinId", id); packet.addProperty("mode", mode);
        if (source != null) packet.addProperty("url", source.toString());
        CompletableFuture<JsonObject> future = new CompletableFuture<>();
        PENDING.put(request, future);
        future.orTimeout(20, TimeUnit.SECONDS).whenComplete((value, error) -> PENDING.remove(request, future));
        try {
            if (!WebsocketClient.getInstance().sendSkinRequest(packet.toString())) {
                future.completeExceptionally(new IOException("Southside authentication connection is unavailable"));
            }
        } catch (RuntimeException error) { future.completeExceptionally(error); }
        return future;
    }

    public static void receive(String payload) {
        try {
            JsonObject packet = JsonParser.parseString(payload).getAsJsonObject();
            String id = packet.get("rid").getAsString();
            CompletableFuture<JsonObject> pending = PENDING.remove(id);
            if (pending != null) pending.complete(packet);
        } catch (RuntimeException ignored) { /* A malformed reply times out without touching the login or IRC state. */ }
    }

    public static void disconnected() {
        for (CompletableFuture<JsonObject> future : PENDING.values()) {
            future.completeExceptionally(new IOException("Southside authentication connection closed"));
        }
        PENDING.clear();
    }
}
