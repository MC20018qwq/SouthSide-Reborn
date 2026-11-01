package dev.southside.utils;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record BlockData(BlockPos pos, Direction facing) {

   public Direction getFace() {
      return this.facing;
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
