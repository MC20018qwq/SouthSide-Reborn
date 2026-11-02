package dev.southside.event.events;

import dev.southside.event.Event;
import dev.southside.event.Stage;
import lombok.Generated;

public class MotionEvent extends Event {
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;
   public boolean onGround;
   public boolean horizontalCollision;
   public boolean rotationModified = false;
   public Stage phase;
   public boolean forceGroundPacket;
   private boolean forceFullPacket;

   public boolean isForceFullPacket() {
      return this.forceFullPacket;
   }

   public void setForceFullPacket(boolean forceFullPacket) {
      this.forceFullPacket = forceFullPacket;
   }

   @Generated
   public boolean isForceGroundPacket() {
      return this.forceGroundPacket;
   }

   @Generated
   public void setY(double y) {
      this.y = y;
   }

   @Generated
   public void setForceGroundPacket(boolean forceGroundPacket) {
      this.forceGroundPacket = forceGroundPacket;
   }

   @Generated
   public void setPhase(Stage phase) {
      this.phase = phase;
   }

   @Generated
   public Stage getPhase() {
      return this.phase;
   }

   public void setYaw(float yaw) {
      this.yaw = yaw;
      this.rotationModified = true;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   public MotionEvent(double x, double y, double z, float yaw, float pitch, boolean onGround, boolean horizontalCollision, Stage phase) {
      this.x = x;
      this.y = y;
      this.z = z;
      this.yaw = yaw;
      this.pitch = pitch;
      this.onGround = onGround;
      this.horizontalCollision = horizontalCollision;
      this.phase = phase;
      this.forceGroundPacket = false;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public void setZ(double z) {
      this.z = z;
   }

   @Generated
   public double getZ() {
      return this.z;
   }

   @Generated
   public void setOnGround(boolean onGround) {
      this.onGround = onGround;
   }

   @Generated
   public boolean isRotationModified() {
      return this.rotationModified;
   }

   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   @Generated
   public boolean isOnGround() {
      return this.onGround;
   }

   @Generated
   public void setHorizontalCollision(boolean horizontalCollision) {
      this.horizontalCollision = horizontalCollision;
   }

   @Generated
   public void setRotationModified(boolean rotationModified) {
      this.rotationModified = rotationModified;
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
   public void setX(double x) {
      this.x = x;
   }

   @Generated
   public double getY() {
      return this.y;
   }
}
