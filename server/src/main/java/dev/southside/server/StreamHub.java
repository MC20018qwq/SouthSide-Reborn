package dev.southside.server;

import com.google.gson.*;
import io.javalin.Javalin;
import io.javalin.websocket.WsContext;
import java.util.*;
import java.util.concurrent.*;
import static dev.southside.wire.Wire.*;
import static dev.southside.server.Problem.require;

/** A single-node IRC hub. Identity always comes from the redeemed session ticket. */
public final class StreamHub {
    private static final class Peer {
        final String sid,name;
        final WsContext socket;
        long seq;
        String uuid="";
        boolean pvp;
        Peer(String sid,String name,WsContext socket){this.sid=sid;this.name=name;this.socket=socket;}
    }
    private final IdentityService service;
    private final Map<String,Peer> peers=new ConcurrentHashMap<>();
    private final ScheduledExecutorService reaper=Executors.newSingleThreadScheduledExecutor(r->{Thread t=new Thread(r,"presence-reaper");t.setDaemon(true);return t;});
    StreamHub(IdentityService service){this.service=service;}
    public void install(Javalin app) {
        app.wsBeforeUpgrade(STREAM,ctx->{
            var s=service.takeTicket(ctx.header(TICKET_HEADER));
            ctx.attribute("ss.sid",s.s("id"));ctx.attribute("ss.name",s.s("username"));
        });
        app.ws(STREAM,ws->{
            ws.onConnect(ctx->{
                String sid=ctx.attribute("ss.sid"),name=ctx.attribute("ss.name");
                require(sid!=null && name!=null,401,"TICKET");
                Peer old=peers.put(sid,new Peer(sid,name,ctx));
                if(old!=null)old.socket.closeSession(1008,"replaced");
                broadcastPresence();
            });
            ws.onMessage(ctx->{
                String sid=ctx.attribute("ss.sid");Peer p=peers.get(sid);
                try {
                    require(p!=null && p.socket.session.equals(ctx.session),401,"SESSION");
                    service.socketSession(sid);service.limits.take("ws:"+sid,60);
                    JsonObject b=JsonParser.parseString(ctx.message()).getAsJsonObject();
                    synchronized(p) {
                        require(num(b,"v")==VERSION && num(b,"seq")==p.seq+1,409,"SEQUENCE");
                        p.seq++;
                        switch(str(b,"type")) {
                            case "presence" -> {
                                String uuid=str(b,"uuid");
                                require(uuid.isEmpty()||uuid.matches("[a-fA-F0-9]{8}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{4}-[a-fA-F0-9]{12}"),400,"UUID");
                                p.uuid=uuid;p.pvp=bool(b,"pvp");broadcastPresence();
                            }
                            case "chat" -> {
                                String message=str(b,"message");
                                require(!message.isBlank()&&message.length()<=255&&!message.contains("\u00a7"),400,"MESSAGE");
                                broadcast(object("v",VERSION,"type","chat","name",p.name,"message",message));
                            }
                            default -> throw new Problem(400,"MESSAGE_TYPE");
                        }
                    }
                } catch(Exception e){ctx.closeSession(1008,"session or protocol rejected");}
            });
            ws.onClose(ctx->{
                String sid=ctx.attribute("ss.sid");Peer p=peers.get(sid);
                if(p!=null && p.socket.session.equals(ctx.session))peers.remove(sid,p);
                broadcastPresence();
            });
            ws.onError(ctx->ctx.closeSession(1011,"connection failed"));
        });
        reaper.scheduleWithFixedDelay(()->{
            boolean changed=false;
            for(Peer p:peers.values()) {
                try {service.socketSession(p.sid);}
                catch(Exception e){peers.remove(p.sid,p);p.socket.closeSession(1008,"session ended");changed=true;}
            }
            if(changed)broadcastPresence();
        },5,5,TimeUnit.SECONDS);
        app.events(e->e.serverStopped(()->reaper.shutdownNow()));
    }
    private void broadcastPresence() {
        List<JsonObject> list=new ArrayList<>();
        for(Peer p:peers.values())list.add(object("name",p.name,"pvp",p.pvp,"uuids",p.uuid.isEmpty()?List.of():List.of(p.uuid)));
        broadcast(object("v",VERSION,"type","presence","users",list));
    }
    private void broadcast(JsonObject message) {
        String json=JSON.toJson(message);
        for(Peer p:peers.values()) {
            try {service.socketSession(p.sid);p.socket.send(json);}
            catch(Exception e){peers.remove(p.sid,p);p.socket.closeSession(1008,"session ended");}
        }
    }
}
