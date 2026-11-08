package dev.southside.server;

import com.google.gson.*;
import dev.southside.wire.Wire;
import java.security.MessageDigest;
import java.sql.*;
import java.time.Clock;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import static dev.southside.server.Database.*;
import static dev.southside.server.Problem.require;
import static dev.southside.wire.Wire.*;

public final class IdentityService {
    final Database db;
    final Config config;
    final Clock clock;
    final Limits limits;
    private final Passwords passwords=new Passwords();
    private final String dummyHash;
    private record Ticket(String session,long until) {}
    private final Map<String,Ticket> tickets=new ConcurrentHashMap<>();

    public IdentityService(Database db,Config config,Clock clock) {
        this.db=db;this.config=config;this.clock=clock;this.limits=new Limits(clock);
        dummyHash=passwords.hash(random());
    }
    public long now(){return clock.millis();}
    private static String id(){return UUID.randomUUID().toString();}
    public void audit(Connection c,String actor,String action,String target,String detail)throws SQLException {
        exec(c,"INSERT INTO audit_log VALUES (?,?,?,?,?,?)",id(),actor,action,target,detail,now());
    }
    public void accept(Request r,String ip) {
        limits.take("ip:"+ip,180);
        require(r!=null && r.v()==VERSION,426,"PROTOCOL_UPDATE");
        require(r.op()!=null && r.op().matches("[a-z]{3,16}") && r.key()!=null && r.key().length()<256
            && r.body()!=null && r.body().length()<=16384 && r.sig()!=null,400,"ENVELOPE");
        require(r.ts()>=now()-WINDOW && r.ts()<=now()+WINDOW,401,"CLOCK_WINDOW");
        require(r.nonce()!=null && r.nonce().matches("[A-Za-z0-9_-]{32,64}"),400,"NONCE");
        try {require(check(publicKey(r.key()),canonical(r),r.sig()),401,"SIGNATURE");}
        catch(java.security.GeneralSecurityException|IllegalArgumentException e){throw new Problem(401,"SIGNATURE");}
        db.tx(c->{
            // Unique constraint is the authority, including across processes and restarts.
            try {exec(c,"INSERT INTO request_nonces VALUES (?,?)",r.nonce(),now()+2*WINDOW+1000);}
            catch(SQLException e){if("23505".equals(e.getSQLState()))throw new Problem(409,"REPLAY");throw e;}
            return null;
        });
    }
    public JsonObject exchange(Request r,String ip) {
        accept(r,ip);
        JsonObject b;
        try {b=JsonParser.parseString(r.body()).getAsJsonObject();}
        catch(RuntimeException e){throw new Problem(400,"JSON");}
        return switch(r.op()) {
            case CHALLENGE -> challenge(b,r.key(),ip);
            case REGISTER -> register(b,r.key(),ip);
            case LOGIN -> login(b,r.key(),ip);
            case REFRESH_OP -> refresh(b,r.key());
            case ADMIN -> admin(b);
            default -> account(r.op(),b,r.key());
        };
    }
    private String username(JsonObject b) {
        String name=str(b,"username").strip().toLowerCase(Locale.ROOT);
        require(name.matches("[\\p{L}\\p{N}_-]{3,32}"),400,"USERNAME");return name;
    }
    private JsonObject challenge(JsonObject b,String key,String ip) {
        String name=username(b);
        limits.take("challenge:"+name,10);
        String challenge=random();
        db.tx(c->{exec(c,"INSERT INTO challenges VALUES (?,?,?,?,?)",challenge,name,hash(key),ip,now()+WINDOW);return null;});
        return object("challenge",challenge,"expires",now()+WINDOW);
    }
    private void consume(JsonObject b,String key,String ip) {
        String name=username(b);
        int used=db.tx(c->exec(c,"DELETE FROM challenges WHERE id=? AND username=? AND key_hash=? AND ip=? AND expires_at>?",
            str(b,"challenge"),name,hash(key),ip,now()));
        require(used==1,401,"CHALLENGE_EXPIRED");
    }
    private JsonObject register(JsonObject b,String key,String ip) {
        consume(b,key,ip);limits.take("register:"+ip,5);
        String code=str(b,"code","").strip();
        require(!code.isEmpty(),400,"CARD_REQUIRED");
        require(code.matches("[A-Za-z0-9_-]{43}"),400,"CARD_FORMAT");
        String hardware=hwid(b),version=bounded(str(b,"version"),64),risk=risk(b);
        String name=username(b),encoded=passwords.hash(str(b,"password")),uid=id();
        return db.tx(c->{
            approvedVersion(c,version,risk);
            require(one(c,"SELECT id FROM users WHERE username=?",name)==null,409,"ACCOUNT_EXISTS");
            try {exec(c,"INSERT INTO users(id,username,password_hash,hwid,created_at) VALUES (?,?,?,?,?)",uid,name,encoded,hardware,now());}
            catch(SQLException e){if("23505".equals(e.getSQLState()))throw new Problem(409,"ACCOUNT_EXISTS");throw e;}
            // Registration, card consumption, device binding and session creation commit together.
            redeemCard(c,uid,code);
            audit(c,uid,"register",uid,"created and activated");
            audit(c,uid,"hwid.bind",uid,"registration");
            return openSession(c,uid,key,hardware,version,risk);
        });
    }
    private JsonObject login(JsonObject b,String key,String ip) {
        consume(b,key,ip);String name=username(b);limits.take("login:"+name,12);
        Row snapshot=db.tx(c->one(c,"SELECT * FROM users WHERE username=?",name));
        boolean valid=passwords.matches(str(b,"password"),snapshot==null?dummyHash:snapshot.s("password_hash"));
        if(snapshot==null||!valid) {
            db.tx(c->{
                audit(c,"anonymous","login.failed",hash(name),"ip="+ip);return null;
            });
            throw new Problem(401,"CREDENTIALS");
        }
        String hardware=hwid(b);
        return db.tx(c->{
            Row u=one(c,"SELECT * FROM users WHERE id=? FOR UPDATE",snapshot.s("id"));
            require(u.s("password_hash").equals(snapshot.s("password_hash")),401,"CREDENTIALS_CHANGED");
            require(!u.b("banned"),403,"ACCOUNT_BANNED");
            if(u.s("hwid")==null) {
                exec(c,"UPDATE users SET hwid=? WHERE id=?",hardware,u.s("id"));
                audit(c,u.s("id"),"hwid.bind",u.s("id"),"first login");
            } else require(u.s("hwid").equals(hardware),403,"HWID_MISMATCH");
            return openSession(c,u.s("id"),key,hardware,bounded(str(b,"version"),64),risk(b));
        });
    }
    private JsonObject openSession(Connection c,String uid,String key,String hardware,String version,String risk)throws SQLException {
        // Callers hold the user lock; only one session remains active per account.
        exec(c,"UPDATE sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",now(),uid);
        String access=random(),refresh=random(),sid=id();
        exec(c,"INSERT INTO sessions(id,user_id,public_key,hwid,access_hash,refresh_hash,access_until,refresh_until,version,risk,created_at) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
            sid,uid,key,hardware,hash(access),hash(refresh),now()+ACCESS,now()+REFRESH,version,risk,now());
        audit(c,uid,"login",sid,"created");
        return credentials(c,sid,access,refresh);
    }
    private static String bounded(String s,int max){require(!s.isBlank()&&s.length()<=max,400,"FIELD_LENGTH");return s;}
    private String risk(JsonObject b) {
        String risk=str(b,"risk","");require(risk.length()<=512,400,"RISK_LENGTH");return risk;
    }
    private static String hwid(JsonObject body) {
        String value=str(body,"hwid","");
        require(value.matches("[a-f0-9]{64}"),400,"HWID_FORMAT");
        return value;
    }
    private boolean subscribed(Row user){return user.n("expires_at")==-1 || user.n("expires_at")>now()/1000;}
    private Row session(Connection c,String token,String key,boolean refresh)throws SQLException {
        require(token.length()>=32 && token.length()<=128,401,"SESSION");
        String column=refresh?"refresh_hash":"access_hash";
        Row initial=one(c,"SELECT user_id FROM sessions WHERE "+column+"=?",hash(token));
        require(initial!=null,401,"SESSION");
        // Every user mutation locks users before sessions/cards.
        one(c,"SELECT id FROM users WHERE id=? FOR UPDATE",initial.s("user_id"));
        Row s=one(c,"SELECT * FROM sessions WHERE "+column+"=? FOR UPDATE",hash(token));
        require(s!=null,401,"SESSION");
        checkSession(c,s,key,refresh);
        return s;
    }
    private void checkSession(Connection c,Row s,String key,boolean refresh)throws SQLException {
        require(s!=null && s.get("revoked_at")==null && s.n(refresh?"refresh_until":"access_until")>now()
            && s.n("refresh_until")>now(),401,"SESSION_EXPIRED");
        Row u=one(c,"SELECT * FROM users WHERE id=?",s.s("user_id"));
        require(u!=null && !u.b("banned"),403,"ACCOUNT_BANNED");
        require(s.s("hwid").equals(u.s("hwid")),403,"HWID_MISMATCH");
        require(key==null || s.s("public_key").equals(key),401,"DEVICE_KEY");
    }
    private JsonObject credentials(Connection c,String sid,String access,String refresh)throws SQLException {
        Row s=one(c,"SELECT * FROM sessions WHERE id=?",sid);
        Row u=one(c,"SELECT * FROM users WHERE id=?",s.s("user_id"));
        return object("sid",sid,"uid",s.s("user_id"),"username",u.s("username"),"device",hash(s.s("public_key")),
            "access",access,"refresh",refresh,"expires",s.n("access_until"),"refreshExpires",s.n("refresh_until"),
            "subscribed",subscribed(u),"permanent",u.n("expires_at")==-1,"subscriptionExpires",u.n("expires_at"));
    }
    private JsonObject refresh(JsonObject b,String key) {
        String old=str(b,"refresh");limits.take("refresh:"+hash(old),10);
        JsonObject result=db.tx(c->{
            Row owner=one(c,"SELECT user_id FROM sessions WHERE refresh_hash=?",hash(old));
            if(owner==null)owner=one(c,"SELECT s.user_id FROM refresh_history h JOIN sessions s ON h.session_id=s.id WHERE h.token_hash=?",hash(old));
            require(owner!=null,401,"SESSION");
            one(c,"SELECT id FROM users WHERE id=? FOR UPDATE",owner.s("user_id"));
            Row historic=one(c,"SELECT * FROM refresh_history WHERE token_hash=?",hash(old));
            if(historic!=null) {
                Row s=one(c,"SELECT * FROM sessions WHERE id=? FOR UPDATE",historic.s("session_id"));
                require(s.s("public_key").equals(key),401,"DEVICE_KEY");
                exec(c,"UPDATE sessions SET revoked_at=? WHERE id=?",now(),s.s("id"));
                audit(c,s.s("user_id"),"refresh.reuse",s.s("id"),"revoked");
                return object("reuse",true);
            }
            Row s=session(c,old,key,true);
        require(hwid(b).equals(s.s("hwid")),403,"HWID_MISMATCH");
            String access=random(),refresh=random();
            exec(c,"INSERT INTO refresh_history VALUES (?,?,?)",hash(old),s.s("id"),s.n("refresh_until"));
            exec(c,"UPDATE sessions SET access_hash=?,refresh_hash=?,access_until=?,version=?,risk=? WHERE id=?",
                hash(access),hash(refresh),Math.min(now()+ACCESS,s.n("refresh_until")),
                bounded(str(b,"version"),64),risk(b),s.s("id"));
            audit(c,s.s("user_id"),"refresh",s.s("id"),"rotated");
            return credentials(c,s.s("id"),access,refresh);
        });
        require(!bool(result,"reuse"),401,"REFRESH_REUSED");return result;
    }
    private void entitled(Connection c,Row s)throws SQLException {
        Row u=one(c,"SELECT * FROM users WHERE id=?",s.s("user_id"));
        require(u!=null && subscribed(u),403,"SUBSCRIPTION_EXPIRED");
        approvedVersion(c,s);
    }
    private void approvedVersion(Connection c,Row s)throws SQLException {
        approvedVersion(c,s.s("version"),s.s("risk"));
    }
    private void approvedVersion(Connection c,String version,String risk)throws SQLException {
        Row release=one(c,"SELECT * FROM client_versions WHERE version=?",version);
        require(!config.strictRelease() || (release!=null && release.b("enabled")
            && release.n("min_protocol")<=VERSION),426,"RELEASE_REQUIRED");
        require(!config.rejectRisk() || risk.isEmpty(),403,"ENVIRONMENT_REJECTED");
    }
    private JsonObject account(String op,JsonObject b,String key) {
        String token=str(b,"access");limits.take("account:"+hash(key),90);
        return db.tx(c->{
            Row s=session(c,token,key,false);String sid=s.s("id"),uid=s.s("user_id");
            return switch(op) {
                case LOGOUT -> {
                    exec(c,"UPDATE sessions SET revoked_at=? WHERE id=?",now(),sid);
                    audit(c,uid,"logout",sid,"revoked");yield object("done",true);
                }
                case PASSWORD -> {
                    Row u=one(c,"SELECT * FROM users WHERE id=? FOR UPDATE",uid);
                    require(passwords.matches(str(b,"oldPassword"),u.s("password_hash")),401,"CREDENTIALS");
                    exec(c,"UPDATE users SET password_hash=? WHERE id=?",passwords.hash(str(b,"newPassword")),uid);
                    exec(c,"UPDATE sessions SET revoked_at=? WHERE user_id=?",now(),uid);
                    audit(c,uid,"password.changed",uid,"all sessions revoked");yield object("done",true);
                }
                case REDEEM -> redeem(c,s,str(b,"code"));
                case HEARTBEAT, BOOTSTRAP -> {
                    require(hwid(b).equals(s.s("hwid")),403,"HWID_MISMATCH");
                    if(b.has("risk")) {
                        String risk=risk(b);exec(c,"UPDATE sessions SET risk=? WHERE id=?",risk,sid);s.put("risk",risk);
                    }
                    entitled(c,s);
                    long until=Math.min(now()+ACCESS,s.n("refresh_until"));
                    Row u=one(c,"SELECT * FROM users WHERE id=?",uid);
                    if(u.n("expires_at")!=-1)until=Math.min(until,Math.multiplyExact(u.n("expires_at"),1000));
                    exec(c,"UPDATE sessions SET access_until=? WHERE id=?",until,sid);
                    JsonObject data=object("sid",sid,"device",hash(key),"expires",until,"version",s.s("version"),"material",random());
                    if(op.equals(BOOTSTRAP)) {
                        data.addProperty("vertex",resource("/bootstrap/pos_color.vert"));
                        data.addProperty("fragment",resource("/bootstrap/pos_color.frag"));
                        audit(c,uid,"bootstrap",sid,"version="+s.s("version"));
                    }
                    yield data;
                }
                case TICKET -> {
                    entitled(c,s);
                    tickets.entrySet().removeIf(e->e.getValue().until()<now());
                    require(tickets.size()<10_000,429,"BUSY");
                    String ticket=random();tickets.put(hash(ticket),new Ticket(sid,now()+15_000));
                    yield object("ticket",ticket,"expires",now()+15_000);
                }
                default -> throw new Problem(404,"OPERATION");
            };
        });
    }
    private JsonObject redeem(Connection c,Row s,String code)throws SQLException {
        // Check version policy before consuming a card or changing subscription time.
        approvedVersion(c,s);
        String uid=s.s("user_id");
        limits.take("redeem:"+uid,10);
        return redeemCard(c,uid,code.strip());
    }
    private JsonObject redeemCard(Connection c,String uid,String code)throws SQLException {
        require(code.matches("[A-Za-z0-9_-]{43}"),400,"CARD_FORMAT");
        // The user lock serializes paid time; the card lock prevents double spend.
        Row u=one(c,"SELECT * FROM users WHERE id=? FOR UPDATE",uid);
        Row card=one(c,"SELECT * FROM cards WHERE code_hash=? FOR UPDATE",hash(code));
        require(card!=null && card.s("state").equals("UNUSED"),409,"CARD_UNAVAILABLE");
        Row batch=one(c,"SELECT * FROM card_batches WHERE id=?",card.s("batch_id"));
        boolean permanent=u.n("expires_at")==-1||batch.b("permanent");
        long until=permanent?-1:Math.addExact(Math.max(now()/1000,u.n("expires_at")),batch.n("duration_seconds"));
        exec(c,"UPDATE users SET expires_at=? WHERE id=?",until,uid);
        exec(c,"UPDATE cards SET state='USED',redeemed_by=?,redeemed_at=? WHERE id=?",uid,now(),card.s("id"));
        audit(c,uid,"card.redeem",card.s("id"),"batch="+card.s("batch_id"));
        return object("subscribed",true,"permanent",permanent,"subscriptionExpires",until);
    }
    public JsonObject admin(JsonObject b) {
        require(MessageDigest.isEqual(bytes(hash(str(b,"secret"))),bytes(config.adminHash())),403,"ADMIN");
        limits.take("admin",120);
        String action=str(b,"action");
        return db.tx(c->{
            JsonObject result=switch(action) {
                case "cards.create" -> {
                    int count=(int)num(b,"count");long seconds=num(b,"seconds");boolean permanent=bool(b,"permanent");
                    require(count>0 && count<=1000 && seconds>=0 && seconds<=315360000L && (permanent||seconds>0),400,"CARD_BATCH");
                    String batch=id(),note=str(b,"note","");
                    require(note.length()<=512,400,"NOTE_LENGTH");
                    exec(c,"INSERT INTO card_batches VALUES (?,?,?,?,?)",batch,seconds,permanent,note,now());
                    List<JsonObject> codes=new ArrayList<>();
                    for(int i=0;i<count;i++) {
                        String code=random(),cid=id();
                        exec(c,"INSERT INTO cards(id,code_hash,batch_id,state) VALUES (?,?,?,'UNUSED')",cid,hash(code),batch);
                        codes.add(object("id",cid,"code",code));
                    }
                    yield object("batch",batch,"cards",codes);
                }
                case "cards.void" -> {
                    String target=str(b,"id");
                    int changed=exec(c,"UPDATE cards SET state='VOID' WHERE id=? AND state='UNUSED'",target);
                    require(changed==1,409,"CARD_UNAVAILABLE");yield object("changed",changed);
                }
                case "batch.void" -> object("changed",exec(c,"UPDATE cards SET state='VOID' WHERE batch_id=? AND state='UNUSED'",str(b,"id")));
                case "user.ban" -> {
                    boolean banned=bool(b,"banned");String target=str(b,"id");
                    one(c,"SELECT id FROM users WHERE id=? FOR UPDATE",target);
                    require(exec(c,"UPDATE users SET banned=? WHERE id=?",banned,target)==1,404,"NOT_FOUND");
                    if(banned)exec(c,"UPDATE sessions SET revoked_at=? WHERE user_id=?",now(),target);
                    yield object("done",true);
                }
                case "kick" -> {
                    one(c,"SELECT id FROM users WHERE id=? FOR UPDATE",str(b,"id"));
                    yield object("changed",exec(c,"UPDATE sessions SET revoked_at=? WHERE user_id=? AND revoked_at IS NULL",now(),str(b,"id")));
                }
                case "release" -> {
                    String version=bounded(str(b,"version"),64);long protocol=num(b,"minProtocol");
                    require(protocol>=1 && protocol<=Integer.MAX_VALUE,400,"RELEASE");
                    exec(c,"DELETE FROM client_versions WHERE version=?",version);
                    exec(c,"INSERT INTO client_versions VALUES (?,?,?,?)",version,protocol,bool(b,"enabled"),now());
                    yield object("done",true);
                }
                case "audit" -> object("entries",rows(c,"SELECT * FROM audit_log WHERE created_at<? ORDER BY created_at DESC,id LIMIT 200",b.has("before")?num(b,"before"):now()+1));
                case "releases" -> object("versions",rows(c,"SELECT * FROM client_versions ORDER BY updated_at DESC LIMIT 100"));
                case "sessions" -> object("sessions",rows(c,"SELECT id,user_id,version,risk,revoked_at,created_at FROM sessions WHERE user_id=? ORDER BY created_at DESC LIMIT 20",str(b,"id")));
                case "users" -> object("users",rows(c,"SELECT id,username,banned,hwid,expires_at,created_at FROM users WHERE username LIKE ? ORDER BY username LIMIT 100",str(b,"prefix","")+"%"));
                default -> throw new Problem(404,"ADMIN_OPERATION");
            };
            audit(c,"admin",action,str(b,"id","-"),"completed");return result;
        });
    }
    public Row takeTicket(String raw) {
        require(raw!=null && raw.length()<=128,401,"TICKET");
        Ticket ticket=tickets.remove(hash(raw));
        require(ticket!=null && ticket.until()>now(),401,"TICKET");
        return socketSession(ticket.session());
    }
    public Row socketSession(String sid) {
        return db.tx(c->{
            Row s=one(c,"SELECT * FROM sessions WHERE id=?",sid);
            checkSession(c,s,null,false);entitled(c,s);
            Row u=one(c,"SELECT username FROM users WHERE id=?",s.s("user_id"));
            s.put("username",u.s("username"));return s;
        });
    }
    public void cleanup() {
        db.tx(c->{
            exec(c,"DELETE FROM request_nonces WHERE expires_at<?",now());
            exec(c,"DELETE FROM challenges WHERE expires_at<?",now());
            exec(c,"DELETE FROM refresh_history WHERE expires_at<?",now());
            return null;
        });
        tickets.entrySet().removeIf(e->e.getValue().until()<now());
    }
    private static String resource(String path) {
        try(var in=IdentityService.class.getResourceAsStream(path)) {
            if(in==null)throw new IllegalStateException("Missing bootstrap data");
            return new String(in.readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);
        } catch(java.io.IOException e){throw new IllegalStateException(e);}
    }
}
