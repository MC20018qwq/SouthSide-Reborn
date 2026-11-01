package dev.southside.utils;

import dev.southside.utils.types.Rotation;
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

public final class TrajectoryUtil implements MinecraftInstance {
   private static final int HISTORY_LENGTH = 5;
   private static final double GROUND_DRAG = 0.91;
   private static final double FALL_GRAVITY = 0.08;
   private static final Map<UUID, ArrayDeque<Vec3d>> positionHistory = new HashMap<>();

   private TrajectoryUtil() {
   }

   public static void clearHistory() {
      positionHistory.clear();
   }

   public static Rotation getRotationTo(Vec3d target) {
      double playerX = client.player.getX();
      double eyeY = client.player.getY() + client.player.getEyeHeight(client.player.getPose());
      double playerZ = client.player.getZ();
      double deltaX = target.x - playerX;
      double deltaZ = target.z - playerZ;
      double deltaY = target.y + 1.0 - eyeY;
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float) (Math.atan2(deltaZ, deltaX) * 180.0 / Math.PI) - 90.0F;
      float shotDistance = (float) horizontalDistance;
      float shotHeight = (float) deltaY;
      float launchSpeed = 1.0F;
      float gravity = 0.006F;
      float discriminant = launchSpeed * launchSpeed * launchSpeed * launchSpeed
         - gravity * (gravity * shotDistance * shotDistance + 2.0F * shotHeight * launchSpeed * launchSpeed);
      float pitch = -(float) Math.toDegrees(Math.atan(
         (launchSpeed * launchSpeed - Math.sqrt(discriminant)) / (gravity * shotDistance)));
      if (Float.isNaN(pitch)) {
         pitch = (float) (-Math.atan2(deltaY, horizontalDistance) * 180.0 / Math.PI);
      }

      return new Rotation(yaw, pitch);
   }

   public static void removeHistory(UUID entityId) {
      positionHistory.remove(entityId);
   }

   public static Vec3d getVelocity(LivingEntity entity) {
      ArrayDeque<Vec3d> history = positionHistory.get(entity.getUuid());
      if (history != null && history.size() >= 2) {
         Vec3d first = history.peekFirst();
         Vec3d last = history.peekLast();
         int intervals = history.size() - 1;
         return new Vec3d((last.x - first.x) / intervals, (last.y - first.y) / intervals, (last.z - first.z) / intervals);
      }
      return new Vec3d(entity.getX() - entity.prevX, entity.getY() - entity.prevY, entity.getZ() - entity.prevZ);
   }

   public static Vec3d predictPosition(LivingEntity entity, int ticks, boolean checkWalls) {
      Vec3d velocity = getVelocity(entity);
      double x = entity.getX();
      double y = entity.getY();
      double z = entity.getZ();
      double velocityX = velocity.x;
      double velocityY = velocity.y;
      double velocityZ = velocity.z;
      boolean onGround = entity.isOnGround();

      for (int tick = 0; tick < ticks; tick++) {
         x += velocityX;
         z += velocityZ;
         if (onGround) {
            velocityX *= GROUND_DRAG;
            velocityZ *= GROUND_DRAG;
            if (velocityY <= 0.0) {
               velocityY = 0.0;
            }
         }

         y += velocityY;
         if (!onGround) {
            velocityY -= FALL_GRAVITY;
         }
      }

      Vec3d predicted = new Vec3d(x, y, z);
      if (checkWalls && client.world != null) {
         Vec3d start = entity.getPos().add(0.0, entity.getHeight() / 2.0, 0.0);
         Vec3d end = predicted.add(0.0, entity.getHeight() / 2.0, 0.0);
         BlockHitResult hit = client.world.raycast(new RaycastContext(start, end, ShapeType.COLLIDER, FluidHandling.NONE, client.player));
         if (hit.getType() == Type.BLOCK) {
            predicted = new Vec3d(hit.getPos().x, y, hit.getPos().z);
         }
      }

      return predicted;
   }

   public static void recordPosition(LivingEntity entity) {
      ArrayDeque<Vec3d> history = positionHistory.computeIfAbsent(entity.getUuid(), ignored -> new ArrayDeque<>());
      history.addLast(entity.getPos());
      while (history.size() > HISTORY_LENGTH) {
         history.removeFirst();
      }
   }
}
