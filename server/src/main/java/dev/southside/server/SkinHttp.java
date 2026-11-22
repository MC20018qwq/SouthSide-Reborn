package dev.southside.server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;

final class SkinHttp {
    private static final HttpClient CLIENT = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER).build();

    static HttpRequest.Builder request(URI uri) {
        return HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(30))
                .header("User-Agent", "Southside-NEL/3.0 (shared skin service)");
    }

    static HttpResponse<byte[]> send(HttpRequest request, int limit) throws IOException, InterruptedException {
        return CLIENT.send(request, info -> new LimitedBody(limit));
    }

    static JsonObject json(HttpResponse<byte[]> response) throws IOException {
        try { return JsonParser.parseString(new String(response.body(), StandardCharsets.UTF_8)).getAsJsonObject(); }
        catch (RuntimeException error) { throw new IOException("Skin service returned invalid JSON (HTTP " + response.statusCode() + ")"); }
    }

    /** Java 21 equivalent of BodyHandlers.limiting; the request timeout covers the entire body. */
    private static final class LimitedBody implements HttpResponse.BodySubscriber<byte[]> {
        private final HttpResponse.BodySubscriber<byte[]> delegate = HttpResponse.BodySubscribers.ofByteArray();
        private final int limit;
        private Flow.Subscription subscription;
        private long received;
        private boolean failed;
        LimitedBody(int limit) { this.limit = limit; }
        @Override public CompletionStage<byte[]> getBody() { return delegate.getBody(); }
        @Override public void onSubscribe(Flow.Subscription subscription) { this.subscription = subscription; delegate.onSubscribe(subscription); }
        @Override public void onNext(List<ByteBuffer> buffers) {
            if (failed) return;
            for (ByteBuffer buffer : buffers) received += buffer.remaining();
            if (received > limit) {
                failed = true;
                subscription.cancel();
                delegate.onError(new IOException("Skin response is too large"));
            } else delegate.onNext(buffers);
        }
        @Override public void onError(Throwable failure) { if (!failed) { failed = true; delegate.onError(failure); } }
        @Override public void onComplete() { if (!failed) delegate.onComplete(); }
    }
}
