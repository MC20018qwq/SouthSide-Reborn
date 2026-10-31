package dev.southside.event.impl;

import dev.southside.event.Event;
import dev.southside.event.EventPhase;
import lombok.Generated;

public class MotionEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;
   public boolean onGround;
   public boolean horizontalCollision;
   public boolean rotationModified = false;
   public EventPhase flw$8;
   public boolean forceGroundPacket;

   @Generated
   public boolean isForceGroundPacket() {
      return this.forceGroundPacket;
   }

   @Generated
   public void setY(double d) {
      this.y = d;
   }

   @Generated
   public void setForceGroundPacket(boolean flag) {
      this.forceGroundPacket = flag;
   }

   @Generated
   public void setPhase(EventPhase eventPhase) {
      this.flw$8 = eventPhase;
   }

   @Generated
   public EventPhase getPhase() {
      return this.flw$8;
   }

   public void setYaw(float f) {
      this.yaw = f;
      this.rotationModified = true;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   public MotionEvent(double d, double d2, double d3, float f, float f2, boolean flag, boolean flag2, EventPhase eventPhase) {
      this.x = d;
      this.y = d2;
      this.z = d3;
      this.yaw = f;
      this.pitch = f2;
      this.onGround = flag;
      this.horizontalCollision = flag2;
      this.flw$8 = eventPhase;
      this.forceGroundPacket = false;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public void setZ(double d) {
      this.z = d;
   }

   @Generated
   public double getZ() {
      return this.z;
   }

   @Generated
   public void setOnGround(boolean flag) {
      this.onGround = flag;
   }

   @Generated
   public boolean isRotationModified() {
      return this.rotationModified;
   }

   public void setPitch(float f) {
      this.pitch = f;
   }

   @Generated
   public boolean isOnGround() {
      return this.onGround;
   }

   @Generated
   public void setHorizontalCollision(boolean flag) {
      this.horizontalCollision = flag;
   }

   @Generated
   public void setRotationModified(boolean flag) {
      this.rotationModified = flag;
   }

   @Generated
   public double getX() {
      return this.x;
   }

   @Generated
   public boolean isHorizontalCollision() {
      return this.horizontalCollision;
   }

   @Generated
   public void setX(double d) {
      this.x = d;
   }

   @Generated
   public double getY() {
      return this.y;
   }
}
