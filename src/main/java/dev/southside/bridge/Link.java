package dev.southside.bridge;

import com.google.gson.*;
import dev.southside.wire.Wire;
import java.io.*;
import java.net.*;
import java.net.http.*;
import java.security.*;
import java.security.cert.*;
import java.time.Duration;
import java.util.*;
import javax.net.ssl.*;
import static dev.southside.wire.Wire.*;

/** Pinned transport. Trust checks run during TLS, before a password or token is sent. */
public final class Link {
    public static final class Failure extends RuntimeException {
        public final String code;
        public Failure(String code){super(code);this.code=code;}
    }
    private final URI base;
    private final PublicKey responseKey;
    private final SSLContext tls;
    private final HttpClient http;
    private final KeyPair pair;
    public Link(KeyPair pair)throws Exception {
        base=URI.create(Destination.ORIGIN);
        if(!"https".equals(base.getScheme())||base.getHost()==null||base.getUserInfo()!=null
            ||base.getHost().endsWith(".invalid")||base.getQuery()!=null||base.getFragment()!=null
            ||(!base.getPath().isEmpty()&&!base.getPath().equals("/")))
            throw new Failure("CONFIG_ENDPOINT");
        responseKey=publicKey(Destination.RESPONSE_KEY);
        Set<String> pins=new HashSet<>();
        pins.add(Destination.SPKI);
        if(pins.isEmpty()||pins.stream().anyMatch(v->!v.matches("[a-f0-9]{64}")))throw new Failure("CONFIG_PIN");
        TrustManagerFactory factory=TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        KeyStore roots=KeyStore.getInstance(KeyStore.getDefaultType());roots.load(null,null);
        var certificate=(X509Certificate)CertificateFactory.getInstance("X.509")
            .generateCertificate(new ByteArrayInputStream(un64(Destination.TLS_CERTIFICATE)));
        certificate.checkValidity();
        roots.setCertificateEntry("southside-service",certificate);
        factory.init(roots);
        X509ExtendedTrustManager delegate=Arrays.stream(factory.getTrustManagers())
            .filter(X509ExtendedTrustManager.class::isInstance).map(X509ExtendedTrustManager.class::cast).findFirst().orElseThrow();
        tls=SSLContext.getInstance("TLS");
        tls.init(null,new TrustManager[]{new PinnedTrust(delegate,pins)},new SecureRandom());
        SSLParameters parameters=new SSLParameters();parameters.setEndpointIdentificationAlgorithm("HTTPS");
        http=HttpClient.newBuilder().sslContext(tls).sslParameters(parameters).connectTimeout(Duration.ofSeconds(8))
            .proxy(new ProxySelector() {
                public List<Proxy> select(URI uri){return List.of(Proxy.NO_PROXY);}
                public void connectFailed(URI uri,SocketAddress address,IOException failure){}
            })
            .followRedirects(HttpClient.Redirect.NEVER).build();
        this.pair=pair;
    }
    public JsonObject call(String op,JsonObject body)throws Exception {
        Request r=request(op,body,pair,System.currentTimeMillis());
        HttpRequest request=HttpRequest.newBuilder(base.resolve(ENDPOINT)).timeout(Duration.ofSeconds(15))
            .header("Content-Type","application/json").header("Accept","application/json")
            .POST(HttpRequest.BodyPublishers.ofString(JSON.toJson(r))).build();
        HttpResponse<InputStream> response=http.send(request,HttpResponse.BodyHandlers.ofInputStream());
        byte[] raw;
        try(InputStream in=response.body()){raw=in.readNBytes(262145);}
        if(raw.length>262144)throw new Failure("RESPONSE_SIZE");
        Reply reply;
        try{reply=JSON.fromJson(new String(raw,java.nio.charset.StandardCharsets.UTF_8),Reply.class);}
        catch(RuntimeException e){throw new Failure("RESPONSE_SIGNATURE");}
        if(reply==null||reply.payload()==null||reply.sig()==null||!check(responseKey,reply.payload(),reply.sig()))throw new Failure("RESPONSE_SIGNATURE");
        JsonObject payload=JsonParser.parseString(reply.payload()).getAsJsonObject();
        long serverTime=num(payload,"serverTime"),now=System.currentTimeMillis();
        if(!str(payload,"nonce").equals(r.nonce())||serverTime<now-WINDOW||serverTime>now+WINDOW)throw new Failure("RESPONSE_BINDING");
        if(!bool(payload,"ok"))throw new Failure(str(payload,"error"));
        if(response.statusCode()!=200)throw new Failure("HTTP_STATUS");
        return payload.getAsJsonObject("data");
    }
    public String device(){return hash(b64(pair.getPublic().getEncoded()));}
    public URI stream(){return URI.create("wss://"+base.getRawAuthority()+STREAM);}
    public SSLContext tls(){return tls;}
    private static final class PinnedTrust extends X509ExtendedTrustManager {
        final X509ExtendedTrustManager delegate;final Set<String> pins;
        PinnedTrust(X509ExtendedTrustManager delegate,Set<String> pins){this.delegate=delegate;this.pins=pins;}
        private void pin(X509Certificate[] chain)throws CertificateException {
            if(chain.length==0||!pins.contains(hash(chain[0].getPublicKey().getEncoded())))throw new CertificateException("SPKI mismatch");
        }
        public void checkServerTrusted(X509Certificate[] c,String a)throws CertificateException{delegate.checkServerTrusted(c,a);pin(c);}
        public void checkServerTrusted(X509Certificate[] c,String a,java.net.Socket s)throws CertificateException{delegate.checkServerTrusted(c,a,s);pin(c);}
        public void checkServerTrusted(X509Certificate[] c,String a,SSLEngine e)throws CertificateException{delegate.checkServerTrusted(c,a,e);pin(c);}
        public void checkClientTrusted(X509Certificate[] c,String a)throws CertificateException{delegate.checkClientTrusted(c,a);}
        public void checkClientTrusted(X509Certificate[] c,String a,java.net.Socket s)throws CertificateException{delegate.checkClientTrusted(c,a,s);}
        public void checkClientTrusted(X509Certificate[] c,String a,SSLEngine e)throws CertificateException{delegate.checkClientTrusted(c,a,e);}
        public X509Certificate[] getAcceptedIssuers(){return delegate.getAcceptedIssuers();}
    }
}
