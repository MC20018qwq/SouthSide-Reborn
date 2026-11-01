package dev.southside.utils.raytrace;

import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.types.Rotation;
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

public class RayCastUtils implements MinecraftInstance {

   public static BlockHitResult raycast(double distance, Rotation rotation, boolean includeFluids, float tickDelta) {
      Entity camera = client.cameraEntity;
      if (camera == null || client.player == null || client.world == null) {
         return null;
      }
      Vec3d start = client.player.getCameraPosVec(tickDelta);
      Vec3d direction = getRotationVector(rotation.pitch, rotation.yaw);
      Vec3d end = start.add(direction.x * distance, direction.y * distance, direction.z * distance);
      return client.world.raycast(new RaycastContext(start, end, ShapeType.OUTLINE, includeFluids ? FluidHandling.ANY : FluidHandling.NONE, camera));
   }
   public static boolean raycastMatchesBlock(World world, PlayerEntity player, Rotation rotation, Direction targetFace, BlockPos targetPos, boolean requireFace) {
      Vec3d origin = player.getCameraPosVec(1.0F);
      float pitch = rotation.getPitch();
      float yaw = rotation.getYaw();
      float shiftedYawRadians = (float)Math.toRadians((double)(-yaw - 180.0F));
      float negativePitchRadians = (float)Math.toRadians((double)(-pitch));
      float directionX = MathHelper.cos(negativePitchRadians) * MathHelper.sin(shiftedYawRadians);
      float directionY = MathHelper.sin(negativePitchRadians);
      float directionZ = MathHelper.cos(negativePitchRadians) * MathHelper.cos(shiftedYawRadians);
      Vec3d rayDirection = new Vec3d((double)directionX, (double)directionY, (double)directionZ).normalize();
      Vec3d end = origin.add(rayDirection.multiply(4.5));
      BlockHitResult hit = world.raycast(new RaycastContext(origin, end, ShapeType.OUTLINE, FluidHandling.NONE, player));
      if (hit == null || hit.getType() != Type.BLOCK) {
         return false;
      } else if (!hit.getBlockPos().equals(targetPos)) {
         return false;
      } else {
         return (!requireFace || hit.getSide().equals(targetFace));
      }
   }

