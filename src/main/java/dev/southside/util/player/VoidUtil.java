package dev.southside.util.player;

import dev.southside.util.MinecraftInstance;
import dev.southside.util.Pair;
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
   public static boolean hasGroundBelow(double d) {
      for (double d2 = 0.0; d2 < d; d2++) {
         BlockPos blockPos = BlockPos.ofFloored(
            MinecraftInstance.client.player.getX(), MinecraftInstance.client.player.getY() - d2, MinecraftInstance.client.player.getZ()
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

   public static boolean hasSupportAhead() {
      if (MinecraftInstance.client.player != null && MinecraftInstance.client.world != null) {
         Vec3d pos = MinecraftInstance.client.player.getPos();
         BlockPos blockPos = new BlockPos(
            (int)Math.floor(pos.x + Math.sin(Math.toRadians((double)MinecraftInstance.client.player.getYaw())) * 0.8),
            (int)Math.floor(pos.y),
            (int)Math.floor(pos.z + -Math.cos(Math.toRadians((double)MinecraftInstance.client.player.getYaw())) * 0.8)
         );
         if (MinecraftInstance.client.world.getBlockState(blockPos).getBlock() == Blocks.LAVA) {
            return false;
         } else {
            BlockPos blockPos2 = blockPos.down();
            BlockState blockState = MinecraftInstance.client.world.getBlockState(blockPos2);
            if (blockState.getBlock() == Blocks.LAVA) {
               return false;
            } else {
               if (blockState.isAir()) {
                  if (blockPos2.getY() < MinecraftInstance.client.world.getBottomY()) {
                     return false;
                  }

                  if (MinecraftInstance.client.world.getBlockState(blockPos2.down()).isAir()) {
                     boolean flag;
                     if (blockPos2.down().getY() >= MinecraftInstance.client.world.getBottomY()
                        && !MinecraftInstance.client.world.getBlockState(blockPos2.down().down()).isAir()) {
                        flag = true;
                     } else {
                        flag = false;
                     }

                     return flag;
                  }
               }

               return true;
            }
         }
      } else {
         return true;
      }
   }

   public static boolean isSupportBlockAt(Vec3d vec3d) {
      return isTerrainBlock(MinecraftInstance.client.world.getBlockState(new BlockPos((int)vec3d.x, (int)vec3d.y, (int)vec3d.z)).getBlock());
   }

   public static List scanNearbyBlocks(int n) {
      ArrayList arrayList = new ArrayList();
      if (MinecraftClient.getInstance().world != null && MinecraftClient.getInstance().player != null) {
         for (int i = -n; 0 <= n; i++) {
            for (int j = -n; j <= n; j++) {
               for (int k = 0; k <= n; k++) {
                  double x = MinecraftClient.getInstance().player.getX();
                  double y = MinecraftClient.getInstance().player.getY();
                  double z = MinecraftClient.getInstance().player.getZ();
                  BlockPos blockPos = new BlockPos((int)((double)i + x), (int)((double)j + y), (int)((double)k + z));
                  arrayList.add(new Pair<>(blockPos, MinecraftClient.getInstance().world.getBlockState(blockPos).getBlock()));
               }
            }
         }

         return arrayList;
      } else {
         return null;
      }
   }

   public static boolean isTerrainBlock(Block block) {
      boolean flag;
      if (!(block instanceof FluidBlock)
         && !(block instanceof AirBlock)
         && !(block instanceof ChestBlock)
         && !(block instanceof FurnaceBlock)
         && !(block instanceof LadderBlock)
         && !(block instanceof TntBlock)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
