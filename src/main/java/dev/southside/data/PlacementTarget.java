package dev.southside.data;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record PlacementTarget(BlockPos pos, Direction face) {

   public Direction getFace() {
      return this.face;
   }

   public BlockPos getPos() {
      return this.pos;
   }
}