   public static HitResult raycastFromRotation(Rotation rotation, double maxDistance, float extraMargin, Entity viewEntity, boolean ignoreBlockLimit, float predictionFactor, float tickDelta) {
      if (viewEntity != null && client.world != null) {
         float pitch = rotation.getPitch();
         float yaw = rotation.getYaw();
         Vec3d blockTraceOrigin = viewEntity.getCameraPosVec(tickDelta);
         float yawRadians = yaw * (float) (Math.PI / 180.0);
         float negativePitchRadians = -pitch * (float) (Math.PI / 180.0);
         float pitchCos = MathHelper.cos(negativePitchRadians);
         float pitchSin = MathHelper.sin(negativePitchRadians);
         float yawCos = MathHelper.cos(yawRadians);
         float yawSin = MathHelper.sin(yawRadians);
         Vec3d blockTraceDirection = new Vec3d((double)(pitchSin * yawCos), (double)(-yawSin), (double)(pitchCos * yawCos));
         Vec3d blockTraceEnd = blockTraceOrigin.add(blockTraceDirection.x * maxDistance, blockTraceDirection.y * maxDistance, blockTraceDirection.z * maxDistance);
         HitResult hitResult = viewEntity.getWorld().raycast(new RaycastContext(blockTraceOrigin, blockTraceEnd, ShapeType.OUTLINE, FluidHandling.NONE, viewEntity));
         double entityDistanceLimit = maxDistance;
         Vec3d entityTraceOrigin = viewEntity.getCameraPosVec(tickDelta);
         if (hitResult != null && hitResult.getType() == Type.BLOCK && !ignoreBlockLimit) {
            entityDistanceLimit = hitResult.getPos().distanceTo(entityTraceOrigin);
         }

         float entityYaw = rotation.getYaw();
         float entityPitch = rotation.getPitch();
         float entityYawRadians = entityYaw * (float) (Math.PI / 180.0);
         float negativeEntityPitchRadians = -entityPitch * (float) (Math.PI / 180.0);
         float entityPitchCos = MathHelper.cos(negativeEntityPitchRadians);
         float entityPitchSin = MathHelper.sin(negativeEntityPitchRadians);
         float entityYawCos = MathHelper.cos(entityYawRadians);
         float entityYawSin = MathHelper.sin(entityYawRadians);
         Vec3d entityTraceDirection = new Vec3d((double)(entityPitchSin * entityYawCos), (double)(-entityYawSin), (double)(entityPitchCos * entityYawCos));
         Vec3d entityTraceEnd = entityTraceOrigin.add(entityTraceDirection.x * maxDistance, entityTraceDirection.y * maxDistance, entityTraceDirection.z * maxDistance);
         Entity selectedEntity = null;
         Vec3d selectedPoint = null;
         List<Entity> entities = client.world
            .getOtherEntities(
               viewEntity,
               viewEntity.getBoundingBox().stretch(entityTraceDirection.x * maxDistance, entityTraceDirection.y * maxDistance, entityTraceDirection.z * maxDistance).expand(1.0),
               EntityPredicates.EXCEPT_CREATIVE_OR_SPECTATOR.and(Entity::canHit)
            );
         double selectedDistance = entityDistanceLimit;

         for (Entity candidate : entities) {
            if (!candidate.getUuid().equals(client.player.getUuid())) {
               float expandedMargin = candidate.getTargetingMargin() + extraMargin;
               Box candidateBounds = candidate.getBoundingBox().expand((double)expandedMargin);
               if (predictionFactor != 0.0F) {
                  candidateBounds = candidateBounds.offset(
                     (candidate.getX() - candidate.prevX) * (double)predictionFactor, (candidate.getY() - candidate.prevY) * (double)predictionFactor, (candidate.getZ() - candidate.prevZ) * (double)predictionFactor
                  );
               }

               Optional intersection = candidateBounds.raycast(entityTraceOrigin, entityTraceEnd);
               BlockHitResult candidateHit = null;
               if (intersection.isPresent()) {
                  Vec3d intersectionPoint = (Vec3d)intersection.get();
                  candidateHit = new BlockHitResult(intersectionPoint, Direction.getFacing(entityTraceDirection.x, entityTraceDirection.y, entityTraceDirection.z), BlockPos.ofFloored(intersectionPoint), false);
               }

               if (candidateBounds.contains(entityTraceOrigin)) {
                  if (selectedDistance >= 0.0) {
                     selectedEntity = candidate;
                     Vec3d insideHitPoint = candidateHit == null ? entityTraceOrigin : candidateHit.getPos();

                     selectedPoint = insideHitPoint;
                     selectedDistance = 0.0;
                  }
               } else if (candidateHit != null) {
                  double candidateDistance = entityTraceOrigin.distanceTo(candidateHit.getPos());
                  if (candidateDistance < selectedDistance || selectedDistance == 0.0) {
                     selectedEntity = candidate;
                     selectedPoint = candidateHit.getPos();
                     selectedDistance = candidateDistance;
                  }
               }
            }
         }

         if (selectedEntity != null && (selectedDistance < entityDistanceLimit || hitResult == null)) {
            hitResult = new EntityHitResult(selectedEntity, selectedPoint);
         }

         return (HitResult)hitResult;
      } else {
         return null;
      }
   }

   public static BlockHitResult raycastBlockFromRotation(double maxDistance, Rotation rotation, BlockPos position, BlockState blockState) {
      Entity cameraEntity = client.cameraEntity;
      if (cameraEntity == null) {
         return null;
      } else {
         Vec3d eyePos = cameraEntity.getEyePos();
         float negativeYawCos = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
         float negativeYawSin = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
         float pitchCos = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
         float pitchSin = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
         Vec3d rayDirection = new Vec3d((double)(negativeYawSin * pitchCos), (double)(-pitchSin), (double)(negativeYawCos * pitchCos));
         Vec3d end = eyePos.add(rayDirection.x * maxDistance, rayDirection.y * maxDistance, rayDirection.z * maxDistance);
         return client.world.raycastBlock(eyePos, end, position, blockState.getOutlineShape(client.world, position, ShapeContext.of(client.player)), blockState);
      }
   }

