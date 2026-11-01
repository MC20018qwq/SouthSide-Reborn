package dev.southside.utils.network;

import net.minecraft.network.OffThreadException;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.thread.ThreadExecutor;
import org.slf4j.Logger;

public class PacketThreadUtils {
   public static void applyTeamPacket(Logger logger, TeamS2CPacket packet, ClientPlayPacketListener listener) {
      try {
         packet.apply(listener);
      } catch (IllegalStateException exception) {
         logger.warn("Failed to handle team packet: {}", exception.getMessage());
      } catch (NullPointerException exception) {
         logger.warn("Safely suppressed NullPointerException while handling team packet: {}", exception.getMessage());
      } catch (Exception exception) {
         logger.error("Error handling team packet", exception);
      }
   }

   public static <T extends PacketListener> void forceMainThread(
      Logger logger, Packet<T> packet, T listener, ThreadExecutor<?> executor
   ) throws OffThreadException {
      if (!executor.isOnThread()) {
         executor.executeSync(() -> dispatch(listener, packet, logger));
         throw OffThreadException.INSTANCE;
      }
   }

   public static <T extends PacketListener> void dispatch(T listener, Packet<T> packet, Logger logger) {
      if (!listener.accepts(packet)) {
         logger.debug("Ignoring packet due to disconnection: {}", packet);
         return;
      }

      try {
         if (packet instanceof TeamS2CPacket teamPacket && listener instanceof ClientPlayPacketListener playListener) {
            applyTeamPacket(logger, teamPacket, playListener);
            return;
         }
         packet.apply(listener);
      } catch (Exception exception) {
         if (exception instanceof NullPointerException) {
            logger.warn("Safely suppressed NullPointerException while handling packet {}: {}", packet, exception.getMessage());
            return;
         }
         if (exception instanceof CrashException crashException && crashException.getCause() instanceof OutOfMemoryError) {
            return;
         }
         listener.onPacketException(packet, exception);
      }
   }
}
