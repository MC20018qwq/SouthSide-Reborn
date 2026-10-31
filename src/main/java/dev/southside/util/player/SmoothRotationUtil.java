package dev.southside.util.player;

import dev.southside.config.Configurable;
import dev.southside.util.math.Rotation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class SmoothRotationUtil {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final float step = 0.15F;
   public static final float tolerance = 0.1F;
   public static Rotation targetRotation = null;
   public static Rotation startRotation = null;
   public static boolean active = false;

   public static Rotation rotationToFace(BlockPos blockPos, Direction direction) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.5, (double)direction.getOffsetY() * 0.5, (double)direction.getOffsetZ() * 0.5);
         Vec3d eyePos = minecraftClient.player.getEyePos();
         Vec3d vec3d2 = vec3d.subtract(eyePos);
         float yaw = minecraftClient.player.getYaw();
         double d = Math.toRadians((double)yaw);
         double d2 = vec3d2.x * -Math.sin(d) + vec3d2.z * Math.cos(d);
         float f = (float)Math.toDegrees(-Math.atan2(vec3d2.y, Math.abs(d2)));
         return new Rotation(yaw, f);
      }
   }

   public static void reset() {
      active = false;
      targetRotation = null;
   }

   public static Rotation interpolateToFaceCenter(BlockPos blockPos, Direction direction, Rotation rotation, float f) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Rotation rotation2 = rotationToFaceCenter(blockPos, direction);
         return rotation2 == null ? null : interpolate(rotation, rotation2, f);
      }
   }

   public static float wrapDegrees(float f) {
      float f2 = f % 360.0F;
      if (f2 >= 180.0F) {
         f2 -= 360.0F;
      }

      if (f2 < -180.0F) {
         f2 += 360.0F;
      }

      return f2;
   }

   public static Rotation clampTowardFace(BlockPos blockPos, Direction direction, float f, float f2) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Rotation rotation = rotationToFaceCenter(blockPos, direction);
         if (rotation == null) {
            return null;
         } else {
            Rotation rotation2 = new Rotation(minecraftClient.player.getYaw(), minecraftClient.player.getPitch());
            float f3 = wrapDegrees(rotation.getYaw() - rotation2.getYaw());
            float pitch = rotation.getPitch() - rotation2.getPitch();
            f3 = MathHelper.clamp(f3, -f, f);
            pitch = MathHelper.clamp(pitch, -f2, f2);
            float f4 = rotation2.getYaw() + f3;
            float f5 = MathHelper.clamp(rotation2.getPitch() + pitch, -90.0F, 90.0F);
            return new Rotation(f4, f5);
         }
      }
   }

   public static void beginSmooth(BlockPos blockPos, Direction direction) {
      if (minecraftClient.player != null) {
         targetRotation = rotationToFaceCenter(blockPos, direction);
         startRotation = new Rotation(minecraftClient.player.getYaw(), minecraftClient.player.getPitch());
         active = true;
      }
   }

   public static Rotation smoothToFaceStep(BlockPos blockPos, Direction direction, Rotation rotation) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Rotation rotation2 = rotationToFaceCenter(blockPos, direction);
         return rotation2 == null ? null : interpolate(rotation, rotation2, 0.15F);
      }
   }

   public static Rotation nextSmoothRotation(Rotation rotation) {
      if (active && minecraftClient.player != null && targetRotation != null) {
         startRotation = rotation;
         Rotation rotation2 = interpolate(startRotation, targetRotation, 0.15F);
         Rotation rotation3 = targetRotation;
         Rotation rotation4 = rotation3;
         float pitch = rotation4.pitch;
         float yaw = rotation2.yaw;
         if ((float)Math.hypot((double)(((yaw - pitch) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(rotation2.pitch - rotation4.pitch)) < 0.1F) {
            active = false;
            Rotation rotation5 = targetRotation;
            return new Rotation(rotation5.yaw, rotation5.pitch, rotation5.vec3d, rotation5.vec3d2);
         } else {
            return rotation2;
         }
      } else {
         return null;
      }
   }

   public static boolean isSmoothActive() {
      return active;
   }

   public static Rotation smoothToFaceOffset(BlockPos blockPos, Direction direction, Rotation rotation, float f) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Rotation rotation2 = rotationToFace(blockPos, direction);
         return rotation2 == null ? null : interpolate(rotation, rotation2, f);
      }
   }

   public static Rotation interpolateToFaceMidpoint(BlockPos blockPos, Direction direction, Rotation rotation, float f) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Rotation rotation2 = rotationToFaceMidpoint(blockPos, direction);
         return rotation2 == null ? null : interpolate(rotation, rotation2, f);
      }
   }

   public static Rotation rotationToFaceMidpoint(BlockPos blockPos, Direction direction) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.501, (double)direction.getOffsetY() * 0.301, (double)direction.getOffsetZ() * 0.501);
         Vec3d eyePos = minecraftClient.player.getEyePos();
         Vec3d vec3d2 = eyePos;
         Vec3d vec3d3 = vec3d;
         double d = vec3d3.x - vec3d2.x;
         String marker = Rotation.getMarker();
         double d2 = vec3d3.y - vec3d2.y;
         double d3 = vec3d3.z - vec3d2.z;
         String str = marker;
         double d4 = Math.sqrt(d * d + d3 * d3);
         float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
         float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
         Rotation rotation = new Rotation(f, f2, vec3d3, vec3d2);
         Rotation rotation2;
         if (str != null) {
            rotation2 = rotation;
         } else {
            Configurable.setGlobalFlag(false);
            rotation2 = rotation;
         }

         return rotation2;
      }
   }

   public static Rotation interpolate(Rotation rotation, Rotation rotation2, float f) {
      float f2 = wrapDegrees(rotation2.getYaw() - rotation.getYaw());
      float pitch = rotation2.getPitch() - rotation.getPitch();
      if (Math.abs(f2) < 0.1F && Math.abs(pitch) < 0.1F) {
         return new Rotation(rotation2.yaw, rotation2.pitch, rotation2.vec3d, rotation2.vec3d2);
      } else {
         float f3 = rotation.getYaw() + f2 * f;
         float f4 = rotation.getPitch() + pitch * f;
         f4 = MathHelper.clamp(f4, -90.0F, 90.0F);
         return new Rotation(f3, f4);
      }
   }

   public static Rotation rotationToFaceCenter(BlockPos blockPos, Direction direction) {
      if (minecraftClient.player == null) {
         return null;
      } else {
         Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.501, (double)direction.getOffsetY() * 0.501, (double)direction.getOffsetZ() * 0.501);
         Vec3d eyePos = minecraftClient.player.getEyePos();
         Vec3d vec3d2 = eyePos;
         Vec3d vec3d3 = vec3d;
         double d = vec3d3.x - vec3d2.x;
         String marker = Rotation.getMarker();
         double d2 = vec3d3.y - vec3d2.y;
         double d3 = vec3d3.z - vec3d2.z;
         String str = marker;
         double d4 = Math.sqrt(d * d + d3 * d3);
         float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
         float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
         Rotation rotation = new Rotation(f, f2, vec3d3, vec3d2);
         Rotation rotation2;
         if (str != null) {
            rotation2 = rotation;
         } else {
            Configurable.setGlobalFlag(false);
            rotation2 = rotation;
         }

         return rotation2;
      }
   }
}