   public static boolean isAttackableTarget(Entity excludedEntity, Entity candidate) {
      return candidate != excludedEntity && EntityPredicates.EXCEPT_SPECTATOR.test(candidate) && candidate.canHit();
   }

   public static HitResult raycastEntitiesFromPlayer(Rotation rotation, double maxDistance) {
      float extraMargin = 0.0F;
      return raycastEntitiesOrBlock(rotation, maxDistance, extraMargin, client.player);
   }

   public static boolean hasLineOfSight(Entity sourceEntity, Entity target, Rotation rotation, double maxDistance, double fallbackDistance) {
      Vec3d eyePos = sourceEntity.getEyePos();
      float negativeYawCos = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
      float negativeYawSin = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
      float pitchCos = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
      float pitchSin = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
      Vec3d rayDirection = new Vec3d((double)(negativeYawSin * pitchCos), (double)(-pitchSin), (double)(negativeYawCos * pitchCos));
      double maxDistanceSquared = maxDistance * maxDistance;
      double fallbackDistanceSquared = fallbackDistance * fallbackDistance;
      Vec3d end = eyePos.add(rayDirection.x * maxDistance, rayDirection.y * maxDistance, rayDirection.z * maxDistance);
      Box searchBounds = sourceEntity.getBoundingBox().stretch(rayDirection.multiply(maxDistance)).expand(1.0, 1.0, 1.0);
      EntityHitResult hit = ProjectileUtil.raycast(sourceEntity, eyePos, end, searchBounds, candidate -> isSpecificEntityHittable(target, candidate), maxDistanceSquared);
      if (hit == null) {
         return false;
      } else {
         double hitDistanceSquared = eyePos.squaredDistanceTo(hit.getPos());
         if (hitDistanceSquared <= maxDistanceSquared) {
            Vec3d hitPoint = hit.getPos();
            boolean unobstructed = client.world.raycast(new RaycastContext(eyePos, hitPoint, ShapeType.OUTLINE, FluidHandling.NONE, client.player)).getType() == Type.MISS;

            if (unobstructed) {
               return true;
            }
         }

         return hitDistanceSquared <= fallbackDistanceSquared;
      }
   }

