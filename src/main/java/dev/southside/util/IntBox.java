package dev.southside.util;

import lombok.Generated;

public class IntBox {
   public static Object objectArray = new Object[0][9];
   public int intValue;

   @Generated
   public IntBox(int n) {
      this.intValue = n;
   }

   @Generated
   public int getValue() {
      return this.intValue;
   }
}
