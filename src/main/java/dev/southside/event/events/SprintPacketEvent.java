package dev.southside.event.events;

import dev.southside.event.Event;
import lombok.Generated;

public class SprintPacketEvent extends Event {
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
