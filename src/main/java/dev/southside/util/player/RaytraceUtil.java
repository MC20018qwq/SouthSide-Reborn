package dev.southside.util.player;

import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.List;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class RaytraceUtil implements MinecraftInstance {
   public static boolean all(World world, PlayerEntity playerEntity, Rotation rotation, Direction direction, BlockPos blockPos, boolean flag) {
      BlockRaycastUtil.getAnchorMarker();
      Vec3d cameraPosVec = playerEntity.getCameraPosVec(1.0F);
      float pitch = rotation.getPitch();
      float yaw = rotation.getYaw();
      float f = (float)Math.toRadians((double)(-yaw - 180.0F));
      float f2 = (float)Math.toRadians((double)(-pitch));
      float f3 = MathHelper.cos(f2) * MathHelper.sin(f);
      float f4 = MathHelper.sin(f2);
      float f5 = MathHelper.cos(f2) * MathHelper.cos(f);
      Vec3d vec3d = new Vec3d((double)f3, (double)f4, (double)f5).normalize();
      Vec3d vec3d2 = cameraPosVec.add(vec3d.multiply(4.5));
      BlockHitResult blockHitResult = world.raycast(new RaycastContext(cameraPosVec, vec3d2, ShapeType.OUTLINE, FluidHandling.NONE, playerEntity));
      if (blockHitResult == null || blockHitResult.getType() != Type.BLOCK) {
         return false;
      } else if (!blockHitResult.getBlockPos().equals(blockPos)) {
         return false;
      } else {
         boolean flag2;
         if (flag && !blockHitResult.getSide().equals(direction)) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         return flag2;
      }
   }

   public static HitResult raycastFromRotation(Rotation rotation, double d, float f, Entity entity, boolean flag, float f2, float f3) {
      BlockRaycastUtil.getAnchorMarker();
      if (entity != null && client.world != null) {
         float pitch = rotation.getPitch();
         float yaw = rotation.getYaw();
         Entity entity2 = entity;
         Vec3d cameraPosVec = entity2.getCameraPosVec(f3);
         float f4 = yaw * (float) (Math.PI / 180.0);
         float f5 = -pitch * (float) (Math.PI / 180.0);
         float f6 = MathHelper.cos(f5);
         float f7 = MathHelper.sin(f5);
         float f8 = MathHelper.cos(f4);
         float f9 = MathHelper.sin(f4);
         Vec3d vec3d = new Vec3d((double)(f7 * f8), (double)(-f9), (double)(f6 * f8));
         Vec3d vec3d2 = cameraPosVec.add(vec3d.x * d, vec3d.y * d, vec3d.z * d);
         HitResult hitResult = entity2.getWorld().raycast(new RaycastContext(cameraPosVec, vec3d2, ShapeType.OUTLINE, FluidHandling.NONE, entity2));
         double d2 = d;
         Vec3d cameraPosVec2 = entity.getCameraPosVec(f3);
         if (hitResult != null && hitResult.getType() == Type.BLOCK && !flag) {
            d2 = hitResult.getPos().distanceTo(cameraPosVec2);
         }

         float yaw2 = rotation.getYaw();
         float pitch2 = rotation.getPitch();
         float f10 = yaw2 * (float) (Math.PI / 180.0);
         float f11 = -pitch2 * (float) (Math.PI / 180.0);
         float f12 = MathHelper.cos(f11);
         float f13 = MathHelper.sin(f11);
         float f14 = MathHelper.cos(f10);
         float f15 = MathHelper.sin(f10);
         Vec3d vec3d3 = new Vec3d((double)(f13 * f14), (double)(-f15), (double)(f12 * f14));
         Vec3d vec3d4 = cameraPosVec2.add(vec3d3.x * d, vec3d3.y * d, vec3d3.z * d);
         Entity entity3 = null;
         Vec3d vec3d5 = null;
         float f16 = 1.0F;
         List<Entity> entities = client.world
            .getOtherEntities(
               entity,
               entity.getBoundingBox().stretch(vec3d3.x * d, vec3d3.y * d, vec3d3.z * d).expand(1.0),
               EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR.and(Entity::canHit)
            );
         double d3 = d2;

         for (Entity entity4 : entities) {
            if (!entity4.getUuid().equals(client.player.getUuid())) {
               float f17 = entity4.getTargetingMargin() + f;
               Box box = entity4.getBoundingBox().expand((double)f17);
               if (f2 != 0.0F) {
                  box = box.offset(
                     (entity4.getX() - entity4.prevX) * (double)f2, (entity4.getY() - entity4.prevY) * (double)f2, (entity4.getZ() - entity4.prevZ) * (double)f2
                  );
               }

               Optional optional = box.raycast(cameraPosVec2, vec3d4);
               BlockHitResult blockHitResult = null;
               if (optional.isPresent()) {
                  Vec3d vec3d6 = (Vec3d)optional.get();
                  blockHitResult = new BlockHitResult(vec3d6, Direction.getFacing(vec3d3.x, vec3d3.y, vec3d3.z), BlockPos.ofFloored(vec3d6), false);
               }

               if (box.contains(cameraPosVec2)) {
                  if (d3 >= 0.0) {
                     entity3 = entity4;
                     Vec3d vec3d7;
                     if (blockHitResult == null) {
                        vec3d7 = cameraPosVec2;
                     } else {
                        vec3d7 = blockHitResult.getPos();
                     }

                     vec3d5 = vec3d7;
                     d3 = 0.0;
                  }
               } else if (blockHitResult != null) {
                  double d4 = cameraPosVec2.distanceTo(blockHitResult.getPos());
                  if (d4 < d3 || d3 == 0.0) {
                     entity3 = entity4;
                     vec3d5 = blockHitResult.getPos();
                     d3 = d4;
                  }
               }
            }
         }

         if (entity3 != null && (d3 < d2 || hitResult == null)) {
            hitResult = new EntityHitResult(entity3, vec3d5);
         }

         return (HitResult)hitResult;
      } else {
         return null;
      }
   }

   public static BlockHitResult raycastBlockFromRotation(double d, Rotation rotation, BlockPos blockPos, BlockState blockState) {
      Entity cameraEntity = client.cameraEntity;
      if (cameraEntity == null) {
         return null;
      } else {
         Vec3d eyePos = cameraEntity.getEyePos();
         float f = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
         float f2 = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
         Rotation.getMarker();
         float f3 = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
         float f4 = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
         Vec3d vec3d = new Vec3d((double)(f2 * f3), (double)(-f4), (double)(f * f3));
         Vec3d vec3d2 = eyePos.add(vec3d.x * d, vec3d.y * d, vec3d.z * d);
         return client.world.raycastBlock(eyePos, vec3d2, blockPos, blockState.getOutlineShape(client.world, blockPos, ShapeContext.of(client.player)), blockState);
      }
   }

   public static boolean isAttackableTarget(Entity entity, Entity entity2) {
      boolean flag;
      if (entity2 != entity && EntityPredicates.EXCEPT_SPECTATOR.test(entity2) && entity2.canHit()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static HitResult raycastEntitiesFromPlayer(Rotation rotation, double d) {
      float f = 0.0F;
      Rotation rotation2 = rotation;
      return all(rotation2, d, f, client.player);
   }

   public static boolean hasLineOfSight(Entity entity, Entity entity2, Rotation rotation, double d, double d2) {
      BlockRaycastUtil.getAnchorMarker();
      Vec3d eyePos = entity.getEyePos();
      float f = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
      float f2 = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
      Rotation.getMarker();
      float f3 = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
      float f4 = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
      Vec3d vec3d = new Vec3d((double)(f2 * f3), (double)(-f4), (double)(f * f3));
      double d3 = d * d;
      double d4 = d2 * d2;
      Vec3d vec3d2 = eyePos.add(vec3d.x * d, vec3d.y * d, vec3d.z * d);
      Box box = entity.getBoundingBox().stretch(vec3d.multiply(d)).expand(1.0, 1.0, 1.0);
      EntityHitResult entityHitResult = ProjectileUtil.raycast(entity, eyePos, vec3d2, box, var1x -> isSpecificEntityHittable(entity2, var1x), d3);
      if (entityHitResult == null) {
         return false;
      } else {
         double d5 = eyePos.squaredDistanceTo(entityHitResult.getPos());
         if (d5 <= d3) {
            Vec3d pos = entityHitResult.getPos();
            Vec3d vec3d3 = eyePos;
            Vec3d vec3d4 = pos;
            boolean flag;
            if (client.world.raycast(new RaycastContext(vec3d3, vec3d4, ShapeType.OUTLINE, FluidHandling.NONE, client.player)).getType() == Type.MISS) {
               flag = true;
            } else {
               flag = false;
            }

            if (flag) {
               return true;
            }
         }

         return d5 <= d4;
      }
   }

   public static HitResult raycastFromYawPitch(double d, float f, float f2) {
      if (client.player != null && client.world != null) {
         Vec3d cameraPosVec = client.player.getCameraPosVec(1.0F);
         Rotation rotation = new Rotation(f, f2);
         Rotation rotation2 = rotation;
         float f3 = (float)Math.cos((double)(-rotation2.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float f4 = (float)Math.sin((double)(-rotation2.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float f5 = (float)(-Math.cos((double)(-rotation2.getPitch() * (float) (Math.PI / 180.0))));
         float f6 = (float)Math.sin((double)(-rotation2.getPitch() * (float) (Math.PI / 180.0)));
         Vec3d vec3d = new Vec3d((double)(f4 * f5), (double)f6, (double)(f3 * f5));
         Vec3d vec3d2 = cameraPosVec.add(vec3d.x * d, vec3d.y * d, vec3d.z * d);
         return client.world.raycast(new RaycastContext(cameraPosVec, vec3d2, ShapeType.OUTLINE, FluidHandling.NONE, client.player));
      } else {
         return null;
      }
   }

   public static BlockHitResult raycastBlock(Vec3d vec3d, Vec3d vec3d2) {
      BlockHitResult blockHitResult = client.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.COLLIDER, FluidHandling.ANY, client.player));
      return blockHitResult != null && blockHitResult.getType() == Type.BLOCK ? blockHitResult : null;
   }

   public static HitResult all(Rotation rotation, double d, float f, Entity entity) {
      if (entity != null && client.world != null) {
         float tickDelta = client.getRenderTickCounter().getTickDelta(false);
         Vec3d cameraPosVec = entity.getCameraPosVec(tickDelta);
         Rotation rotation2 = rotation;
         float f2 = (float)Math.cos((double)(-rotation2.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float f3 = (float)Math.sin((double)(-rotation2.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float f4 = (float)(-Math.cos((double)(-rotation2.getPitch() * (float) (Math.PI / 180.0))));
         float f5 = (float)Math.sin((double)(-rotation2.getPitch() * (float) (Math.PI / 180.0)));
         Vec3d vec3d = new Vec3d((double)(f3 * f4), (double)f5, (double)(f2 * f4));
         Vec3d vec3d2 = cameraPosVec.add(vec3d.x * d, vec3d.y * d, vec3d.z * d);
         double d2 = d + (double)f;
         Box box = new Box(cameraPosVec.x - d2, cameraPosVec.y - d2, cameraPosVec.z - d2, cameraPosVec.x + d2, cameraPosVec.y + d2, cameraPosVec.z + d2);
         List<Entity> entities = client.world.getEntitiesByClass(Entity.class, box, var1x -> isAttackableTarget(entity, var1x));
         Entity entity2 = null;
         Vec3d vec3d3 = null;
         double d3 = d * d;

         for (Entity entity3 : entities) {
            Box box2 = entity3.getBoundingBox().expand((double)f);
            Optional optional = box2.raycast(cameraPosVec, vec3d2);
            if (optional.isPresent()) {
               Vec3d vec3d4 = (Vec3d)optional.get();
               double d4 = cameraPosVec.squaredDistanceTo(vec3d4);
               if (d4 < d3) {
                  d3 = d4;
                  entity2 = entity3;
                  vec3d3 = vec3d4;
               }
            }
         }

         return (HitResult)(entity2 != null
            ? new EntityHitResult(entity2, vec3d3)
            : client.world.raycast(new RaycastContext(cameraPosVec, vec3d2, ShapeType.OUTLINE, FluidHandling.NONE, entity)));
      } else {
         return null;
      }
   }

   public static boolean isSpecificEntityHittable(Entity entity, Entity entity2) {
      boolean flag;
      if (!entity2.isSpectator() && entity2.canHit() && entity2 == entity) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Vec3d getRotationVector(float f, float f2) {
      float f3 = f * (float) (Math.PI / 180.0);
      float f4 = -f2 * (float) (Math.PI / 180.0);
      float f5 = MathHelper.cos(f4);
      float f6 = MathHelper.sin(f4);
      float f7 = MathHelper.cos(f3);
      float f8 = MathHelper.sin(f3);
      return new Vec3d((double)(f6 * f7), (double)(-f8), (double)(f5 * f7));
   }

   public static boolean raycastHitsBlockFace(Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos, Direction direction, Double doubleValue) {
      BlockHitResult blockHitResult = client.world.raycast(new RaycastContext(vec3d, vec3d2, ShapeType.OUTLINE, FluidHandling.NONE, client.player));
      if (blockHitResult.getType() == Type.BLOCK && (direction == null || blockHitResult.getSide() == direction)) {
         return doubleValue != null && blockHitResult.getPos().squaredDistanceTo(vec3d) > doubleValue * doubleValue ? false : blockHitResult.getBlockPos().equals(blockPos);
      } else {
         return false;
      }
   }

   public static boolean isHittable(Entity entity) {
      boolean flag;
      if (!entity.isSpectator() && entity.canHit()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @FunctionalInterface
   public interface BooleanCondition {
      boolean getAsBoolean();
   }
}
