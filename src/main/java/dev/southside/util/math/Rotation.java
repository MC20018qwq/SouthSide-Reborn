package dev.southside.util.math;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;

public final class Rotation {
   public static String marker;
   public float yaw;
   public float pitch;
   public Vec3d targetPosition;
   public Vec3d sourcePosition;

   @Generated
   public void setYaw(float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   public Rotation(float yaw, float pitch, Vec3d targetPosition, Vec3d sourcePosition) {
      this.yaw = yaw;
      this.pitch = pitch;
      this.targetPosition = targetPosition;
      this.sourcePosition = sourcePosition;
   }

   public static String getMarker() {
      return marker;
   }

   @Generated
   public Vec3d getSourcePosition() {
      return this.sourcePosition;
   }

   @Generated
   public void setTargetPosition(Vec3d targetPosition) {
      this.targetPosition = targetPosition;
   }

   public Rotation(float yaw, float pitch) {
      this.yaw = yaw;
      this.pitch = pitch;
   }

   @Generated
   public Vec3d getTargetPosition() {
      return this.targetPosition;
   }

   static {
      clinit$body();
   }

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public static void setMarker(String newMarker) {
      marker = newMarker;
   }

   @Generated
   public void setSourcePosition(Vec3d sourcePosition) {
      this.sourcePosition = sourcePosition;
   }

   private static void clinit$body() {
      if (getMarker() == null) {
         setMarker("Ys2Tob");
      }
   }
}
