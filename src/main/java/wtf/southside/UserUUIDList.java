package wtf.southside;

import dev.southside.bootstrap.WebsocketClient;
import dev.southside.manager.ServerIdentityManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.text.TextComponent;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.ArrayBlockingQueue;
import net.minecraft.ChatFormatting;

public class UserUUIDList implements MinecraftInstance {
   public static volatile Set<OnlineUser> onlineUsers = Set.of();
   public static final Queue<TextComponent> pendingChatMessages = new ArrayBlockingQueue<>(256);

   public static void parseOnlineUserList(String json) {
      try {
         JsonArray users = JsonParser.parseString(json).getAsJsonArray();
         Set<OnlineUser> snapshot = new LinkedHashSet<>();

         for (JsonElement element : users) {
            JsonObject userData = element.getAsJsonObject();
            String name = userData.get("name").getAsString();
            boolean allowPvp = userData.get("pvp").getAsBoolean();
            JsonArray uuids = userData.get("uuids").getAsJsonArray();
            OnlineUser user = new OnlineUser(name, allowPvp, new ArrayList<>());
            for (JsonElement uuid : uuids) {
               user.getUuids().add(uuid.getAsString());
            }
            snapshot.add(user);
         }
         onlineUsers = Set.copyOf(snapshot);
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

   public static void enqueueServerError(String message) {
      pendingChatMessages.offer(TextComponent.literal(message).color(ChatFormatting.RED));
   }

   public static void clear() {
      onlineUsers = Set.of();
      pendingChatMessages.clear();
   }

   public static void syncLocalPresence() {
      WebsocketClient connection = WebsocketClient.getInstance();
      if (!connection.isConnected() || client.player == null || client.level == null) {
         return;
      }

      java.util.UUID uuid = ServerIdentityManager.INSTANCE.presenceUuid();
      if (uuid == null) {
         connection.clearLocalPresence();
      } else {
         connection.updateLocalPresence(uuid.toString(), ClientSettings.ircAllowPvp.getValue());
      }
   }
}
