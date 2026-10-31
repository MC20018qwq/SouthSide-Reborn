package dev.southside.event.impl;

import lombok.Generated;

public class EntityUpdateVelocityInvokeEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public float velocityScale;

   @Generated
   public float getVelocityScale() {
      return this.velocityScale;
   }

   @Generated
   public void setVelocityScale(float f) {
      this.velocityScale = f;
   }

   @Generated
   public EntityUpdateVelocityInvokeEvent(float f) {
      this.velocityScale = f;
   }
}
