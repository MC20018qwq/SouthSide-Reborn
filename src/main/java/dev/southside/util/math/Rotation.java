package dev.southside.util.math;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;

public final class Rotation {
   public static String marker;
   public float yaw;
   public float pitch;
   public Vec3d vec3d;
   public Vec3d vec3d2;

   @Generated
   public void setYaw(float f) {
      this.yaw = f;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   public Rotation(float f, float f2, Vec3d vec3d, Vec3d vec3d2) {
      this.yaw = f;
      this.pitch = f2;
      this.vec3d = vec3d;
      this.vec3d2 = vec3d2;
   }

   public static String getMarker() {
      return marker;
   }

   @Generated
   public Vec3d getVec2() {
      return this.vec3d2;
   }

   @Generated
   public void setVec(Vec3d vec3d) {
      this.vec3d = vec3d;
   }

   public Rotation(float f, float f2) {
      this.yaw = f;
      this.pitch = f2;
   }

   @Generated
   public Vec3d getVec() {
      return this.vec3d;
   }

   static {
      clinit$body();
   }

   @Generated
   public void setPitch(float f) {
      this.pitch = f;
   }

   public static void setMarker(String str) {
      marker = str;
   }

   @Generated
   public void setVec2(Vec3d vec3d) {
      this.vec3d2 = vec3d;
   }

   private static void clinit$body() {
      if (getMarker() == null) {
         setMarker("Ys2Tob");
      }
   }
}
