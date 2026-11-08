package dev.southside.auth;

import com.google.gson.*;
import dev.southside.bridge.*;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import static dev.southside.wire.Wire.*;

/** Account facade; disk and network work stay on its worker. */
public final class LoginService implements AutoCloseable {
    public record Session(String username,UUID id) {}
    public record SocketLink(java.net.URI uri,javax.net.ssl.SSLContext tls,String ticket) {}
    private final Path directory;
    private final String version;
    private final ScheduledExecutorService worker=Executors.newSingleThreadScheduledExecutor(r->{
        Thread t=new Thread(r,"southside-link");t.setDaemon(true);return t;
    });
    private Pocket pocket;
    private Link link;
    private String hwid;
    private String access="",refresh="",sid="";
    private boolean remember;
    private long nextBeat;
    private volatile Session session;
    private volatile Stamp stamp;
    private volatile String message="请登录后继续";
    private volatile boolean subscribed;
    private volatile Runnable changed=()->{};
    public LoginService(Path directory,String version) {
        this.directory=directory;this.version=version;
        worker.scheduleWithFixedDelay(this::pulse,1,1,TimeUnit.SECONDS);
    }
    public void onChanged(Runnable callback){changed=Objects.requireNonNull(callback);}
    public boolean isAvailable(){return link!=null;}
    public Optional<Session> getSession(){return Optional.ofNullable(session);}
    public boolean ready(){Stamp s=stamp;return s!=null&&s.live();}
    public boolean subscribed(){return subscribed;}
    public String message(){return message;}
    public String resource(boolean vertex) {
        Stamp s=stamp;if(s==null||!s.live())throw new Link.Failure("SESSION_EXPIRED");
        return vertex?s.vertex:s.fragment;
    }
    private record Stamp(String sid,String device,long deadline,String material,String vertex,String fragment) {
        boolean live(){return System.nanoTime()<deadline && material.length()>=32 && !vertex.isEmpty()&&!fragment.isEmpty();}
    }
    private void ensure()throws Exception {
        if(pocket==null)pocket=new Pocket(directory);
        if(link==null)link=new Link(pocket.pair());
    }
    private JsonObject facts()throws Exception {
        if(hwid==null)hwid=HardwareId.collect();
        return object("hwid",hwid,"version",version,"risk",Footprint.risk());
    }
    @FunctionalInterface private interface Job<T>{T run()throws Exception;}
    private <T>CompletableFuture<T> submit(Job<T> job) {
        CompletableFuture<T> future=new CompletableFuture<>();
        worker.execute(()->{
            try {ensure();future.complete(job.run());}
            catch(Exception e){
                message=explain(e);
                if(e instanceof Link.Failure f && f.code.equals("SUBSCRIPTION_EXPIRED"))subscribed=false;
                if(e instanceof Link.Failure f && accountEnding(f.code))try{end(true);}catch(Exception ignored){}
                future.completeExceptionally(e);changed.run();
            }
        });
        return future;
    }
    public CompletableFuture<Boolean> restore() {
        return submit(()->{
            if(pocket.refresh().isEmpty())return false;
            remember=true;refresh=pocket.refresh();
            try {rotate();load();return true;}
            catch(Link.Failure e) {
                if(accountEnding(e.code))end(true);
                if(e.code.equals("SUBSCRIPTION_EXPIRED")){subscribed=false;message=explain(e);return false;}
                throw e;
            }
        });
    }
    private JsonObject proof(String name,String password)throws Exception {
        JsonObject challenge=link.call(CHALLENGE,object("username",name));
        JsonObject body=facts();body.addProperty("username",name);body.addProperty("password",password);
        body.addProperty("challenge",str(challenge,"challenge"));return body;
    }
    public CompletableFuture<Session> register(String name,String password,String code) {
        return submit(()->{
            JsonObject body=proof(name,password);body.addProperty("code",code.strip());
            JsonObject response=link.call(REGISTER,body);
            remember=false;stamp=null;accept(response);load();
            return session;
        });
    }
    public CompletableFuture<Session> login(String name,String password){return login(name,password,false);}
    public CompletableFuture<Session> login(String name,String password,boolean remember) {
        return submit(()->{
            JsonObject response=link.call(LOGIN,proof(name,password));
            this.remember=remember;accept(response);
            stamp=null;
            if(subscribed)load();else message="登录成功，请兑换卡密激活订阅";
            return session;
        });
    }
    public CompletableFuture<Void> redeem(String code) {
        return submit(()->{
            requireAccount();rotate();link.call(REDEEM,object("access",access,"code",code.strip()));
            subscribed=true;load();message="兑换成功";return null;
        });
    }
    public CompletableFuture<SocketLink> socketLink() {
        return submit(()->{
            if(!ready())throw new Link.Failure("SESSION_EXPIRED");
            return new SocketLink(link.stream(),link.tls(),str(link.call(TICKET,object("access",access)),"ticket"));
        });
    }
    private void requireAccount(){if(session==null)throw new Link.Failure("SESSION");}
    private void accept(JsonObject data)throws Exception {
        if(!str(data,"device").equals(link.device()))throw new Link.Failure("RESPONSE_BINDING");
        access=str(data,"access");refresh=str(data,"refresh");sid=str(data,"sid");
        session=new Session(str(data,"username"),UUID.fromString(str(data,"uid")));
        subscribed=bool(data,"subscribed");
        pocket.remember(remember?refresh:"");nextBeat=System.nanoTime()+TimeUnit.SECONDS.toNanos(30);
    }
    private void rotate()throws Exception {
        JsonObject b=facts();b.addProperty("refresh",refresh);accept(link.call(REFRESH_OP,b));
    }
    private void load()throws Exception {
        stamp=null;
        requireAccount();JsonObject b=facts();b.addProperty("access",access);
        JsonObject data=link.call(BOOTSTRAP,b);
        install(data,str(data,"vertex"),str(data,"fragment"));
        subscribed=true;message="已连接，正在准备客户端";changed.run();
    }
    private void install(JsonObject data,String vertex,String fragment) {
        long remaining=num(data,"expires")-System.currentTimeMillis();
        if(!str(data,"sid").equals(sid)||!str(data,"device").equals(link.device())
            ||!str(data,"version").equals(version)||remaining<=0||remaining>ACCESS+WINDOW
            ||vertex.length()>65536||fragment.length()>65536)throw new Link.Failure("RESPONSE_BINDING");
        stamp=new Stamp(sid,link.device(),System.nanoTime()+TimeUnit.MILLISECONDS.toNanos(Math.min(remaining,ACCESS)),
            str(data,"material"),vertex,fragment);
    }
    private void pulse() {
        try {
            Stamp old=stamp;
            if(old!=null&&!old.live()){stamp=null;message="会话已到期，请重新连接";changed.run();}
            if(session==null||System.nanoTime()<nextBeat||link==null)return;
            nextBeat=System.nanoTime()+TimeUnit.SECONDS.toNanos(30);
            rotate();
            if(old!=null&&old.live()) {
                JsonObject b=facts();b.addProperty("access",access);
                JsonObject data=link.call(HEARTBEAT,b);install(data,old.vertex,old.fragment);
                changed.run();
            }
        } catch(Link.Failure e) {
            stamp=null;message=explain(e);
            if(e.code.equals("SUBSCRIPTION_EXPIRED"))subscribed=false;
            if(accountEnding(e.code))try{end(true);}catch(Exception ignored){}
            changed.run();
        } catch(Exception e) {
            message="连接中断，将在会话到期时暂停；正在重试";
        }
    }
    private static boolean accountEnding(String code) {
        return Set.of("SESSION","SESSION_EXPIRED","DEVICE_KEY","HWID_MISMATCH","ACCOUNT_BANNED","REFRESH_REUSED").contains(code);
    }
    private void end(boolean forget)throws Exception {
        stamp=null;session=null;subscribed=false;access="";refresh="";sid="";
        if(forget&&pocket!=null)pocket.remember("");changed.run();
    }
    public void close(){stamp=null;worker.shutdownNow();}
    public static String explain(Throwable problem) {
        while(problem instanceof CompletionException&&problem.getCause()!=null)problem=problem.getCause();
        if(!(problem instanceof Link.Failure f)) {
            for(Throwable cause=problem;cause!=null;cause=cause.getCause()) {
                if(cause instanceof java.nio.file.FileSystemException)return "无法读写 configs/auth.dat，请检查文件权限";
                if(cause instanceof java.net.http.HttpTimeoutException || cause instanceof java.net.SocketTimeoutException)
                    return "服务端响应超时，请稍后重试";
                if(cause instanceof javax.net.ssl.SSLException || cause instanceof java.security.cert.CertificateException)
                    return "安全连接失败，请检查系统时间或更新客户端";
                if(cause instanceof java.net.ConnectException)return "无法连接服务端，请确认本机服务已启动";
                if(cause instanceof java.net.UnknownHostException)return "无法解析服务端地址";
            }
            return "请求未完成（"+problem.getClass().getSimpleName()+"），请稍后重试";
        }
        return switch(f.code) {
            case "CONFIG_MISSING","CONFIG_ENDPOINT","CONFIG_PIN" -> "此构建未配置正式服务，请联系发布者更新客户端";
            case "DEVICE_STORAGE" -> "无法读取 configs/auth.dat，请检查文件内容及权限";
            case "CREDENTIALS" -> "账号或密码不正确";
            case "ACCOUNT_EXISTS" -> "账号已存在";
            case "USERNAME" -> "账号需为 3–32 位文字、数字、下划线或连字符";
            case "PASSWORD_LENGTH" -> "密码长度需为 1–128 位";
            case "ACCOUNT_LOCKED","RATE_LIMIT","PASSWORD_BUSY","BUSY" -> "请求过于频繁，请稍后重试";
            case "HWID_MISMATCH" -> "机器码与账号绑定不一致，请联系管理员；客户端不支持换绑";
            case "HWID_UNAVAILABLE","HWID_FORMAT" -> "无法读取有效机器码，请检查硬件信息或系统服务";
            case "ACCOUNT_BANNED","DEVICE_BANNED" -> "账号或设备已被停用，请联系管理员";
            case "SUBSCRIPTION_EXPIRED" -> "订阅未激活或已到期，请兑换卡密";
            case "CARD_REQUIRED" -> "请输入卡密后注册";
            case "CARD_UNAVAILABLE","CARD_FORMAT" -> "卡密无效、已使用或已作废";
            case "RELEASE_REQUIRED","PROTOCOL_UPDATE" -> "当前版本未获准运行，请更新客户端";
            case "ENVIRONMENT_REJECTED" -> "运行环境未获准，请关闭调试或注入工具后重试";
            case "RESPONSE_SIGNATURE","RESPONSE_BINDING" -> "服务响应校验失败，已停止连接";
            case "CLOCK_WINDOW","CHALLENGE_EXPIRED" -> "请求已过期，请同步系统时间后重试";
            case "SESSION","SESSION_EXPIRED","REFRESH_REUSED","DEVICE_KEY" -> "会话已失效或被下线，请重新登录";
            default -> "服务拒绝了请求，请稍后重试";
        };
    }
}
