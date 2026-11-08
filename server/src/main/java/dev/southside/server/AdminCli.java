package dev.southside.server;

import com.google.gson.*;
import dev.southside.wire.Wire;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import java.security.*;
import java.net.URI;
import java.nio.file.*;
import static dev.southside.wire.Wire.*;

/** Usage: admin payload.json output.json. Secrets never appear in command-line arguments. */
public final class AdminCli {
    public static void local(String input,String output)throws Exception {
        KeyStore roots=KeyStore.getInstance(KeyStore.getDefaultType());roots.load(null,null);
        roots.setCertificateEntry("local",LocalSetup.certificate());
        TrustManagerFactory trust=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());trust.init(roots);
        SSLContext ssl=SSLContext.getInstance("TLS");ssl.init(null,trust.getTrustManagers(),new SecureRandom());
        String pin=hash(roots.getCertificate("local").getPublicKey().getEncoded());
        send(input,output,URI.create(LocalSetup.ORIGIN),pin,LocalSetup.signing().getPublic(),LocalSetup.adminSecret(),ssl);
    }
    private static void send(String input,String output,URI base,String pin,PublicKey key,String secret,SSLContext ssl)throws Exception {
        JsonObject body=JsonParser.parseString(Files.readString(Path.of(input))).getAsJsonObject();
        body.addProperty("secret",secret);
        Request request=request(ADMIN,body,keyPair(),System.currentTimeMillis());
        HttpsURLConnection conn=(HttpsURLConnection)base.resolve(ENDPOINT).toURL().openConnection();
        if(ssl!=null)conn.setSSLSocketFactory(ssl.getSocketFactory());
        conn.setRequestMethod("POST");conn.setDoOutput(true);conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(8000);conn.setReadTimeout(15000);conn.setRequestProperty("Content-Type","application/json");
        conn.connect();
        try {
            if(!hash(conn.getServerCertificates()[0].getPublicKey().getEncoded()).equals(pin))throw new SecurityException("TLS pin mismatch");
            try(var out=conn.getOutputStream()){out.write(bytes(JSON.toJson(request)));}
            int status=conn.getResponseCode();
            byte[] response;
            try(var in=status==200?conn.getInputStream():conn.getErrorStream()){response=in.readNBytes(1048577);}
            if(response.length>1048576)throw new SecurityException("Response too large");
            Reply reply=JSON.fromJson(new String(response,java.nio.charset.StandardCharsets.UTF_8),Reply.class);
            if(!check(key,reply.payload(),reply.sig()))throw new SecurityException("Reply signature mismatch");
            JsonObject result=JsonParser.parseString(reply.payload()).getAsJsonObject();
            if(!str(result,"nonce").equals(request.nonce()))throw new SecurityException("Reply nonce mismatch");
            if(!bool(result,"ok"))throw new IllegalStateException(str(result,"error"));
            Files.writeString(Path.of(output),JSON.toJson(result.get("data")),StandardOpenOption.CREATE_NEW);
            System.out.println("Result written to the requested file. Card plaintext is returned only once.");
        }finally{conn.disconnect();}
    }
}
