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
import dev.southside.event.events.ServerSessionResetEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.render.NameProtect;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.text.TextComponent;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket.Entry;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket.ActionType;
import net.minecraft.world.entity.player.Player;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;
import dev.southside.bootstrap.WebsocketClient;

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
      java.util.UUID uuid = ServerIdentityManager.INSTANCE.presenceUuid();
      return client.player == null || uuid == null ? null : findOnlineUser(uuid.toString());
   }

   @EventHandler
   public void onConnectionPacket(ConnectionPacketEvent event) {
      if (event.packet instanceof ClientboundPlayerInfoUpdatePacket packet) {
         for (Entry entry : packet.entries()) {
            if (entry != null && entry.profile() != null && entry.profile().id() != null) {
               OnlineUser user = findOnlineUser(entry.profile().id().toString());
               if (user != null && NameProtect.isIrcProtectionActive()) {
                  nameOverrides.put(user, entry.profile().name());
               }
            }
         }
      }
   }

   @EventHandler
   public void onAddEntity(AddEntityEvent event) {
      if (event.entity instanceof Player player) ServerIdentityManager.INSTANCE.onPlayerAdded(player);
      if (NameProtect.isIrcProtectionActive() && event.entity instanceof Player player) {
         OnlineUser user = findOnlineUser(player.getUUID().toString());
         if (user != null) nameOverrides.put(user, player.getGameProfile().name());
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
         ChatUtils.sendError(Component.literal("IRC 尚未连接，消息未发送。"));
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
      ServerIdentityManager.INSTANCE.begin(client.getConnection());
      UserUUIDList.syncLocalPresence();
   }

   @EventHandler
   public void onSessionReset(ServerSessionResetEvent event) {
      ServerIdentityManager.INSTANCE.clear();
      nameOverrides.clear();
      WebsocketClient connection = WebsocketClient.getInstance();
      if (connection.isConnected()) connection.clearLocalPresence();
   }

   @EventHandler
   public void onDisconnect(DisconnectEvent event) {
      ServerIdentityManager.INSTANCE.disconnect();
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
            MutableComponent message = Component.empty().withStyle(ChatFormatting.GRAY)
               .append("[").append(Component.literal("IRC").withStyle(ChatFormatting.GOLD)).append("] ")
               .append(component.toText());
            if (Minecraft.getInstance().gui != null) {
               Minecraft.getInstance().gui.getChat().addMessage(Component.empty().append(ChatUtils.chatPrefix).append(message));
            }
         }
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.isSend() && event.getPacket() instanceof ServerboundInteractPacket packet
            && packet.action.getType().equals(ActionType.ATTACK) && client.level != null
            && client.level.getEntity(packet.entityId) instanceof Player player) {
         OnlineUser self = getSelfUser();
         OnlineUser user = findOnlineUser(player.getUUID().toString());
         if (self != null && user != null && (!ClientSettings.ircAllowPvp.getValue() || !user.isPvpEnabled())) {
            event.setCancelled(true);
         }
      }
   }
}
