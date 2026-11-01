package dev.southside.manager;

import dev.southside.utils.network.PacketUtils;

import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.QueuedPacketEvent;
import dev.southside.utils.player.MovementUtils;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;

public final class ServerPacketManager {
   public static MinecraftClient client = MinecraftClient.getInstance();
   public static boolean deSyncing = false;
   public static LinkedBlockingQueue<Object> packetQueue = new LinkedBlockingQueue<>();
   public static int deSyncTick;
   public static int holdLimit = 0;
   public static String uninstantiableMessage = "This is a utility class and cannot be instantiated";

   public static void setup() {
      if (!deSyncing) {
         deSyncing = true;
      }
   }

   @SneakyThrows
   public static boolean queuePacket(Packet<?> packet) {
      if (client.currentScreen instanceof ConnectScreen) {
         releaseAll();
         return false;
      } else {
         LinkedBlockingQueue<Object> linkedBlockingQueue = packetQueue;
         synchronized (linkedBlockingQueue) {
            if (deSyncing) {
               Southside.INSTANCE.getEventBus().postCancellable(new QueuedPacketEvent(packet));
               if (PacketUtils.shouldQueuePacket(packet)) {
                  packetQueue.add(packet);
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static void flushAndHold() {
      if (deSyncing) {
         packetQueue.add(new KeepAliveC2SPacket(-1337L));
      }
   }

   @Generated
   private ServerPacketManager() {
      throw new UnsupportedOperationException(uninstantiableMessage);
   }

   public static void releaseAll() {
      deSyncing = false;
      deSyncTick = 0;
      packetQueue.clear();
   }

   public static void tick() {
      if (deSyncing) {
         deSyncTick++;
      }
   }

   public static void reset() {
      reset(true);
   }

   public static void reset(boolean dispatchEvents) {
      try {
         if (client.getNetworkHandler() == null) {
            releaseAll();
            return;
         }
         while (true) {
            LinkedBlockingQueue<Object> queue = packetQueue;
            Packet<?> packet;
            synchronized (queue) {
               Object queued = packetQueue.poll();
               if (queued instanceof Packet<?> queuedPacket) {
                  packet = queuedPacket;
               } else if (queued instanceof Runnable action) {
                  action.run();
                  continue;
               } else {
                  deSyncing = false;
                  deSyncTick = 0;
                  break;
               }
            }
            if (packet instanceof KeepAliveC2SPacket) {
               continue;
            }
            replayPacket(packet, dispatchEvents);
         }
      } catch (Exception ignored) {
      }
   }

   @SuppressWarnings({"rawtypes", "unchecked"})
   public static void applyQueuedPacket(Packet<?> packet) {
      ((Packet)packet).apply(client.getNetworkHandler());
   }

   public static void releaseTick(boolean dispatchEvents) {
      if (client.getNetworkHandler() == null) {
         releaseAll();
         return;
      }
      while (true) {
         Packet<?> packet;
         synchronized (packetQueue) {
            Object queued = packetQueue.poll();
            if (queued instanceof Runnable action) {
               action.run();
               continue;
            }
            if (!(queued instanceof Packet<?> queuedPacket)) {
               deSyncTick = 0;
               return;
            }
            packet = queuedPacket;
         }
         if (packet instanceof KeepAliveC2SPacket) {
            deSyncTick = Math.max(0, deSyncTick - 1);
            return;
         }
         replayPacket(packet, dispatchEvents);
      }
   }

   private static void replayPacket(Packet<?> packet, boolean dispatchEvents) {
      if (dispatchEvents) {
         PacketEvent event = new PacketEvent(PacketDirection.RECEIVE, packet, client.getNetworkHandler().getConnection());
         Southside.INSTANCE.getEventBus().postCancellable(event);
         if (event.isCancelled()) {
            return;
         }
      }
      MovementUtils.onPacketReceived(packet);
      try {
         applyQueuedPacket(packet);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static void setHoldLimit(int n) {
      holdLimit = n;
   }
}
