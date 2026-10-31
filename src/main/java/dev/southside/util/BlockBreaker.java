package dev.southside.util;

import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Nullable;

public final class BlockBreaker implements MinecraftInstance {
   public BlockPos blockPos;
   public Direction direction = Direction.UP;
   public float progress;
   public boolean breaking;
   public long breakTime;
   public long nextBreakTime;
   public BlockBreaker.BlockBreakListener breakListener;
   public long extraDelay;
   public boolean swung;

   public void sendActionPacket(Action action, BlockPos blockPos, Direction direction) {
      if (client.player != null && client.interactionManager != null && client.world != null) {
         client.interactionManager.sendSequencedPacket(client.world, var3x -> createActionPacket(action, blockPos, direction, var3x));
      }
   }

   public void scheduleCooldown() {
      long l;
      if (this.extraDelay == 0L) {
         l = 0L;
      } else {
         l = this.extraDelay;
      }

      this.nextBreakTime = System.currentTimeMillis() + Math.max(this.breakTime, l);
   }

   public boolean startBreaking(BlockPos blockPos, Direction direction, long l, @Nullable BlockBreaker.BlockBreakListener blockBreakListener) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag && client.interactionManager != null && blockPos != null && direction != null) {
         if (System.currentTimeMillis() < this.nextBreakTime) {
            return false;
         } else {
            ClientPlayerEntity player = client.player;
            if (player == null) {
               return false;
            } else {
               BlockState blockState = client.world.getBlockState(blockPos);
               if (blockState.isAir()) {
                  return false;
               } else if (this.breaking && blockPos.equals(this.blockPos) && direction == this.direction) {
                  return true;
               } else {
                  if (this.breaking) {
                     this.abortBreaking();
                  }

                  this.blockPos = blockPos.toImmutable();
                  this.direction = direction;
                  this.progress = 0.0F;
                  this.breaking = true;
                  this.breakTime = Math.max(0L, l);
                  this.breakListener = blockBreakListener;
                  this.extraDelay = this.getBreakDelay(player);
                  this.swung = false;
                  this.sendActionPacket(Action.START_DESTROY_BLOCK, this.blockPos, this.direction);
                  float f = blockState.calcBlockBreakingDelta(player, player.clientWorld, this.blockPos);
                  if (player.getAbilities().creativeMode || f >= 1.0F) {
                     player.swingHand(Hand.MAIN_HAND);
                     this.swung = true;
                     this.progress = 1.0F;
                     this.onBlockBroken(blockState);
                  }

                  return true;
               }
            }
         }
      } else {
         return false;
      }
   }

   public void abortBreaking() {
      if (this.breaking && this.blockPos != null && this.direction != null && client.player != null) {
         if (!this.swung && client.player != null) {
            client.player.swingHand(Hand.MAIN_HAND);
         }

         this.sendActionPacket(Action.ABORT_DESTROY_BLOCK, this.blockPos, this.direction);
         client.world.setBlockBreakingInfo(client.player.getId(), this.blockPos, -1);
         this.scheduleCooldown();
         this.reset();
      } else {
         this.reset();
      }
   }

   public BlockPos getTargetPos() {
      return this.blockPos;
   }

   public void reset() {
      this.breaking = false;
      this.progress = 0.0F;
      this.blockPos = null;
      this.direction = Direction.UP;
      this.breakListener = null;
      this.extraDelay = 0L;
      this.swung = false;
   }

   public boolean isBreakingAt(BlockPos blockPos) {
      boolean flag;
      if (this.breaking && this.blockPos != null && this.blockPos.equals(blockPos)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isBreaking() {
      return this.breaking;
   }

   public long getBreakDelay(ClientPlayerEntity clientPlayerEntity) {
      long l;
      if (clientPlayerEntity.getAbilities().creativeMode) {
         l = 50L;
      } else {
         l = 250L;
      }

      return l;
   }

   public static Packet createActionPacket(Action action, BlockPos blockPos, Direction direction, int n) {
      return new PlayerActionC2SPacket(action, blockPos, direction, n);
   }

   public void tickBreaking() {
      if (this.breaking) {
         boolean flag;
         if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
            flag = false;
         } else {
            flag = true;
         }

         if (!flag && this.blockPos != null && this.direction != null) {
            BlockState blockState = client.world.getBlockState(this.blockPos);
            ClientPlayerEntity player = client.player;
            if (player != null && client.interactionManager != null) {
               if (blockState.isAir()) {
                  this.abortBreaking();
                  return;
               }

               float f = blockState.calcBlockBreakingDelta(player, player.clientWorld, this.blockPos);
               if (f <= 0.0F) {
                  return;
               }

               player.swingHand(Hand.MAIN_HAND);
               this.swung = true;
               this.progress += f;
               client.world.setBlockBreakingInfo(player.getId(), this.blockPos, (int)(this.progress * 10.0F) - 1);
               if (this.progress >= 1.0F) {
                  this.onBlockBroken(blockState);
               }

               return;
            }

            this.abortBreaking();
            return;
         }
      }
   }

   public void onBlockBroken(BlockState blockState) {
      if (client.player != null && client.interactionManager != null && this.blockPos != null && this.direction != null) {
         if (!this.swung && client.player != null) {
            client.player.swingHand(Hand.MAIN_HAND);
            this.swung = true;
         }

         this.sendActionPacket(Action.STOP_DESTROY_BLOCK, this.blockPos, this.direction);
         client.interactionManager.breakBlock(this.blockPos);
         client.world.setBlockBreakingInfo(client.player.getId(), this.blockPos, -1);
         this.scheduleCooldown();
         if (this.breakListener != null) {
            this.breakListener.onBlockBroken(this.blockPos, blockState);
         }

         this.reset();
      } else {
         this.reset();
      }
   }

   public interface BlockBreakListener {
      void onBlockBroken(BlockPos blockPos, BlockState blockState);
   }
}
