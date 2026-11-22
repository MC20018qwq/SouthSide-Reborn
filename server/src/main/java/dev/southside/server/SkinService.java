package dev.southside.server;

import com.google.gson.JsonObject;
import java.net.URI;
import java.util.Map;
import java.util.concurrent.*;
import org.java_websocket.WebSocket;
import org.java_websocket.exceptions.WebsocketNotConnectedException;

/** Skin requests share the authenticated WSS session; generation never occupies an auth worker. */
final class SkinService implements AutoCloseable {
    private static final System.Logger LOG = System.getLogger(SkinService.class.getName());
    private final SkinStore store;
    private final MineSkinClient mineskin = new MineSkinClient();
    private final ScheduledExecutorService generator = Executors.newSingleThreadScheduledExecutor(Thread.ofPlatform().daemon().name("shared-skin-generator").factory());
    private final ConcurrentHashMap<Long, Quota> reports = new ConcurrentHashMap<>();
    private volatile boolean closed;

    SkinService(AccountStore accounts) throws Exception {
        store = new SkinStore(accounts);
        store.importBundled();
        generator.scheduleWithFixedDelay(this::generateNext, 5, 5, TimeUnit.SECONDS);
    }

    void handle(WebSocket socket, long account, JsonObject packet) {
        String request = "";
        try {
            request = NativeProtocol.text(packet, "rid", 36);
            if (!request.matches("[A-Za-z0-9-]{1,36}")) throw new ProtocolException("Invalid skin request id");
            String id = NativeProtocol.text(packet, "skinId", 64);
            long rawMode = NativeProtocol.integer(packet, "mode");
            if (!id.matches("[A-Za-z0-9_-]{1,64}") || rawMode < 0 || rawMode > 1) throw new ProtocolException("Invalid skin identity");
            int mode = (int) rawMode;
            SignedSkin cached = store.get(id, mode);
            if (cached != null) {
                JsonObject response = cached.json();
                response.addProperty("rid", request); response.addProperty("status", "ready");
                send(socket, response); return;
            }
            boolean known = store.knownSource(id, mode);
            if (packet.has("url") && !known) {
                String url = NativeProtocol.text(packet, "url", 2048);
                URI source = MineSkinClient.neteaseImageUri(URI.create(url));
                if (!reports.computeIfAbsent(account, ignored -> new Quota()).accept()) throw new ProtocolException("Skin report quota exceeded; retry later");
                store.report(id, mode, source.toString(), account);
                known = true;
            }
            JsonObject response = new JsonObject();
            response.addProperty("rid", request); response.addProperty("status", known ? "pending" : "missing");
            response.addProperty("retryAfter", 15);
            send(socket, response);
        } catch (Exception failure) {
            JsonObject response = new JsonObject();
            response.addProperty("rid", request); response.addProperty("status", "error");
            response.addProperty("message", failure instanceof ProtocolException ? failure.getMessage() : "Skin service unavailable; retry later");
            send(socket, response);
            if (!(failure instanceof ProtocolException)) LOG.log(System.Logger.Level.WARNING, "Skin request failed: {0}", failure.getClass().getSimpleName());
        }
    }

    private void generateNext() {
        if (closed || System.currentTimeMillis() < mineskin.nextSubmission()) return;
        reports.entrySet().removeIf(entry -> entry.getValue().expired());
        SkinStore.Source source = null;
        try {
            source = store.claim();
            if (source == null) return;
            SignedSkin skin = mineskin.generate(URI.create(source.url()), source.mode(), () -> !closed);
            store.complete(source, skin);
            LOG.log(System.Logger.Level.INFO, "Stored shared NetEase skin {0}, model {1}", source.id(), source.mode());
        } catch (Exception failure) {
            if (failure instanceof InterruptedException) Thread.currentThread().interrupt();
            if (source != null) try {
                long backoff = Math.min(86400000L, 60000L << Math.min(10, source.attempts() - 1));
                store.retry(source, Math.max(System.currentTimeMillis() + backoff, mineskin.nextSubmission()), (failure instanceof java.io.IOException && failure.getMessage() != null) ? failure.getMessage() : failure.getClass().getSimpleName());
            } catch (Exception storageFailure) { LOG.log(System.Logger.Level.WARNING, "Could not update skin retry; database lease will expire"); }
            if (!closed) LOG.log(System.Logger.Level.WARNING, "Shared skin generation deferred: {0}", failure.getClass().getSimpleName());
        }
    }

    private static void send(WebSocket socket, JsonObject response) {
        if (socket.isOpen()) try { socket.send(NativeProtocol.encode(Map.of("t", 24, "m", response.toString()))); }
        catch (WebsocketNotConnectedException ignored) { }
    }
    @Override public void close() {
        closed = true; generator.shutdownNow();
        try { generator.awaitTermination(10, TimeUnit.SECONDS); }
        catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
    }
    private static final class Quota {
        private long start = System.currentTimeMillis();
        private int count;
        synchronized boolean accept() {
            if (expired()) { start = System.currentTimeMillis(); count = 0; }
            return ++count <= 10;
        }
        synchronized boolean expired() { return System.currentTimeMillis() - start >= 60000; }
    }
}
