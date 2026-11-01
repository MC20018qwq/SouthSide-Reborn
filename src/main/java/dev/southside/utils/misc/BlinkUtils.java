package dev.southside.utils.misc;

import dev.southside.utils.network.PacketUtils;

import dev.southside.event.events.PacketSendPostEvent;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.math.MathUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;

public class BlinkUtils {
   public static final BlinkUtils instance = new BlinkUtils();
   public static boolean blinking = false;
   public static final List<Class<?>> cancelClasses = new ArrayList<>();
   public static final Map<Class<?>, Predicate<Packet<?>>> queuePredicates = new HashMap<>();
   public static final Map<Class<?>, Predicate<Packet<?>>> sendNowPredicates = new HashMap<>();
   public static final Map<Class<?>, Predicate<Packet<?>>> dropPredicates = new HashMap<>();
   public static final Map<Class<?>, Consumer<Packet<?>>> queueCallbacks = new HashMap<>();
   public static final Map<Class<?>, Consumer<Packet<?>>> sendCallbacks = new HashMap<>();
   public static final List<Class<?>> allowList = new ArrayList<>();
   public static LinkedBlockingQueue<Packet<?>> queuedPackets = new LinkedBlockingQueue<>();
   public static boolean replaying = false;

   public static boolean shouldSendNow(Packet packet) {
      if (blinking && !replaying) {
         queueCallbacks.forEach((var1, var2) -> acceptIfInstance(packet, var1, var2));

         for (Class entryIterator : cancelClasses) {
            if (entryIterator.isAssignableFrom(packet.getClass())) {
               return true;
            }
         }

         for (Entry entry : sendNowPredicates.entrySet()) {
            if (((Class)entry.getKey()).isAssignableFrom(packet.getClass()) && ((Predicate)entry.getValue()).test(packet)) {
               return true;
            }
         }

         if (!allowList.isEmpty() && !allowList.contains(packet.getClass())) {
            return true;
         } else {
            boolean flag = true;

            for (Entry entry2 : queuePredicates.entrySet()) {
               if (((Class)entry2.getKey()).isAssignableFrom(packet.getClass()) && ((Predicate)entry2.getValue()).test(packet)) {
                  flag = false;
               }
            }

            if (flag) {
               queuedPackets.add(packet);
            }

            return false;
         }
      } else {
         return true;
      }
   }

   public static void flushAllBuffered(boolean flag) {
      replayQueuedPackets(queuedPackets.size(), true, flag);
   }

   @EventHandler
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      if (MinecraftInstance.client.getNetworkHandler() == null) {
         reset();
      }

