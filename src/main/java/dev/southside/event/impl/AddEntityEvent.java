package dev.southside.event.impl;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

public class AddEntityEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public Entity entity;
   public Object world;

   @Generated
   public AddEntityEvent(Entity entity, World world) {
      this.entity = entity;
      this.world = world;
   }
}
