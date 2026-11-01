package wtf.southside;

import dev.southside.utils.ChatUtils;
import java.lang.invoke.MethodHandles.Lookup;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class WebsocketClient {
   public static WebsocketClient INSTANCE;
   private WebSocket webSocket;
   private final String serverUrl;
   public boolean enabled = false;
   public long lastActivityTime = System.currentTimeMillis();
   public final ScheduledExecutorService reconnectScheduler = Executors.newSingleThreadScheduledExecutor();
   private static final WebsocketState VALUES = new WebsocketState();
   private static final Set<String> REPORTED = ConcurrentHashMap.newKeySet();

   public WebsocketClient(String url) {
      this.serverUrl = url;
      INSTANCE = this;
   }

   public void beginConnect() {
      this.enabled = true;
      this.lastActivityTime = System.currentTimeMillis();
   }

   public void onConnected() {
      this.enabled = true;
      this.lastActivityTime = System.currentTimeMillis();
   }

   public void onDisconnected() {
      this.enabled = false;
      this.reconnectScheduler.shutdown();
   }

   public void onServerMessage(String message) {
      unavailable("服务器消息接收");
   }

   public void sendServerMessage(String message) {
      unavailable("服务器消息发送");
   }

   public void updateLocalPresence(String uuid, boolean pvpEnabled) {
      localPresence(uuid, pvpEnabled);
   }

   public void sendChatMessage(String message) {
      unavailable("联网聊天");
   }

   public String getField340() {
      return WebsocketState.getField340(VALUES);
   }

   public String getField360() {
      return WebsocketState.getField360(VALUES);
   }

   public void requestCrcData() {
      unavailable("服务器CRC数据请求");
   }

   private void startHealthCheck() {
      this.reconnectScheduler.scheduleAtFixedRate(this::checkConnectionHealth, 10L, 5L, TimeUnit.SECONDS);
   }

   private void startPing() {
      this.reconnectScheduler.scheduleAtFixedRate(this::sendPing, 3L, 3L, TimeUnit.SECONDS);
   }

   private void sendPing() {
      if (this.enabled) {
         try {
            if (this.webSocket != null && !this.webSocket.isOutputClosed() && !this.webSocket.isInputClosed()) {
               this.webSocket.sendPing(ByteBuffer.allocate(0));
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }

   private void checkConnectionHealth() {
      if (this.enabled) {
         try {
            if (this.webSocket == null) {
               this.beginConnect();
               return;
            }

            if (this.webSocket.isOutputClosed() || this.webSocket.isInputClosed() || System.currentTimeMillis() - this.lastActivityTime > 5000L) {
               this.webSocket.abort();
               ChatUtils.sendReconnectNotice();
               this.beginConnect();
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }

   public static Object execute(Object receiver, String methodName, Object[] arguments, Lookup lookup) throws Throwable {
      Objects.requireNonNull(receiver, "client");
      switch (methodName) {
         case "i()V":
         case "a()V":
            ((WebsocketClient)receiver).enabled = true;
            ((WebsocketClient)receiver).lastActivityTime = System.currentTimeMillis();
            break;
         case "b()V":
            ((WebsocketClient)receiver).enabled = false;
            ScheduledExecutorService scheduler = ((WebsocketClient)receiver).reconnectScheduler;
            scheduler.shutdown();
            break;
         case "c(Ljava/lang/String;Z)V":
            localPresence((String)arguments[0], (Boolean)arguments[1]);
            break;
         case "c()Ljava/lang/String;":
            return WebsocketState.getField340(VALUES);
         case "d()Ljava/lang/String;":
            return WebsocketState.getField360(VALUES);
         case "a(Ljava/lang/String;)V":
            unavailable("服务器消息接收");
            break;
         case "b(Ljava/lang/String;)V":
            unavailable("服务器消息发送");
            break;
         case "d(Ljava/lang/String;)V":
            unavailable("联网聊天");
            break;
         case "e()V":
            unavailable("服务器CRC数据请求");
            break;
         default:
            throw new IllegalArgumentException("Unknown offline operation: " + methodName);
      }

      return null;
   }

   private static void localPresence(String uuid, boolean pvpEnabled) {
      Objects.requireNonNull(uuid, "playerId");
      CopyOnWriteArraySet<OnlineUser> onlineUsers = UserUUIDList.onlineUsers;
      List<String> uuids = new ArrayList<>(List.of(uuid));
      OnlineUser localUser = new OnlineUser(OfflineProfile.LOCAL.username(), pvpEnabled, uuids);

      for (OnlineUser onlineUser : onlineUsers) {
         String username = onlineUser.getUsername();
         if (OfflineProfile.LOCAL.username().equals(username)) {
            onlineUsers.remove(onlineUser);
         }
      }

      onlineUsers.add(localUser);
   }

   private static void unavailable(String operation) {
      if (REPORTED.add(operation)) {
         System.out.println("[Southside] 离线模式：" + operation + "不可用。");
      }
   }

   static class Listener implements WebSocket.Listener {
      private final StringBuilder messageBuffer;
      final WebsocketClient client;

      private Listener(WebsocketClient websocketClient) {
         this.client = websocketClient;
         this.messageBuffer = new StringBuilder();
      }

      @Override
      public void onOpen(WebSocket webSocket) {
         this.client.webSocket = webSocket;
         this.client.webSocket.request(1L);
         this.client.onConnected();
         if (!this.client.enabled) {
            this.client.enabled = true;
            this.client.startHealthCheck();
            this.client.startPing();
         }
      }

      @Override
      public CompletionStage<?> onPong(WebSocket webSocket, ByteBuffer message) {
         this.client.lastActivityTime = System.currentTimeMillis();
         webSocket.request(1L);
         return null;
      }

      @Override
      public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
         this.messageBuffer.append(data);
         if (last) {
            this.client.onServerMessage(this.messageBuffer.toString());
            this.messageBuffer.setLength(0);
         }

         this.client.webSocket.request(1L);
         this.client.lastActivityTime = System.currentTimeMillis();
         return null;
      }

      @Override
      public void onError(WebSocket webSocket, Throwable error) {
         this.client.onDisconnected();
         System.err.println("出错了： " + error.getMessage());
      }
   }
}
