package dev.southside.util;

import dev.southside.data.TextComponent;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AddEntityEvent;
import dev.southside.event.impl.ChannelRead0Event;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.DisconnectEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SendChatMessageEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.render.NameProtect;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import lombok.SneakyThrows;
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

public class IrcManager implements MinecraftInstance {
   public static IrcManager instance = new IrcManager();
   public static Map<OnlineUser, String> nameOverrides = new ConcurrentHashMap<>();
   public static ConcurrentLinkedQueue<PlayerEntity> trackedPlayers = new ConcurrentLinkedQueue<>();
   public static Object longValueArray = new long[]{-2071702686597505425L, 6269499256590600967L};
   public static Object intValueArray = new Integer[2];
   public static Object nameOverrideMap = new HashMap(13);

   public static boolean matchesEntryUuid(Entry entry, OnlineUser onlineUser) {
      return onlineUser.getUuids().equals(entry.profile().getId().toString());
   }

   public static void trackUserEntity(AddEntityEvent addEntityEvent, OnlineUser onlineUser) {
      if (onlineUser.getUuids().contains(addEntityEvent.entity.getUuid().toString()) && addEntityEvent.entity.getDisplayName() != null && addEntityEvent.entity instanceof PlayerEntity playerEntity) {
         if (NameProtect.isIrcProtectionActive()) {
            nameOverrides.put(onlineUser, playerEntity.getGameProfile().getName());
         }

         trackedPlayers.add(playerEntity);
      }
   }

   @EventTarget
   public void onChannelRead0(ChannelRead0Event channelRead0Event) {
      if (channelRead0Event.packet instanceof PlayerListS2CPacket playerListS2CPacket) {
         for (Entry entry : playerListS2CPacket.getEntries()) {
            if (entry != null && entry.profile() != null && entry.profile().getId() != null) {
               OnlineUser onlineUser = UserUUIDList.onlineUsers.stream().filter(var1x -> matchesEntryUuid(entry, var1x)).findFirst().orElse(null);
               if (onlineUser != null && NameProtect.isIrcProtectionActive()) {
                  nameOverrides.put(onlineUser, entry.profile().getName());
               }
            }
         }
      }
   }

   public static boolean isUserUuid(String str, OnlineUser onlineUser) {
      return onlineUser.getUuids().contains(str);
   }

   @EventTarget
   public void onAddEntity(AddEntityEvent addEntityEvent) {
      UserUUIDList.onlineUsers.forEach(var1x -> trackUserEntity(addEntityEvent, var1x));
   }

   public void sendIrcMessage(String str) {
      String str2 = str;
      if (!str.isBlank()) {
         if (str.length() > 255) {
            str2 = str.substring(0, 255);
         }

         WebsocketClient.INSTANCE.sendChatMessage(str2);
      }
   }

   public static OnlineUser getSelfUser() {
      String str = client.player.getUuid().toString();
      String str2 = str;
      return UserUUIDList.onlineUsers.stream().filter(var1x -> isUserUuid(str2, var1x)).findFirst().orElse(null);
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      trackedPlayers.clear();
      nameOverrides.clear();
   }

   @EventTarget
   public void onDisconnect(DisconnectEvent disconnectEvent) {
      WebsocketClient connection = WebsocketClient.INSTANCE;
      if (connection != null && client.player != null) {
         connection.updateLocalPresence("!" + client.player.getUuid().toString(), ClientSettings.ircAllowPvp.getValue());
      }
   }

   @EventTarget
   public void onSendChatMessage(SendChatMessageEvent sendChatMessageEvent) {
      if (ClientSettings.booleanSetting.getValue() && ClientSettings.ircFastChatEnabled.getValue()) {
         String message = sendChatMessageEvent.message;
         String ircChatPrefix = ClientSettings.ircChatPrefix.getValue();
         if (message.startsWith(ircChatPrefix)) {
            message = message.substring(ircChatPrefix.length());
            this.sendIrcMessage(message);
            sendChatMessageEvent.cancel();
         }
      }
   }

   static {
      String[] strs = new String[]{"IRC", "] "};
   }

   @EventTarget
   @SneakyThrows
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase().equals(EventPhase.PRE)) {
         ConcurrentLinkedQueue<TextComponent> textComponents = UserUUIDList.pendingChatMessages;
         synchronized (textComponents) {
            while (!textComponents.isEmpty()) {
               TextComponent textComponent = textComponents.poll();
               if (ClientSettings.booleanSetting.getValue()) {
                  MutableText mutableText = Text.empty().formatted(Formatting.GRAY).append("[").append(Text.literal("IRC").formatted(Formatting.GOLD)).append("] ");
                  MutableText mutableText2 = mutableText.append(textComponent.toText());
                  MutableText mutableText3 = mutableText2;
                  Text text = mutableText3;
                  Text text2 = text;
                  if (text2 != null && MinecraftClient.getInstance().inGameHud != null) {
                     MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtil.chatPrefix).append(text2));
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket && playerInteractEntityC2SPacket.type.getType().equals(InteractType.ATTACK)) {
         for (PlayerEntity playerEntity : trackedPlayers) {
            String str = playerEntity.getUuid().toString();
            String str2 = str;
            OnlineUser onlineUser = UserUUIDList.onlineUsers.stream().filter(var1x -> isUserUuid(str2, var1x)).findFirst().orElse(null);
            if (playerEntity.getId() == playerInteractEntityC2SPacket.entityId && (!onlineUser.isPvpEnabled() || !getSelfUser().isPvpEnabled())) {
               packetEvent.setCancelled(true);
               return;
            }
         }
      }
   }
}
