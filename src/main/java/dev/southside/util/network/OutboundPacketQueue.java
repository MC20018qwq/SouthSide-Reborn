package dev.southside.util.network;

import dev.southside.Southside;
import dev.southside.event.impl.QueuedPacketEvent;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;

public final class OutboundPacketQueue {
   public static MinecraftClient client = MinecraftClient.getInstance();
   public static boolean holding = false;
   public static LinkedBlockingQueue packetQueue = new LinkedBlockingQueue();
   public static int flushRequested;
   public static int holdLimit = 0;
   public static String uninstantiableMessage = "This is a utility class and cannot be instantiated";

   public static void startHolding() {
      if (!holding) {
         holding = true;
      }
   }

   @SneakyThrows
   public static boolean queuePacket(Packet packet) {
      if (client.currentScreen instanceof ConnectScreen) {
         releaseAll();
         return false;
      } else {
         LinkedBlockingQueue linkedBlockingQueue = packetQueue;
         synchronized (linkedBlockingQueue) {
            if (holding) {
               Southside.INSTANCE.getEventBus().postCancellable(new QueuedPacketEvent(packet));
               if (PacketDispatcher.shouldQueuePacket(packet)) {
                  packetQueue.add(packet);
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static void flushAndHold() {
      if (holding) {
         packetQueue.add(new KeepAliveC2SPacket(-1337L));
      }
   }

   @Generated
   private OutboundPacketQueue() {
      throw new UnsupportedOperationException(uninstantiableMessage);
   }

   public static void releaseAll() {
      holding = false;
      flushRequested = 0;
      packetQueue.clear();
   }

   public static void requestFlush() {
      if (holding) {
         flushRequested = 1;
      }
   }

   public static void setHoldLimit(int n) {
      holdLimit = n;
   }
}
