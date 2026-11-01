package dev.southside.utils.types;

import lombok.Generated;
import net.minecraft.util.math.Vec3d;

public final class Rotation {
   public float yaw;
   public float pitch;
   public Vec3d targetPosition;
   public Vec3d sourcePosition;

   public void fixedSensitivity(float sensitivity) {
      float adjusted = sensitivity * 0.6F + 0.2F;
      float step = adjusted * adjusted * adjusted * 1.2F;
      this.yaw -= this.yaw % step;
      this.pitch -= this.pitch % step;
   }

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

   @Generated
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   @Generated
   public void setSourcePosition(Vec3d sourcePosition) {
      this.sourcePosition = sourcePosition;
   }

}
