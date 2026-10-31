package dev.southside.event.impl;

import dev.southside.event.EventPhase;
import lombok.Generated;

public class ClientTickPostEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public EventPhase fdx$0;

   @Generated
   public void setPhase(EventPhase eventPhase) {
      this.fdx$0 = eventPhase;
   }

   @Generated
   public ClientTickPostEvent(EventPhase eventPhase) {
      this.fdx$0 = eventPhase;
   }

   @Generated
   public EventPhase getPhase() {
      return this.fdx$0;
   }
}
