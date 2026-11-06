package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EntityCollisionEvent extends Event {
   public BlockState blockState;
   public World world;
   public BlockPos blockPos;
   public Entity entity;

   public void setBlockState(BlockState blockState) {
      this.blockState = blockState;
   }

   public EntityCollisionEvent(BlockState blockState, World world, BlockPos blockPos, Entity entity) {
      this.blockState = blockState;
      this.world = world;
      this.blockPos = blockPos;
      this.entity = entity;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public void setBlockPos(BlockPos blockPos) {
      this.blockPos = blockPos;
   }

   public void setWorld(World world) {
      this.world = world;
   }

   public BlockState getBlockState() {
      return this.blockState;
   }

   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   public void setEntity(Entity entity) {
      this.entity = entity;
   }

   public World getWorld() {
      return this.world;
   }
}
