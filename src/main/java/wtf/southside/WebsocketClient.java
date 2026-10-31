package wtf.southside;

import dev.southside.util.ChatUtil;
import java.lang.invoke.MethodHandles;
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
import lombok.SneakyThrows;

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

   @SneakyThrows
   public void beginConnect() {
      offline$i(this, null, new Object[0], MethodHandles.lookup());
   }

   @SneakyThrows
   public void onConnected() {
      offline$a(this, null, new Object[0], MethodHandles.lookup());
   }

   @SneakyThrows
   public void onDisconnected() {
      offline$b(this, null, new Object[0], MethodHandles.lookup());
   }

   @SneakyThrows
   public void onServerMessage(String str) {
      offline$a2(this, null, new Object[]{str}, MethodHandles.lookup());
   }

   @SneakyThrows
   public void sendServerMessage(String str) {
      offline$b2(this, null, new Object[]{str}, MethodHandles.lookup());
   }

   @SneakyThrows
   public void updateLocalPresence(String str, boolean flag) {
      offline$c(this, null, new Object[]{str, flag}, MethodHandles.lookup());
   }

   @SneakyThrows
   public void sendChatMessage(String str) {
      offline$d(this, null, new Object[]{str}, MethodHandles.lookup());
   }

   @SneakyThrows
   public String getField340() {
      return (String)offline$c2(this, null, new Object[0], MethodHandles.lookup());
   }

   @SneakyThrows
   public String getField360() {
      return (String)offline$d2(this, null, new Object[0], MethodHandles.lookup());
   }

   @SneakyThrows
   public void requestCrcData() {
      offline$e(this, null, new Object[0], MethodHandles.lookup());
   }

   private void startHealthCheck() {
      this.reconnectScheduler.scheduleAtFixedRate(this::lambda$startHealthCheck$0, 10L, 5L, TimeUnit.SECONDS);
   }

   private void S() {
      this.reconnectScheduler.scheduleAtFixedRate(this::lambda$startPing$1, 3L, 3L, TimeUnit.SECONDS);
   }

   private void lambda$startPing$1() {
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

   private void lambda$startHealthCheck$0() {
      if (this.enabled) {
         try {
            if (this.webSocket == null) {
               this.beginConnect();
               return;
            }

            if (this.webSocket.isOutputClosed() || this.webSocket.isInputClosed() || System.currentTimeMillis() - this.lastActivityTime > 5000L) {
               this.webSocket.abort();
               ChatUtil.sendReconnectNotice(68720743407206L, "Disconnected, reconnecting...", new Object[0]);
               this.beginConnect();
            }
         } catch (Exception exception) {
            exception.printStackTrace();
         }
      }
   }

   public static void setStringTable(int[] ns) {
   }

   static {
      int[] ns = new int[1];
   }

   private static Object offline$i(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      ((WebsocketClient)obj).enabled = true;
      ((WebsocketClient)obj).lastActivityTime = System.currentTimeMillis();
      return null;
   }

   private static Object offline$a(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      ((WebsocketClient)obj).enabled = true;
      ((WebsocketClient)obj).lastActivityTime = System.currentTimeMillis();
      return null;
   }

   private static Object offline$b(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      ((WebsocketClient)obj).enabled = false;
      ScheduledExecutorService scheduledExecutorService = ((WebsocketClient)obj).reconnectScheduler;
      scheduledExecutorService.shutdown();
      return null;
   }

   private static Object offline$a2(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      unavailable("服务器消息接收");
      return null;
   }

   private static Object offline$b2(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      unavailable("服务器消息发送");
      return null;
   }

   private static Object offline$c(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      localPresence((String)objs[0], (Boolean)objs[1]);
      return null;
   }

   private static Object offline$d(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      unavailable("联网聊天");
      return null;
   }

   private static Object offline$c2(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      return WebsocketState.getField340(VALUES);
   }

   private static Object offline$d2(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      return WebsocketState.getField360(VALUES);
   }

   private static Object offline$e(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      unavailable("服务器CRC数据请求");
      return null;
   }

   public static Object execute(Object obj, String str, Object[] objs, Lookup lookup) throws Throwable {
      Objects.requireNonNull(obj, "client");
      switch (str) {
         case "i()V":
         case "a()V":
            ((WebsocketClient)obj).enabled = true;
            ((WebsocketClient)obj).lastActivityTime = System.currentTimeMillis();
            break;
         case "b()V":
            ((WebsocketClient)obj).enabled = false;
            ScheduledExecutorService scheduledExecutorService = ((WebsocketClient)obj).reconnectScheduler;
            scheduledExecutorService.shutdown();
            break;
         case "c(Ljava/lang/String;Z)V":
            localPresence((String)objs[0], (Boolean)objs[1]);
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
            throw new IllegalArgumentException("Unknown offline operation: " + str);
      }

      return null;
   }

   private static void localPresence(String str, boolean flag) throws Throwable {
      Objects.requireNonNull(str, "playerId");
      CopyOnWriteArraySet copyOnWriteArraySet = UserUUIDList.onlineUsers;
      ArrayList arrayList = new ArrayList<>(List.of(str));
      OfflineProfile offlineProfile = OfflineProfile.LOCAL;
      String str2 = offlineProfile.username();
      List list = arrayList;
      String str3 = str2;
      OnlineUser onlineUser = new OnlineUser(str3, flag, list);

      for (Object obj : copyOnWriteArraySet) {
         String username = ((OnlineUser)obj).getUsername();
         if (OfflineProfile.LOCAL.username().equals(username)) {
            copyOnWriteArraySet.remove(obj);
         }
      }

      copyOnWriteArraySet.add(onlineUser);
   }

   private static void unavailable(String str) {
      if (REPORTED.add(str)) {
         System.out.println("[Southside] 离线模式：" + str + "不可用。");
      }
   }

   static class Listener implements WebSocket.Listener {
      private final StringBuilder stringBuilder;
      final WebsocketClient client;

      private Listener(WebsocketClient websocketClient) {
         this.client = websocketClient;
         this.stringBuilder = new StringBuilder();
      }

      @Override
      public void onOpen(WebSocket webSocket) {
         this.client.webSocket = webSocket;
         this.client.webSocket.request(1L);
         this.client.onConnected();
         if (!this.client.enabled) {
            this.client.enabled = true;
            this.client.startHealthCheck();
            this.client.S();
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
         this.stringBuilder.append(data);
         if (last) {
            this.client.onServerMessage(this.stringBuilder.toString());
            this.stringBuilder.setLength(0);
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
