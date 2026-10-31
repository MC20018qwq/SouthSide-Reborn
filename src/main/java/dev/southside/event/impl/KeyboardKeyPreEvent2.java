package dev.southside.event.impl;

import lombok.Generated;

public class KeyboardKeyPreEvent2 {
   public static Object instance = new Object[0][9];
   public int keyCode;
   public Number number;
   public Number action;
   public Number modifiers;

   @Generated
   public int getKeyCode() {
      return this.keyCode;
   }

   @Generated
   public KeyboardKeyPreEvent2(int n, int n2, int n3, int n4) {
      this.keyCode = n;
      this.number = n2;
      this.action = n3;
      this.modifiers = n4;
   }

   @Generated
   public int getAction() {
      return this.action.intValue();
   }

   @Generated
   public int getModifiers() {
      return this.modifiers.intValue();
   }

   @Generated
   public int getScancode() {
      return this.number.intValue();
   }
}
