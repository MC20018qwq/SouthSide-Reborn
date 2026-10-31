package dev.southside.event.impl;

import lombok.Generated;

public class MouseButtonEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public int button;
   public Number number;
   public Number modifiers;

   @Generated
   public int getButton() {
      return this.button;
   }

   @Generated
   public int getModifiers() {
      return this.modifiers.intValue();
   }

   @Generated
   public int getAction() {
      return this.number.intValue();
   }

   @Generated
   public MouseButtonEvent(int n, int n2, int n3) {
      this.button = n;
      this.number = n2;
      this.modifiers = n3;
   }
}
