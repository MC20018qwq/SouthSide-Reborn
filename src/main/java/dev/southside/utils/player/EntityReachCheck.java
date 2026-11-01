package dev.southside.utils.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EntityReachCheck {
   public static double distanceToBox(PlayerEntity player, Entity target) {
      Vec3d eyePos = player.getEyePos();
      Box targetBounds = target.getBoundingBox();
      double eyeX = eyePos.x;
      double eyeY = eyePos.y;
      double eyeZ = eyePos.z;
      double minX = targetBounds.minX;
      double minY = targetBounds.minY;
      double minZ = targetBounds.minZ;
      double maxX = targetBounds.maxX;
      double maxY = targetBounds.maxY;
      double maxZ = targetBounds.maxZ;
      double closestX = Math.max(minX, Math.min(eyeX, maxX));
      double closestY = Math.max(minY, Math.min(eyeY, maxY));
      double closestZ = Math.max(minZ, Math.min(eyeZ, maxZ));
      Vec3d closestPoint = new Vec3d(closestX, closestY, closestZ);
      return eyePos.distanceTo(closestPoint);
   }
}
