package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;

public class SprintPacketEvent extends Event {
   public static Object object = new Object[0][9];
   public boolean sprinting;

   @Generated
   public void setSprinting(boolean flag) {
      this.sprinting = flag;
   }

   @Generated
   public boolean isSprinting() {
      return this.sprinting;
   }

   @Generated
   public SprintPacketEvent(boolean flag) {
      this.sprinting = flag;
   }
}
