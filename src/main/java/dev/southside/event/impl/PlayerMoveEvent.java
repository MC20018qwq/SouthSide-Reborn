package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;

public class PlayerMoveEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public double x;
   public double y;
   public double z;

   @Generated
   public double getZ() {
      return this.z;
   }

   public PlayerMoveEvent(double d, double d2, double d3) {
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   @Generated
   public double getX() {
      return this.x;
   }

   @Generated
   public void setY(double d) {
      this.y = d;
   }

   @Generated
   public void setX(double d) {
      this.x = d;
   }

   @Generated
   public double getY() {
      return this.y;
   }

   @Generated
   public void setZ(double d) {
      this.z = d;
   }
}
