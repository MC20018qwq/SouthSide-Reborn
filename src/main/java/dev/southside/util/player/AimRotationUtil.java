package dev.southside.util.player;

import dev.southside.util.RandomUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.ArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public final class AimRotationUtil {
   public static float[] getRotationsTo(Vec3d origin, Vec3d target) {
      double deltaX = target.x - origin.x;
      double deltaY = target.y - origin.y;
      double deltaZ = target.z - origin.z;
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      yaw = MathHelper.wrapDegrees(yaw);
      return new float[]{yaw, pitch};
   }

   public static Vec3d getUpperBodyCenter(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      double centerX = (boundingBox.minX + boundingBox.maxX) * 0.5;
      double centerZ = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
      double sampleY = MathHelper.lerp(0.8, boundingBox.minY, boundingBox.maxY);
      return new Vec3d(centerX, sampleY, centerZ);
   }

   public static Rotation toRotation(AimRotationUtil.AimTarget aimTarget) {
      return new Rotation(aimTarget.targetYaw, aimTarget.pitch);
   }

   public static Vec3d clampToBox(Vec3d point, Box box) {
      double clampedX = MathHelper.clamp(point.x, box.minX, box.maxX);
      double clampedY = MathHelper.clamp(point.y, box.minY, box.maxY);
      double clampedZ = MathHelper.clamp(point.z, box.minZ, box.maxZ);
      return new Vec3d(clampedX, clampedY, clampedZ);
   }

   public static AimRotationUtil.AimTarget findBestRotation(ClientPlayerEntity player, Entity target, float tickDelta) {
      Vec3d eyePos = BlockRaycastUtil.eyePos;
      Box boundingBox = target.getBoundingBox();
      RandomUtil.getString();
      ArrayList<Vec3d> candidatePoints = new ArrayList(4);
      Vec3d closestPoint = clampToBox(eyePos, boundingBox);
      candidatePoints.add(closestPoint);
      Vec3d upperBodyCenter = getUpperBodyCenter(target);
      candidatePoints.add(upperBodyCenter);
      Vec3d center = getCenter(target);
      candidatePoints.add(center);
      Vec3d lowerBodyCenter = getLowerBodyCenter(target);
      candidatePoints.add(lowerBodyCenter);
      Vec3d selectedPoint = closestPoint;
      float selectedScore = Float.MAX_VALUE;
      boolean foundVisible = false;
      float currentYaw = player.getYaw(tickDelta);
      float currentPitch = player.getPitch(tickDelta);

      for (Vec3d candidatePoint : candidatePoints) {
         float[] candidateAngles = getRotationsTo(eyePos, candidatePoint);
         float candidateYaw = candidateAngles[0];
         float candidatePitch = candidateAngles[1];
         double maxReach = 3.0;
         float tracePitch = candidatePitch;
         float traceYaw = candidateYaw;
         Box traceBounds = target.getBoundingBox();
         boolean candidateVisible;
         if (traceBounds == null) {
            candidateVisible = false;
         } else {
            Vec3d traceOrigin = BlockRaycastUtil.eyePos;
            ClientWorld clientWorld = MinecraftClient.getInstance().world;
            Vec3d rayDirection = Vec3d.fromPolar(tracePitch, traceYaw).normalize();
            if (rayDirection.lengthSquared() < 1.0E-12) {
               candidateVisible = false;
            } else {
               double entityDistance = BlockRaycastUtil.rayIntersectsBox(traceOrigin, rayDirection, traceBounds);
               if (Double.isFinite(entityDistance) && !(entityDistance < 0.0) && !(entityDistance > maxReach)) {
                  ClientPlayerEntity tracePlayer = BlockRaycastUtil.minecraftClient.player;
                  World traceWorld = clientWorld;
                  double tracedEntityDistance = entityDistance;
                  Entity shapeEntity = tracePlayer;
                  int blockX = MathHelper.floor(traceOrigin.x);
                  int blockY = MathHelper.floor(traceOrigin.y);
                  int blockZ = MathHelper.floor(traceOrigin.z);
                  byte xStep;
                  if (rayDirection.x > 0.0) {
                     xStep = 1;
                  } else if (rayDirection.x < 0.0) {
                     xStep = -1;
                  } else {
                     xStep = 0;
                  }

                  byte voxelStepX = xStep;
                  byte yStep;
                  if (rayDirection.y > 0.0) {
                     yStep = 1;
                  } else if (rayDirection.y < 0.0) {
                     yStep = -1;
                  } else {
                     yStep = 0;
                  }

                  byte voxelStepY = yStep;
                  byte zStep;
                  if (rayDirection.z > 0.0) {
                     zStep = 1;
                  } else if (rayDirection.z < 0.0) {
                     zStep = -1;
                  } else {
                     zStep = 0;
                  }

                  byte voxelStepZ = zStep;
                  double directionX = rayDirection.x;
                  double originX = traceOrigin.x;
                  double firstBoundaryDistanceX;
                  if (xStep == 0) {
                     firstBoundaryDistanceX = Double.POSITIVE_INFINITY;
                  } else {
                     double boundaryX = xStep > 0 ? (double)(blockX + 1) : (double)blockX;

                     firstBoundaryDistanceX = (boundaryX - originX) / directionX;
                  }

                  double nextBoundaryDistanceX = firstBoundaryDistanceX;
                  double directionY = rayDirection.y;
                  double originY = traceOrigin.y;
                  double firstBoundaryDistanceY;
                  if (yStep == 0) {
                     firstBoundaryDistanceY = Double.POSITIVE_INFINITY;
                  } else {
                     double boundaryY = yStep > 0 ? (double)(blockY + 1) : (double)blockY;

                     firstBoundaryDistanceY = (boundaryY - originY) / directionY;
                  }

                  double nextBoundaryDistanceY = firstBoundaryDistanceY;
                  double directionZ = rayDirection.z;
                  double originZ = traceOrigin.z;
                  double firstBoundaryDistanceZ;
                  if (zStep == 0) {
                     firstBoundaryDistanceZ = Double.POSITIVE_INFINITY;
                  } else {
                     double boundaryZ = zStep > 0 ? (double)(blockZ + 1) : (double)blockZ;

                     firstBoundaryDistanceZ = (boundaryZ - originZ) / directionZ;
                  }

                  double nextBoundaryDistanceZ = firstBoundaryDistanceZ;
                  double stepDistanceX = xStep != 0 ? 1.0 / Math.abs(rayDirection.x) : Double.POSITIVE_INFINITY;

                  double voxelStepDistanceX = stepDistanceX;
                  double stepDistanceY = yStep != 0 ? 1.0 / Math.abs(rayDirection.y) : Double.POSITIVE_INFINITY;

                  double voxelStepDistanceY = stepDistanceY;
                  double stepDistanceZ = zStep != 0 ? 1.0 / Math.abs(rayDirection.z) : Double.POSITIVE_INFINITY;

                  double voxelStepDistanceZ = stepDistanceZ;
                  double traversalLimit = Math.min(entityDistance, maxReach);
                  boolean pathBlocked;
                  if (BlockRaycastUtil.isBlockOutlineBlockingRay(traceWorld, traceOrigin, rayDirection, new BlockPos(blockX, blockY, blockZ), entityDistance, shapeEntity)) {
                     pathBlocked = true;
                  } else {
                     label182: {
                        while (true) {
                           if (nextBoundaryDistanceX < nextBoundaryDistanceY) {
                              if (nextBoundaryDistanceX < nextBoundaryDistanceZ) {
                                 if (nextBoundaryDistanceX > traversalLimit) {
                                    break;
                                 }

                                 blockX += voxelStepX;
                                 if (BlockRaycastUtil.isBlockOutlineBlockingRay(traceWorld, traceOrigin, rayDirection, new BlockPos(blockX, blockY, blockZ), tracedEntityDistance, shapeEntity)) {
                                    pathBlocked = true;
                                    break label182;
                                 }

                                 nextBoundaryDistanceX += voxelStepDistanceX;
                              } else {
                                 if (nextBoundaryDistanceZ > traversalLimit) {
                                    break;
                                 }

                                 blockZ += voxelStepZ;
                                 if (BlockRaycastUtil.isBlockOutlineBlockingRay(traceWorld, traceOrigin, rayDirection, new BlockPos(blockX, blockY, blockZ), tracedEntityDistance, shapeEntity)) {
                                    pathBlocked = true;
                                    break label182;
                                 }

                                 nextBoundaryDistanceZ += voxelStepDistanceZ;
                              }
                           } else if (nextBoundaryDistanceY < nextBoundaryDistanceZ) {
                              if (nextBoundaryDistanceY > traversalLimit) {
                                 break;
                              }

                              blockY += voxelStepY;
                              if (BlockRaycastUtil.isBlockOutlineBlockingRay(traceWorld, traceOrigin, rayDirection, new BlockPos(blockX, blockY, blockZ), tracedEntityDistance, shapeEntity)) {
                                 pathBlocked = true;
                                 break label182;
                              }

                              nextBoundaryDistanceY += voxelStepDistanceY;
                           } else {
                              if (nextBoundaryDistanceZ > traversalLimit) {
                                 break;
                              }

                              blockZ += voxelStepZ;
                              if (BlockRaycastUtil.isBlockOutlineBlockingRay(traceWorld, traceOrigin, rayDirection, new BlockPos(blockX, blockY, blockZ), tracedEntityDistance, shapeEntity)) {
                                 pathBlocked = true;
                                 break label182;
                              }

                              nextBoundaryDistanceZ += voxelStepDistanceZ;
                           }
                        }

                        pathBlocked = false;
                     }
                  }

                  if (pathBlocked) {
                     candidateVisible = false;
                  } else {
                     candidateVisible = true;
                  }
               } else {
                  candidateVisible = false;
               }
            }
         }

         float candidateYawDifference = getYawDifference(currentYaw, candidateAngles[0]);
         float candidatePitchDifference = Math.abs(currentPitch - candidateAngles[1]);
         float candidateScore = candidateYawDifference + candidatePitchDifference;
         if (candidateVisible) {
            if (!foundVisible || candidateScore < selectedScore) {
               foundVisible = true;
               selectedScore = candidateScore;
               selectedPoint = candidatePoint;
            }
         } else if (!foundVisible && candidateScore < selectedScore) {
            selectedScore = candidateScore;
            selectedPoint = candidatePoint;
         }
      }

      float[] selectedAngles = getRotationsTo(eyePos, selectedPoint);
      float selectedYawDifference = getYawDifference(selectedAngles[0], currentYaw);
      float selectedPitchDifference = Math.abs(selectedAngles[1] - currentPitch);
      return new AimRotationUtil.AimTarget(selectedAngles[0], selectedAngles[1], selectedPoint, foundVisible, selectedYawDifference, selectedPitchDifference);
   }

   public static Vec3d getLowerBodyCenter(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      double centerX = (boundingBox.minX + boundingBox.maxX) * 0.5;
      double centerZ = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
      double sampleY = MathHelper.lerp(0.15, boundingBox.minY, boundingBox.maxY);
      return new Vec3d(centerX, sampleY, centerZ);
   }

   public static Vec3d getCenter(Entity entity) {
      Box boundingBox = entity.getBoundingBox();
      double centerX = (boundingBox.minX + boundingBox.maxX) * 0.5;
      double centerY = (boundingBox.minY + boundingBox.maxY) * 0.5;
      double centerZ = (boundingBox.minZ + boundingBox.maxZ) * 0.5;
      return new Vec3d(centerX, centerY, centerZ);
   }

   public static float getYawDifference(float firstYaw, float secondYaw) {
      return Math.abs(MathHelper.wrapDegrees(firstYaw - secondYaw));
   }

   public static final class AimTarget {
      public final float targetYaw;
      public final float pitch;
      public final Vec3d point;
      public final boolean visible;
      public final float yawDiff;
      public final float pitchDiff;

      public AimTarget(float targetYaw, float pitch, Vec3d point, boolean visible, float yawDiff, float pitchDiff) {
         this.targetYaw = targetYaw;
         this.pitch = pitch;
         this.point = point;
         this.visible = visible;
         this.yawDiff = yawDiff;
         this.pitchDiff = pitchDiff;
      }
   }
}
