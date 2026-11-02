package wtf.southside;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.text.TextComponent;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArraySet;

public class UserUUIDList implements MinecraftInstance {
   public static final CopyOnWriteArraySet<OnlineUser> onlineUsers = new CopyOnWriteArraySet<>();
   public static final ConcurrentLinkedQueue<TextComponent> pendingChatMessages = new ConcurrentLinkedQueue<>();

   public static void parseOnlineUserList(String json) {
      try {
         JsonArray users = JsonParser.parseString(json).getAsJsonArray();
         onlineUsers.clear();

         for (JsonElement element : users) {
            JsonObject userData = element.getAsJsonObject();
            String name = userData.get("name").getAsString();
            boolean allowPvp = userData.get("pvp").getAsBoolean();
            JsonArray uuids = userData.get("uuids").getAsJsonArray();
            OnlineUser user = new OnlineUser(name, allowPvp, new ArrayList<>());
            for (JsonElement uuid : uuids) {
               user.getUuids().add(uuid.getAsString());
            }
            onlineUsers.add(user);
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static void enqueueChatMessage(String json) {
      try {
         pendingChatMessages.offer(TextComponent.fromJson(JsonParser.parseString(json).getAsJsonObject()));
      } catch (Throwable throwable) {
         throwable.printStackTrace();
      }
   }

   public static void clear() {
      onlineUsers.clear();
      pendingChatMessages.clear();
   }

   public static void syncLocalPresence() {
      WebsocketClient connection = WebsocketClient.getInstance();
      if (!connection.isConnected() || client.player == null || client.world == null) {
         return;
      }

      connection.updateLocalPresence(client.player.getUuid().toString(), ClientSettings.ircAllowPvp.getValue());
   }
}
