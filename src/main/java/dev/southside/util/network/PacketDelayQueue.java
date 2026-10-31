package dev.southside.util.network;

import dev.southside.Southside;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.player.Stealer2;
import dev.southside.util.MinecraftInstance;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;

public final class PacketDelayQueue implements MinecraftInstance {
   public static final LinkedBlockingQueue<DelayedPacket> delayedPackets = new LinkedBlockingQueue<>();
   public static boolean delaying = false;

   @SneakyThrows
   public static void updateActiveState() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Stealer2> clazz = Stealer2.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Stealer2 stealer2 = (Stealer2)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      if (stealer2.instant.getValue()) {
         delaying = true;
      } else if (delaying) {
         delaying = false;
         LinkedBlockingQueue linkedBlockingQueue = delayedPackets;
         synchronized (linkedBlockingQueue) {
            while (!delayedPackets.isEmpty()) {
               DelayedPacket delayedPacket = delayedPackets.poll();
               if (delayedPacket != null) {
                  try {
                     delayedPacket.getPacket().apply(client.getNetworkHandler());
                  } catch (Exception exception) {
                     exception.printStackTrace();
                  }
               }
            }
         }
      }
   }

   @SneakyThrows
   public static void tick() {
      updateActiveState();
      if (delaying) {
         LinkedBlockingQueue linkedBlockingQueue = delayedPackets;
         synchronized (linkedBlockingQueue) {
            while (!delayedPackets.isEmpty()) {
               DelayedPacket delayedPacket = delayedPackets.peek();
               if (delayedPacket == null || System.currentTimeMillis() - delayedPacket.getQueuedAt() < 1000L) {
                  break;
               }

               delayedPackets.poll();

               try {
                  delayedPacket.getPacket().apply(client.getNetworkHandler());
               } catch (Exception exception) {
                  exception.printStackTrace();
               }
            }
         }
      }
   }

   public static boolean delayIfKeepAlive(Packet packet) {
      if (!delaying) {
         return false;
      } else if (packet instanceof KeepAliveS2CPacket) {
         delayedPackets.add(new DelayedPacket(packet));
         return true;
      } else {
         return false;
      }
   }

   @Generated
   private PacketDelayQueue() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }
}
