package dev.southside.event.impl;

import lombok.Generated;

public class KeyboardKeyPreEvent {
   public static Object instance = new Object[0][9];
   public int keyCode;

   @Generated
   public KeyboardKeyPreEvent(int n) {
      this.keyCode = n;
   }

   @Generated
   public int getKeyCode() {
      return this.keyCode;
   }
}
