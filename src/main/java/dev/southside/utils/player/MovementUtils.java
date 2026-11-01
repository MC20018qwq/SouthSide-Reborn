package dev.southside.utils.player;

import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.EntityMoveEvent;
import dev.southside.event.events.PlayerTickEvent;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

public final class MovementUtils {
   public static final MovementUtils INSTANCE = new MovementUtils();
   public static int velocityHoldTicks = 0;
   public static boolean cancelMove = false;
   public static Vec3d cameraOffset;
   public static float savedFallDistance = 0.0F;
   public static int holdTicks = 0;
   public static MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static boolean externalOverride;

   public static void cancelMove() {
      if (minecraftClient.player == null || minecraftClient.world == null || cancelMove) {
         return;
      }
      cameraOffset = minecraftClient.player.getVelocity();
      savedFallDistance = minecraftClient.player.fallDistance;
      cancelMove = true;
   }

   public static void resetMove() {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null && cameraOffset != null) {
            cancelMove = false;
            velocityHoldTicks = 0;
            minecraftClient.player.setVelocity(cameraOffset);
            cameraOffset = null;
            minecraftClient.player.fallDistance = savedFallDistance;
         }
      }
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (holdTicks > 0) {
               holdTicks--;
               boolean flag2 = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

               if (!flag2 && minecraftClient.player.getVelocity() != null && !externalOverride && minecraftClient.player != null && !cancelMove) {
                  cancelMove = true;
                  cameraOffset = minecraftClient.player.getVelocity();
                  savedFallDistance = minecraftClient.player.fallDistance;
               }
            }

            if (cancelMove) {
               minecraftClient.player.setVelocity(cameraOffset);
               minecraftClient.player.fallDistance = savedFallDistance;
            }
         }
      }
   }

   @EventHandler
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (clientTickPostEvent.getState() == Stage.PRE) {
               externalOverride = false;
               resetMove();
            } else {
               if (cancelMove) {
                  minecraftClient.player.setVelocity(cameraOffset);
                  minecraftClient.player.fallDistance = savedFallDistance;
               }
            }
         }
      }
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent entityMoveEvent) {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (cancelMove) {
               entityMoveEvent.setCancelled(true);
            }
         }
      }
   }

   public static void onPacketReceived(Packet packet) {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && cancelMove && minecraftClient.player.getId() == entityVelocityUpdateS2CPacket.getEntityId()) {
               cameraOffset = new Vec3d(entityVelocityUpdateS2CPacket.getVelocityX() / 8000.0, entityVelocityUpdateS2CPacket.getVelocityY() / 8000.0, entityVelocityUpdateS2CPacket.getVelocityZ() / 8000.0);
            }

            if (packet instanceof ExplosionS2CPacket explosionS2CPacket && cancelMove) {
               Optional<Vec3d> vec3d = explosionS2CPacket.playerKnockback();
               vec3d.ifPresent(MovementUtils::addCameraOffset);
            }
         }
      }
   }

   public static void setVelocityHoldTicks(int n) {
      boolean flag = (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null);

      if (!flag) {
         holdTicks = n;
      }
   }

   public static void addCameraOffset(Vec3d vec3d) {
      cameraOffset.add(vec3d.x, vec3d.y, vec3d.z);
   }
}
