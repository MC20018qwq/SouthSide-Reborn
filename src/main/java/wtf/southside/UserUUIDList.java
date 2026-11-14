package wtf.southside;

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
import net.minecraft.util.Formatting;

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
      pendingChatMessages.offer(TextComponent.literal(message).color(Formatting.RED));
   }

   public static void enqueueNotice(String message) {
      pendingChatMessages.offer(TextComponent.literal(message));
   }

   public static void clear() {
      onlineUsers = Set.of();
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
