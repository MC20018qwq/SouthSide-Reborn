package dev.southside.server;

import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

/** Only the server owns the signing key; a client cannot mint or extend access. */
final class AccessLeases {
    private static final long LIFETIME = 90_000;
    private final PrivateKey key;

    AccessLeases(String keyFile) throws Exception {
        Path path = Path.of(keyFile);
        if (!Files.exists(path)) {
            key = null;
            System.getLogger(getClass().getName()).log(System.Logger.Level.WARNING,
                    "Access signing key is not configured; legacy authentication remains available");
            return;
        }
        if (Files.size(path) > 4096) throw new IllegalArgumentException("Invalid access signing key size");
        key = KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(Files.readAllBytes(path)));
        if (!(key instanceof java.security.interfaces.ECPrivateKey ec) || ec.getParams().getOrder().bitLength() != 256)
            throw new IllegalArgumentException("Access signing requires a P-256 private key");
    }

    Map<String, String> issue(AccountStore.Account account, String hardware, String token, long sessionExpiry, String nonce) {
        if (key == null) throw new ProtocolException("Signed access is not configured on this server.");
        if (!nonce.matches("[a-f0-9]{64}")) throw new ProtocolException("Update the client to enable signed access.");
        long now = System.currentTimeMillis();
        long expiry = Math.min(now + LIFETIME, sessionExpiry);
        if (account.expiresAt() != null) expiry = Math.min(expiry, account.expiresAt());
        if (!account.enabled() || expiry <= now) throw new ProtocolException("Account access has expired.");
        JsonObject payload = new JsonObject();
        payload.addProperty("v", 1); payload.addProperty("aud", "southside-client");
        payload.addProperty("id", account.id()); payload.addProperty("user", account.username());
        payload.addProperty("hardware", hardware); payload.addProperty("session", token);
        payload.addProperty("nonce", nonce); payload.addProperty("issued", now); payload.addProperty("expires", expiry);
        payload.addProperty("capabilities", 7);
        byte[] bytes = payload.toString().getBytes(StandardCharsets.UTF_8);
        return Map.of("lp", Base64.getEncoder().encodeToString(bytes), "ls", signPayload(bytes));
    }

    String signPayload(byte[] bytes) {
        if (key == null) throw new ProtocolException("Server signing is not configured");
        try {
            Signature signer = Signature.getInstance("SHA256withECDSAinP1363Format");
            signer.initSign(key); signer.update(bytes);
            return Base64.getEncoder().encodeToString(signer.sign());
        } catch (java.security.GeneralSecurityException failure) {
            throw new IllegalStateException("Could not sign server payload", failure);
        }
    }
}
