package dev.southside.server;

import io.javalin.Javalin;
import dev.southside.wire.Wire;
import java.security.KeyStore;
import java.time.Clock;
import java.util.concurrent.*;
import org.eclipse.jetty.server.*;
import org.eclipse.jetty.util.ssl.SslContextFactory;
import static dev.southside.wire.Wire.*;

public final class Main {
    public static void main(String[] args)throws Exception {
        if(args.length==3 && args[0].equals("local-admin")){AdminCli.local(args[1],args[2]);return;}
        if(args.length>1 || (args.length==1 && !args[0].equals("local")))throw new IllegalArgumentException("Unsupported command");
        Config config=LocalSetup.config();
        Database db=new Database(config.database(),config.dbUser(),config.dbPassword());
        IdentityService service=new IdentityService(db,config,Clock.systemUTC());
        Javalin app=create(service,LocalSetup.keyStore(),LocalSetup.tlsPassword());
        var maintenance=Executors.newSingleThreadScheduledExecutor();
        maintenance.scheduleWithFixedDelay(()->{try{service.cleanup();}catch(Exception e){System.err.println("Maintenance failed: "+e.getClass().getSimpleName());}},30,30,TimeUnit.SECONDS);
        Runtime.getRuntime().addShutdownHook(new Thread(()->{app.stop();maintenance.shutdownNow();db.close();}));
        app.start(config.host(),config.port());
    }
    public static Javalin create(IdentityService service) {
        return create(service,null,null);
    }
    public static Javalin create(IdentityService service,KeyStore keyStore,String password) {
        Javalin app=Javalin.create(c->{
            c.http.maxRequestSize=24_576;
            c.showJavalinBanner=false;
            c.jetty.modifyWebSocketServletFactory(f->f.setMaxTextMessageSize(4096));
            if(keyStore!=null)c.jetty.addConnector((server,httpConfig)->{
                SslContextFactory.Server ssl=new SslContextFactory.Server();
                ssl.setKeyStore(keyStore);ssl.setKeyStorePassword(password);
                ssl.setIncludeProtocols("TLSv1.3","TLSv1.2");
                HttpConfiguration https=new HttpConfiguration(httpConfig);https.addCustomizer(new SecureRequestCustomizer());
                ServerConnector connector=new ServerConnector(server,new SslConnectionFactory(ssl,"http/1.1"),new HttpConnectionFactory(https));
                connector.setHost(service.config.host());connector.setPort(service.config.port());
                return connector;
            });
        });
        app.before(ctx->{
            service.limits.take("route:"+clientIp(ctx,service.config),240);
            ctx.header("Cache-Control","no-store");
            ctx.header("X-Content-Type-Options","nosniff");
        });
        app.post(ENDPOINT,ctx->{
            Wire.Request r=null;
            int status=200;
            com.google.gson.JsonObject payload;
            try {
                r=JSON.fromJson(ctx.body(),Wire.Request.class);
                String ip=clientIp(ctx,service.config);
                payload=object("ok",true,"data",service.exchange(r,ip));
            } catch(Problem e) {
                status=e.status;payload=object("ok",false,"error",e.code);
                if(r!=null && e.status!=429 && !e.code.equals("REPLAY")) {
                    Wire.Request failed=r;
                    try{service.db.tx(c->{
                        service.audit(c,"request", "request.rejected",failed.op()!=null&&failed.op().matches("[a-z]{3,16}")?failed.op():"invalid",
                            e.code+";peer="+ctx.ip());return null;
                    });}catch(RuntimeException ignored){}
                }
            } catch(com.google.gson.JsonParseException|IllegalArgumentException|NullPointerException e) {
                status=400;payload=object("ok",false,"error","BAD_REQUEST");
            } catch(Exception e) {
                status=500;payload=object("ok",false,"error","INTERNAL");
                // No bodies, stack traces containing SQL arguments, passwords or tokens.
                System.err.println("Exchange failure: "+e.getClass().getSimpleName());
            }
            payload.addProperty("nonce",r==null?"":r.nonce());
            payload.addProperty("serverTime",service.now());
            ctx.status(status).contentType("application/json").result(JSON.toJson(reply(payload,service.config.signing().getPrivate())));
        });
        new StreamHub(service).install(app);
        app.exception(Problem.class,(e,ctx)->ctx.status(e.status).result(e.code));
        return app;
    }
    private static String clientIp(io.javalin.http.Context ctx,Config config) {
        if(!config.trustedProxy())return ctx.ip();
        String forwarded=ctx.header("X-Southside-Client-IP");
        Problem.require(forwarded!=null && forwarded.matches("[0-9a-fA-F:.]{3,64}"),400,"PROXY_IP");
        return forwarded;
    }
}
