package dev.southside.utils.network;

import lombok.SneakyThrows;
import net.minecraft.network.OffThreadException;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.thread.ThreadExecutor;
import org.slf4j.Logger;

public class PacketThreadUtils {
   public static void applyTeamPacket(Logger logger, TeamS2CPacket teamS2CPacket, ClientPlayPacketListener clientPlayPacketListener) {
      try {
         teamS2CPacket.apply(clientPlayPacketListener);
      } catch (IllegalStateException illegalStateException) {
         logger.warn("Failed to handle team packet: {}", illegalStateException.getMessage());
      } catch (NullPointerException nullPointerException) {
         logger.warn("Safely suppressed NullPointerException while handling team packet: {}", nullPointerException.getMessage());
      } catch (Exception exception) {
         logger.error("Error handling team packet", (Throwable)exception);
      }
   }

   @SneakyThrows
   public static void forceMainThread(Logger logger, Packet packet, PacketListener packetListener, ThreadExecutor threadExecutor) throws OffThreadException {
      if (!threadExecutor.isOnThread()) {
         threadExecutor.executeSync(() -> dispatch(packetListener, packet, logger));
         throw OffThreadException.INSTANCE;
      }
   }

   public static void dispatch(PacketListener packetListener, Packet packet2, Logger logger) {
      if (packetListener.accepts(packet2)) {
         try {
            boolean flag = packet2 instanceof TeamS2CPacket;
            if (flag) {
               TeamS2CPacket teamS2CPacket = (TeamS2CPacket)packet2;
               if (packetListener instanceof ClientPlayPacketListener clientPlayPacketListener) {
                  applyTeamPacket(logger, teamS2CPacket, clientPlayPacketListener);
                  return;
               }
            }

            packet2.apply(packetListener);
         } catch (Exception exception) {
            if (exception instanceof NullPointerException) {
               logger.warn("Safely suppressed NullPointerException while handling packet {}: {}", packet2, exception.getMessage());
               return;
            }

            if (exception instanceof CrashException crashException && crashException.getCause() instanceof OutOfMemoryError) {
               return;
            }

            packetListener.onPacketException(packet2, exception);
         }
      } else {
         logger.debug("Ignoring packet due to disconnection: {}", packet2);
      }
   }
}
