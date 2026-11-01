package dev.southside.event.impl;

import dev.southside.event.Stage;
import lombok.Generated;

public class ClientRenderEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public Stage phase;
   public float tickDelta;

   @Generated
   public ClientRenderEvent(Stage phase, float tickDelta) {
      this.phase = phase;
      this.tickDelta = tickDelta;
   }
}
