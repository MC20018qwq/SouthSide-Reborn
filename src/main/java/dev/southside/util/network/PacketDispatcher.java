package dev.southside.util.network;

import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.NameMapper;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import net.minecraft.client.network.SequencedPacketCreator;
import net.minecraft.network.NetworkSide;
import net.minecraft.network.OffThreadException;
import net.minecraft.network.listener.ClientPacketListener;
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

public class PacketDispatcher implements MinecraftInstance {
   public static int positionOnlyPacketTicks = 0;
   public static final HashMap<Class<?>, NetworkSide> networkSideCache = new HashMap<>();

   public static void switchRotationAndUseItem(Rotation rotation) {
      if (client.interactionManager != null) {
         Rotation currentRotation = RotationUtil.currentRotation;
         Rotation rotation2 = new Rotation(currentRotation.yaw, currentRotation.pitch, currentRotation.vec3d, currentRotation.vec3d2);
         RotationUtil.currentRotation = rotation;
         client.interactionManager.interactItem(client.player, Hand.MAIN_HAND);
         RotationUtil.currentRotation = rotation2;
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
                  Object obj = Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
               }
         }
      } catch (OffThreadException offThreadException) {
      } catch (Throwable throwable) {
         throwable.printStackTrace();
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
         throwable.printStackTrace();
      }
   }

   public static void sendImmediately(Packet<?> packet) {
      if (client.getNetworkHandler() != null) {
         client.getNetworkHandler().getConnection().send(packet, null);
         Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packet));
      }
   }

   public static NetworkSide resolveNetworkSide(Class clazz) {
      if (networkSideCache.containsKey(clazz)) {
         return networkSideCache.get(clazz);
      } else {
         int n = 0;
         int n2 = 0;

         try {
            ArrayList<String> strings = new ArrayList<>();
            Type genericSuperclass = clazz.getGenericSuperclass();
            if (!genericSuperclass.getTypeName().equals(Object.class.getTypeName())) {
               boolean flag = genericSuperclass.getTypeName().equals(Record.class.getTypeName());
               if (!flag) {
                  boolean flag2 = strings.add(genericSuperclass.getTypeName());
               }
            }

            Type[] genericInterfaces = clazz.getGenericInterfaces();

            for (Type type : genericInterfaces) {
               boolean flag3 = type.getTypeName().equals(Object.class.getTypeName());
               if (!flag3) {
                  boolean flag4 = type.getTypeName().equals(Record.class.getTypeName());
                  if (!flag4) {
                     boolean flag5 = strings.add(type.getTypeName());
                  }
               }
            }

            for (String str : strings) {
               boolean flag6 = str.contains("<");
               if (flag6 && str.contains(">")) {
                  int n3 = str.lastIndexOf("<") + 1;
                  int n4 = str.lastIndexOf(">");
                  String str2 = str.substring(n3, n4);
                  Class clazz2 = Class.forName(NameMapper.remapTypeName(str2));
                  if (ServerPacketListener.class.isAssignableFrom(clazz2)) {
                     n++;
                  } else {
                     boolean flag7 = ClientPacketListener.class.isAssignableFrom(clazz2);
                     if (flag7) {
                        n2++;
                     }
                  }
               } else {
                  Class clazz3 = Class.forName(NameMapper.remapTypeName(str));
                  if (Packet.class.isAssignableFrom(clazz3)) {
                     NetworkSide networkSide = resolveNetworkSide(clazz3);
                     switch (networkSide) {
                        case CLIENTBOUND:
                           n2++;
                           break;
                        case SERVERBOUND:
                           n++;
                     }
                  }
               }
            }
         } catch (Throwable throwable) {
         }

         NetworkSide networkSide2;
         if (n2 >= n) {
            networkSide2 = NetworkSide.CLIENTBOUND;
         } else {
            networkSide2 = NetworkSide.SERVERBOUND;
         }

         networkSideCache.put(clazz, networkSide2);
         return networkSide2;
      }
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

   static {
      Configurable[] configurables = new Configurable[4];
   }

   public static void ceh$k(Packet packet) {
      if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket) {
         if (playerMoveC2SPacket.changesPosition()) {
            positionOnlyPacketTicks = 0;
         } else {
            positionOnlyPacketTicks++;
         }
      }
   }

   public static void sendPacket(Packet packet) {
      if (client.getNetworkHandler() != null) {
         client.getNetworkHandler().sendPacket(packet);
      }
   }
}
