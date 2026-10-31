package dev.southside.event.impl;

import lombok.Generated;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public class ChestOpenEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public PlayerEntity player;
   public BlockPos pos;

   @Generated
   public BlockPos getPos() {
      return this.pos;
   }

   @Generated
   public PlayerEntity getPlayer() {
      return this.player;
   }

   @Generated
   public ChestOpenEvent(PlayerEntity playerEntity, BlockPos blockPos) {
      this.player = playerEntity;
      this.pos = blockPos;
   }
}
