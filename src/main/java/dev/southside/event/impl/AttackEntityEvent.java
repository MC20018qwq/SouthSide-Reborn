package dev.southside.event.impl;

import dev.southside.event.Event;
import dev.southside.event.Stage;
import net.minecraft.entity.Entity;

public class AttackEntityEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public Entity entity;
   public Stage phase;

   public AttackEntityEvent(Entity entity, Stage phase) {
      this.entity = entity;
      this.phase = phase;
   }
}
