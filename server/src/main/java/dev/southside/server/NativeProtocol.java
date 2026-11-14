package dev.southside.server;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** Compatible server implementation of the recovered client protocol, not original server source. */
final class NativeProtocol {
    private static final Gson JSON = new GsonBuilder().disableHtmlEscaping().serializeNulls().create();
    private static final byte[] CLIENT_OUTGOING = Base64.getDecoder().decode("hwoa1+KlkH0kkkQYH7u1jbInVdZbDBbg/I9Z72iZIJk=");
    private static final byte[] CLIENT_INCOMING = Base64.getDecoder().decode("L+akszqYQPkvoQg/JGdk0uEU/HT158mJa+t/iyOmvFg=");
    private static final byte[] SIGNING = "YUCcKp93q0whbW7ce07VbfM0NOsAZCLHnlA9KwaPAvU=".getBytes(StandardCharsets.US_ASCII);
    private static final byte[] MASK_PASSWORD = ("w+JtJRzkXgNSRvUIFsNjAfM5kozXDzG0GrBV9loKy9Q="
        + "lcl7EhWVyPcfAHEHMz3z57iFCwZsTKRwP/5FB+OaqZs=").getBytes(StandardCharsets.US_ASCII);
    private static final byte[] STREAM_PASSWORD = ("eMSnzajmPvwTtvcerEZyFjO2JwA0BWz3NN+kDCg5AYc="
        + "5iICI8MRWZyHZ91iJ/QEzqF4VewXlhJ+CLT25Qlv5qc=").getBytes(StandardCharsets.US_ASCII);
    private static final SecureRandom RANDOM = new SecureRandom();

    record Credentials(int type, String username, String passwordDigest, String hardware, String card, String replayKey) {
        @Override public String toString() { return "Credentials[redacted]"; }
    }

