package dev.southside.event.impl;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.world.World;

public class RemoveEntityEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public Entity entity;
   public Object removalReason;
   public Object world;

   @Generated
   public RemoveEntityEvent(Entity entity, RemovalReason removalReason, World world) {
      this.entity = entity;
      this.removalReason = removalReason;
      this.world = world;
   }
}
