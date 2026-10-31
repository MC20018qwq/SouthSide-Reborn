package dev.southside.event.impl;

import dev.southside.event.EventPhase;
import lombok.Generated;

public class ClientRenderEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public EventPhase fqf$0;
   public float tickDelta;

   @Generated
   public ClientRenderEvent(EventPhase eventPhase, float f) {
      this.fqf$0 = eventPhase;
      this.tickDelta = f;
   }
}
