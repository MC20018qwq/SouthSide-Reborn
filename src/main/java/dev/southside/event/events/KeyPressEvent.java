package dev.southside.event.events;

import lombok.Generated;

public class KeyPressEvent {
   public int keyCode;

   @Generated
   public KeyPressEvent(int keyCode) {
      this.keyCode = keyCode;
   }

   @Generated
   public int getKeyCode() {
      return this.keyCode;
   }
}