    static JsonObject decode(String ciphertext) {
        if (ciphertext.length() > 65536) throw new ProtocolException("Packet too large.");
        try {
            byte[] encrypted = Base64.getDecoder().decode(ciphertext);
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(CLIENT_OUTGOING, "AES"));
            byte[] plaintext = cipher.doFinal(encrypted);
            try {
                JsonElement packet = JsonParser.parseString(new String(plaintext, StandardCharsets.UTF_8));
                if (!packet.isJsonObject()) throw new ProtocolException("Expected a JSON packet.");
                return packet.getAsJsonObject();
            } finally { Arrays.fill(plaintext, (byte) 0); }
        } catch (GeneralSecurityException | IllegalArgumentException failure) {
            throw new ProtocolException("Malformed encrypted packet.");
        }
    }

    static String encode(Map<String, Object> packet) {
        try {
            byte[] plaintext = JSON.toJson(new TreeMap<>(packet)).getBytes(StandardCharsets.UTF_8);
            Cipher cipher = Cipher.getInstance("AES/ECB/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(CLIENT_INCOMING, "AES"));
            return Base64.getEncoder().encodeToString(cipher.doFinal(plaintext));
        } catch (GeneralSecurityException failure) { throw new IllegalStateException("Protocol cipher unavailable", failure); }
    }

    static String sign(String material) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(SIGNING, "HmacSHA256"));
            String encoded = Base64.getEncoder().encodeToString(mac.doFinal(material.getBytes(StandardCharsets.UTF_8)));
            StringBuilder filtered = new StringBuilder();
            for (char value : encoded.toCharArray())
                if (value >= 'A' && value <= 'Z' || value >= 'a' && value <= 'z' || value >= '0' && value <= '9') filtered.append(value);
            return filtered.toString();
        } catch (GeneralSecurityException failure) { throw new IllegalStateException("Protocol MAC unavailable", failure); }
    }

    static boolean equal(String first, String second) {
        return MessageDigest.isEqual(first.getBytes(StandardCharsets.UTF_8), second.getBytes(StandardCharsets.UTF_8));
    }
    static String text(JsonObject packet, String name, int maximum) {
        JsonElement value = packet.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())
            throw new ProtocolException("Invalid field: " + name);
        String text = value.getAsString();
        if (text.indexOf(0) >= 0 || text.getBytes(StandardCharsets.UTF_8).length > maximum)
            throw new ProtocolException("Invalid field: " + name);
        return text;
    }
    static long integer(JsonObject packet, String name) {
        JsonElement value = packet.get(name);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber())
            throw new ProtocolException("Invalid field: " + name);
        try { return Long.parseLong(value.getAsString()); }
        catch (NumberFormatException failure) { throw new ProtocolException("Invalid integer: " + name); }
    }
    static long timestamp(JsonObject packet) {
        long value = integer(packet, "ts"), now = System.currentTimeMillis();
        if (value < now - 300000 || value > now + 300000) throw new ProtocolException("Invalid Packet.");
        return value;
    }
    static void verify(JsonObject packet, String material) {
        if (!equal(sign(material), text(packet, "s", 128))) throw new ProtocolException("Invalid access.");
    }
    static Credentials credentials(JsonObject packet) {
        int type = Math.toIntExact(integer(packet, "t"));
        String username = text(packet, "u", 255), password = text(packet, "p", 64), hardware = text(packet, "h", 128);
        AccountStore.validateUsername(username);
        if (!password.matches("[0-9a-f]{64}")) throw new ProtocolException("Invalid password digest.");
        if (!hardware.matches("[A-Za-z0-9]{1,128}")) throw new ProtocolException("Invalid hardware identifier.");
        String card = type == 4 || type == 5 ? text(packet, "ck", 255) : "";
        long now = timestamp(packet);
        verify(packet, username + password + hardware + card + now);
        String replayKey = sha256(type + ":" + username + ":" + hardware + ":" + now + ":" + text(packet, "s", 128));
        return new Credentials(type, username, password, hardware, card, replayKey);
    }

    static Map<String, Object> profile(int type, AccountStore.Account account, String hardware, String token, long tokenExpiry) {
        long now = System.currentTimeMillis();
        Map<String, Object> result = new TreeMap<>();
        result.put("t", type); result.put("i", account.id()); result.put("u", account.username());
        result.put("te", tokenExpiry); result.put("h", hardware); result.put("ae", account.expiresAt());
        result.put("a", account.enabled()); result.put("ts", now);
        if (type == 16) result.put("tk", token);
        String material = account.id() + account.username() + (type == 16 ? token : "") + tokenExpiry + hardware
            + (account.expiresAt() == null ? "null" : account.expiresAt().toString()) + account.enabled() + now;
        result.put("s", sign(material));
        return result;
    }

    static String token(String hardware, String username, String sessionToken) {
        byte[] plaintext = (hardware + " " + username + " " + sessionToken + " " + System.currentTimeMillis()).getBytes(StandardCharsets.UTF_8);
        byte[] nonce = randomBytes(12), seedInput = Arrays.copyOf(STREAM_PASSWORD, STREAM_PASSWORD.length + 12);
        System.arraycopy(nonce, 0, seedInput, STREAM_PASSWORD.length, 12);
        byte[] round = Arrays.copyOf(hash(seedInput), 48);
        System.arraycopy(nonce, 0, round, 32, 12);
        byte[] envelope = new byte[28 + plaintext.length];
        System.arraycopy(nonce, 0, envelope, 0, 12);
        System.arraycopy(randomBytes(16), 0, envelope, 12, 16);
        for (int offset = 0, counter = 0; offset < plaintext.length; offset += 32, counter++) {
            round[44] = (byte) (counter >>> 24); round[45] = (byte) (counter >>> 16);
            round[46] = (byte) (counter >>> 8); round[47] = (byte) counter;
            byte[] stream = hash(round);
            for (int i = 0; i < Math.min(32, plaintext.length - offset); i++)
                envelope[28 + offset + i] = (byte) (plaintext[offset + i] ^ stream[i]);
        }
        int mask = 0x7f4a7c15;
        for (int i = 0; i < MASK_PASSWORD.length; i++) {
            mask ^= (MASK_PASSWORD[i] & 255) << ((i & 3) * 8);
            mask = Integer.rotateLeft(mask, 7) + 0x6a09e667;
        }
        byte[] characters = Base64.getEncoder().encode(envelope);
        char[] digits = "0123456789ABCDEF".toCharArray();
        StringBuilder result = new StringBuilder(characters.length * 4);
        for (int i = 0; i < characters.length; i++) {
            int word = ((characters[i] ^ (mask >>> ((i & 3) * 8)) ^ (i * 37)) & 255) << 5;
            for (int shift = 12; shift >= 0; shift -= 4) result.append(digits[(word >>> shift) & 15]);
        }
        return result.toString();
    }
    static byte[] randomBytes(int count) { byte[] result = new byte[count]; RANDOM.nextBytes(result); return result; }
    static String randomToken() { return HexFormat.of().formatHex(randomBytes(32)); }
    static byte[] hash(byte[] value) {
        try { return MessageDigest.getInstance("SHA-256").digest(value); }
        catch (GeneralSecurityException failure) { throw new IllegalStateException(failure); }
    }
    static String sha256(String value) { return HexFormat.of().formatHex(hash(value.getBytes(StandardCharsets.UTF_8))); }
}
