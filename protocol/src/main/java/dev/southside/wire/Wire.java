package dev.southside.wire;

import com.google.gson.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.security.spec.*;
import java.util.*;

/** Versioned wire contract. Keep JSON names stable; never log request bodies. */
public final class Wire {
    public static final int VERSION = 1;
    public static final long WINDOW = 60_000, ACCESS = 120_000, REFRESH = 30L * 86400_000;
    public static final String ENDPOINT = "/v1/exchange", STREAM = "/v1/stream", TICKET_HEADER = "X-Southside-Ticket";
    public static final String CHALLENGE="challenge", REGISTER="register", LOGIN="login", REFRESH_OP="refresh",
        HEARTBEAT="heartbeat", BOOTSTRAP="bootstrap", REDEEM="redeem", PASSWORD="password",
        LOGOUT="logout", TICKET="ticket", ADMIN="admin";
    public static final Gson JSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final SecureRandom RANDOM = new SecureRandom();
    private Wire() {}
    public record Request(int v, String op, long ts, String nonce, String key, String body, String sig) {}
    public record Reply(String payload, String sig) {}
    public static JsonObject object(Object... kv) {
        JsonObject o=new JsonObject();
        for(int i=0;i<kv.length;i+=2) o.add((String)kv[i],JSON.toJsonTree(kv[i+1]));
        return o;
    }
    public static String str(JsonObject o,String k) {
        if (!o.has(k) || !o.get(k).isJsonPrimitive() || !o.get(k).getAsJsonPrimitive().isString())
            throw new IllegalArgumentException("Missing string: "+k);
        return o.get(k).getAsString();
    }
    public static String str(JsonObject o,String k,String fallback) {return o.has(k)?str(o,k):fallback;}
    public static long num(JsonObject o,String k) {return o.get(k).getAsLong();}
    public static boolean bool(JsonObject o,String k) {return o.has(k) && o.get(k).getAsBoolean();}
    public static byte[] bytes(String s) {return s.getBytes(StandardCharsets.UTF_8);}
    public static String b64(byte[] b) {return Base64.getEncoder().encodeToString(b);}
    public static byte[] un64(String s) {return Base64.getDecoder().decode(s);}
    public static String hash(byte[] b) {
        try {return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(b));}
        catch(GeneralSecurityException e) {throw new IllegalStateException(e);}
    }
    public static String hash(String s) {return hash(bytes(s));}
    public static String random() {byte[] b=new byte[32];RANDOM.nextBytes(b);return Base64.getUrlEncoder().withoutPadding().encodeToString(b);}
    public static KeyPair keyPair() {
        try {return KeyPairGenerator.getInstance("Ed25519").generateKeyPair();}
        catch(GeneralSecurityException e){throw new IllegalStateException(e);}
    }
    public static PublicKey publicKey(String s) throws GeneralSecurityException {return KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(un64(s)));}
    public static PrivateKey privateKey(String s) throws GeneralSecurityException {return KeyFactory.getInstance("Ed25519").generatePrivate(new PKCS8EncodedKeySpec(un64(s)));}
    public static String sign(PrivateKey key,String value) {
        try {Signature s=Signature.getInstance("Ed25519");s.initSign(key);s.update(bytes(value));return b64(s.sign());}
        catch(GeneralSecurityException e){throw new IllegalStateException(e);}
    }
    public static boolean check(PublicKey key,String value,String sig) {
        try {Signature s=Signature.getInstance("Ed25519");s.initVerify(key);s.update(bytes(value));return s.verify(un64(sig));}
        catch(GeneralSecurityException|IllegalArgumentException e){return false;}
    }
    public static String canonical(Request r) {
        return r.v()+"\n"+r.op()+"\n"+r.ts()+"\n"+r.nonce()+"\n"+r.key()+"\n"+hash(r.body());
    }
    public static Request request(String op,JsonObject body,KeyPair pair,long now) {
        Request r=new Request(VERSION,op,now,random(),b64(pair.getPublic().getEncoded()),JSON.toJson(body),"");
        return new Request(r.v(),r.op(),r.ts(),r.nonce(),r.key(),r.body(),sign(pair.getPrivate(),canonical(r)));
    }
    public static Reply reply(JsonObject payload,PrivateKey key) {
        String raw=JSON.toJson(payload);return new Reply(raw,sign(key,raw));
    }
}
