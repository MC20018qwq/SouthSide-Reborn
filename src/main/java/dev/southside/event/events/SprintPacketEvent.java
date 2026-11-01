package dev.southside.event.events;

import dev.southside.event.Event;
import lombok.Generated;

public class SprintPacketEvent extends Event {
   public boolean sprinting;

   @Generated
   public void setSprinting(boolean sprinting) {
      this.sprinting = sprinting;
   }

   @Generated
   public boolean isSprinting() {
      return this.sprinting;
   }

   @Generated
   public SprintPacketEvent(boolean sprinting) {
      this.sprinting = sprinting;
   }
}