      if (blinking) {
         queuedPackets.add(new KeepAliveC2SPacket(MathUtils.secureRandom.nextLong()));
      }
   }

   public static void acceptIfInstance(Packet packet, Class clazz, Consumer consumer) {
      if (clazz.isAssignableFrom(packet.getClass())) {
         consumer.accept(packet);
      }
   }

   public static void sendQueuedPackets(int n, boolean flag) {
      replayQueuedPackets(n, flag, false);
   }

   public static void cancelAlways(Class clazz) {
      cancelClasses.add(clazz);
      sendNowPredicates.put(clazz, BlinkUtils::alwaysTrue);
   }

   public static void reset() {
      blinking = false;
      replaying = false;
      flush();
      cancelClasses.clear();
      sendNowPredicates.clear();
      queueCallbacks.clear();
      sendCallbacks.clear();
      dropPredicates.clear();
      allowList.clear();
      queuedPackets.clear();
   }

   public static void notifyIfInstance(Packet packet, Class clazz, Consumer consumer) {
      if (clazz.isAssignableFrom(packet.getClass())) {
         consumer.accept(packet);
      }
   }

   public static void putSendNowPredicate(Class clazz, Predicate predicate) {
      boolean flag = false;

      for (Class clazz2 : sendNowPredicates.keySet()) {
         if (clazz2 == clazz) {
            flag = true;
            break;
         }
      }

      if (flag) {
         sendNowPredicates.replace(clazz, predicate);
      } else {
         sendNowPredicates.put(clazz, predicate);
      }
   }

   public static void putSendCallback(Class clazz, Consumer consumer) {
      boolean flag = false;

      for (Class clazz2 : sendCallbacks.keySet()) {
         if (clazz2 == clazz) {
            flag = true;
            break;
         }
      }

      if (flag) {
         sendCallbacks.replace(clazz, consumer);
      } else {
         sendCallbacks.put(clazz, consumer);
      }
   }

   public static boolean alwaysTrue(Packet packet) {
      return true;
   }

   public static void clearCancelFilters() {
      cancelClasses.clear();
   }

   public static void allowOnlyClasses(Class... clazzs) {
      allowList.addAll(Arrays.<Class<?>>asList(clazzs));
   }

   public static boolean startLag(Class... clazzs) {
      if (blinking) {
         return false;
      } else {
         Arrays.asList(clazzs).forEach(BlinkUtils::cancelAlways);
         blinking = true;
         return true;
      }
   }

   public static void putQueuePredicate(Class clazz, Predicate predicate) {
      boolean flag = false;

      for (Class clazz2 : queuePredicates.keySet()) {
         if (clazz2 == clazz) {
            flag = true;
            break;
         }
      }

      if (flag) {
         queuePredicates.replace(clazz, predicate);
      } else {
         queuePredicates.put(clazz, predicate);
      }
   }

   public static void putQueueCallback(Class clazz, Consumer consumer) {
      boolean flag = false;

      for (Class clazz2 : queueCallbacks.keySet()) {
         if (clazz2 == clazz) {
            flag = true;
            break;
         }
      }

      if (flag) {
         queueCallbacks.replace(clazz, consumer);
      } else {
         queueCallbacks.put(clazz, consumer);
      }
   }

   public static void flush() {
      sendQueuedPackets(queuedPackets.size(), true);
   }

   public static void putDropPredicate(Class clazz, Predicate predicate) {
      boolean flag = false;

      for (Class clazz2 : dropPredicates.keySet()) {
         if (clazz2 == clazz) {
            flag = true;
            break;
         }
      }

      if (flag) {
         dropPredicates.replace(clazz, predicate);
      } else {
         dropPredicates.put(clazz, predicate);
      }
   }

   public static void replayQueuedPackets(int n, boolean flag, boolean flag2) {
      int n2 = 0;

      try {
         label64:
         while (!queuedPackets.isEmpty()) {
            Packet packet = queuedPackets.take();
            if (packet instanceof KeepAliveC2SPacket) {
               if (flag2) {
                  break;
               }
            } else {
               for (Entry entry : dropPredicates.entrySet()) {
                  boolean flag3 = ((Class)entry.getKey()).isAssignableFrom(packet.getClass());
                  if (flag3) {
                     boolean flag4 = ((Predicate)entry.getValue()).test(packet);
                     if (flag4) {
                        continue label64;
                     }
                  }
               }

               sendCallbacks.forEach((var1, var2x) -> notifyIfInstance(packet, var1, var2x));
               n2++;
               if (flag) {
                  replaying = true;
                  if (PacketUtils.client.getNetworkHandler() != null) {
                     PacketUtils.client.getNetworkHandler().getConnection().send(packet, null);
                     Object obj = Southside.INSTANCE.getEventBus().post(new PacketSendPostEvent(packet));
                  }

                  replaying = false;
               } else {
                  replaying = true;
                  MinecraftInstance.client.getNetworkHandler().sendPacket(packet);
                  boolean flag5 = false;
                  replaying = flag5;
               }

               if (n2 >= n) {
                  break;
               }
            }
         }
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public static void sendPacketNow(Packet packet, boolean flag) {
      if (flag) {
         PacketEvent packetEvent = new PacketEvent(dev.southside.event.PacketDirection.SEND, packet, MinecraftInstance.client.getNetworkHandler().getConnection());
         Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
         if (packetEvent.isCancelled()) {
            return;
         }
      }

      replaying = true;
      if (PacketUtils.client.getNetworkHandler() != null) {
         PacketUtils.client.getNetworkHandler().getConnection().send(packet, null);
         Southside.INSTANCE.getEventBus().post(new PacketSendPostEvent(packet));
      }

      replaying = false;
   }

   public static void restoreCancelFilter(Class clazz) {
      cancelClasses.remove(clazz);
   }
}
