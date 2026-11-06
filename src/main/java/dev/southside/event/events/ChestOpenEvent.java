package dev.southside.event.events;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public class ChestOpenEvent {
   public PlayerEntity player;
   public BlockPos pos;

   public BlockPos getPos() {
      return this.pos;
   }

   public PlayerEntity getPlayer() {
      return this.player;
   }

   public ChestOpenEvent(PlayerEntity playerEntity, BlockPos blockPos) {
      this.player = playerEntity;
      this.pos = blockPos;
   }
}
