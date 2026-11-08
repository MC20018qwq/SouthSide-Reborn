package wtf.southside;

import com.google.gson.*;
import dev.southside.Southside;
import dev.southside.manager.IrcManager;
import dev.southside.utils.text.TextComponent;
import net.minecraft.client.MinecraftClient;
import org.java_websocket.handshake.ServerHandshake;
import javax.net.ssl.SSLParameters;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;
import static dev.southside.wire.Wire.*;

/** Session-bound IRC transport. The server is the only source of online identity. */
public final class WebsocketClient {
    private static volatile WebsocketClient instance=new WebsocketClient();
    private volatile WebsocketState state=WebsocketState.DISCONNECTED;
    private org.java_websocket.client.WebSocketClient socket;
    private CompletableFuture<Void> pending;
    private long generation,sequence;
    public static WebsocketClient getInstance(){return instance;}
    public static synchronized void install(WebsocketClient replacement) {
        Objects.requireNonNull(replacement);
        if(instance!=replacement){instance.disconnect();instance=replacement;}
    }
    public WebsocketState getState(){return state;}
    public boolean isConnected(){return state==WebsocketState.CONNECTED && Southside.INSTANCE.getLoginService().ready();}
    public synchronized CompletableFuture<Void> connect() {
        if(isConnected())return CompletableFuture.completedFuture(null);
        if(state==WebsocketState.CONNECTING)return pending;
        if(!Southside.INSTANCE.getLoginService().ready())return CompletableFuture.failedFuture(new IllegalStateException("Session unavailable"));
        long attempt=++generation;state=WebsocketState.CONNECTING;sequence=0;
        pending=new CompletableFuture<>();CompletableFuture<Void> result=pending;
        Southside.INSTANCE.getLoginService().socketLink().whenComplete((link,error)->{
            synchronized(this) {
                if(generation!=attempt)return;
                if(error!=null){fail(result,error);return;}
                socket=new org.java_websocket.client.WebSocketClient(link.uri(),Map.of(TICKET_HEADER,link.ticket())) {
                    @Override protected void onSetSSLParameters(SSLParameters parameters) {
                        super.onSetSSLParameters(parameters);
                        parameters.setEndpointIdentificationAlgorithm("HTTPS");
                    }
                    @Override public void onOpen(ServerHandshake response) {
                        synchronized(WebsocketClient.this) {
                            if(generation!=attempt||!Southside.INSTANCE.getLoginService().ready()){close();return;}
                            state=WebsocketState.CONNECTED;result.complete(null);
                        }
                        MinecraftClient.getInstance().execute(UserUUIDList::syncLocalPresence);
                    }
                    @Override public void onMessage(String message) {
                        if(generation!=attempt||!isConnected()||message.length()>262144)return;
                        try {
                            JsonObject data=JsonParser.parseString(message).getAsJsonObject();
                            if(num(data,"v")!=VERSION)throw new IllegalArgumentException();
                            switch(str(data,"type")) {
                                case "presence" -> {
                                    UserUUIDList.parseOnlineUserList(JSON.toJson(data.get("users")));
                                    IrcManager.nameOverrides.keySet().removeIf(u->!UserUUIDList.onlineUsers.contains(u));
                                }
                                case "chat" -> {
                                    if(UserUUIDList.pendingChatMessages.size()<200)
                                        UserUUIDList.pendingChatMessages.offer(TextComponent.literal(str(data,"name")+": "+str(data,"message")));
                                }
                                default -> throw new IllegalArgumentException();
                            }
                        }catch(RuntimeException e){close(1008,"invalid data");}
                    }
                    @Override public void onClose(int code,String reason,boolean remote) {
                        synchronized(WebsocketClient.this){if(generation==attempt)fail(result,new IllegalStateException("Connection closed"));}
                    }
                    @Override public void onError(Exception error) {
                        synchronized(WebsocketClient.this){if(generation==attempt)fail(result,error);}
                    }
                };
                socket.setSocketFactory(link.tls().getSocketFactory());
                socket.setConnectionLostTimeout(30);
                socket.connect();
            }
        });
        result.orTimeout(15,TimeUnit.SECONDS).whenComplete((v,e)->{
            if(e!=null)synchronized(this){if(generation==attempt)disconnect();}
        });
        return result;
    }
    private void fail(CompletableFuture<Void> result,Throwable error) {
        state=WebsocketState.DISCONNECTED;UserUUIDList.clear();IrcManager.nameOverrides.clear();
        result.completeExceptionally(error);
    }
    public synchronized void disconnect() {
        generation++;state=WebsocketState.DISCONNECTED;
        if(socket!=null){socket.close();socket=null;}
        if(pending!=null&&!pending.isDone())pending.completeExceptionally(new CancellationException());
        UserUUIDList.clear();IrcManager.nameOverrides.clear();
    }
    private synchronized boolean send(JsonObject body) {
        if(!isConnected()||socket==null||!socket.isOpen())return false;
        body.addProperty("v",VERSION);body.addProperty("seq",++sequence);
        try{socket.send(JSON.toJson(body));return true;}catch(RuntimeException e){disconnect();return false;}
    }
    public boolean sendServerMessage(String message){return sendChatMessage(message);}
    public boolean sendChatMessage(String message) {
        return message!=null&&!message.isBlank()&&message.length()<=255&&send(object("type","chat","message",message));
    }
    public boolean updateLocalPresence(String uuid,boolean pvpEnabled){return send(object("type","presence","uuid",uuid,"pvp",pvpEnabled));}
    public boolean clearLocalPresence(String uuid){return send(object("type","presence","uuid","","pvp",false));}
}
