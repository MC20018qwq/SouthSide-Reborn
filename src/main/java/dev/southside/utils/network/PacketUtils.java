package dev.southside.utils.network;

import dev.southside.event.events.PacketSendPostEvent;
import com.google.common.reflect.TypeToken;
import dev.southside.Southside;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.rotation.RotationUtils;
import java.util.HashMap;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.OffThreadException;
import net.minecraft.network.listener.ServerPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.BossBarS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ClearTitleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEquipmentUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardDisplayS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardObjectiveUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreResetS2CPacket;
import net.minecraft.network.packet.s2c.play.ScoreboardScoreUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.SubtitleS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleFadeS2CPacket;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.util.Hand;

public class PacketUtils implements MinecraftInstance {
   public static int movementPacketsSincePositionUpdate = 0;
   public static final HashMap<Class<?>, NetworkSide> networkSideCache = new HashMap<>();

   public static void switchRotationAndUseItem(Rotation rotation) {
      if (client.interactionManager != null) {
         Rotation currentRotation = RotationUtils.rotation;
         Rotation rotation2 = new Rotation(currentRotation.yaw, currentRotation.pitch, currentRotation.targetPosition, currentRotation.sourcePosition);
         RotationUtils.rotation = rotation;
         client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
         RotationUtils.rotation = rotation2;
      }
   }

   public static void sendOrApplyPacket(Packet packet) {
      try {
         if (client.getNetworkHandler() == null) {
            return;
         }

         NetworkSide networkSide = resolveNetworkSide(packet.getClass());
         switch (networkSide) {
            case CLIENTBOUND:
               packet.apply(client.getNetworkHandler());
               break;
            case SERVERBOUND:
               if (client.getNetworkHandler() != null) {
                  client.getNetworkHandler().getConnection().send(packet, null);
                  Object obj = Southside.INSTANCE.getEventBus().post(new PacketSendPostEvent(packet));
               }
         }
      } catch (OffThreadException offThreadException) {
      } catch (Throwable throwable) {
         Southside.LOGGER.error("Unexpected error in PacketUtils", throwable);
      }
   }

   public static void sendSequencedPacket(SequencedPacketCreator sequencedPacketCreator) {
      client.interactionManager.sendSequencedPacket(client.world, sequencedPacketCreator);
   }

   public static void sendOrQueuePacket(Packet packet) {
      try {
         if (client.getNetworkHandler() == null) {
            return;
         }

         NetworkSide networkSide = resolveNetworkSide(packet.getClass());
         switch (networkSide) {
            case CLIENTBOUND:
               packet.apply(client.getNetworkHandler());
               break;
            case SERVERBOUND:
               sendPacket(packet);
         }
      } catch (OffThreadException offThreadException) {
      } catch (Throwable throwable) {
         Southside.LOGGER.error("Unexpected error in PacketUtils", throwable);
      }
   }

   public static void sendPacketNoEvent(Packet<?> packet) {
      if (client.getNetworkHandler() != null) {
         client.getNetworkHandler().getConnection().send(packet, null);
         Southside.INSTANCE.getEventBus().post(new PacketSendPostEvent(packet));
      }
   }

   public static NetworkSide resolveNetworkSide(Class<?> packetClass) {
      if (networkSideCache.containsKey(packetClass)) {
         return networkSideCache.get(packetClass);
      }

      NetworkSide side = NetworkSide.CLIENTBOUND;
      try {
         TypeToken<?> listenerType = TypeToken.of(packetClass).resolveType(Packet.class.getTypeParameters()[0]);
         if (listenerType.isSubtypeOf(ServerPacketListener.class)) {
            side = NetworkSide.SERVERBOUND;
         }
      } catch (Throwable throwable) {
      }

      networkSideCache.put(packetClass, side);
      return side;
   }

   public static boolean shouldQueuePacket(Packet packet) {
      return !(packet instanceof ChatMessageS2CPacket)
         && !(packet instanceof ScoreboardDisplayS2CPacket)
         && !(packet instanceof EntityEquipmentUpdateS2CPacket)
         && !(packet instanceof ClearTitleS2CPacket)
         && !(packet instanceof TitleS2CPacket)
         && !(packet instanceof BossBarS2CPacket)
         && !(packet instanceof EntitiesDestroyS2CPacket)
         && !(packet instanceof HealthUpdateS2CPacket)
         && !(packet instanceof ScoreboardObjectiveUpdateS2CPacket)
         && !(packet instanceof ScoreboardScoreResetS2CPacket)
         && !(packet instanceof ScoreboardScoreUpdateS2CPacket)
         && !(packet instanceof SubtitleS2CPacket)
         && !(packet instanceof TitleFadeS2CPacket)
         && !(packet instanceof PlaySoundS2CPacket)
         && !(packet instanceof PlaySoundFromEntityS2CPacket)
         && !(packet instanceof EntitySetHeadYawS2CPacket)
         && !(packet instanceof EntityS2CPacket)
         && !(packet instanceof EntityPositionS2CPacket)
         && !(packet instanceof EntityPositionSyncS2CPacket)
         && !(packet instanceof KeepAliveS2CPacket)
         && !(packet instanceof EntityDamageS2CPacket);
   }

   public static void trackMovementPacket(Packet<?> packet) {
      if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
         if (playerMoveC2SPacket.changesPosition()) {
            movementPacketsSincePositionUpdate = 0;
         } else {
            movementPacketsSincePositionUpdate++;
         }
      }
   }

   public static void sendPacket(Packet packet) {
      if (client.getNetworkHandler() != null) {
         client.getNetworkHandler().sendPacket(packet);
      }
   }
}
