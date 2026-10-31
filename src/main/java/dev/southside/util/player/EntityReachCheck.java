package dev.southside.util.player;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class EntityReachCheck {
   public static double distanceToBox(PlayerEntity playerEntity, Entity entity) {
      Vec3d eyePos = playerEntity.getEyePos();
      Box boundingBox = entity.getBoundingBox();
      double d = eyePos.x;
      double d2 = eyePos.y;
      double d3 = eyePos.z;
      double minX = boundingBox.minX;
      double minY = boundingBox.minY;
      double minZ = boundingBox.minZ;
      double maxX = boundingBox.maxX;
      double maxY = boundingBox.maxY;
      double maxZ = boundingBox.maxZ;
      double d4 = Math.max(minX, Math.min(d, maxX));
      double d5 = Math.max(minY, Math.min(d2, maxY));
      double d6 = Math.max(minZ, Math.min(d3, maxZ));
      Vec3d vec3d2 = new Vec3d(d4, d5, d6);
      return eyePos.distanceTo(vec3d2);
   }
}
