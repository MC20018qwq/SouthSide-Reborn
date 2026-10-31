package wtf.southside;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.data.TextComponent;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.util.MinecraftInstance;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class UserUUIDList implements MinecraftInstance {
   public static CopyOnWriteArraySet<OnlineUser> onlineUsers;
   private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();
   public static ConcurrentLinkedQueue<TextComponent> pendingChatMessages;

   public static void parseOnlineUserList(String json) {
      try {
         JsonArray asJsonArray = JsonParser.parseString(json).getAsJsonArray();
         onlineUsers.clear();

         for (JsonElement jsonElement : asJsonArray) {
            JsonObject asJsonObject = jsonElement.getAsJsonObject();
            String asString = asJsonObject.get("name").getAsString();
            boolean asBoolean = asJsonObject.get("pvp").getAsBoolean();
            JsonArray asJsonArray2 = asJsonObject.get("uuids").getAsJsonArray();
            OnlineUser onlineUser = new OnlineUser(asString, asBoolean, new ArrayList<>());

            for (JsonElement jsonElement2 : asJsonArray2) {
               String asString2 = jsonElement2.getAsString();
               onlineUser.getUuids().add(asString2);
            }

            onlineUsers.add(onlineUser);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static void enqueueChatMessage(String msg) {
      try {
         pendingChatMessages.offer(TextComponent.fromJson(JsonParser.parseString(msg).getAsJsonObject()));
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   public static void startUuidSync() {
      Southside.INSTANCE.scheduler.scheduleAtFixedRate(UserUUIDList::syncLocalPresence, 10L, 3L, TimeUnit.SECONDS);
   }

   private static void syncLocalPresence() {
      try {
         WebsocketClient connection = WebsocketClient.INSTANCE;
         if (connection == null) {
            return;
         }
         if (client != null && client.player != null && client.world != null) {
            AtomicBoolean atomicBoolean = new AtomicBoolean(false);
            String str = client.player.getUuid().toString();
            onlineUsers.forEach(var2x -> {
               if (var2x.getUuids().contains(str)) {
                  atomicBoolean.set(true);
               }
            });
            if (!atomicBoolean.get()) {
               connection.updateLocalPresence(str, ClientSettings.ircAllowPvp.getValue());
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   static {
      clinit$body();
   }

   public static void setStringTable(String[] strs) {
   }

   private static void clinit$body() {
      setStringTable(null);
      onlineUsers = new CopyOnWriteArraySet<>();
      pendingChatMessages = new ConcurrentLinkedQueue<>();
   }
}
