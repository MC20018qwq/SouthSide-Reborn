package dev.southside.bootstrap;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.AlgorithmParameters;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Properties;
import java.util.HashSet;
import java.nio.ByteBuffer;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.zip.ZipFile;
import dev.southside.bootstrap.NativeWebsocketClient;
import dev.southside.bootstrap.WebsocketClient;

/** Runs before Minecraft classes load. Only cloud release archives contain the descriptor. */
public final class CloudBootstrap {
    private static final long MAX_BYTES = 64L * 1024 * 1024;
    private static final byte[] SEALED_MAGIC = {'S', 'S', 'C', 'R', 0, 1, 13, 10};
    private static volatile boolean loaded;
    public static boolean isLoaded() { return loaded; }

    public Path prepareRuntime() {
        try (InputStream descriptor = CloudBootstrap.class.getResourceAsStream("/southside-cloud.properties")) {
            if (descriptor == null) return null; // Full development/release archives keep their existing login flow.
            Properties release = new Properties();
            release.load(descriptor);
            String build = release.getProperty("build", "");
            long size = Long.parseLong(release.getProperty("bytes", "0"));
            int count = Integer.parseInt(release.getProperty("classes", "0"));
            String format = release.getProperty("format", "jar-v1");
            if (!build.matches("[a-f0-9]{64}") || size < 1 || size > MAX_BYTES || count < 1 || count > 20000
                    || !("jar-v1".equals(format) || "sealed-v1".equals(format)))
                throw new IllegalStateException("Invalid cloud release descriptor");
            if (!NativeWebsocketClient.initializeLogin()) throw new IllegalStateException("Native login was not completed");
            String nonce = HexFormat.of().formatHex(new SecureRandom().generateSeed(32));
            JsonObject query = request("manifest", build);
            query.addProperty("nonce", nonce);
            JsonObject response = CloudChannel.request(query);
            byte[] key = verifyManifest(response, nonce, build, size, format);
            Path directory = null;
            Path bundle = null;
            Path transport = null;
            try {
                directory = Files.createTempDirectory("southside-runtime-");
                directory.toFile().deleteOnExit();
                bundle = directory.resolve(build + ".jar");
                bundle.toFile().deleteOnExit();
                transport = key == null ? bundle : directory.resolve(build + ".bin");
                download(transport, build, size);
                if (key != null) {
                    unseal(transport, bundle, key);
                    Files.delete(transport);
                }
                validateArchive(bundle, count);
                if (!WebsocketClient.getInstance().hasAccess(7)) throw new IllegalStateException("Authorization expired during cloud download");
                Path runtime = normalizeRuntime(bundle);
                loaded = true;
                return runtime;
            } finally {
                if (key != null) Arrays.fill(key, (byte) 0);
                if (!loaded) {
                    if (transport != null) Files.deleteIfExists(transport);
                    if (bundle != null) Files.deleteIfExists(bundle);
                    if (directory != null) Files.deleteIfExists(directory);
                }
            }
        } catch (Exception failure) {
            WebsocketClient.getInstance().disconnect();
            throw new IllegalStateException("Southside cloud runtime could not be loaded. Check the connection and restart login.", failure);
        }
    }

    /** FML discovers packages from ordinary entries; transport archives retain the directory layout. */
    private static Path normalizeRuntime(Path bundle) throws Exception {
        Path runtime = bundle.resolveSibling("runtime.jar");
        runtime.toFile().deleteOnExit();
        try (ZipFile input = new ZipFile(bundle.toFile());
             var output = new java.util.zip.ZipOutputStream(Files.newOutputStream(runtime))) {
            var names = new HashSet<String>();
            for (var entry : java.util.Collections.list(input.entries())) {
                String name = entry.getName();
                if (name.endsWith(".class/")) name = name.substring(0, name.length() - 1);
                else if (entry.isDirectory()) continue;
                if (!names.add(name)) throw new IllegalStateException("Duplicate runtime entry: " + name);
                output.putNextEntry(new java.util.zip.ZipEntry(name));
                try (InputStream bytes = input.getInputStream(entry)) { bytes.transferTo(output); }
                output.closeEntry();
            }
        }
        return runtime;
    }

