package dev.southside.event.impl;

import dev.southside.event.Event;
import dev.southside.event.EventPhase;
import net.minecraft.entity.Entity;

public class AttackEntityEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public Entity entity;
   public EventPhase fmv$1;

   public AttackEntityEvent(Entity entity, EventPhase eventPhase) {
      this.entity = entity;
      this.fmv$1 = eventPhase;
   }
}
