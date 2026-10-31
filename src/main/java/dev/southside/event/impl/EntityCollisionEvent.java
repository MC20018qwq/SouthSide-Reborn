package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityCollisionEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public BlockState blockState;
   public World world;
   public BlockPos blockPos;
   public Entity entity;

   @Generated
   public void setBlockState(BlockState blockState) {
      this.blockState = blockState;
   }

   @Generated
   public EntityCollisionEvent(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
      this.blockState = blockState;
      this.world = world;
      this.blockPos = blockPos;
      this.entity = entity;
   }

   @Generated
   public Entity getEntity() {
      return this.entity;
   }

   @Generated
   public void setBlockPos(BlockPos blockPos) {
      this.blockPos = blockPos;
   }

   @Generated
   public void setWorld(World world) {
      this.world = world;
   }

   @Generated
   public BlockState getBlockState() {
      return this.blockState;
   }

   @Generated
   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   @Generated
   public void setEntity(Entity entity) {
      this.entity = entity;
   }

   @Generated
   public World getWorld() {
      return this.world;
   }
}
