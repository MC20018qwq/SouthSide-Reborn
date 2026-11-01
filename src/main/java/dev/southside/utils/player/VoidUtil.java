package dev.southside.utils.player;

import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.misc.Pair;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.FurnaceBlock;
import net.minecraft.block.LadderBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class VoidUtil {
   public static boolean hasNonCollidingBlockBelow(double maxDepth) {
      for (double depth = 0.0; depth < maxDepth; depth++) {
         BlockPos blockPos = BlockPos.ofFloored(
            MinecraftInstance.client.player.getX(), MinecraftInstance.client.player.getY() - depth, MinecraftInstance.client.player.getZ()
         );
         BlockState blockState = MinecraftInstance.client.world.getBlockState(blockPos);
         if (!blockState.isAir()
            && !MinecraftInstance.client
               .world
               .getBlockCollisions(
                  MinecraftInstance.client.player,
                  new Box(
                     (double)blockPos.getX(),
                     (double)blockPos.getY(),
                     (double)blockPos.getZ(),
                     (double)(blockPos.getX() + 1),
                     (double)(blockPos.getY() + 1),
                     (double)(blockPos.getZ() + 1)
                  )
               )
               .iterator()
               .hasNext()) {
            return true;
         }
      }

      return false;
   }

   public static boolean hasSupportBehind() {
      if (MinecraftInstance.client.player != null && MinecraftInstance.client.world != null) {
         Vec3d playerPosition = MinecraftInstance.client.player.getPos();
         BlockPos behindPosition = new BlockPos(
            (int)Math.floor(playerPosition.x + Math.sin(Math.toRadians((double)MinecraftInstance.client.player.getYaw())) * 0.8),
            (int)Math.floor(playerPosition.y),
            (int)Math.floor(playerPosition.z + -Math.cos(Math.toRadians((double)MinecraftInstance.client.player.getYaw())) * 0.8)
         );
         if (MinecraftInstance.client.world.getBlockState(behindPosition).getBlock() == Blocks.LAVA) {
            return false;
         } else {
            BlockPos belowPosition = behindPosition.down();
            BlockState belowState = MinecraftInstance.client.world.getBlockState(belowPosition);
            if (belowState.getBlock() == Blocks.LAVA) {
               return false;
            } else {
               if (belowState.isAir()) {
                  if (belowPosition.getY() < MinecraftInstance.client.world.getBottomY()) {
                     return false;
                  }

                  if (MinecraftInstance.client.world.getBlockState(belowPosition.down()).isAir()) {
                     return belowPosition.down().getY() >= MinecraftInstance.client.world.getBottomY()
                        && !MinecraftInstance.client.world.getBlockState(belowPosition.down().down()).isAir();
                  }
               }

               return true;
            }
         }
      } else {
         return true;
      }
   }

   public static boolean isTerrainBlockAt(Vec3d position) {
      return isTerrainBlock(MinecraftInstance.client.world.getBlockState(new BlockPos((int)position.x, (int)position.y, (int)position.z)).getBlock());
   }

   public static List<Pair<BlockPos, Block>> scanNearbyBlocks(int radius) {
      List<Pair<BlockPos, Block>> nearbyBlocks = new ArrayList<>();
      if (MinecraftClient.getInstance().world == null || MinecraftClient.getInstance().player == null) {
         return null;
      }

      for (int offsetX = -radius; offsetX <= radius; offsetX++) {
         for (int offsetY = -radius; offsetY <= radius; offsetY++) {
            for (int offsetZ = -radius; offsetZ <= radius; offsetZ++) {
               double playerX = MinecraftClient.getInstance().player.getX();
               double playerY = MinecraftClient.getInstance().player.getY();
               double playerZ = MinecraftClient.getInstance().player.getZ();
               BlockPos blockPos = new BlockPos(
                  (int)((double)offsetX + playerX), (int)((double)offsetY + playerY), (int)((double)offsetZ + playerZ)
               );
               nearbyBlocks.add(new Pair<>(blockPos, MinecraftClient.getInstance().world.getBlockState(blockPos).getBlock()));
            }
         }
      }

      return nearbyBlocks;
   }

   public static boolean isTerrainBlock(Block block) {
      return !(block instanceof FluidBlock)
         && !(block instanceof AirBlock)
         && !(block instanceof ChestBlock)
         && !(block instanceof FurnaceBlock)
         && !(block instanceof LadderBlock)
         && !(block instanceof TntBlock);
   }
}