   public static HitResult raycastFromYawPitch(double maxDistance, float yaw, float pitch) {
      if (client.player != null && client.world != null) {
         Vec3d origin = client.player.getCameraPosVec(1.0F);
         Rotation rotation = new Rotation(yaw, pitch);
         float shiftedYawCos = (float)Math.cos((double)(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float shiftedYawSin = (float)Math.sin((double)(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float negativePitchCos = (float)(-Math.cos((double)(-rotation.getPitch() * (float) (Math.PI / 180.0))));
         float pitchSin = (float)Math.sin((double)(-rotation.getPitch() * (float) (Math.PI / 180.0)));
         Vec3d rayDirection = new Vec3d((double)(shiftedYawSin * negativePitchCos), (double)pitchSin, (double)(shiftedYawCos * negativePitchCos));
         Vec3d end = origin.add(rayDirection.x * maxDistance, rayDirection.y * maxDistance, rayDirection.z * maxDistance);
         return client.world.raycast(new RaycastContext(origin, end, ShapeType.OUTLINE, FluidHandling.NONE, client.player));
      } else {
         return null;
      }
   }

   public static BlockHitResult raycastBlock(Vec3d origin, Vec3d end) {
      BlockHitResult hit = client.world.raycast(new RaycastContext(origin, end, ShapeType.COLLIDER, FluidHandling.ANY, client.player));
      return hit != null && hit.getType() == Type.BLOCK ? hit : null;
   }

   public static HitResult raycastEntitiesOrBlock(Rotation rotation, double maxDistance, float extraMargin, Entity viewEntity) {
      if (viewEntity != null && client.world != null) {
         float tickDelta = client.getRenderTickCounter().getTickDelta(false);
         Vec3d origin = viewEntity.getCameraPosVec(tickDelta);
         float shiftedYawCos = (float)Math.cos((double)(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float shiftedYawSin = (float)Math.sin((double)(-rotation.getYaw() * (float) (Math.PI / 180.0) - (float) Math.PI));
         float negativePitchCos = (float)(-Math.cos((double)(-rotation.getPitch() * (float) (Math.PI / 180.0))));
         float pitchSin = (float)Math.sin((double)(-rotation.getPitch() * (float) (Math.PI / 180.0)));
         Vec3d rayDirection = new Vec3d((double)(shiftedYawSin * negativePitchCos), (double)pitchSin, (double)(shiftedYawCos * negativePitchCos));
         Vec3d end = origin.add(rayDirection.x * maxDistance, rayDirection.y * maxDistance, rayDirection.z * maxDistance);
         double searchRadius = maxDistance + (double)extraMargin;
         Box searchBounds = new Box(origin.x - searchRadius, origin.y - searchRadius, origin.z - searchRadius, origin.x + searchRadius, origin.y + searchRadius, origin.z + searchRadius);
         List<Entity> entities = client.world.getEntitiesByClass(Entity.class, searchBounds, filteredEntity -> isAttackableTarget(viewEntity, filteredEntity));
         Entity selectedEntity = null;
         Vec3d selectedPoint = null;
         double selectedDistanceSquared = maxDistance * maxDistance;

         for (Entity candidate : entities) {
            Box candidateBounds = candidate.getBoundingBox().expand((double)extraMargin);
            Optional intersection = candidateBounds.raycast(origin, end);
            if (intersection.isPresent()) {
               Vec3d hitPoint = (Vec3d)intersection.get();
               double candidateDistanceSquared = origin.squaredDistanceTo(hitPoint);
               if (candidateDistanceSquared < selectedDistanceSquared) {
                  selectedDistanceSquared = candidateDistanceSquared;
                  selectedEntity = candidate;
                  selectedPoint = hitPoint;
               }
            }
         }

         return (HitResult)(selectedEntity != null
            ? new EntityHitResult(selectedEntity, selectedPoint)
            : client.world.raycast(new RaycastContext(origin, end, ShapeType.OUTLINE, FluidHandling.NONE, viewEntity)));
      } else {
         return null;
      }
   }

   public static boolean isSpecificEntityHittable(Entity target, Entity candidate) {
      return !candidate.isSpectator() && candidate.canHit() && candidate == target;
   }

   public static Vec3d getRotationVector(float pitch, float yaw) {
      float pitchRadians = pitch * (float) (Math.PI / 180.0);
      float negativeYawRadians = -yaw * (float) (Math.PI / 180.0);
      float yawCos = MathHelper.cos(negativeYawRadians);
      float yawSin = MathHelper.sin(negativeYawRadians);
      float pitchCos = MathHelper.cos(pitchRadians);
      float pitchSin = MathHelper.sin(pitchRadians);
      return new Vec3d((double)(yawSin * pitchCos), (double)(-pitchSin), (double)(yawCos * pitchCos));
   }

   public static boolean raycastHitsBlockFace(Vec3d origin, Vec3d end, BlockPos position, Direction face, Double maxDistance) {
      BlockHitResult hit = client.world.raycast(new RaycastContext(origin, end, ShapeType.OUTLINE, FluidHandling.NONE, client.player));
      if (hit.getType() == Type.BLOCK && (face == null || hit.getSide() == face)) {
         return maxDistance != null && hit.getPos().squaredDistanceTo(origin) > maxDistance * maxDistance ? false : hit.getBlockPos().equals(position);
      } else {
         return false;
      }
   }

   public static boolean isHittable(Entity entity) {
      return !entity.isSpectator() && entity.canHit();
   }

   @FunctionalInterface
   public interface BooleanCondition {
      boolean getAsBoolean();
   }
}
