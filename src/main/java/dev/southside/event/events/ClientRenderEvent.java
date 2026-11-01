package dev.southside.event.events;

import dev.southside.event.Stage;
import lombok.Generated;

public class ClientRenderEvent {
   public Stage phase;
   public float tickDelta;

   @Generated
   public ClientRenderEvent(Stage phase, float tickDelta) {
      this.phase = phase;
      this.tickDelta = tickDelta;
   }
}
