package dev.southside.event.events;

import lombok.Generated;
import net.minecraft.entity.Entity;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.world.World;

public class RemoveEntityEvent {
   public Entity entity;
   public RemovalReason removalReason;
   public World world;

   @Generated
   public RemoveEntityEvent(Entity entity, RemovalReason removalReason, World world) {
      this.entity = entity;
      this.removalReason = removalReason;
      this.world = world;
   }
}
