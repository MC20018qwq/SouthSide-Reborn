package dev.southside.event.events;

import lombok.Generated;

public class StrafeEvent {
   public float yaw;

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public StrafeEvent(float yaw) {
      this.yaw = yaw;
   }
}
