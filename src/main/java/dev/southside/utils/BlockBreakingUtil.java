package dev.southside.utils;

import net.minecraft.block.BlockState;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class BlockBreakingUtil implements MinecraftInstance {
   private static BlockPos currentBlock;
   private static Direction currentFace;
   private static boolean breaking;
   private static float progress;

   private BlockBreakingUtil() {
   }

   private static void sendAction(Action action, BlockPos position, Direction face) {
      if (client.interactionManager != null && client.world != null) {
         client.interactionManager.sendSequencedPacket(client.world,
            sequence -> new PlayerActionC2SPacket(action, position, face, sequence));
      }
   }

   public static void startBreaking(BlockHitResult hit) {
      if (hit == null || client.player == null || client.interactionManager == null || client.world == null) {
         return;
      }
      BlockPos targetPos = hit.getBlockPos();
      Direction targetFace = hit.getSide();
      BlockState state = client.world.getBlockState(targetPos);
      if (state.isAir() || state.getHardness(client.world, targetPos) < 0.0F) {
         return;
      }
      if (currentBlock == null || !currentBlock.equals(targetPos) || currentFace != targetFace) {
         abortBreak();
         currentBlock = targetPos.toImmutable();
         currentFace = targetFace;
         progress = 0.0F;
      }
      if (!breaking) {
         client.player.swingHand(Hand.MAIN_HAND);
         sendAction(Action.START_DESTROY_BLOCK, currentBlock, currentFace);
         breaking = true;
      }
   }

   public static void breakInstantly(BlockHitResult hit) {
      if (hit == null || client.player == null || client.interactionManager == null || client.world == null) {
         return;
      }
      BlockPos targetPos = hit.getBlockPos();
      Direction targetFace = hit.getSide();
      BlockState state = client.world.getBlockState(targetPos);
      if (state.isAir() || state.getHardness(client.world, targetPos) < 0.0F) {
         reset();
         return;
      }
      if (currentBlock == null || !currentBlock.equals(targetPos) || currentFace != targetFace) {
         currentBlock = targetPos.toImmutable();
         currentFace = targetFace;
      }
      client.player.swingHand(Hand.MAIN_HAND);
      sendAction(Action.STOP_DESTROY_BLOCK, currentBlock, currentFace);
      client.interactionManager.breakBlock(currentBlock);
      client.world.setBlockBreakingInfo(client.player.getId(), currentBlock, -1);
      reset();
   }

   public static void breakBlock(BlockHitResult hit, boolean forceInstant) {
      if (hit == null || client.player == null || client.interactionManager == null || client.world == null) {
         return;
      }
      BlockPos targetPos = hit.getBlockPos();
      Direction targetFace = hit.getSide();
      BlockState state = client.world.getBlockState(targetPos);
      if (state.isAir() || state.getHardness(client.world, targetPos) < 0.0F) {
         return;
      }
      if (currentBlock == null || !currentBlock.equals(targetPos) || currentFace != targetFace) {
         abortBreak();
         currentBlock = targetPos.toImmutable();
         currentFace = targetFace;
         breaking = false;
         progress = 0.0F;
      }

      if (!forceInstant && !client.player.getAbilities().creativeMode) {
         if (!breaking) {
            sendAction(Action.START_DESTROY_BLOCK, currentBlock, currentFace);
            breaking = true;
         }
         float delta = state.calcBlockBreakingDelta(client.player, client.player.clientWorld, currentBlock);
         if (delta <= 0.0F) {
            return;
         }
         client.player.swingHand(Hand.MAIN_HAND);
         progress += delta;
         client.world.setBlockBreakingInfo(client.player.getId(), currentBlock, Math.max(0, (int) (progress * 10.0F) - 1));
         if (progress >= 1.0F) {
            sendAction(Action.STOP_DESTROY_BLOCK, currentBlock, currentFace);
            client.interactionManager.breakBlock(currentBlock);
            client.world.setBlockBreakingInfo(client.player.getId(), currentBlock, -1);
            reset();
         }
      } else {
         client.player.swingHand(Hand.MAIN_HAND);
         sendAction(Action.START_DESTROY_BLOCK, targetPos, targetFace);
         sendAction(Action.STOP_DESTROY_BLOCK, targetPos, targetFace);
         client.interactionManager.breakBlock(targetPos);
         client.world.setBlockBreakingInfo(client.player.getId(), targetPos, -1);
         reset();
      }
   }

   public static void reset() {
      currentBlock = null;
      currentFace = null;
      breaking = false;
      progress = 0.0F;
   }

   public static void abortBreak() {
      if (client.player != null && client.interactionManager != null && client.world != null
            && breaking && currentBlock != null && !client.world.getBlockState(currentBlock).isAir()) {
         sendAction(Action.ABORT_DESTROY_BLOCK, currentBlock, currentFace != null ? currentFace : Direction.UP);
         client.world.setBlockBreakingInfo(client.player.getId(), currentBlock, -1);
      }
      reset();
   }
}
