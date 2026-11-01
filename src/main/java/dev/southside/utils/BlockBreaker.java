package dev.southside.utils;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

public final class BlockBreaker implements MinecraftInstance {
   private BlockPos targetPos;
   private Direction targetFace = Direction.UP;
   private float progress;
   private boolean breaking;
   private long cooldownMillis;
   private long nextBreakTime;
   private BlockBreakListener listener;
   private long minimumCooldownMillis;
   private boolean swung;

   private static boolean hasWorld() {
      return MinecraftClient.getInstance() != null
         && MinecraftClient.getInstance().player != null
         && MinecraftClient.getInstance().world != null;
   }

   private void sendActionPacket(Action action, BlockPos position, Direction face) {
      if (client.player != null && client.interactionManager != null && client.world != null) {
         client.interactionManager.sendSequencedPacket(client.world,
            sequence -> new PlayerActionC2SPacket(action, position, face, sequence));
      }
   }

   private void scheduleCooldown() {
      nextBreakTime = System.currentTimeMillis() + Math.max(cooldownMillis, minimumCooldownMillis);
   }

   public boolean startBreaking(BlockPos position, Direction face, long cooldownMillis, @Nullable BlockBreakListener listener) {
      if (!hasWorld() || client.interactionManager == null || position == null || face == null) {
         return false;
      }
      if (System.currentTimeMillis() < nextBreakTime) {
         return false;
      }
      ClientPlayerEntity player = client.player;
      if (player == null) {
         return false;
      }
      BlockState state = client.world.getBlockState(position);
      if (state.isAir()) {
         return false;
      }
      if (breaking && position.equals(targetPos) && face == targetFace) {
         return true;
      }
      if (breaking) {
         abortBreaking();
      }

      targetPos = position.toImmutable();
      targetFace = face;
      progress = 0.0F;
      breaking = true;
      this.cooldownMillis = Math.max(0L, cooldownMillis);
      this.listener = listener;
      minimumCooldownMillis = getMinimumCooldownMillis(player);
      swung = false;
      sendActionPacket(Action.START_DESTROY_BLOCK, targetPos, targetFace);
      float delta = state.calcBlockBreakingDelta(player, player.clientWorld, targetPos);
      if (player.getAbilities().creativeMode || delta >= 1.0F) {
         player.swingHand(Hand.MAIN_HAND);
         swung = true;
         progress = 1.0F;
         finishBreaking(state);
      }
      return true;
   }

   public void abortBreaking() {
      if (breaking && targetPos != null && targetFace != null && client.player != null) {
         if (!swung && client.player != null) {
            client.player.swingHand(Hand.MAIN_HAND);
         }
         sendActionPacket(Action.ABORT_DESTROY_BLOCK, targetPos, targetFace);
         client.world.setBlockBreakingInfo(client.player.getId(), targetPos, -1);
         scheduleCooldown();
      }
      reset();
   }

   public BlockPos getTargetPos() {
      return targetPos;
   }

   public boolean isBreakingAt(BlockPos position) {
      return breaking && targetPos != null && targetPos.equals(position);
   }

   public boolean isBreaking() {
      return breaking;
   }

   private static long getMinimumCooldownMillis(ClientPlayerEntity player) {
      return player.getAbilities().creativeMode ? 50L : 250L;
   }

   public void tickBreaking() {
      if (!breaking || !hasWorld() || targetPos == null || targetFace == null) {
         return;
      }
      BlockState state = client.world.getBlockState(targetPos);
      ClientPlayerEntity player = client.player;
      if (player == null || client.interactionManager == null) {
         abortBreaking();
         return;
      }
      if (state.isAir()) {
         abortBreaking();
         return;
      }
      float delta = state.calcBlockBreakingDelta(player, player.clientWorld, targetPos);
      if (delta <= 0.0F) {
         return;
      }
      player.swingHand(Hand.MAIN_HAND);
      swung = true;
      progress += delta;
      client.world.setBlockBreakingInfo(player.getId(), targetPos, (int) (progress * 10.0F) - 1);
      if (progress >= 1.0F) {
         finishBreaking(state);
      }
   }

   private void finishBreaking(BlockState state) {
      if (client.player != null && client.interactionManager != null && targetPos != null && targetFace != null) {
         if (!swung && client.player != null) {
            client.player.swingHand(Hand.MAIN_HAND);
            swung = true;
         }
         sendActionPacket(Action.STOP_DESTROY_BLOCK, targetPos, targetFace);
         client.interactionManager.breakBlock(targetPos);
         client.world.setBlockBreakingInfo(client.player.getId(), targetPos, -1);
         scheduleCooldown();
         if (listener != null) {
            listener.onBlockBroken(targetPos, state);
         }
      }
      reset();
   }

   public void reset() {
      breaking = false;
      progress = 0.0F;
      targetPos = null;
      targetFace = Direction.UP;
      listener = null;
      minimumCooldownMillis = 0L;
      swung = false;
   }

   public interface BlockBreakListener {
      void onBlockBroken(BlockPos position, BlockState state);
   }
}