    private static JsonObject request(String operation, String build) {
        JsonObject request = new JsonObject();
        request.addProperty("op", operation);
        request.addProperty("build", build);
        return request;
    }
    private static byte[] verifyManifest(JsonObject response, String nonce, String build, long size, String format) throws Exception {
        byte[] payload = Base64.getDecoder().decode(response.get("payload").getAsString());
        byte[] signature = Base64.getDecoder().decode(response.get("signature").getAsString());
        if (payload.length > 4096 || signature.length != 64) throw new IllegalStateException("Invalid cloud signature");
        byte[] point = Base64.getDecoder().decode("PAsz0XncOOX0h8vXrU6kHk1VqvU0X1jmERA3rgAkaqyLoV2+UUiI/O2xXEdz9Bu9k1y9I48WEy6E6+10L84GhA==");
        AlgorithmParameters parameters = AlgorithmParameters.getInstance("EC");
        parameters.init(new ECGenParameterSpec("secp256r1"));
        ECPublicKeySpec specification = new ECPublicKeySpec(new ECPoint(new BigInteger(1, Arrays.copyOfRange(point, 0, 32)),
                new BigInteger(1, Arrays.copyOfRange(point, 32, 64))), parameters.getParameterSpec(ECParameterSpec.class));
        Signature verifier = Signature.getInstance("SHA256withECDSAinP1363Format");
        verifier.initVerify(KeyFactory.getInstance("EC").generatePublic(specification));
        verifier.update(payload);
        if (!verifier.verify(signature)) throw new IllegalStateException("Cloud manifest signature rejected");
        JsonObject manifest = JsonParser.parseString(new String(payload, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
        long now = System.currentTimeMillis();
        long issued = manifest.get("issued").getAsLong(), expires = manifest.get("expires").getAsLong();
        boolean sealed = "sealed-v1".equals(format);
        if (manifest.get("v").getAsInt() != (sealed ? 2 : 1) || !"southside-cloud".equals(manifest.get("aud").getAsString())
                || !nonce.equals(manifest.get("nonce").getAsString()) || !build.equals(manifest.get("build").getAsString())
                || !build.equals(manifest.get("sha256").getAsString()) || size != manifest.get("bytes").getAsLong()
                || issued > now + 30000 || expires <= now || expires <= issued || expires - issued > 120000)
            throw new IllegalStateException("Cloud manifest identity or expiry mismatch");
        if (!sealed) return null;
        if (!format.equals(manifest.get("format").getAsString())
                || !"AES-256-GCM".equals(manifest.get("encryption").getAsString()))
            throw new IllegalStateException("Unsupported cloud runtime encryption");
        byte[] key = Base64.getDecoder().decode(manifest.get("key").getAsString());
        if (key.length != 32) throw new IllegalStateException("Invalid cloud runtime key");
        return key;
    }
    private static void unseal(Path transport, Path bundle, byte[] key) throws Exception {
        long length = Files.size(transport);
        if (length <= 36 || length > MAX_BYTES) throw new IllegalStateException("Invalid sealed runtime size");
        byte[] encrypted = Files.readAllBytes(transport);
        if (!Arrays.equals(SEALED_MAGIC, Arrays.copyOf(encrypted, 8)))
            throw new IllegalStateException("Invalid sealed runtime header");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                new GCMParameterSpec(128, Arrays.copyOfRange(encrypted, 8, 20)));
        cipher.updateAAD(SEALED_MAGIC);
        // Authenticate the complete ciphertext before writing any plaintext file.
        byte[] clear = cipher.doFinal(encrypted, 20, encrypted.length - 20);
        try {
            if (clear.length < 4 || ByteBuffer.wrap(clear).getInt() != 0x504b0304)
                throw new IllegalStateException("Invalid decrypted runtime archive");
            Files.write(bundle, clear);
        } finally { Arrays.fill(clear, (byte) 0); }
    }
    private static boolean matches(Path bundle, String hash, long size) throws Exception {
        if (!Files.isRegularFile(bundle) || Files.size(bundle) != size) return false;
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (InputStream input = Files.newInputStream(bundle)) {
            byte[] buffer = new byte[65536];
            for (int read; (read = input.read(buffer)) != -1;) digest.update(buffer, 0, read);
        }
        return hash.equals(HexFormat.of().formatHex(digest.digest()));
    }
    private static void download(Path bundle, String build, long size) throws Exception {
        Path temporary = Files.createTempFile(bundle.getParent(), "cloud-", ".part");
        long deadline = System.nanoTime() + java.util.concurrent.TimeUnit.MINUTES.toNanos(8);
        try {
            try (OutputStream output = Files.newOutputStream(temporary)) {
                for (long offset = 0; offset < size;) {
                    if (System.nanoTime() >= deadline) throw new IllegalStateException("Cloud download timed out");
                    JsonObject query = request("chunk", build);
                    query.addProperty("offset", offset);
                    JsonObject response = CloudChannel.request(query);
                    if (response.get("offset").getAsLong() != offset) throw new IllegalStateException("Unexpected cloud chunk offset");
                    byte[] bytes = Base64.getDecoder().decode(response.get("data").getAsString());
                    if (bytes.length != Math.min(24576L, size - offset)) throw new IllegalStateException("Invalid cloud chunk length");
                    output.write(bytes);
                    offset += bytes.length;
                }
            }
            if (!matches(temporary, build, size)) throw new IllegalStateException("Cloud runtime hash mismatch");
            Files.move(temporary, bundle, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally { Files.deleteIfExists(temporary); }
    }
    private static void validateArchive(Path bundle, int expected) throws Exception {
        int classes = 0;
        long expanded = 0;
        var names = new HashSet<String>();
        try (ZipFile zip = new ZipFile(bundle.toFile())) {
            var entries = zip.entries();
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                String name = entry.getName();
                if (name.endsWith(".class/")) name = name.substring(0, name.length() - 1);
                if (!name.endsWith(".class") || name.startsWith("/") || name.contains("..") || name.contains("\\")
                        || !names.add(name) || entry.getSize() < 8 || entry.getSize() > 4L * 1024 * 1024)
                    throw new IllegalStateException("Invalid cloud runtime entry");
                try (InputStream input = zip.getInputStream(entry)) {
                    byte[] magic = input.readNBytes(4);
                    if (magic.length != 4 || ByteBuffer.wrap(magic).getInt() != 0xcafebabe)
                        throw new IllegalStateException("Invalid cloud class header");
                }
                expanded += entry.getSize();
                if (++classes > expected || expanded > 128L * 1024 * 1024) throw new IllegalStateException("Cloud runtime exceeds limits");
            }
        }
        if (classes != expected) throw new IllegalStateException("Cloud runtime class count mismatch");
    }
}
