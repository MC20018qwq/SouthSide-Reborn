package dev.southside.server;

import com.google.gson.JsonObject;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Arrays;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.Map;

/** Optional immutable release store. Existing clients do not use this protocol. */
final class CloudBundles {
    private static final byte[] SEALED_MAGIC = {'S', 'S', 'C', 'R', 0, 1, 13, 10};
    private record Bundle(Path file, long bytes, byte[] key) { }
    private final Map<String, Bundle> bundles = new HashMap<>();
    CloudBundles() throws Exception {
        String configured = System.getenv("SOUTHSIDE_CLOUD_DIRECTORY");
        if (configured == null || configured.isBlank()) return;
        Path directory = Path.of(configured);
        if (!Files.isDirectory(directory)) throw new IllegalArgumentException("Cloud release directory does not exist");
        try (var files = Files.list(directory)) {
            for (Path file : files.filter(p -> p.getFileName().toString().matches("[a-f0-9]{64}\\.(jar|bin)")).toList()) {
                if (bundles.size() >= 16) throw new IllegalArgumentException("Keep at most 16 cloud releases online");
                long size = Files.size(file);
                if (size < 1 || size > 64L * 1024 * 1024) throw new IllegalArgumentException("Invalid cloud release size");
                String hash = file.getFileName().toString().substring(0, 64);
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                try (InputStream input = Files.newInputStream(file)) {
                    byte[] buffer = new byte[65536];
                    for (int read; (read = input.read(buffer)) != -1;) digest.update(buffer, 0, read);
                }
                if (!hash.equals(HexFormat.of().formatHex(digest.digest()))) throw new IllegalArgumentException("Cloud release hash mismatch");
                byte[] key = null;
                if (file.getFileName().toString().endsWith(".bin")) {
                    Path keyFile = directory.resolve(hash + ".key");
                    if (!Files.isRegularFile(keyFile) || Files.size(keyFile) != 32)
                        throw new IllegalArgumentException("Missing or invalid cloud release key");
                    key = Files.readAllBytes(keyFile);
                    verifySealed(file, key);
                }
                if (bundles.putIfAbsent(hash, new Bundle(file, size, key)) != null)
                    throw new IllegalArgumentException("Duplicate cloud build identity");
            }
        }
        System.getLogger(getClass().getName()).log(System.Logger.Level.INFO, "Verified cloud releases: {0}", bundles.size());
    }
    private static void verifySealed(Path file, byte[] key) throws Exception {
        byte[] encrypted = Files.readAllBytes(file);
        if (encrypted.length <= 36 || !Arrays.equals(SEALED_MAGIC, Arrays.copyOf(encrypted, 8)))
            throw new IllegalArgumentException("Invalid sealed cloud header");
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(key, "AES"),
                new GCMParameterSpec(128, Arrays.copyOfRange(encrypted, 8, 20)));
        cipher.updateAAD(SEALED_MAGIC);
        byte[] clear = cipher.doFinal(encrypted, 20, encrypted.length - 20);
        try {
            if (clear.length < 4 || ByteBuffer.wrap(clear).getInt() != 0x504b0304)
                throw new IllegalArgumentException("Invalid sealed cloud archive");
        } finally { Arrays.fill(clear, (byte) 0); }
    }
    JsonObject handle(JsonObject request, AccessLeases signer) throws Exception {
        String id = NativeProtocol.text(request, "rid", 36);
        JsonObject response = new JsonObject();
        response.addProperty("rid", id);
        String build = NativeProtocol.text(request, "build", 64);
        Bundle bundle = bundles.get(build);
        if (bundle == null) {
            response.addProperty("error", "This client release is not available. Please update the client.");
            return response;
        }
        switch (NativeProtocol.text(request, "op", 16)) {
            case "manifest" -> {
                String nonce = NativeProtocol.text(request, "nonce", 64);
                if (!nonce.matches("[a-f0-9]{64}")) throw new ProtocolException("Invalid cloud request nonce");
                long now = System.currentTimeMillis();
                JsonObject payload = new JsonObject();
                payload.addProperty("v", bundle.key() == null ? 1 : 2); payload.addProperty("aud", "southside-cloud");
                payload.addProperty("build", build); payload.addProperty("sha256", build);
                payload.addProperty("bytes", bundle.bytes()); payload.addProperty("nonce", nonce);
                payload.addProperty("issued", now); payload.addProperty("expires", now + 90000);
                if (bundle.key() != null) {
                    payload.addProperty("format", "sealed-v1");
                    payload.addProperty("encryption", "AES-256-GCM");
                    payload.addProperty("key", Base64.getEncoder().encodeToString(bundle.key()));
                }
                byte[] bytes = payload.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
                response.addProperty("payload", Base64.getEncoder().encodeToString(bytes));
                response.addProperty("signature", signer.signPayload(bytes));
            }
            case "chunk" -> {
                long offset = NativeProtocol.integer(request, "offset");
                if (offset < 0 || offset >= bundle.bytes() || offset % 24576 != 0) throw new ProtocolException("Invalid cloud chunk offset");
                ByteBuffer data = ByteBuffer.allocate((int) Math.min(24576, bundle.bytes() - offset));
                try (FileChannel input = FileChannel.open(bundle.file(), StandardOpenOption.READ)) {
                    input.position(offset);
                    while (data.hasRemaining()) if (input.read(data) < 0) throw new java.io.IOException("Truncated cloud release");
                }
                response.addProperty("offset", offset);
                response.addProperty("data", Base64.getEncoder().encodeToString(data.array()));
            }
            default -> throw new ProtocolException("Unsupported cloud operation");
        }
        return response;
    }
}
