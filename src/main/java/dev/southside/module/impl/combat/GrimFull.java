package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.misc.AutoGApple;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.player.MovementUtils;
import dev.southside.manager.ServerPacketManager;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class GrimFull extends Module {
   private boolean knockbackPending;
   private boolean supportFound;
   private boolean discardQueuedVelocity;

   public GrimFull() {
      super(Category.Combat, "GrimFull");
   }

   private boolean isSignificantKnockback(EntityVelocityUpdateS2CPacket packet) {
      return !AutoGApple.appleUsed && new Vec3d(packet.getVelocityX(), 0.0, packet.getVelocityZ()).length() >= 0.15;
   }

   private boolean isUnderPlayer(BlockPos pos) {
      return pos != null && new Box(pos.up()).intersects(minecraftClient.player.getBoundingBox());
   }

   private BlockHitResult raycastBelowPlayer() {
      return ClientRayTraceUtil.getFacedBlock(minecraftClient.player.getYaw(), 90.0F, ClientRayTraceUtil::isIgnoredBlock);
   }

   @EventHandler
   public void onKeyboardInputTick(MovementInputEvent event) {
      if (this.knockbackPending && MovementUtils.cancelMove) {
         event.setSneak(true);
      }
   }

   @EventHandler
   public void onPreInputTick(RotationAppliedEvent event) {
      if (!this.knockbackPending || !this.supportFound || minecraftClient.player == null
         || minecraftClient.world == null || minecraftClient.interactionManager == null) {
         return;
      }
      this.sendChatInfo("send");
      this.supportFound = false;
      BlockHitResult hit = this.raycastBelowPlayer();
      if (hit != null) {
         minecraftClient.interactionManager.interactBlock(minecraftClient.player, Hand.MAIN_HAND, hit);
      }
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (this.discardQueuedVelocity) {
         this.flushWithoutVelocityUpdates();
      }
      if (!this.knockbackPending || minecraftClient.player == null || minecraftClient.world == null) {
         return;
      }
      BlockHitResult hit = this.raycastBelowPlayer();
      if (hit != null && this.isUnderPlayer(hit.getBlockPos()) && minecraftClient.player.isOnGround()) {
         if (!this.supportFound) {
            this.sendChatInfo("found");
            this.supportFound = true;
            Rotation rotation = new Rotation(minecraftClient.player.getYaw(), 90.0F);
            RotationUtils.rotationList.add(new Pair<>(rotation, Integer.MAX_VALUE));
         }
         this.holdPlayerVelocity();
      }
   }

   private void holdPlayerVelocity() {
      if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null) {
         return;
      }
      if (MovementUtils.mc.player.getVelocity() != null
         && !MovementUtils.externalOverride
         && MovementUtils.mc.player != null
         && !MovementUtils.cancelMove) {
         MovementUtils.cancelMove = true;
         MovementUtils.savedVelocity = MovementUtils.mc.player.getVelocity();
         MovementUtils.savedFallDistance = MovementUtils.mc.player.fallDistance;
      }
   }

   private void flushWithoutVelocityUpdates() {
      if (ServerPacketManager.client.getNetworkHandler() == null) {
         ServerPacketManager.releaseAll();
         return;
      }
      while (true) {
         LinkedBlockingQueue<Object> queue = ServerPacketManager.packetQueue;
         Packet<?> packet;
         synchronized (queue) {
            Object queued = ServerPacketManager.packetQueue.poll();
            if (queued instanceof Packet<?> queuedPacket) {
               packet = queuedPacket;
            } else if (queued instanceof Runnable action) {
               action.run();
               continue;
            } else {
               ServerPacketManager.deSyncing = false;
               ServerPacketManager.deSyncTick = 0;
               break;
            }
         }
         if (packet instanceof KeepAliveC2SPacket) {
            ServerPacketManager.deSyncTick = Math.max(0, ServerPacketManager.deSyncTick - 1);
         } else if (!(packet instanceof EntityVelocityUpdateS2CPacket)) {
            MovementUtils.onPacketReceived(packet);
            try {
               ServerPacketManager.applyQueuedPacket(packet);
            } catch (Exception exception) {
               Southside.LOGGER.error("Unexpected error in GrimFull", exception);
            }
         }
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (minecraftClient.player == null || minecraftClient.world == null) {
         return;
      }
      Packet<?> packet = event.getPacket();
      if (!event.isCancelled() && packet instanceof EntityVelocityUpdateS2CPacket velocity
         && velocity.getEntityId() == minecraftClient.player.getId() && this.isSignificantKnockback(velocity)) {
         BlockHitResult hit = this.raycastBelowPlayer();
         if (hit != null && this.isUnderPlayer(hit.getBlockPos())) {
            this.knockbackPending = true;
            this.sendChatInfo("kb");
         }
      }
      if (packet instanceof BlockUpdateS2CPacket update && update.getPos() != null
         && minecraftClient.player.isOnGround() && this.isUnderPlayer(update.getPos())) {
         this.sendChatInfo("received");
         this.discardQueuedVelocity = true;
         this.knockbackPending = false;
      }
   }
}
