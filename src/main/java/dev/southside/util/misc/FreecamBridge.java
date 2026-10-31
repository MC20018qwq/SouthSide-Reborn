package dev.southside.util.misc;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.EntityMoveEvent;
import dev.southside.event.impl.PlayerTickEvent;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

public final class FreecamBridge {
   public static final FreecamBridge INSTANCE = new FreecamBridge();
   public static int velocityHoldTicks = 0;
   public static boolean velocityHeld = false;
   public static Vec3d cameraOffset;
   public static float savedFallDistance = 0.0F;
   public static int holdTicks = 0;
   public static MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static boolean externalOverride;

   public static void releaseVelocity() {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null && cameraOffset != null) {
            velocityHeld = false;
            velocityHoldTicks = 0;
            minecraftClient.player.setVelocity(cameraOffset);
            cameraOffset = null;
            minecraftClient.player.fallDistance = savedFallDistance;
         }
      }
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (holdTicks > 0) {
               holdTicks--;
               boolean flag2;
               if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
                  flag2 = false;
               } else {
                  flag2 = true;
               }

               if (!flag2 && minecraftClient.player.getVelocity() != null && !externalOverride && minecraftClient.player != null && !velocityHeld) {
                  velocityHeld = true;
                  cameraOffset = minecraftClient.player.getVelocity();
                  savedFallDistance = minecraftClient.player.fallDistance;
               }
            }

            if (velocityHeld) {
               minecraftClient.player.setVelocity(cameraOffset);
               minecraftClient.player.fallDistance = savedFallDistance;
            }
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
               externalOverride = false;
               releaseVelocity();
            } else {
               if (velocityHeld) {
                  minecraftClient.player.setVelocity(cameraOffset);
                  minecraftClient.player.fallDistance = savedFallDistance;
               }
            }
         }
      }
   }

   @EventTarget
   public void onEntityMove(EntityMoveEvent entityMoveEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (velocityHeld) {
               entityMoveEvent.setCancelled(true);
            }
         }
      }
   }

   public static void onPacketReceived(Packet packet) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (minecraftClient.player.getVelocity() != null) {
            if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket && velocityHeld && minecraftClient.player.getId() == entityVelocityUpdateS2CPacket.getEntityId()) {
               cameraOffset = new Vec3d(entityVelocityUpdateS2CPacket.getVelocityX() / 8000.0, entityVelocityUpdateS2CPacket.getVelocityY() / 8000.0, entityVelocityUpdateS2CPacket.getVelocityZ() / 8000.0);
            }

            if (packet instanceof ExplosionS2CPacket explosionS2CPacket && velocityHeld) {
               Optional<Vec3d> vec3d = explosionS2CPacket.playerKnockback();
               vec3d.ifPresent(FreecamBridge::addCameraOffset);
            }
         }
      }
   }

   public static void setVelocityHoldTicks(int n) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         holdTicks = n;
      }
   }

   public static void addCameraOffset(Vec3d vec3d) {
      cameraOffset.add(vec3d.x, vec3d.y, vec3d.z);
   }
}
