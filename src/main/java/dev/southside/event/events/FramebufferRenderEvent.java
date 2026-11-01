package dev.southside.event.events;

import dev.southside.event.Stage;
import lombok.Generated;

public class FramebufferRenderEvent {
   public Stage phase;

   @Generated
   public FramebufferRenderEvent(Stage phase) {
      this.phase = phase;
   }
}
