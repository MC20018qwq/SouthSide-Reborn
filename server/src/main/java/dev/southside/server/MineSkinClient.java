package dev.southside.server;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.awt.AlphaComposite;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Iterator;
import java.util.Locale;
import java.util.concurrent.CancellationException;
import java.util.function.BooleanSupplier;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

/** Free anonymous MineSkin v2 queue, serialized by SkinService with server-directed backoff. */
final class MineSkinClient {
    private static final String API = "https://api.mineskin.org/v2";
    private long nextSubmission;

    long nextSubmission() { return nextSubmission; }

    SignedSkin generate(URI image, int mode, BooleanSupplier active) throws IOException, InterruptedException {
        checkActive(active);
        byte[] png = normalize(download(image));
        JsonObject body = new JsonObject();
        body.addProperty("url", "data:image/png;base64," + Base64.getEncoder().encodeToString(png));
        body.addProperty("variant", mode == 1 ? "slim" : "classic");
        body.addProperty("visibility", "unlisted");
        long deadline = System.currentTimeMillis() + Duration.ofMinutes(3).toMillis();
        JsonObject response = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            waitUntil(nextSubmission, deadline, active);
            var http = SkinHttp.send(SkinHttp.request(URI.create(API + "/queue"))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build(), 131072);
            response = SkinHttp.json(http);
            updateLimit(http, response);
            if (http.statusCode() == 429) continue;
            requireSuccess(http, response);
            break;
        }
        if (response == null || !success(response)) throw new IOException("MineSkin generation is rate limited; retry later");
        while (true) {
            checkActive(active);
            if (response.has("skin") && response.get("skin").isJsonObject()) return skin(response, mode);
            JsonObject job = response.getAsJsonObject("job");
            if (job == null) throw new IOException("MineSkin returned no job or signed skin");
            String status = job.get("status").getAsString();
            if ("failed".equals(status) || "unknown".equals(status)) throw new IOException("MineSkin skin job " + status);
            String endpoint;
            if ("completed".equals(status) && job.has("result")) {
                endpoint = "/skins/" + identifier(job.get("result").getAsString());
            } else {
                endpoint = "/queue/" + identifier(job.get("id").getAsString());
            }
            waitUntil(System.currentTimeMillis() + 1500, deadline, active);
            var http = SkinHttp.send(SkinHttp.request(URI.create(API + endpoint)).GET().build(), 131072);
            JsonObject poll = SkinHttp.json(http);
            if (http.statusCode() == 429) {
                updateLimit(http, poll);
                waitUntil(nextSubmission, deadline, active);
                continue;
            }
            requireSuccess(http, poll);
            response = poll;
        }
    }

    private static SignedSkin skin(JsonObject response, int mode) throws IOException {
        try {
            SignedSkin skin = SignedSkin.read(response.getAsJsonObject("skin").getAsJsonObject("texture").getAsJsonObject("data"));
            if (skin.mode() != mode) throw new IOException("MineSkin returned a different arm model");
            return skin;
        } catch (RuntimeException error) { throw new IOException("MineSkin returned an invalid signed texture"); }
    }

    private void updateLimit(HttpResponse<?> response, JsonObject json) {
        long now = System.currentTimeMillis();
        long delay = response.statusCode() == 429 ? 60000 : 6000;
        try {
            JsonObject rate = json.getAsJsonObject("rateLimit");
            if (rate != null) {
                JsonObject next = rate.getAsJsonObject("next");
                if (next != null && next.has("relative")) delay = Math.max(delay, next.get("relative").getAsLong());
                if (next != null && next.has("absolute")) delay = Math.max(delay, next.get("absolute").getAsLong() - now);
                JsonObject interval = rate.getAsJsonObject("delay");
                if (interval != null && interval.has("millis")) delay = Math.max(delay, interval.get("millis").getAsLong());
            }
            String retry = response.headers().firstValue("Retry-After").orElse("");
            if (!retry.isEmpty()) {
                try { delay = Math.max(delay, Long.parseLong(retry) * 1000); }
                catch (NumberFormatException ignored) {
                    delay = Math.max(delay, ZonedDateTime.parse(retry, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant().toEpochMilli() - now);
                }
            }
        } catch (RuntimeException ignored) { /* Keep a conservative delay if optional headers are malformed. */ }
        nextSubmission = now + Math.max(0, Math.min(delay, Duration.ofDays(1).toMillis()));
    }

    private static void waitUntil(long target, long deadline, BooleanSupplier active) throws IOException, InterruptedException {
        if (target > deadline || System.currentTimeMillis() > deadline) throw new IOException("MineSkin queue timed out; retry later");
        while (System.currentTimeMillis() < target) {
            checkActive(active);
            Thread.sleep(Math.min(500, Math.max(1, target - System.currentTimeMillis())));
        }
        checkActive(active);
    }

    private static void checkActive(BooleanSupplier active) {
        if (!active.getAsBoolean()) throw new CancellationException("NEL skin session closed");
    }
    private static String identifier(String id) throws IOException {
        if (!id.matches("[A-Za-z0-9_-]{1,128}")) throw new IOException("Invalid MineSkin result identifier");
        return id;
    }
    private static boolean success(JsonObject json) {
        JsonElement value = json.get("success");
        return value != null && value.isJsonPrimitive() && value.getAsBoolean();
    }
    private static void requireSuccess(HttpResponse<?> http, JsonObject json) throws IOException {
        if (http.statusCode() < 200 || http.statusCode() >= 300 || !success(json)) {
            throw new IOException("MineSkin returned HTTP " + http.statusCode());
        }
    }

    static URI neteaseImageUri(URI uri) throws IOException {
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        if (!(host.endsWith(".netease.com") || host.endsWith(".nosdn.127.net"))
                || uri.getUserInfo() != null || uri.getPort() != -1
                || !("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))) {
            throw new IOException("Unexpected NetEase skin CDN URL");
        }
        return "http".equalsIgnoreCase(uri.getScheme()) ? URI.create("https" + uri.toString().substring(4)) : uri;
    }

    private static byte[] download(URI uri) throws IOException, InterruptedException {
        for (int redirect = 0; redirect <= 3; redirect++) {
            uri = neteaseImageUri(uri);
            var http = SkinHttp.send(SkinHttp.request(uri).GET().build(), 4 * 1024 * 1024);
            if (http.statusCode() >= 300 && http.statusCode() < 400) {
                String location = http.headers().firstValue("Location").orElseThrow(() -> new IOException("Empty skin redirect"));
                uri = uri.resolve(location);
            } else {
                if (http.statusCode() != 200) throw new IOException("Skin download returned HTTP " + http.statusCode());
                return http.body();
            }
        }
        throw new IOException("Too many skin CDN redirects");
    }

    private static byte[] normalize(byte[] data) throws IOException {
        try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) throw new IOException("NetEase skin is not a supported PNG");
            ImageReader reader = readers.next();
            try {
                if (!"png".equalsIgnoreCase(reader.getFormatName())) throw new IOException("NetEase skin is not a PNG");
                reader.setInput(input);
                int width = reader.getWidth(0), height = reader.getHeight(0);
                if (width < 64 || width > 2048 || width % 64 != 0 || !(height == width || height * 2 == width)) {
                    throw new IOException("Unsupported skin dimensions: " + width + "x" + height);
                }
                BufferedImage image = reader.read(0);
                if (width != 64) {
                    var scaled = new BufferedImage(64, height == width ? 64 : 32, BufferedImage.TYPE_INT_ARGB);
                    var graphics = scaled.createGraphics();
                    try {
                        graphics.setComposite(AlphaComposite.Src);
                        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                        graphics.drawImage(image, 0, 0, scaled.getWidth(), scaled.getHeight(), null);
                    } finally { graphics.dispose(); }
                    image = scaled;
                }
                var output = new ByteArrayOutputStream();
                if (!ImageIO.write(image, "png", output)) throw new IOException("No PNG writer available");
                return output.toByteArray();
            } finally { reader.dispose(); }
        }
    }
}
