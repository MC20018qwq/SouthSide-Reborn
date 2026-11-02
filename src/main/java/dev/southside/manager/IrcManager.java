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
import java.util.concurrent.ConcurrentLinkedQueue;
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
   private static final ConcurrentLinkedQueue<PlayerEntity> trackedPlayers = new ConcurrentLinkedQueue<>();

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

   private static void trackUserEntity(AddEntityEvent event, OnlineUser user) {
      if (user.getUuids().contains(event.entity.getUuid().toString()) && event.entity.getDisplayName() != null && event.entity instanceof PlayerEntity player) {
         if (NameProtect.isIrcProtectionActive()) {
            nameOverrides.put(user, player.getGameProfile().getName());
         }
         trackedPlayers.add(player);
      }
   }

   @EventHandler
   public void onAddEntity(AddEntityEvent event) {
      UserUUIDList.onlineUsers.forEach(user -> trackUserEntity(event, user));
   }

   public boolean sendIrcMessage(String message) {
      if (message == null || message.isBlank()) {
         return false;
      }
      if (message.length() > 255) {
         message = message.substring(0, 255);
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
      trackedPlayers.clear();
      nameOverrides.clear();
   }

   @EventHandler
   public void onGameJoin(GameJoinPostEvent event) {
      UserUUIDList.syncLocalPresence();
   }

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      WebsocketClient connection = WebsocketClient.getInstance();
      if (connection.isConnected() && client.player != null) {
         connection.clearLocalPresence(client.player.getUuid().toString());
      }
      UserUUIDList.clear();
      trackedPlayers.clear();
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

      ConcurrentLinkedQueue<TextComponent> messages = UserUUIDList.pendingChatMessages;
      synchronized (messages) {
         while (!messages.isEmpty()) {
            TextComponent component = messages.poll();
            if (component != null && ClientSettings.ircEnabled.getValue()) {
               MutableText message = Text.empty().formatted(Formatting.GRAY)
                  .append("[").append(Text.literal("IRC").formatted(Formatting.GOLD)).append("] ")
                  .append(component.toText());
               if (MinecraftClient.getInstance().inGameHud != null) {
                  MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(message));
               }
            }
         }
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.isSend() && event.getPacket() instanceof PlayerInteractEntityC2SPacket packet && packet.type.getType().equals(InteractType.ATTACK)) {
         OnlineUser self = getSelfUser();
         if (self == null) {
            return;
         }
         for (PlayerEntity player : trackedPlayers) {
            OnlineUser user = findOnlineUser(player.getUuid().toString());
            if (player.getId() == packet.entityId && user != null && (!user.isPvpEnabled() || !self.isPvpEnabled())) {
               event.setCancelled(true);
               return;
            }
         }
      }
   }
}
