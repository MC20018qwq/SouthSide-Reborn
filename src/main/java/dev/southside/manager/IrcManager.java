package dev.southside.manager;

import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.AddEntityEvent;
import dev.southside.event.events.ConnectionPacketEvent;
import dev.southside.event.events.DisconnectEvent;
import dev.southside.event.events.GameJoinPostEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.SendChatMessageEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.text.TextComponent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket.InteractType;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket.Entry;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;
import wtf.southside.WebsocketClient;

public final class IrcManager implements MinecraftInstance {
   public static final IrcManager INSTANCE = new IrcManager();
   public static final Map<OnlineUser, String> nameOverrides = new ConcurrentHashMap<>();

   private IrcManager() {
   }

   public static boolean isUserUuid(String uuid, OnlineUser user) {
      return user.getUuids().contains(uuid);
   }

   public static OnlineUser findOnlineUser(String uuid) {
      return UserUUIDList.onlineUsers.stream().filter(user -> isUserUuid(uuid, user)).findFirst().orElse(null);
   }

   public static OnlineUser getSelfUser() {
      return client.player == null ? null : findOnlineUser(client.player.getUuid().toString());
   }

   @EventHandler
   public void onConnectionPacket(ConnectionPacketEvent event) {
      if (event.packet instanceof PlayerListS2CPacket packet) {
         for (Entry entry : packet.getEntries()) {
            if (entry != null && entry.profile() != null && entry.profile().getId() != null) {
               OnlineUser user = findOnlineUser(entry.profile().getId().toString());
               if (user != null && NameProtect.isIrcProtectionActive()) {
                  nameOverrides.put(user, entry.profile().getName());
               }
            }
         }
      }
   }

   @EventHandler
   public void onAddEntity(AddEntityEvent event) {
      if (NameProtect.isIrcProtectionActive() && event.entity instanceof PlayerEntity player) {
         OnlineUser user = findOnlineUser(player.getUuid().toString());
         if (user != null) nameOverrides.put(user, player.getGameProfile().getName());
      }
   }

   public boolean sendIrcMessage(String message) {
      if (message == null || message.isBlank()) {
         return false;
      }
      if (message.codePointCount(0, message.length()) > 255) {
         message = message.substring(0, message.offsetByCodePoints(0, 255));
      }

      WebsocketClient connection = WebsocketClient.getInstance();
      if (!connection.isConnected() || !connection.sendChatMessage(message)) {
         ChatUtils.sendError(Text.literal("IRC 尚未连接，消息未发送。"));
         return false;
      }
      return true;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      nameOverrides.clear();
   }

   @EventHandler
   public void onGameJoin(GameJoinPostEvent event) {
      UserUUIDList.syncLocalPresence();
   }

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      WebsocketClient connection = WebsocketClient.getInstance();
      if (connection.isConnected()) {
         connection.clearLocalPresence();
      }
      nameOverrides.clear();
   }

   @EventHandler
   public void onSendChatMessage(SendChatMessageEvent event) {
      if (ClientSettings.ircEnabled.getValue() && ClientSettings.ircFastChatEnabled.getValue()) {
         String message = event.message;
         String prefix = ClientSettings.ircChatPrefix.getValue();
         if (!prefix.isEmpty() && message.startsWith(prefix)) {
            this.sendIrcMessage(message.substring(prefix.length()));
            event.cancel();
         }
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (!event.getState().equals(Stage.PRE)) {
         return;
      }

      for (TextComponent component; (component = UserUUIDList.pendingChatMessages.poll()) != null;) {
         if (ClientSettings.ircEnabled.getValue()) {
            MutableText message = Text.empty().formatted(Formatting.GRAY)
               .append("[").append(Text.literal("IRC").formatted(Formatting.GOLD)).append("] ")
               .append(component.toText());
            if (MinecraftClient.getInstance().inGameHud != null) {
               MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(message));
            }
         }
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.isSend() && event.getPacket() instanceof PlayerInteractEntityC2SPacket packet
            && packet.type.getType().equals(InteractType.ATTACK) && client.world != null
            && client.world.getEntityById(packet.entityId) instanceof PlayerEntity player) {
         OnlineUser self = getSelfUser();
         OnlineUser user = findOnlineUser(player.getUuid().toString());
         if (self != null && user != null && (!ClientSettings.ircAllowPvp.getValue() || !user.isPvpEnabled())) {
            event.setCancelled(true);
         }
      }
   }
}
