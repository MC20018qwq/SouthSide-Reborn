package dev.southside.event.events;

import dev.southside.event.Event;
import lombok.Generated;

public class UpdateFoVEvent extends Event {
   public float fovMultiplier;

   public void setFov(float fov) {
      this.fovMultiplier = fov;
   }

   @Generated
   public void setFovMultiplier(float f) {
      this.fovMultiplier = f;
   }

   public UpdateFoVEvent(float f) {
      this.fovMultiplier = f;
   }

   @Generated
   public float getFovMultiplier() {
      return this.fovMultiplier;
   }
}
