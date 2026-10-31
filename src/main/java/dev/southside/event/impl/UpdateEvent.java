package dev.southside.event.impl;

import lombok.Generated;

public class UpdateEvent {
   public static Object object = new Object[0][9];
   public boolean flag;

   @Generated
   public void setPre(boolean flag) {
      this.flag = flag;
   }

   @Generated
   public UpdateEvent(boolean flag) {
      this.flag = flag;
   }

   @Generated
   public boolean isPre() {
      return this.flag;
   }
}
