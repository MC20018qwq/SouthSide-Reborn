package dev.southside.event.impl;

import dev.southside.event.EventPhase;
import lombok.Generated;

public class ClientTickPostEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public EventPhase phase;

   @Generated
   public void setPhase(EventPhase phase) {
      this.phase = phase;
   }

   @Generated
   public ClientTickPostEvent(EventPhase phase) {
      this.phase = phase;
   }

   @Generated
   public EventPhase getPhase() {
      return this.phase;
   }
}
