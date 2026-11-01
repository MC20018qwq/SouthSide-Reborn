package dev.southside.event.impl;

import dev.southside.event.EventPhase;
import lombok.Generated;

public class ClientRenderEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public EventPhase phase;
   public float tickDelta;

   @Generated
   public ClientRenderEvent(EventPhase phase, float tickDelta) {
      this.phase = phase;
      this.tickDelta = tickDelta;
   }
}
