package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;

public class GetFovMultiplierEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public float fovMultiplier;

   @Generated
   public void setFovMultiplier(float f) {
      this.fovMultiplier = f;
   }

   public GetFovMultiplierEvent(float f) {
      this.fovMultiplier = f;
   }

   @Generated
   public float getFovMultiplier() {
      return this.fovMultiplier;
   }
}
