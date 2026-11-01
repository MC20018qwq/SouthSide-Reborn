package dev.southside.utils;

import net.minecraft.block.BlockState;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class BlockBreakingUtil implements MinecraftInstance {
   public static BlockPos blockPos;
   public static Direction direction;
   public static boolean breaking;
   public static float progress;

   public static void sendAction(Action action, BlockPos blockPos, Direction direction) {
      if (client.interactionManager != null && client.world != null) {
         client.interactionManager.sendSequencedPacket(client.world, var3 -> createActionPacket(action, blockPos, direction, var3));
      }
   }

   public static void swingHand(ClientPlayerEntity clientPlayerEntity) {
      clientPlayerEntity.swingHand(Hand.MAIN_HAND);
   }

   public static Packet createActionPacket(Action action, BlockPos blockPos, Direction direction, int n) {
      return new PlayerActionC2SPacket(action, blockPos, direction, n);
   }

   private BlockBreakingUtil() {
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
      if (blockPos == null || !blockPos.equals(targetPos) || direction != targetFace) {
         abortBreak();
         blockPos = targetPos.toImmutable();
         direction = targetFace;
         progress = 0.0F;
      }
      if (!breaking) {
         swingHand(client.player);
         sendAction(Action.START_DESTROY_BLOCK, blockPos, direction);
         breaking = true;
      }
   }

   public static void breakInstantly(BlockHitResult blockHitResult) {
      if (blockHitResult != null && client.player != null && client.interactionManager != null && client.world != null) {
         BlockPos blockPos2 = blockHitResult.getBlockPos();
         Direction side = blockHitResult.getSide();
         BlockState blockState = client.world.getBlockState(blockPos2);
         if (!blockState.isAir() && !(blockState.getHardness(client.world, blockPos2) < 0.0F)) {
            if (blockPos == null || !blockPos.equals(blockPos2) || direction != side) {
               blockPos = blockPos2.toImmutable();
               direction = side;
            }

            swingHand(client.player);
            sendAction(Action.STOP_DESTROY_BLOCK, blockPos, direction);
            client.interactionManager.breakBlock(blockPos);
            client.world.setBlockBreakingInfo(client.player.getId(), blockPos, -1);
            reset();
         } else {
            reset();
         }
      }
   }

   public static void breakBlock2(BlockHitResult blockHitResult, boolean flag) {
      if (blockHitResult != null && client.player != null && client.interactionManager != null && client.world != null) {
         BlockPos blockPos2 = blockHitResult.getBlockPos();
         Direction side = blockHitResult.getSide();
         BlockState blockState = client.world.getBlockState(blockPos2);
         if (!blockState.isAir() && !(blockState.getHardness(client.world, blockPos2) < 0.0F)) {
            if (blockPos == null || !blockPos.equals(blockPos2) || direction != side) {
               abortBreak();
               blockPos = blockPos2.toImmutable();
               direction = side;
               breaking = false;
               progress = 0.0F;
            }

            if (!flag && !client.player.getAbilities().creativeMode) {
               if (!breaking) {
                  sendAction(Action.START_DESTROY_BLOCK, blockPos, direction);
                  breaking = true;
               }

               float f = blockState.calcBlockBreakingDelta(client.player, client.player.clientWorld, blockPos);
               if (!(f <= 0.0F)) {
                  swingHand(client.player);
                  progress += f;
                  client.world.setBlockBreakingInfo(client.player.getId(), blockPos, Math.max(0, (int)(progress * 10.0F) - 1));
                  if (progress >= 1.0F) {
                     sendAction(Action.STOP_DESTROY_BLOCK, blockPos, direction);
                     client.interactionManager.breakBlock(blockPos);
                     client.world.setBlockBreakingInfo(client.player.getId(), blockPos, -1);
                     reset();
                  }
               }
            } else {
               swingHand(client.player);
               sendAction(Action.START_DESTROY_BLOCK, blockPos2, side);
               sendAction(Action.STOP_DESTROY_BLOCK, blockPos2, side);
               client.interactionManager.breakBlock(blockPos2);
               client.world.setBlockBreakingInfo(client.player.getId(), blockPos2, -1);
               reset();
            }
         }
      }
   }

   public static void reset() {
      blockPos = null;
      direction = null;
      breaking = false;
      progress = 0.0F;
   }

   public static void abortBreak() {
      if (client.player != null && client.interactionManager != null && client.world != null) {
         if (breaking && blockPos != null && !client.world.getBlockState(blockPos).isAir()) {
            Action action;
            BlockPos blockPos2;
            Direction direction2;
            if (direction != null) {
               BlockPos blockPos3 = blockPos;
               Action action2 = Action.ABORT_DESTROY_BLOCK;
               direction2 = direction;
               blockPos2 = blockPos3;
               action = action2;
            } else {
               direction2 = Direction.UP;
               blockPos2 = blockPos;
               action = Action.ABORT_DESTROY_BLOCK;
            }

            sendAction(action, blockPos2, direction2);
            client.world.setBlockBreakingInfo(client.player.getId(), blockPos, -1);
         }

         reset();
      } else {
         reset();
      }
   }

   public static void breakBlock(BlockHitResult blockHitResult, boolean flag) {
      breakBlock2(blockHitResult, flag);
   }
}
