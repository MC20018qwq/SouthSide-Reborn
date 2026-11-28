package dev.southside.bootstrap;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import dev.southside.bootstrap.NativeWebsocketClient;
import dev.southside.bootstrap.WebsocketClient;

/** Correlates bounded requests on the existing native-authenticated WSS session. */
public final class CloudChannel {
    private static final ConcurrentHashMap<String, CompletableFuture<JsonObject>> pending = new ConcurrentHashMap<>();
    private CloudChannel() { }

    static JsonObject request(JsonObject request) throws Exception {
        if (pending.size() >= 2) throw new IllegalStateException("Too many cloud requests");
        String id = UUID.randomUUID().toString();
        request.addProperty("rid", id);
        CompletableFuture<JsonObject> response = new CompletableFuture<>();
        pending.put(id, response);
        try {
            if (!(WebsocketClient.getInstance() instanceof NativeWebsocketClient connection)
                    || !connection.requestCloud(request.toString()))
                throw new IllegalStateException("Cloud download requires an authenticated connection");
            JsonObject result = response.get(Duration.ofSeconds(20).toMillis(), TimeUnit.MILLISECONDS);
            if (result.has("error")) throw new IllegalStateException(result.get("error").getAsString());
            return result;
        } finally { pending.remove(id); }
    }
    public static void receive(String text) {
        try {
            if (text.length() > 48000) return;
            JsonObject packet = JsonParser.parseString(text).getAsJsonObject();
            String id = packet.get("rid").getAsString();
            CompletableFuture<JsonObject> response = pending.get(id);
            if (response != null) response.complete(packet);
        } catch (RuntimeException ignored) { /* An invalid response never completes a pending request. */ }
    }
    public static void disconnected() {
        pending.values().forEach(result -> result.completeExceptionally(new IllegalStateException("Cloud connection closed; restart login")));
    }
}
