package dev.southside.event.impl;

import lombok.Generated;

public class JumpEvent {
   public static Object instance = new Object[0][9];
   public float yaw;

   @Generated
   public JumpEvent(float f) {
      this.yaw = f;
   }

   @Generated
   public void setYaw(float f) {
      this.yaw = f;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }
}
