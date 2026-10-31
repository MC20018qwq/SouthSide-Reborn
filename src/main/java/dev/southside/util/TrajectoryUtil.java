package dev.southside.util;

import dev.southside.util.math.Rotation;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class TrajectoryUtil implements MinecraftInstance {
   public static final double DOUBLE_VALUE = 1.5;
   public static final double DOUBLE_VALUE2 = 0.99;
   public static final double DOUBLE_VALUE3 = 0.91;
   public static final int INT_VALUE = 8;
   public static final int INT_VALUE2 = 5;
   public static final Map<UUID, ArrayDeque<Vec3d>> positionHistory = new HashMap<>();
   public static final long[] LONG_VALUE_ARRAY = new long[]{1445931336168515141L, -7720907015717488640L, 3915686401211284597L};
   public static final Integer[] INTEGER_ARRAY = new Integer[3];
   public static final Map<Object, Object[]> cipherCache = new HashMap<>(13);

   public static void clearHistory() {
      positionHistory.clear();
   }

   public static Rotation getRotationTo(Vec3d vec3d) {
      double x = client.player.getX();
      double d = client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose());
      double z = client.player.getZ();
      double d2 = vec3d.x - x;
      double d3 = vec3d.z - z;
      double d4 = vec3d.y + 1.0 - d;
      double d5 = Math.sqrt(d2 * d2 + d3 * d3);
      float f = (float)(Math.atan2(d3, d2) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)d5;
      float f3 = (float)d4;
      float f4 = 1.0F;
      float f5 = f3;
      float f6 = f2;
      float f7 = 0.006F;
      float f8 = f4 * f4 * f4 * f4 - f7 * (f7 * f6 * f6 + 2.0F * f5 * f4 * f4);
      float f9 = -((float)Math.toDegrees(Math.atan(((double)(f4 * f4) - Math.sqrt((double)f8)) / (double)(f7 * f6))));
      if (Float.isNaN(f9)) {
         f9 = (float)(-Math.atan2(d4, d5) * 180.0 / Math.PI);
      }

      return new Rotation(f, f9);
   }

   public static void removeHistory(UUID uuid) {
      positionHistory.remove(uuid);
   }

   public static Vec3d getVelocity(LivingEntity livingEntity) {
      ArrayDeque<Vec3d> vec3ds = positionHistory.get(livingEntity.getUuid());
      if (vec3ds != null && vec3ds.size() >= 2) {
         Vec3d vec3d = vec3ds.peekFirst();
         Vec3d vec3d2 = vec3ds.peekLast();
         int n = vec3ds.size() - 1;
         return new Vec3d((vec3d2.x - vec3d.x) / (double)n, (vec3d2.y - vec3d.y) / (double)n, (vec3d2.z - vec3d.z) / (double)n);
      } else {
         return new Vec3d(livingEntity.getX() - livingEntity.prevX, livingEntity.getY() - livingEntity.prevY, livingEntity.getZ() - livingEntity.prevZ);
      }
   }

   public static Vec3d predictPosition(LivingEntity livingEntity, int n, boolean flag) {
      Vec3d velocity = getVelocity(livingEntity);
      double x = livingEntity.getX();
      double y = livingEntity.getY();
      double z = livingEntity.getZ();
      double d = velocity.x;
      double d2 = velocity.y;
      double d3 = velocity.z;
      boolean onGround = livingEntity.isOnGround();

      for (int i = 0; i < n; i++) {
         x += d;
         z += d3;
         if (onGround) {
            d *= 0.91;
            d3 *= 0.91;
            if (d2 <= 0.0) {
               d2 = 0.0;
            }
         }

         y += d2;
         if (!onGround) {
            d2 -= 0.08;
         }
      }

      Vec3d vec3d = new Vec3d(x, y, z);
      if (flag && client.world != null) {
         Vec3d vec3d2 = livingEntity.getPos().add(0.0, (double)livingEntity.getHeight() / 2.0, 0.0);
         Vec3d vec3d3 = vec3d.add(0.0, (double)livingEntity.getHeight() / 2.0, 0.0);
         BlockHitResult blockHitResult = client.world.raycast(new RaycastContext(vec3d2, vec3d3, ShapeType.COLLIDER, FluidHandling.NONE, client.player));
         if (blockHitResult.getType() == Type.BLOCK) {
            vec3d = new Vec3d(blockHitResult.getPos().x, y, blockHitResult.getPos().z);
         }
      }

      return vec3d;
   }

   public static ArrayDeque createHistory(UUID uuid) {
      return new ArrayDeque();
   }
}
