package dev.southside.utils.player;

import dev.southside.event.Stage;
import dev.southside.event.events.EntityMoveEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.orbit.EventHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;

public final class MovementUtils {
   public static final MovementUtils INSTANCE = new MovementUtils();
   public static int velocityHoldTicks = 0;
   public static boolean cancelMove = false;
   public static Vec3d savedVelocity;
   public static float savedFallDistance = 0.0F;
   public static int holdTicks = 0;
   public static MinecraftClient mc = MinecraftClient.getInstance();
   public static boolean externalOverride;

   private static boolean isWorldUnavailable() {
      return MinecraftClient.getInstance() == null
         || MinecraftClient.getInstance().player == null
         || MinecraftClient.getInstance().world == null;
   }

   public static void cancelMove() {
      if (mc.player == null || mc.world == null || cancelMove) {
         return;
      }
      savedVelocity = mc.player.getVelocity();
      savedFallDistance = mc.player.fallDistance;
      cancelMove = true;
   }

   public static void resetMove() {
      if (isWorldUnavailable() || mc.player.getVelocity() == null || savedVelocity == null) {
         return;
      }
      cancelMove = false;
      velocityHoldTicks = 0;
      mc.player.setVelocity(savedVelocity);
      savedVelocity = null;
      mc.player.fallDistance = savedFallDistance;
   }

   @EventHandler
   public void onPlayerTick(PlayerTickEvent event) {
      if (isWorldUnavailable() || mc.player.getVelocity() == null) {
         return;
      }
      if (holdTicks > 0) {
         holdTicks--;
         if (!isWorldUnavailable() && mc.player.getVelocity() != null
            && !externalOverride && mc.player != null && !cancelMove) {
            cancelMove = true;
            savedVelocity = mc.player.getVelocity();
            savedFallDistance = mc.player.fallDistance;
         }
      }
      if (cancelMove) {
         restoreSavedMovement();
      }
   }

   @EventHandler
   public void onClientTick(TickEvent event) {
      if (isWorldUnavailable() || mc.player.getVelocity() == null) {
         return;
      }
      if (event.getState() == Stage.PRE) {
         externalOverride = false;
         resetMove();
      } else if (cancelMove) {
         restoreSavedMovement();
      }
   }

   @EventHandler
   public void onEntityMove(EntityMoveEvent event) {
      if (!isWorldUnavailable() && mc.player.getVelocity() != null && cancelMove) {
         event.setCancelled(true);
      }
   }

   private static void restoreSavedMovement() {
      mc.player.setVelocity(savedVelocity);
      mc.player.fallDistance = savedFallDistance;
   }

   public static void onPacketReceived(Packet<?> packet) {
      if (isWorldUnavailable() || mc.player.getVelocity() == null) {
         return;
      }
      if (packet instanceof EntityVelocityUpdateS2CPacket velocity && cancelMove && mc.player.getId() == velocity.getEntityId()) {
         savedVelocity = new Vec3d(
            velocity.getVelocityX() / 8000.0,
            velocity.getVelocityY() / 8000.0,
            velocity.getVelocityZ() / 8000.0
         );
      }
      if (packet instanceof ExplosionS2CPacket explosion && cancelMove) {
         explosion.playerKnockback().ifPresent(MovementUtils::onExplosionKnockback);
      }
   }

   public static void setVelocityHoldTicks(int ticks) {
      if (!isWorldUnavailable()) {
         holdTicks = ticks;
      }
   }

   public static void onExplosionKnockback(Vec3d knockback) {
      // The recovered baseline discards the new vector returned by add.
      savedVelocity.add(knockback.x, knockback.y, knockback.z);
   }
}
