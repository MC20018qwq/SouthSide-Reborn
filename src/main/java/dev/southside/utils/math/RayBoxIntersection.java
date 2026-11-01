package dev.southside.utils.math;

import dev.southside.utils.types.Rotation;

import dev.southside.config.Configurable;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class RayBoxIntersection {
   public static double clampMax(double value, double minimum, double maximum) {
      return value <= minimum ? minimum : Math.min(value, maximum);
   }

   public static Vec3d intersectPlaneZ(Vec3d segmentStart, Vec3d segmentEnd, double planeZ) {
      double deltaX = segmentEnd.x - segmentStart.x;
      double deltaY = segmentEnd.y - segmentStart.y;
      double deltaZ = segmentEnd.z - segmentStart.z;
      if (deltaZ * deltaZ < 1.0E-7F) {
         return null;
      } else {
         double segmentFraction = (planeZ - segmentStart.z) / deltaZ;
         return segmentFraction >= 0.0 && segmentFraction <= 1.0 ? new Vec3d(segmentStart.x + deltaX * segmentFraction, segmentStart.y + deltaY * segmentFraction, segmentStart.z + deltaZ * segmentFraction) : null;
      }
   }

   public static Vec3d intersectPlaneY(Vec3d segmentStart, Vec3d segmentEnd, double planeY) {
      double deltaX = segmentEnd.x - segmentStart.x;
      double deltaY = segmentEnd.y - segmentStart.y;
      double deltaZ = segmentEnd.z - segmentStart.z;
      if (deltaY * deltaY < 1.0E-7F) {
         return null;
      } else {
         double segmentFraction = (planeY - segmentStart.y) / deltaY;
         return segmentFraction >= 0.0 && segmentFraction <= 1.0 ? new Vec3d(segmentStart.x + deltaX * segmentFraction, segmentStart.y + deltaY * segmentFraction, segmentStart.z + deltaZ * segmentFraction) : null;
      }
   }

   public static BlockHitResult raycastBox(Box box, Vec3d rayStart, Rotation rotation, double maxDistance) {
      Integer boxedControlFlowMarker = 1;
      float negativeYawCos = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
      float negativeYawSin = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
      float pitchCos = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
      float pitchSin = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
      Vec3d rayDirection = new Vec3d((double)(negativeYawSin * pitchCos), (double)(-pitchSin), (double)(negativeYawCos * pitchCos));
      int controlFlowMarker = boxedControlFlowMarker;
      Vec3d rayEnd = rayStart.add(rayDirection.x * maxDistance, rayDirection.y * maxDistance, rayDirection.z * maxDistance);
      Vec3d westHit = intersectPlaneX(rayStart, rayEnd, box.minX);
      Vec3d eastHit = intersectPlaneX(rayStart, rayEnd, box.maxX);
      Vec3d downHit = intersectPlaneY(rayStart, rayEnd, box.minY);
      int copiedControlFlowMarker = controlFlowMarker;
      Vec3d upHit = intersectPlaneY(rayStart, rayEnd, box.maxY);
      Vec3d northHit = intersectPlaneZ(rayStart, rayEnd, box.minZ);
      Vec3d southHit = intersectPlaneZ(rayStart, rayEnd, box.maxZ);
      if (!isWithinYzBounds(box, westHit)) {
         westHit = null;
      }

      if (!isWithinYzBounds(box, eastHit)) {
         eastHit = null;
      }

      if (!isWithinXzBounds(box, downHit)) {
         downHit = null;
      }

      if (!isWithinXzBounds(box, upHit)) {
         upHit = null;
      }

      if (!isWithinXyBounds(box, northHit)) {
         northHit = null;
      }

      if (!isWithinXyBounds(box, southHit)) {
         southHit = null;
      }

      Vec3d closestHit = westHit;

      if (eastHit != null && (closestHit == null || rayStart.squaredDistanceTo(eastHit) < rayStart.squaredDistanceTo(closestHit))) {
         closestHit = eastHit;
      }

      if (downHit != null && (closestHit == null || rayStart.squaredDistanceTo(downHit) < rayStart.squaredDistanceTo(closestHit))) {
         closestHit = downHit;
      }

      if (upHit != null && (closestHit == null || rayStart.squaredDistanceTo(upHit) < rayStart.squaredDistanceTo(closestHit))) {
         closestHit = upHit;
      }

      if (northHit != null && (closestHit == null || rayStart.squaredDistanceTo(northHit) < rayStart.squaredDistanceTo(closestHit))) {
         closestHit = northHit;
      }

      if (southHit != null && (closestHit == null || rayStart.squaredDistanceTo(southHit) < rayStart.squaredDistanceTo(closestHit))) {
         closestHit = southHit;
      }

      if (closestHit == null) {
         return null;
      } else {
         Direction hitFace;
         if (closestHit == westHit) {
            hitFace = Direction.WEST;
         } else if (closestHit == eastHit) {
            hitFace = Direction.EAST;
         } else if (closestHit == downHit) {
            hitFace = Direction.DOWN;
         } else if (closestHit == upHit) {
            hitFace = Direction.UP;
         } else if (closestHit == northHit) {
            hitFace = Direction.NORTH;
         } else {
            hitFace = Direction.SOUTH;
         }

         BlockHitResult hitResult = new BlockHitResult(closestHit, hitFace, BlockPos.ORIGIN, false);

         return hitResult;
      }
   }

   public static boolean isWithinXyBounds(Box box, Vec3d point) {
      return point != null && (point.x >= box.minX && point.x <= box.maxX && point.y >= box.minY && point.y <= box.maxY);
   }

   public static boolean isWithinXzBounds(Box box, Vec3d point) {
      return point != null && (point.x >= box.minX && point.x <= box.maxX && point.z >= box.minZ && point.z <= box.maxZ);
   }

   public static Vec3d clampToBox(Vec3d point, Box box) {
      double clampedX = MathHelper.clamp(point.x, box.minX, box.maxX);
      double clampedY = MathHelper.clamp(point.y, box.minY, box.maxY);
      double clampedZ = MathHelper.clamp(point.z, box.minZ, box.maxZ);
      return new Vec3d(clampedX, clampedY, clampedZ);
   }

   public static boolean isWithinYzBounds(Box box, Vec3d point) {
      return point != null && (point.y >= box.minY && point.y <= box.maxY && point.z >= box.minZ && point.z <= box.maxZ);
   }

   public static Vec3d intersectPlaneX(Vec3d segmentStart, Vec3d segmentEnd, double planeX) {
      double deltaX = segmentEnd.x - segmentStart.x;
      double deltaY = segmentEnd.y - segmentStart.y;
      double deltaZ = segmentEnd.z - segmentStart.z;
      if (deltaX * deltaX < 1.0E-7F) {
         return null;
      } else {
         double segmentFraction = (planeX - segmentStart.x) / deltaX;
         return segmentFraction >= 0.0 && segmentFraction <= 1.0 ? new Vec3d(segmentStart.x + deltaX * segmentFraction, segmentStart.y + deltaY * segmentFraction, segmentStart.z + deltaZ * segmentFraction) : null;
      }
   }
}
