package dev.southside.util.world;

import dev.southside.util.MinecraftInstance;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.util.math.BlockPos;

public class LoadedBlockEntities {
   public static Iterable<BlockEntity> all() {
      return BlockEntityIterator::new;
   }

   public static boolean isBlockPosAir(BlockPos blockPos) {
      return MinecraftInstance.client.player != null && MinecraftInstance.client.world != null
         ? MinecraftInstance.client.world.getBlockState(blockPos).isAir()
         : false;
   }
}
