package dev.southside.utils.rotation;

import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.player.AimPoint;
import dev.southside.utils.raytrace.RayCastUtils;

import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.ConnectionPacketEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.StrafeEvent;
import dev.southside.event.events.JumpEvent;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.math.RandomUtils;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.math.Vec2f;
import dev.southside.utils.math.Vec3;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Predicate;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

public class RotationUtils implements MinecraftInstance {
   public static Rotation rotation;
   public static Rotation lastRotation;
   public static Rotation serverRotation;
   public static MoveFixMode strafeFixMode;
   public static List<Pair> rotationList = new ArrayList<>();
   public static RotationEvent rotationEvent = new RotationEvent(false);
   public static ThreadLocalRandom random = ThreadLocalRandom.current();

   public static void choose() {
      if (client.player == null) {
         return;
      }
      if (lastRotation == null) {
         lastRotation = new Rotation(client.player.getYaw(), client.player.getPitch());
      }
      if (serverRotation == null) {
         serverRotation = new Rotation(client.player.getYaw(), client.player.getPitch());
      }
      rotationEvent.setDisableRotation(false);
      Southside.INSTANCE.getEventBus().call(rotationEvent);
      if (rotationList.isEmpty()) {
         setRotation(null);
      }
      rotation = rotationEvent.isDisableRotation() ? null : pickRotationByPriority(rotationList);
      rotationList.clear();
   }

   public static boolean accepted(int priority) {
      return priority >= rotationList.stream().mapToInt(candidate -> (Integer)candidate.getSecond()).max().orElse(Integer.MIN_VALUE);
   }

   public static void setRotation(Rotation angles, int priority) {
      rotationList.add(new Pair<>(angles, priority));
   }

   public static void setRotation(Rotation angles, int priority, MoveFixMode mode) {
      setRotation(angles, priority);
      strafeFixMode = mode;
   }

   public static void setRotation(Rotation angles) {
      setRotation(angles, Priority.Lower);
      strafeFixMode = Southside.INSTANCE.getModuleManager().getModuleByClass(StrafeFix.class).resolveMoveFixMode();
   }

   public static void setRotationDirectly(Rotation angles, MoveFixMode mode) {
      rotation = angles;
      strafeFixMode = mode;
   }

   public static double yawDiffDirectly(float yaw, float referenceYaw) {
      double difference = yaw - referenceYaw;
      return ((difference + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
   }

   public static double normalizeYawDiff(float yaw, float referenceYaw) {
      return Math.abs(yawDiffDirectly(yaw, referenceYaw));
   }

   public static float smooth(float difference, float limit) {
      return clampAngleOffset(difference, limit);
   }

   public static void applyYawToRenderState(PlayerEntityRenderState renderState, float tickDelta) {
      applyBodyYawToRenderState(renderState, tickDelta);
   }

   public static void applyYawToBlendArgs(Args args) {
      applyYawToBlendArgs2(args);
   }

   public static boolean isValidEntityTarget(Entity entity) {
      return !entity.isSpectator() && entity.isCollidable();
   }

   public static List<Vec3d> sampleBoxPoints(Box box) {
      ArrayList<Vec3d> points = new ArrayList<>();
      points.add(box.getCenter());
      points.add(new Vec3d(box.getCenter().x, box.maxY, box.getCenter().z));
      points.add(new Vec3d(box.getCenter().x, box.minY, box.getCenter().z));

      for (double cornerX : new double[]{box.minX, box.maxX}) {
         for (double cornerY : new double[]{box.minY, box.maxY}) {
            for (double cornerZ : new double[]{box.minZ, box.maxZ}) {
               points.add(new Vec3d(cornerX, cornerY, cornerZ));
            }
         }
      }

      for (int sampleIndex = 0; sampleIndex < 10; sampleIndex++) {
         double sampleX = box.minX + Math.random() * (box.maxX - box.minX);
         double sampleY = box.minY + Math.random() * (box.maxY - box.minY);
         double sampleZ = box.minZ + Math.random() * (box.maxZ - box.minZ);
         points.add(new Vec3d(sampleX, sampleY, sampleZ));
      }

      return points;
   }

   public static AimPoint findBestAimPoint(BlockPos targetBlock) {
      if (targetBlock == null) {
         return null;
      } else {
         AimPoint bestAimPoint = null;

         for (double sampleOffsetX = 0.1; sampleOffsetX < 0.9; sampleOffsetX += 0.1) {
            for (double sampleOffsetY = 0.1; sampleOffsetY < 0.9; sampleOffsetY += 0.1) {
               for (double sampleOffsetZ = 0.1; sampleOffsetZ < 0.9; sampleOffsetZ += 0.1) {
                  Vec3d eyePosition = new Vec3d(
                     client.player.getX(),
                     client.player.getBoundingBox().minY + (double)client.player.getEyeHeight(client.player.getPose()),
                     client.player.getZ()
                  );
                  Vec3d samplePosition = new Vec3d((double)targetBlock.getX() + sampleOffsetX, (double)targetBlock.getY() + sampleOffsetY, (double)targetBlock.getZ() + sampleOffsetZ);
                  double sampleDistance = eyePosition.distanceTo(samplePosition);
                  double deltaX = samplePosition.x - eyePosition.x;
                  double deltaY = samplePosition.y - eyePosition.y;
                  double deltaZ = samplePosition.z - eyePosition.z;
                  double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
                  Rotation sampleRotation = new Rotation(
                     MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F),
                     MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance))))
                  );
                  Rotation workingRotation = sampleRotation;
                  float samplePitch = workingRotation.pitch;
                  float sampleYaw = workingRotation.yaw;
                  float pitchRadians = samplePitch * (float) (Math.PI / 180.0);
                  float negativeYawRadians = -sampleYaw * (float) (Math.PI / 180.0);
                  float yawCos = MathHelper.cos(negativeYawRadians);
                  float yawSin = MathHelper.sin(negativeYawRadians);
                  float pitchCos = MathHelper.cos(pitchRadians);
                  float pitchSin = MathHelper.sin(pitchRadians);
                  Vec3d lookDirection = new Vec3d((double)(yawSin * pitchCos), (double)(-pitchSin), (double)(yawCos * pitchCos));
                  Vec3d rayEnd = eyePosition.add(lookDirection.x * sampleDistance, lookDirection.y * sampleDistance, lookDirection.z * sampleDistance);
                  BlockHitResult blockHit = client.world.raycast(new RaycastContext(eyePosition, rayEnd, ShapeType.COLLIDER, FluidHandling.NONE, client.player));
                  if (blockHit.getType() == Type.BLOCK) {
                     AimPoint candidateAimPoint = new AimPoint(samplePosition, sampleRotation);
                     if (bestAimPoint != null) {
                        Rotation candidateRotation = candidateAimPoint.rotation();
                        workingRotation = candidateRotation;
                        double candidateScore;
                        if (lastRotation == null) {
                           candidateScore = 0.0;
                        } else {
                           Rotation previousForCandidate = lastRotation;
                           Rotation candidateForScore = workingRotation;
                           float candidateYaw = candidateForScore.yaw;
                           float previousCandidatePitch = previousForCandidate.getPitch();
                           float copiedCandidateYaw = candidateYaw;
                           candidateScore = Math.hypot((double)(((copiedCandidateYaw - previousCandidatePitch) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(candidateForScore.pitch - previousForCandidate.getYaw()));
                        }

                        Rotation bestRotation = bestAimPoint.rotation();
                        Double boxedCandidateScore = candidateScore;
                        workingRotation = bestRotation;
                        double bestScore;
                        if (lastRotation == null) {
                           bestScore = 0.0;
                        } else {
                           Rotation previousForBest = lastRotation;
                           Rotation bestForScore = workingRotation;
                           float bestYaw = bestForScore.yaw;
                           float previousBestPitch = previousForBest.getPitch();
                           float copiedBestYaw = bestYaw;
                           bestScore = Math.hypot((double)(((copiedBestYaw - previousBestPitch) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(bestForScore.pitch - previousForBest.getYaw()));
                        }

                        Double boxedBestScore = bestScore;
                        if (!(boxedCandidateScore < boxedBestScore)) {
                           continue;
                        }
                     }

                     bestAimPoint = candidateAimPoint;
                  }
               }
            }
         }

         return bestAimPoint;
      }
   }

   public static Rotation getRotationToFace(BlockPos position, Direction face) {
      double targetX = (double)position.getX() + 0.5 + (double)face.getOffsetX() * 0.5;
      double targetY = (double)position.getY() + 0.5 + (double)face.getOffsetY() * 0.5;
      double targetZ = (double)position.getZ() + 0.5 + (double)face.getOffsetZ() * 0.5;
      double eyeX = client.player.getX();
      double eyeY = client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose());
      double eyeZ = client.player.getZ();
      double deltaX = targetX - eyeX;
      double deltaY = targetY - eyeY;
      double deltaZ = targetZ - eyeZ;
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      return new Rotation(yaw, pitch);
   }

   public static boolean hasPriority(int priority, Pair candidate) {
      return (Integer)candidate.getSecond() == priority;
   }

   public static Rotation getRotationSafely() {
      if (rotation != null) {
         return rotation;
      }
      ClientPlayerEntity player = client.player;
      return player == null ? new Rotation(0.0F, 0.0F) : new Rotation(player.getYaw(), player.getPitch());
   }

   public static Rotation getPlayerRotationToPoint(Vec3d target) {
      ClientPlayerEntity player = MinecraftClient.getInstance().player;
      if (player == null) {
         return new Rotation(0.0F, 0.0F);
      }
      Vec3d eyePosition = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
      Vec3d offset = target.subtract(eyePosition);
      double horizontalDistance = MathHelper.hypot(offset.x, offset.z);
      float yaw = (float)(MathHelper.atan2(offset.z, offset.x) * (180.0 / Math.PI)) - 90.0F;
      float pitch = (float)(-(MathHelper.atan2(offset.y, horizontalDistance) * (180.0 / Math.PI)));
      return new Rotation(yaw, pitch);
   }

   public static Rotation getRotationToEntity(Entity target) {
      if (target != null && client.player != null) {
         double deltaX = target.getX() - client.player.getX();
         double deltaZ = target.getZ() - client.player.getZ();
         double targetEyeHeight = (double)target.getEyeHeight(target.getPose());
         double playerEyeHeight = (double)client.player.getEyeHeight(client.player.getPose());
         double deltaY = target.getY() + targetEyeHeight * 0.9 - (client.player.getY() + playerEyeHeight);
         double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
         float targetYaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
         float targetPitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
         return new Rotation(
            client.player.getYaw() + MathHelper.wrapDegrees(targetYaw - client.player.getYaw()),
            client.player.getPitch() + MathHelper.wrapDegrees(targetPitch - client.player.getPitch())
         );
      } else {
         return null;
      }
   }

   public static Rotation getRotationToEntityPredictive(Entity target) {
      double targetDistance = (double)client.player.distanceTo(target);
      double predictedX = target.getX() + (target.getX() - target.lastRenderX) * targetDistance * 0.8;
      double predictedZ = target.getZ() + (target.getZ() - target.lastRenderZ) * targetDistance * 0.8;
      double deltaX = predictedX - client.player.getX();
      double deltaZ = predictedZ - client.player.getZ();
      double deltaY = target.getY() + 1.0 - (client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose()));
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)(Math.atan2(deltaZ, deltaX) * 180.0 / Math.PI) - 90.0F;
      float floatHorizontalDistance = (float)horizontalDistance;
      float floatDeltaY = (float)deltaY;
      float launchSpeed = 1.0F;
      float heightDelta = floatDeltaY;
      float horizontalRange = floatHorizontalDistance;
      float gravity = 0.006F;
      float discriminant = launchSpeed * launchSpeed * launchSpeed * launchSpeed - gravity * (gravity * horizontalRange * horizontalRange + 2.0F * heightDelta * launchSpeed * launchSpeed);
      float pitch = -((float)Math.toDegrees(Math.atan(((double)(launchSpeed * launchSpeed) - Math.sqrt((double)discriminant)) / (double)(gravity * horizontalRange))));
      return new Rotation(yaw, pitch);
   }

   public static double getDistanceToNearestPoint(Box box) {
      Vec3d eyePos = client.player.getEyePos();
      Vec3d nearestPoint = null;

      for (double fractionX = 0.0; fractionX <= 1.0; fractionX += 0.05) {
         for (double fractionY = 0.0; fractionY < 1.0; fractionY += 0.05) {
            for (double fractionZ = 0.0; fractionZ <= 1.0; fractionZ += 0.05) {
               Vec3d samplePoint = new Vec3d(
                  box.minX + (box.maxX - box.minX) * fractionX, box.minY + (box.maxY - box.minY) * fractionY, box.minZ + (box.maxZ - box.minZ) * fractionZ
               );
               double sampleDistanceSquared = eyePos.squaredDistanceTo(samplePoint);
               if (nearestPoint == null || eyePos.squaredDistanceTo(nearestPoint) > sampleDistanceSquared) {
                  nearestPoint = samplePoint;
               }
            }
         }
      }

      return nearestPoint.distanceTo(eyePos);
   }

   @Generated
   public static void setMoveFixMode(MoveFixMode moveFixMode) {
      strafeFixMode = moveFixMode;
   }

   public static Rotation getRotationToBlockFace(Vec3 blockOrigin, Direction face) {
      Vec3 faceTarget = new Vec3(
         blockOrigin.getX() + 0.5 + (double)face.getOffsetX() * 0.5,
         blockOrigin.getY() + 0.5 + (double)face.getOffsetY() * 0.5,
         blockOrigin.getZ() + 0.5 + (double)face.getOffsetZ() * 0.5
      );
      Vec3d pos = client.player.getPos();
      Double horizontalOffset = 0.0;
      float eyeHeight = 1.62F;
      if (client.player.isSleeping()) {
         eyeHeight = 0.2F;
      }

      if (client.player.isSneaking()) {
         eyeHeight -= 0.08F;
      }

      Float boxedEyeHeight = eyeHeight;
      Vec3d eyePosition = pos.add(horizontalOffset, (double)boxedEyeHeight.floatValue(), 0.0);
      Vec3 offset = faceTarget.subtract(new Vec3(eyePosition.x, eyePosition.y, eyePosition.z));
      return new Rotation(
         (float)(MathHelper.atan2(offset.getZ(), offset.getX()) * 180.0F / (float)Math.PI) - 90.0F,
         (float)(-(MathHelper.atan2(offset.getY(), Math.hypot(offset.getX(), offset.getZ())) * 180.0F / (float)Math.PI))
      );
   }

   public static double getAngleOffsetRadians(float baseYaw, double forward, double sideways) {
      float movementYaw = baseYaw;
      if (forward < 0.0) {
         movementYaw = baseYaw + 180.0F;
      }

      float strafeMultiplier = 1.0F;
      if (forward < 0.0) {
         strafeMultiplier = -0.5F;
      } else if (forward > 0.0) {
         strafeMultiplier = 0.5F;
      }

      if (sideways > 0.0) {
         movementYaw -= 90.0F * strafeMultiplier;
      }

      if (sideways < 0.0) {
         movementYaw += 90.0F * strafeMultiplier;
      }

      return Math.toRadians((double)movementYaw);
   }

   public static float[] getRotationToEntityCenter(Entity target) {
      double eyeX = client.player.getX();
      double eyeY = client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose());
      double eyeZ = client.player.getZ();
      double targetX = target.getX();
      double targetCenterY = target.getY() + (double)(target.getHeight() / 2.0F);
      double targetZ = target.getZ();
      double eyeMinusTargetX = eyeX - targetX;
      double eyeMinusTargetY = eyeY - targetCenterY;
      double eyeMinusTargetZ = eyeZ - targetZ;
      double horizontalDistance = Math.sqrt(Math.pow(eyeMinusTargetX, 2.0) + Math.pow(eyeMinusTargetZ, 2.0));
      double yaw = Math.toDegrees(Math.atan2(eyeMinusTargetZ, eyeMinusTargetX)) + 90.0;
      double polarAngle = Math.toDegrees(Math.atan2(horizontalDistance, eyeMinusTargetY));
      return new float[]{(float)yaw, (float)(90.0 - polarAngle)};
   }

   public static Vec2f getRotationVectorTo(Vec3d origin, Vec3d target) {
      double deltaX = target.x - origin.x;
      double deltaY = target.y - origin.y;
      double deltaZ = target.z - origin.z;
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      return new Vec2f(MathHelper.wrapDegrees(yaw), MathHelper.wrapDegrees(pitch));
   }

   public static void applyPitchToRenderState(PlayerEntityRenderState renderState, float tickDelta) {
      if (rotation != null && lastRotation != null) {
         renderState.pitch = MathHelper.lerpAngleDegrees(tickDelta, lastRotation.pitch, rotation.pitch);
      }
   }

   public static Vec3d getRandomPointOnBlockFace(BlockPos position, Direction face) {
      World world = client.player.getWorld();
      BlockState state = world.getBlockState(position);
      ShapeContext shapeContext = ShapeContext.of(client.player);
      VoxelShape sampleShape = state.getOutlineShape(world, position, shapeContext);
      if (sampleShape.isEmpty()) {
         sampleShape = state.getCollisionShape(world, position, shapeContext);
      }

      if (sampleShape.isEmpty()) {
         sampleShape = VoxelShapes.fullCube();
      }

      ArrayList<Box> shapeBoxes = new ArrayList<>(sampleShape.getBoundingBoxes());
      double shapeMinX = Double.POSITIVE_INFINITY;
      double shapeMaxX = Double.NEGATIVE_INFINITY;
      double shapeMinY = Double.POSITIVE_INFINITY;
      double shapeMaxY = Double.NEGATIVE_INFINITY;
      double shapeMinZ = Double.POSITIVE_INFINITY;
      double shapeMaxZ = Double.NEGATIVE_INFINITY;

      for (Box bounds : shapeBoxes) {
         if (bounds.minX < shapeMinX) {
            shapeMinX = bounds.minX;
         }

         if (bounds.maxX > shapeMaxX) {
            shapeMaxX = bounds.maxX;
         }

         if (bounds.minY < shapeMinY) {
            shapeMinY = bounds.minY;
         }

         if (bounds.maxY > shapeMaxY) {
            shapeMaxY = bounds.maxY;
         }

         if (bounds.minZ < shapeMinZ) {
            shapeMinZ = bounds.minZ;
         }

         if (bounds.maxZ > shapeMaxZ) {
            shapeMaxZ = bounds.maxZ;
         }
      }

      ArrayList<RotationUtils.WeightedBox> faceWeights = new ArrayList<>();

      for (Box candidateBounds : shapeBoxes) {
         switch (face) {
            case EAST:
               double eastPlaneX = candidateBounds.maxX;
               boolean isEastBoundary = Math.abs(eastPlaneX - shapeMaxX) <= 1.0E-7;

               if (isEastBoundary) {
                  double eastArea = (candidateBounds.maxY - candidateBounds.minY) * (candidateBounds.maxZ - candidateBounds.minZ);
                  if (eastArea > 0.0) {
                     faceWeights.add(new RotationUtils.WeightedBox(candidateBounds, eastArea));
                  }
               }
               break;
            case WEST:
               double westPlaneX = candidateBounds.minX;
               boolean isWestBoundary = Math.abs(westPlaneX - shapeMinX) <= 1.0E-7;

               if (isWestBoundary) {
                  double westArea = (candidateBounds.maxY - candidateBounds.minY) * (candidateBounds.maxZ - candidateBounds.minZ);
                  if (westArea > 0.0) {
                     faceWeights.add(new RotationUtils.WeightedBox(candidateBounds, westArea));
                  }
               }
               break;
            case UP:
               double topPlaneY = candidateBounds.maxY;
               boolean isTopBoundary = Math.abs(topPlaneY - shapeMaxY) <= 1.0E-7;

               if (isTopBoundary) {
                  double topArea = (candidateBounds.maxX - candidateBounds.minX) * (candidateBounds.maxZ - candidateBounds.minZ);
                  if (topArea > 0.0) {
                     faceWeights.add(new RotationUtils.WeightedBox(candidateBounds, topArea));
                  }
               }
               break;
            case DOWN:
               double bottomPlaneY = candidateBounds.minY;
               boolean isBottomBoundary = Math.abs(bottomPlaneY - shapeMinY) <= 1.0E-7;

               if (isBottomBoundary) {
                  double bottomArea = (candidateBounds.maxX - candidateBounds.minX) * (candidateBounds.maxZ - candidateBounds.minZ);
                  if (bottomArea > 0.0) {
                     faceWeights.add(new RotationUtils.WeightedBox(candidateBounds, bottomArea));
                  }
               }
               break;
            case SOUTH:
               double southPlaneZ = candidateBounds.maxZ;
               boolean isSouthBoundary = Math.abs(southPlaneZ - shapeMaxZ) <= 1.0E-7;

               if (isSouthBoundary) {
                  double southArea = (candidateBounds.maxX - candidateBounds.minX) * (candidateBounds.maxY - candidateBounds.minY);
                  if (southArea > 0.0) {
                     faceWeights.add(new RotationUtils.WeightedBox(candidateBounds, southArea));
                  }
               }
               break;
            case NORTH:
               double northPlaneZ = candidateBounds.minZ;
               boolean isNorthBoundary = Math.abs(northPlaneZ - shapeMinZ) <= 1.0E-7;

               if (isNorthBoundary) {
                  double northArea = (candidateBounds.maxX - candidateBounds.minX) * (candidateBounds.maxY - candidateBounds.minY);
                  if (northArea > 0.0) {
                     faceWeights.add(new RotationUtils.WeightedBox(candidateBounds, northArea));
                  }
               }
         }
      }

      if (faceWeights.isEmpty()) {
         for (Box fallbackBounds : shapeBoxes) {
            double fallbackArea = switch (face.getAxis()) {
               case X -> (fallbackBounds.maxY - fallbackBounds.minY) * (fallbackBounds.maxZ - fallbackBounds.minZ);
               case Y -> (fallbackBounds.maxX - fallbackBounds.minX) * (fallbackBounds.maxZ - fallbackBounds.minZ);
               default -> (fallbackBounds.maxX - fallbackBounds.minX) * (fallbackBounds.maxY - fallbackBounds.minY);
            };
            if (fallbackArea > 0.0) {
               faceWeights.add(new RotationUtils.WeightedBox(fallbackBounds, fallbackArea));
            }
         }
      }

      double totalArea = 0.0;

      for (RotationUtils.WeightedBox weightedFace : faceWeights) {
         totalArea += weightedFace.weight;
      }

      double remainingWeight = random.nextDouble() * totalArea;
      Box selectedBounds = null;

      for (RotationUtils.WeightedBox candidateFace : faceWeights) {
         remainingWeight -= candidateFace.weight;
         if (remainingWeight <= 0.0) {
            selectedBounds = candidateFace.box;
            break;
         }
      }

      if (selectedBounds == null) {
         selectedBounds = faceWeights.get(faceWeights.size() - 1).box;
      }

      double worldX = (double)position.getX();
      double worldY = (double)position.getY();
      double worldZ = (double)position.getZ();
      switch (face) {
         case EAST:
            double eastY = selectedBounds.minY + random.nextDouble() * (selectedBounds.maxY - selectedBounds.minY);
            double eastZ = selectedBounds.minZ + random.nextDouble() * (selectedBounds.maxZ - selectedBounds.minZ);
            worldX += selectedBounds.maxX;
            worldY += eastY;
            worldZ += eastZ;
            break;
         case WEST:
            double westY = selectedBounds.minY + random.nextDouble() * (selectedBounds.maxY - selectedBounds.minY);
            double westZ = selectedBounds.minZ + random.nextDouble() * (selectedBounds.maxZ - selectedBounds.minZ);
            worldX += selectedBounds.minX;
            worldY += westY;
            worldZ += westZ;
            break;
         case UP:
            double topX = selectedBounds.minX + random.nextDouble() * (selectedBounds.maxX - selectedBounds.minX);
            double topZ = selectedBounds.minZ + random.nextDouble() * (selectedBounds.maxZ - selectedBounds.minZ);
            worldX += topX;
            worldY += selectedBounds.maxY;
            worldZ += topZ;
            break;
         case DOWN:
            double bottomX = selectedBounds.minX + random.nextDouble() * (selectedBounds.maxX - selectedBounds.minX);
            double bottomZ = selectedBounds.minZ + random.nextDouble() * (selectedBounds.maxZ - selectedBounds.minZ);
            worldX += bottomX;
            worldY += selectedBounds.minY;
            worldZ += bottomZ;
            break;
         case SOUTH:
            double southX = selectedBounds.minX + random.nextDouble() * (selectedBounds.maxX - selectedBounds.minX);
            double southY = selectedBounds.minY + random.nextDouble() * (selectedBounds.maxY - selectedBounds.minY);
            worldX += southX;
            worldY += southY;
            worldZ += selectedBounds.maxZ;
            break;
         case NORTH:
            double northX = selectedBounds.minX + random.nextDouble() * (selectedBounds.maxX - selectedBounds.minX);
            double northY = selectedBounds.minY + random.nextDouble() * (selectedBounds.maxY - selectedBounds.minY);
            worldX += northX;
            worldY += northY;
            worldZ += selectedBounds.minZ;
      }

      return new Vec3d(worldX, worldY, worldZ);
   }

   @Generated
   public static List<Pair> getRotationList() {
      return rotationList;
   }

   public static float[] getAimRotation(float targetYaw, float targetPitch, float baseYaw, float basePitch) {
      MinecraftClient gameClient = MinecraftClient.getInstance();
      float sensitivity = gameClient.options.getMouseSensitivity().getValue().floatValue();
      float scaledSensitivity = sensitivity * 0.6F + 0.2F;
      float angularStep = scaledSensitivity * scaledSensitivity * scaledSensitivity * 1.2F;
      float yawDelta = targetYaw - baseYaw;
      float pitchDelta = targetPitch - basePitch;
      yawDelta -= yawDelta % angularStep;
      pitchDelta -= pitchDelta % angularStep;
      float quantizedYaw = baseYaw + yawDelta;
      float quantizedPitch = basePitch + pitchDelta;
      if (quantizedPitch > 90.0F) {
         quantizedPitch = 90.0F;
      }

      if (quantizedPitch < -90.0F) {
         quantizedPitch = -90.0F;
      }

      return new float[]{quantizedYaw, quantizedPitch};
   }

   @EventHandler(
      priority = -1145144
   )
   public void onConnectionPacket(ConnectionPacketEvent event) {
      Packet packet = event.packet;
      if (packet instanceof PlayerMoveC2SPacket playerMoveC2SPacket && playerMoveC2SPacket.changeLook) {
         serverRotation = new Rotation(playerMoveC2SPacket.getYaw(client.player.getYaw()), playerMoveC2SPacket.getPitch(client.player.getPitch()));
      }

      if (packet instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
         serverRotation = new Rotation(playerPositionLookS2CPacket.change().yaw(), playerPositionLookS2CPacket.change().pitch());
      }
   }

   public static double clamp(double value, double minimum, double maximum) {
      return Math.max(minimum, Math.min(maximum, value));
   }

   public static void applyBodyYawToRenderState(PlayerEntityRenderState renderState, float tickDelta) {
      if (rotation != null && lastRotation != null) {
         float interpolatedYaw = MathHelper.lerpAngleDegrees(tickDelta, lastRotation.yaw, rotation.yaw);
         ClientPlayerEntity playerSnapshot = client.player;
         LivingEntity viewEntity = playerSnapshot;
         float bodyYaw;
         if (viewEntity.getVehicle() instanceof LivingEntity vehicle) {
            float vehicleBodyYaw = MathHelper.lerpAngleDegrees(tickDelta, vehicle.prevBodyYaw, vehicle.bodyYaw);
            float yawOffset = MathHelper.clamp(MathHelper.wrapDegrees(interpolatedYaw - vehicleBodyYaw), -85.0F, 85.0F);
            vehicleBodyYaw = interpolatedYaw - yawOffset;
            if (Math.abs(yawOffset) > 50.0F) {
               vehicleBodyYaw += yawOffset * 0.2F;
            }

            bodyYaw = vehicleBodyYaw;
         } else {
            bodyYaw = MathHelper.lerpAngleDegrees(tickDelta, viewEntity.prevBodyYaw, viewEntity.bodyYaw);
         }

         Float boxedBodyYaw = bodyYaw;
         renderState.bodyYaw = boxedBodyYaw;
         renderState.yawDegrees = MathHelper.wrapDegrees(interpolatedYaw - renderState.bodyYaw);
      }
   }

   @EventHandler
   public void onClientTickPost(TickEvent event) {
      if (event.state.equals(Stage.PRE) && rotation != null) {
         Rotation snapshot = rotation;
         lastRotation = new Rotation(snapshot.yaw, snapshot.pitch, snapshot.targetPosition, snapshot.sourcePosition);
      }
   }

   @EventHandler
   public void onJump(JumpEvent event) {
      ModuleManager manager = Southside.INSTANCE.getModuleManager();
      Class<StrafeFix> silentFixClass = StrafeFix.class;
      ModuleManager lookupManager = manager;
      Class silentLookupClass = silentFixClass;
      boolean passesSilentFixCheck;
      if (!((StrafeFix)lookupManager.modules.stream().filter(var1x -> ModuleManager.hasExactClass(silentLookupClass, var1x)).findFirst().orElseThrow()).isEnabled()) {
         passesSilentFixCheck = false;
      } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Strict) {
         passesSilentFixCheck = false;
      } else if (getRotation() != null) {
         passesSilentFixCheck = true;
      } else {
         passesSilentFixCheck = false;
      }

      if (!passesSilentFixCheck) {
         manager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> strictFixClass = StrafeFix.class;
         lookupManager = manager;
         Class strictLookupClass = strictFixClass;
         boolean passesStrictFixCheck;
         if (!((StrafeFix)lookupManager.modules.stream().filter(var1x -> ModuleManager.hasExactClass(strictLookupClass, var1x)).findFirst().orElseThrow()).isEnabled()) {
            passesStrictFixCheck = false;
         } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Silent) {
            passesStrictFixCheck = false;
         } else if (getRotation() != null) {
            passesStrictFixCheck = true;
         } else {
            passesStrictFixCheck = false;
         }

         if (!passesStrictFixCheck) {
            return;
         }
      }

      event.setYaw(rotation.getYaw());
   }

   public static Rotation getRotationByVector(Vec3d origin, Vec3d target, boolean randomize) {
      Vec3d offset = target.subtract(origin);
      float baseYaw = MathHelper.wrapDegrees((float)Math.toDegrees(Math.atan2(offset.z, offset.x)) - 90.0F);
      float basePitch = MathHelper.wrapDegrees((float)(-Math.toDegrees(Math.atan2(offset.y, Math.sqrt(offset.x * offset.x + offset.z * offset.z)))));
      float copiedYaw;
      float yawJitter;
      if (!randomize) {
         yawJitter = 0.0F;
         copiedYaw = baseYaw;
      } else {
         yawJitter = (float)ThreadLocalRandom.current().nextGaussian() * 5.0F;
         copiedYaw = baseYaw;
      }

      float jitteredYaw = copiedYaw + yawJitter;
      float copiedPitch;
      float pitchJitter;
      if (!randomize) {
         pitchJitter = 0.0F;
         copiedPitch = basePitch;
      } else {
         pitchJitter = (float)ThreadLocalRandom.current().nextGaussian() * 2.0F;
         copiedPitch = basePitch;
      }

      float jitteredPitch = copiedPitch + pitchJitter;
      return new Rotation(jitteredYaw, jitteredPitch);
   }

   public static float getMovementYaw() {
      float yaw = client.player.getYaw();
      float forwardSpeed = client.player.forwardSpeed;
      float sidewaysSpeed = client.player.sidewaysSpeed;
      float baseYaw = yaw;
      float movementYaw = baseYaw;
      if (forwardSpeed < 0.0F) {
         movementYaw = baseYaw + 180.0F;
      }

      float strafeMultiplier = 1.0F;
      if (forwardSpeed < 0.0F) {
         strafeMultiplier = -0.5F;
      } else if (forwardSpeed > 0.0F) {
         strafeMultiplier = 0.5F;
      }

      if (sidewaysSpeed > 0.0F) {
         movementYaw -= 90.0F * strafeMultiplier;
      }

      if (sidewaysSpeed < 0.0F) {
         movementYaw += 90.0F * strafeMultiplier;
      }

      return movementYaw;
   }

   public static Vec3d computeClickPointOnBox(Box bounds, Direction face, Vec3d rayOrigin, float yaw, double edgeInset) {
      double centerX;
      if (face.getAxis() == Axis.X) {
         if (face == Direction.EAST) {
            centerX = bounds.maxX;
         } else {
            centerX = bounds.minX;
         }
      } else {
         centerX = (bounds.minX + bounds.maxX) * 0.5;
      }

      double centerY;
      if (face.getAxis() == Axis.Y) {
         if (face == Direction.UP) {
            centerY = bounds.maxY;
         } else {
            centerY = bounds.minY;
         }
      } else {
         centerY = (bounds.minY + bounds.maxY) * 0.5;
      }

      double centerZ;
      if (face.getAxis() == Axis.Z) {
         if (face == Direction.SOUTH) {
            centerZ = bounds.maxZ;
         } else {
            centerZ = bounds.minZ;
         }
      } else {
         centerZ = (bounds.minZ + bounds.maxZ) * 0.5;
      }

      Vec3d faceCenter = new Vec3d(centerX, centerY, centerZ);
      Vec3d tangentU;
      Vec3d tangentV;
      switch (face.getAxis()) {
         case X:
            tangentU = new Vec3d(0.0, 1.0, 0.0);
            tangentV = new Vec3d(0.0, 0.0, 1.0);
            break;
         case Y:
            tangentU = new Vec3d(1.0, 0.0, 0.0);
            tangentV = new Vec3d(0.0, 0.0, 1.0);
            break;
         default:
            tangentU = new Vec3d(1.0, 0.0, 0.0);
            tangentV = new Vec3d(0.0, 1.0, 0.0);
      }

      double extentU;
      if (tangentU.x != 0.0) {
         extentU = bounds.maxX - bounds.minX;
      } else if (tangentU.y != 0.0) {
         extentU = bounds.maxY - bounds.minY;
      } else {
         extentU = bounds.maxZ - bounds.minZ;
      }

      double halfExtentU = extentU * 0.5;
      double extentV;
      if (tangentV.x != 0.0) {
         extentV = bounds.maxX - bounds.minX;
      } else if (tangentV.y != 0.0) {
         extentV = bounds.maxY - bounds.minY;
      } else {
         extentV = bounds.maxZ - bounds.minZ;
      }

      double halfExtentV = extentV * 0.5;
      double headingRadians = Math.toRadians((double)(yaw + 90.0F));
      Vec3d rayDirection = new Vec3d(Math.cos(headingRadians), 0.0, Math.sin(headingRadians));
      Vec3d faceNormal = new Vec3d((double)face.getOffsetX(), (double)face.getOffsetY(), (double)face.getOffsetZ());
      double directionDotNormal = faceNormal.dotProduct(rayDirection);
      if (Math.abs(directionDotNormal) > 1.0E-6) {
         double intersectionParameter = faceNormal.dotProduct(faceCenter.subtract(rayOrigin)) / directionDotNormal;
         if (intersectionParameter > 0.0) {
            Vec3d intersectionPoint = rayOrigin.add(rayDirection.multiply(intersectionParameter));
            double offsetU = intersectionPoint.subtract(faceCenter).dotProduct(tangentU);
            double offsetV = intersectionPoint.subtract(faceCenter).dotProduct(tangentV);
            if (Math.abs(offsetU) <= halfExtentU && Math.abs(offsetV) <= halfExtentV) {
               Vec3d hitTangentU = tangentU;
               Vec3d hitTangentV = tangentV;
               double insetU = offsetU;
               double insetV = offsetV;
               if (Math.abs(offsetU) >= halfExtentU - 1.0E-4) {
                  insetU = Math.copySign(halfExtentU - edgeInset, offsetU);
               }

               if (Math.abs(offsetV) >= halfExtentV - 1.0E-4) {
                  insetV = Math.copySign(halfExtentV - edgeInset, offsetV);
               }

               return faceCenter.add(hitTangentU.multiply(insetU)).add(hitTangentV.multiply(insetV));
            }
         }
      }

      Vec3d fallbackTangentU = tangentU;
      Vec3d fallbackTangentV = tangentV;
      Vec3d fallbackEndpoint = rayOrigin.add(rayDirection.multiply(100.0));
      double fallbackU = fallbackEndpoint.subtract(faceCenter).dotProduct(fallbackTangentU);
      double fallbackV = fallbackEndpoint.subtract(faceCenter).dotProduct(fallbackTangentV);
      fallbackU = Math.max(-halfExtentU, Math.min(halfExtentU, fallbackU));
      fallbackV = Math.max(-halfExtentV, Math.min(halfExtentV, fallbackV));
      double insetFallbackU = fallbackU;
      double insetFallbackV = fallbackV;
      if (Math.abs(fallbackU) >= halfExtentU - 1.0E-4) {
         insetFallbackU = Math.copySign(halfExtentU - edgeInset, fallbackU);
      }

      if (Math.abs(fallbackV) >= halfExtentV - 1.0E-4) {
         insetFallbackV = Math.copySign(halfExtentV - edgeInset, fallbackV);
      }

      return faceCenter.add(fallbackTangentU.multiply(insetFallbackU)).add(fallbackTangentV.multiply(insetFallbackV));
   }

   public static Rotation pickRotationByPriority(List<Pair> prioritySource) {
      int maximumPriority = prioritySource.stream().mapToInt(candidateForPriority -> (Integer) candidateForPriority.getSecond()).max().orElse(-1);
      List<Pair> highestPriorityCandidates = rotationList.stream().filter(candidateForFilter -> hasPriority(maximumPriority, candidateForFilter)).toList();
      if (highestPriorityCandidates.size() > 1) {
         Random tieBreaker = new Random();
         return (Rotation)highestPriorityCandidates.get(tieBreaker.nextInt(highestPriorityCandidates.size())).getFirst();
      } else {
         return highestPriorityCandidates.size() == 1 ? (Rotation)highestPriorityCandidates.getFirst().getFirst() : null;
      }
   }

   public static float clampAngleOffset(float offset, float limit) {
      if (Math.abs(offset) < limit) {
         return offset;
      } else if (offset > 0.0F) {
         return limit;
      } else {
         return offset < 0.0F ? -limit : 0.0F;
      }
   }

   public static float getAngleDifferenceToEntity(Entity target) {
      return Math.abs(getRotationToEntityCenter(target)[0] - client.player.getYaw()) % 360.0F > 180.0F ? 360.0F - Math.abs(getRotationToEntityCenter(target)[0] - client.player.getYaw()) % 360.0F : Math.abs(getRotationToEntityCenter(target)[0] - client.player.getYaw()) % 360.0F;
   }

   public static Rotation findVisibleRotationToEntity(Entity observer, Entity target, double maximumDistance) {
      MinecraftClient gameClient = MinecraftClient.getInstance();
      if (gameClient.world == null || observer == null || target == null) {
         return null;
      }
      Vec3d originEyePosition = observer.getEyePos();
      List<Vec3d> samplePoints = sampleBoxPoints(target.getBoundingBox());
      Rotation bestRotation = null;
      double nearestDistance = Double.MAX_VALUE;
      for (Vec3d samplePoint : samplePoints) {
         double sampleDistance = originEyePosition.distanceTo(samplePoint);
         if (sampleDistance > maximumDistance) {
            continue;
         }
         MinecraftClient raycastClient = MinecraftClient.getInstance();
         BlockHitResult blockHit = raycastClient.world.raycast(
            new RaycastContext(originEyePosition, samplePoint, ShapeType.COLLIDER, FluidHandling.NONE, raycastClient.player)
         );
         if (blockHit.getType() != Type.MISS) {
            Vec3d obstruction = blockHit.getPos();
            double eyeMinusHitX = originEyePosition.x - obstruction.getX();
            double eyeMinusHitY = originEyePosition.y - obstruction.getY();
            double eyeMinusHitZ = originEyePosition.z - obstruction.getZ();
            if (!(eyeMinusHitX * eyeMinusHitX + eyeMinusHitY * eyeMinusHitY + eyeMinusHitZ * eyeMinusHitZ
               >= originEyePosition.squaredDistanceTo(samplePoint) - 0.01)) {
               continue;
            }
         }
         if (sampleDistance < nearestDistance) {
            nearestDistance = sampleDistance;
            double deltaX = samplePoint.x - originEyePosition.x;
            double deltaY = samplePoint.y - originEyePosition.y;
            double deltaZ = samplePoint.z - originEyePosition.z;
            double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
            float yaw = (float) Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
            float pitch = (float) (-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
            bestRotation = new Rotation(yaw, pitch, samplePoint, originEyePosition);
         }
      }
      return bestRotation;
   }

   public static Rotation getRotationToEntityInRange(Entity target, double entityRaycastRange, double directAcceptanceRange, float predictionScale) {
      if (client.player == null) {
         return null;
      } else {
         Vec3d targetEyePosition = target.getEyePos();
         Vec3d playerEyePosition = client.player.getEyePos();
         double playerEyeY = client.player.getEyePos().y;
         double boundsMinY = target.getBoundingBox().minY;
         double boundsMaxY = target.getBoundingBox().maxY;
         double clampedTargetY = playerEyeY < boundsMinY ? boundsMinY : Math.min(playerEyeY, boundsMaxY);
         Rotation aimRotation = getRotationByVector(playerEyePosition, new Vec3d(targetEyePosition.x, clampedTargetY, targetEyePosition.z), false);
         Entity cameraEntity = RayCastUtils.client.cameraEntity;
         EntityHitResult entityHit;
         if (cameraEntity == null) {
            entityHit = null;
         } else {
            Vec3d cameraEyePosition = cameraEntity.getEyePos();
            float yawCos = MathHelper.cos(-aimRotation.yaw * (float) (Math.PI / 180.0));
            float yawSin = MathHelper.sin(-aimRotation.yaw * (float) (Math.PI / 180.0));
            float pitchCos = MathHelper.cos(aimRotation.pitch * (float) (Math.PI / 180.0));
            float pitchSin = MathHelper.sin(aimRotation.pitch * (float) (Math.PI / 180.0));
            Vec3d lookDirection = new Vec3d((double)(yawSin * pitchCos), (double)(-pitchSin), (double)(yawCos * pitchCos));
            Vec3d rayEnd = cameraEyePosition.add(lookDirection.x * entityRaycastRange, lookDirection.y * entityRaycastRange, lookDirection.z * entityRaycastRange);
            Box raycastBounds = cameraEntity.getBoundingBox().stretch(lookDirection.multiply(entityRaycastRange)).expand(1.0, 1.0, 1.0);
            EntityHitResult computedEntityHit = ProjectileUtil.raycast(cameraEntity, cameraEyePosition, rayEnd, raycastBounds, RayCastUtils::isHittable, entityRaycastRange * entityRaycastRange);
            entityHit = computedEntityHit;
         }

         return entityHit != null && entityHit.getType() == Type.ENTITY ? aimRotation : getRotationToEntityInterpolated(target, entityRaycastRange, directAcceptanceRange, predictionScale);
      }
   }

   public static Rotation getRotationBetweenPoints(Vec3d origin, Vec3d target) {
      double deltaX = target.x - origin.x;
      double deltaY = target.y - origin.y;
      double deltaZ = target.z - origin.z;
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
      float pitch = (float)(-Math.toDegrees(Math.atan2(deltaY, horizontalDistance)));
      float wrappedYaw = yaw % 360.0F;
      if (wrappedYaw >= 180.0F) {
         wrappedYaw -= 360.0F;
      }

      if (wrappedYaw < -180.0F) {
         wrappedYaw += 360.0F;
      }

      pitch = MathHelper.clamp(pitch, -90.0F, 90.0F);
      return new Rotation(wrappedYaw, pitch);
   }

   public RotationUtils() {
      Southside.INSTANCE.getEventBus().subscribe(this);
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (event.getPhase().equals(Stage.PRE) && rotation != null) {
         event.setYaw(rotation.getYaw());
         event.setPitch(rotation.getPitch());
      }
   }

   @Generated
   public static Rotation getRotation() {
      return rotation;
   }

   @EventHandler
   public void onEntityUpdateVelocityInvoke(StrafeEvent event) {
      ModuleManager manager = Southside.INSTANCE.getModuleManager();
      Class<StrafeFix> silentFixClass = StrafeFix.class;
      ModuleManager lookupManager = manager;
      Class silentLookupClass = silentFixClass;
      boolean passesSilentFixCheck;
      if (!((StrafeFix)lookupManager.modules.stream().filter(var1x -> ModuleManager.hasExactClass(silentLookupClass, var1x)).findFirst().orElseThrow()).isEnabled()) {
         passesSilentFixCheck = false;
      } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Strict) {
         passesSilentFixCheck = false;
      } else if (getRotation() != null) {
         passesSilentFixCheck = true;
      } else {
         passesSilentFixCheck = false;
      }

      if (!passesSilentFixCheck) {
         manager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> strictFixClass = StrafeFix.class;
         lookupManager = manager;
         Class strictLookupClass = strictFixClass;
         boolean passesStrictFixCheck;
         if (!((StrafeFix)lookupManager.modules.stream().filter(var1x -> ModuleManager.hasExactClass(strictLookupClass, var1x)).findFirst().orElseThrow()).isEnabled()) {
            passesStrictFixCheck = false;
         } else if (getMoveFixMode() == MoveFixMode.Off || getMoveFixMode() == MoveFixMode.Silent) {
            passesStrictFixCheck = false;
         } else if (getRotation() != null) {
            passesStrictFixCheck = true;
         } else {
            passesStrictFixCheck = false;
         }

         if (!passesStrictFixCheck) {
            return;
         }
      }

      event.setYaw(rotation.getYaw());
   }

   public static boolean isEntityHitWithinReach(Vec3d origin, HitResult hitResult, Entity target) {
      if (hitResult.getType() == Type.ENTITY && ((EntityHitResult)hitResult).getEntity() == target) {
         Vec3d hitPosition = hitResult.getPos();
         Box targetBounds = target.getBoundingBox();
         boolean originInsideBounds = origin.x > targetBounds.minX && origin.x < targetBounds.maxX && origin.y > targetBounds.minY && origin.y < targetBounds.maxY && origin.z > targetBounds.minZ && origin.z < targetBounds.maxZ;

         return (originInsideBounds || hitPosition.distanceTo(origin) <= 3.0);
      } else {
         return false;
      }
   }

   public static HitResult getCrosshairHitResult(Vec2f rotation) {
      double blockInteractionRange = client.player.getBlockInteractionRange();
      boolean includeFluids = false;
      BlockHitResult blockHit = null;
      Entity cameraEntity = RayCastUtils.client.getCameraEntity();
      if (cameraEntity != null && RayCastUtils.client.world != null) {
         float yaw = rotation.getX();
         float pitch = rotation.getY();
         float copiedYaw = yaw;
         Vec3d playerEyePosition = new Vec3d(RayCastUtils.client.player.getX(), RayCastUtils.client.player.getEyeY(), RayCastUtils.client.player.getZ());
         Vec3d blockLookDirection = RayCastUtils.getRotationVector(pitch, copiedYaw);
         Vec3d blockRayEnd = playerEyePosition.add(blockLookDirection.x * blockInteractionRange, blockLookDirection.y * blockInteractionRange, blockLookDirection.z * blockInteractionRange);
         ClientWorld raycastWorld;
         Vec3d raycastStart;
         Vec3d raycastEnd;
         ShapeType blockShapeType;
         FluidHandling fluidMode;
         if (!includeFluids) {
            ShapeType outlineShapeType = ShapeType.OUTLINE;
            ClientWorld worldSnapshot = RayCastUtils.client.world;
            fluidMode = FluidHandling.NONE;
            blockShapeType = outlineShapeType;
            raycastEnd = blockRayEnd;
            raycastStart = playerEyePosition;
            raycastWorld = worldSnapshot;
         } else {
            fluidMode = FluidHandling.ANY;
            blockShapeType = ShapeType.OUTLINE;
            raycastEnd = blockRayEnd;
            raycastStart = playerEyePosition;
            raycastWorld = RayCastUtils.client.world;
         }

         ClientPlayerEntity raycastPlayer = RayCastUtils.client.player;
         blockHit = raycastWorld.raycast(new RaycastContext(raycastStart, raycastEnd, blockShapeType, fluidMode, raycastPlayer));
      }

      Object selectedHit = blockHit;
      Vec3d cameraPosition = client.player.getCameraPosVec(1.0F);
      boolean capEntityReach = false;
      if (blockInteractionRange > 3.0) {
         capEntityReach = true;
      }

      double entityDistanceLimitSquared = blockInteractionRange * blockInteractionRange;
      if (blockHit != null) {
         entityDistanceLimitSquared = blockHit.getPos().squaredDistanceTo(cameraPosition);
      }

      Vec3d entityLookDirection = getLookVector(rotation.x, rotation.y);
      Vec3d entityRayEnd = cameraPosition.add(entityLookDirection.x * blockInteractionRange, entityLookDirection.y * blockInteractionRange, entityLookDirection.z * blockInteractionRange);
      Box entitySearchBounds = client.player.getBoundingBox().stretch(entityLookDirection.multiply(blockInteractionRange)).expand(1.0);
      EntityHitResult entityHit = ProjectileUtil.raycast(client.player, cameraPosition, entityRayEnd, entitySearchBounds, RotationUtils::isValidEntityTarget, entityDistanceLimitSquared);
      if (entityHit != null) {
         Vec3d entityHitPosition = entityHit.getPos();
         double entityDistanceSquared = cameraPosition.squaredDistanceTo(entityHitPosition);
         if (capEntityReach && entityDistanceSquared > 9.0) {
            selectedHit = BlockHitResult.createMissed(entityHitPosition, Direction.getFacing(entityLookDirection.x, entityLookDirection.y, entityLookDirection.z), BlockPos.ofFloored(entityHitPosition));
         } else if (entityDistanceSquared < entityDistanceLimitSquared || blockHit == null) {
            selectedHit = entityHit;
         }
      }

      return (HitResult)selectedHit;
   }

   @Generated
   public static MoveFixMode getMoveFixMode() {
      return strafeFixMode;
   }

   public static Rotation getClosestToBlockFace(BlockPos targetBlock, Direction targetFace, float baseYaw, float basePitch) {
      ClientPlayerEntity viewPlayer = MinecraftClient.getInstance().player;
      if (viewPlayer == null) {
         return new Rotation(baseYaw, 80.5F);
      } else {
         Rotation initialRotation = new Rotation(baseYaw, basePitch);
         Rotation workingRotation = initialRotation;
         BlockPos workingBlock = targetBlock;
         Direction workingFace = targetFace;
         boolean requireFace = true;
         ClientPlayerEntity queryPlayer = net.minecraft.client.MinecraftClient.getInstance().player;
         float workingYaw = workingRotation.yaw;
         float workingPitch = workingRotation.pitch;
         Predicate<BlockState> initialIgnoredStates = ClientRayTraceUtil::isIgnoredBlock;
         float initialPitch = workingPitch;
         float initialYaw = workingYaw;
         ClientPlayerEntity initialQueryPlayer = queryPlayer;
         PlayerEntity queryViewEntity = initialQueryPlayer;
         BlockPos queryBlock = workingBlock;
         Direction queryFace = workingFace;
         Predicate<BlockState> queryIgnoredStates = initialIgnoredStates;
         boolean initialHitsTarget;
         if (queryViewEntity != null && queryFace != null) {
            BlockHitResult initialHit = ClientRayTraceUtil.getFacedBlock(initialYaw, initialPitch, queryIgnoredStates);
            if (initialHit != null
               && queryBlock.getX() == initialHit.getBlockPos().getX()
               && queryBlock.getY() == initialHit.getBlockPos().getY()
               && queryBlock.getZ() == initialHit.getBlockPos().getZ()
               && (queryFace == initialHit.getSide() || !requireFace)) {
               initialHitsTarget = true;
            } else {
               initialHitsTarget = false;
            }
         } else {
            initialHitsTarget = false;
         }

         if (initialHitsTarget) {
            return initialRotation;
         } else {
            BlockState targetState = viewPlayer.getWorld().getBlockState(targetBlock);
            VoxelShape outlineShape = targetState.getOutlineShape(viewPlayer.getWorld(), targetBlock);
            if (outlineShape.isEmpty()) {
               outlineShape = VoxelShapes.fullCube();
            }

            List<Box> shapeBounds = outlineShape.getBoundingBoxes();
            Rotation selectedRotation = null;
            Rotation lastClickRotation = null;
            double bestOverallYawDifference = Double.MAX_VALUE;
            Vec3d rayOrigin = ClientRayTraceUtil.eyePos;

            for (Box localBounds : shapeBounds) {
               Box worldBounds = localBounds.offset(targetBlock);
               Vec3d bestSamplePoint = null;
               ArrayList<Vec3d> acceptedPoints = new ArrayList<>();
               List<Vec3d> sampledPoints = getAimPointsOnBox(worldBounds, targetFace, rayOrigin, baseYaw);
               double bestBoxYawDifference = Double.MAX_VALUE;

               for (Vec3d samplePoint : sampledPoints) {
                  Vec3d sampleOffset = samplePoint.subtract(rayOrigin);
                  double sampleHorizontalDistance = MathHelper.hypot(sampleOffset.x, sampleOffset.z);
                  float sampleYaw = (float)(MathHelper.atan2(sampleOffset.z, sampleOffset.x) * (180.0 / Math.PI)) - 90.0F;
                  float samplePitch = (float)(-(MathHelper.atan2(sampleOffset.y, sampleHorizontalDistance) * (180.0 / Math.PI)));
                  Rotation sampleRotation = new Rotation(sampleYaw, samplePitch);
                  if (Math.abs(sampleRotation.pitch) > 89.9F) {
                     sampleRotation.yaw = baseYaw;
                  }

                  workingRotation = sampleRotation;
                  workingBlock = targetBlock;
                  workingFace = targetFace;
                  requireFace = true;
                  queryPlayer = net.minecraft.client.MinecraftClient.getInstance().player;
                  workingYaw = workingRotation.yaw;
                  workingPitch = workingRotation.pitch;
                  Predicate<BlockState> sampleIgnoredStates = ClientRayTraceUtil::isIgnoredBlock;
                  float sampleQueryPitch = workingPitch;
                  float sampleQueryYaw = workingYaw;
                  ClientPlayerEntity sampleQueryPlayer = queryPlayer;
                  queryViewEntity = sampleQueryPlayer;
                  queryBlock = workingBlock;
                  queryFace = workingFace;
                  queryIgnoredStates = sampleIgnoredStates;
                  boolean sampleHitsTarget;
                  if (queryViewEntity != null && queryFace != null) {
                     BlockHitResult sampleHit = ClientRayTraceUtil.getFacedBlock(sampleQueryYaw, sampleQueryPitch, queryIgnoredStates);
                     if (sampleHit != null
                        && queryBlock.getX() == sampleHit.getBlockPos().getX()
                        && queryBlock.getY() == sampleHit.getBlockPos().getY()
                        && queryBlock.getZ() == sampleHit.getBlockPos().getZ()
                        && (queryFace == sampleHit.getSide() || !requireFace)) {
                        sampleHitsTarget = true;
                     } else {
                        sampleHitsTarget = false;
                     }
                  } else {
                     sampleHitsTarget = false;
                  }

                  if (sampleHitsTarget) {
                     double sampleYawDelta = (double)(sampleRotation.yaw - baseYaw);
                     double sampleYawDifference = Math.abs(((sampleYawDelta + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
                     if (sampleYawDifference < bestBoxYawDifference) {
                        bestBoxYawDifference = sampleYawDifference;
                        selectedRotation = sampleRotation;
                        bestSamplePoint = samplePoint;
                     }
                  }
               }

               if (bestSamplePoint != null) {
                  acceptedPoints.add(bestSamplePoint);
               }

               Vec3d clickPoint = computeClickPointOnBox(worldBounds, targetFace, rayOrigin, baseYaw, (double)RandomUtils.generateRandomFloat(0.05F, 0.1F));
               Vec3d clickOffset = clickPoint.subtract(rayOrigin);
               double workingHorizontalDistance = MathHelper.hypot(clickOffset.x, clickOffset.z);
               float clickYaw = (float)(MathHelper.atan2(clickOffset.z, clickOffset.x) * (180.0 / Math.PI)) - 90.0F;
               float workingPitchResult = (float)(-(MathHelper.atan2(clickOffset.y, workingHorizontalDistance) * (180.0 / Math.PI)));
               lastClickRotation = new Rotation(clickYaw, workingPitchResult);
               Vec3d clickQueryOffset = clickPoint.subtract(rayOrigin);
               double clickQueryHorizontalDistance = MathHelper.hypot(clickQueryOffset.x, clickQueryOffset.z);
               float clickQueryYaw = (float)(MathHelper.atan2(clickQueryOffset.z, clickQueryOffset.x) * (180.0 / Math.PI)) - 90.0F;
               float clickQueryPitch = (float)(-(MathHelper.atan2(clickQueryOffset.y, clickQueryHorizontalDistance) * (180.0 / Math.PI)));
               Rotation clickQueryRotation = new Rotation(clickQueryYaw, clickQueryPitch);
               boolean requireClickFace = true;
               queryPlayer = net.minecraft.client.MinecraftClient.getInstance().player;
               workingYaw = clickQueryRotation.yaw;
               workingPitch = clickQueryRotation.pitch;
               Predicate<BlockState> clickIgnoredStates = ClientRayTraceUtil::isIgnoredBlock;
               float finalQueryPitch = workingPitch;
               float finalQueryYaw = workingYaw;
               ClientPlayerEntity clickQueryPlayer = queryPlayer;
               PlayerEntity clickViewEntity = clickQueryPlayer;
               boolean clickHitsTarget;
               if (clickViewEntity != null && targetFace != null) {
                  BlockHitResult clickHit = ClientRayTraceUtil.getFacedBlock(finalQueryYaw, finalQueryPitch, clickIgnoredStates);
                  if (clickHit != null
                     && targetBlock.getX() == clickHit.getBlockPos().getX()
                     && targetBlock.getY() == clickHit.getBlockPos().getY()
                     && targetBlock.getZ() == clickHit.getBlockPos().getZ()
                     && (targetFace == clickHit.getSide() || !requireClickFace)) {
                     clickHitsTarget = true;
                  } else {
                     clickHitsTarget = false;
                  }
               } else {
                  clickHitsTarget = false;
               }

               if (clickHitsTarget) {
                  acceptedPoints.add(clickPoint);
               }

               if (!acceptedPoints.isEmpty()) {
                  for (Vec3d acceptedPoint : acceptedPoints) {
                     Vec3d acceptedOffset = acceptedPoint.subtract(rayOrigin);
                     workingHorizontalDistance = MathHelper.hypot(acceptedOffset.x, acceptedOffset.z);
                     float acceptedYaw = (float)(MathHelper.atan2(acceptedOffset.z, acceptedOffset.x) * (180.0 / Math.PI)) - 90.0F;
                     workingPitchResult = (float)(-(MathHelper.atan2(acceptedOffset.y, workingHorizontalDistance) * (180.0 / Math.PI)));
                     Rotation acceptedRotation = new Rotation(acceptedYaw, workingPitchResult);
                     if (Math.abs(acceptedRotation.pitch) > 89.9F) {
                        acceptedRotation.yaw = baseYaw;
                     }

                     double acceptedYawDelta = (double)(acceptedRotation.yaw - baseYaw);
                     double acceptedYawDifference = Math.abs(((acceptedYawDelta + 180.0) % 360.0 + 360.0) % 360.0 - 180.0);
                     if (acceptedYawDifference < bestOverallYawDifference) {
                        bestOverallYawDifference = acceptedYawDifference;
                        selectedRotation = acceptedRotation;
                     }
                  }
               }
            }

            return selectedRotation != null ? selectedRotation : lastClickRotation;
         }
      }
   }

   public static void setRotation(Rotation rotation, MoveFixMode moveFixMode) {
      RotationUtils.rotation = rotation;
      strafeFixMode = moveFixMode;
   }

   public static void applyPitchToBlendArgs(Args args) {
      if (rotation != null && lastRotation != null) {
         args.set(1, lastRotation.pitch);
         args.set(2, rotation.pitch);
      }
   }

   @Generated
   public static Rotation getServerRotation() {
      return serverRotation;
   }


   public static Rotation getRotationToPointLeading(Vec3d target, float playerVelocityScale) {
      Vec3d predictedEyePosition = new Vec3d(client.player.getX(), client.player.getY() + (double)client.player.getEyeHeight(client.player.getPose()), client.player.getZ())
         .add(client.player.getVelocity().multiply((double)playerVelocityScale));
      Vec3d offset = target.subtract(predictedEyePosition);
      double deltaX = offset.x;
      double deltaZ = offset.z;
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0F;
      float pitch = (float)(-Math.toDegrees(Math.atan2(offset.y, horizontalDistance)));
      return new Rotation(yaw, pitch);
   }

   public static Rotation getRotationToFaceCenter(Vec3d blockOrigin, Direction face) {
      double targetX = blockOrigin.x + 0.5;
      double targetY = blockOrigin.y + 0.5;
      double targetZ = blockOrigin.z + 0.5;
      Vec3i vector = face.getVector();
      targetX += (double)vector.getX() * 0.5;
      targetY += (double)vector.getY() * 0.5;
      targetZ += (double)vector.getZ() * 0.5;
      Vec3d faceTarget = new Vec3d(targetX, targetY, targetZ);
      MinecraftClient minecraftClient = MinecraftClient.getInstance();
      ClientPlayerEntity player = minecraftClient.player;
      Rotation result;
      if (player == null) {
         result = new Rotation(0.0F, 0.0F);
      } else {
         Vec3d eyePosition = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
         Vec3d offset = faceTarget.subtract(eyePosition);
         double horizontalDistance = MathHelper.hypot(offset.x, offset.z);
         float yaw = (float)(MathHelper.atan2(offset.z, offset.x) * (180.0 / Math.PI)) - 90.0F;
         float pitch = (float)(-(MathHelper.atan2(offset.y, horizontalDistance) * (180.0 / Math.PI)));
         result = new Rotation(yaw, pitch);
      }

      return result;
   }

   public static double getDistanceToEntity(Entity target) {
      Box targetBounds = target.getBoundingBox();
      if (target instanceof EndCrystalEntity) {
         Vec3d crystalPosition = target.getPos();
         targetBounds = new Box(crystalPosition.x - 1.0, crystalPosition.y, crystalPosition.z - 1.0, crystalPosition.x + 1.0, crystalPosition.y + 2.0, crystalPosition.z + 1.0);
      }

      targetBounds = targetBounds.expand(0.03);
      double baseRange = 3.0;
      double rayRange = baseRange + 3.0;
      double nearestDistance = Double.MAX_VALUE;
      Vec3d yawTargetPosition = target.getPos();
      Vec3d workingTargetPosition = yawTargetPosition;
      MinecraftClient gameClient = MinecraftClient.getInstance();
      ClientPlayerEntity currentPlayer = gameClient.player;
      Rotation yawRotation;
      if (currentPlayer == null) {
         yawRotation = new Rotation(0.0F, 0.0F);
      } else {
         Vec3d yawEyePosition = new Vec3d(currentPlayer.getX(), currentPlayer.getEyeY(), currentPlayer.getZ());
         Vec3d yawTarget = workingTargetPosition;
         Vec3d yawOffset = yawTarget.subtract(yawEyePosition);
         double yawHorizontalDistance = MathHelper.hypot(yawOffset.x, yawOffset.z);
         float calculatedYaw = (float)(MathHelper.atan2(yawOffset.z, yawOffset.x) * (180.0 / Math.PI)) - 90.0F;
         float calculatedPitch = (float)(-(MathHelper.atan2(yawOffset.y, yawHorizontalDistance) * (180.0 / Math.PI)));
         yawRotation = new Rotation(calculatedYaw, calculatedPitch);
      }

      float yaw = yawRotation.yaw;
      Vec3d pitchTargetPosition = target.getPos();
      Float boxedYaw = yaw;
      workingTargetPosition = pitchTargetPosition;
      gameClient = MinecraftClient.getInstance();
      currentPlayer = gameClient.player;
      Rotation pitchRotation;
      if (currentPlayer == null) {
         pitchRotation = new Rotation(0.0F, 0.0F);
      } else {
         Vec3d pitchEyePosition = new Vec3d(currentPlayer.getX(), currentPlayer.getEyeY(), currentPlayer.getZ());
         Vec3d pitchTarget = workingTargetPosition;
         Vec3d pitchOffset = pitchTarget.subtract(pitchEyePosition);
         double pitchHorizontalDistance = MathHelper.hypot(pitchOffset.x, pitchOffset.z);
         float secondYaw = (float)(MathHelper.atan2(pitchOffset.z, pitchOffset.x) * (180.0 / Math.PI)) - 90.0F;
         float secondPitch = (float)(-(MathHelper.atan2(pitchOffset.y, pitchHorizontalDistance) * (180.0 / Math.PI)));
         pitchRotation = new Rotation(secondYaw, secondPitch);
      }

      yaw = boxedYaw;
      float pitch = pitchRotation.pitch;
      float copiedYaw = yaw;
      double negativeYawRadians = Math.toRadians((double)(-copiedYaw));
      double negativePitchRadians = Math.toRadians((double)(-pitch));
      double directionX = Math.cos(negativePitchRadians) * Math.sin(negativeYawRadians);
      double directionY = Math.sin(negativePitchRadians);
      double directionZ = Math.cos(negativePitchRadians) * Math.cos(negativeYawRadians);

      for (Vec3d lookDirection : List.of(new Vec3d(directionX, directionY, directionZ))) {
         Iterator<Float> eyeHeights = List.of(client.player.getEyeHeight(client.player.getPose())).iterator();

         while (eyeHeights.hasNext()) {
            double eyeHeight = (double)eyeHeights.next().floatValue();
            Vec3d eyePosition = new Vec3d(client.player.getX(), client.player.getY() + eyeHeight, client.player.getZ());
            Vec3d rayEnd = eyePosition.add(lookDirection.multiply(rayRange));
            if (targetBounds.contains(eyePosition)) {
               return 0.0;
            }

            Optional boxIntersection = targetBounds.raycast(eyePosition, rayEnd);
            if (boxIntersection.isPresent()) {
               double intersectionDistance = eyePosition.distanceTo((Vec3d)boxIntersection.get());
               if (intersectionDistance < nearestDistance) {
                  nearestDistance = intersectionDistance;
               }
            }
         }
      }

      return nearestDistance;
   }

   public static Rotation getRotationToEntityInterpolated(Entity target, double entityRaycastRange, double directAcceptanceRange, float predictionScale) {
      Box predictedBounds = target.getBoundingBox();
      if (predictionScale != 0.0F) {
         predictedBounds = predictedBounds.offset(
            (target.getX() - target.lastRenderX) * (double)predictionScale, (target.getY() - target.lastRenderY) * (double)predictionScale, (target.getZ() - target.lastRenderZ) * (double)predictionScale
         );
      }

      Vec3d playerEyePosition = null;
      if (client.player != null) {
         playerEyePosition = client.player.getEyePos();
      }

      Vec3d nearestPoint = null;
      if (playerEyePosition != null) {
         double clampedX = playerEyePosition.x < predictedBounds.minX
            ? predictedBounds.minX : Math.min(playerEyePosition.x, predictedBounds.maxX);
         double clampedY = playerEyePosition.y < predictedBounds.minY
            ? predictedBounds.minY : Math.min(playerEyePosition.y, predictedBounds.maxY);
         double clampedZ = playerEyePosition.z < predictedBounds.minZ
            ? predictedBounds.minZ : Math.min(playerEyePosition.z, predictedBounds.maxZ);
         nearestPoint = new Vec3d(clampedX, clampedY, clampedZ);
      }

      Rotation aimRotation = null;
      if (nearestPoint != null) {
         Vec3d currentEyePosition = client.player.getEyePos();
         aimRotation = getRotationByVector(currentEyePosition, nearestPoint, false);
      }

      if (nearestPoint != null && nearestPoint.subtract(playerEyePosition).lengthSquared() <= directAcceptanceRange * directAcceptanceRange) {
         return aimRotation;
      } else {
         Rotation raycastRotation = aimRotation;
         Entity cameraEntity = RayCastUtils.client.cameraEntity;
         EntityHitResult entityHit;
         if (cameraEntity == null) {
            entityHit = null;
         } else {
            Vec3d cameraEyePosition = cameraEntity.getEyePos();
            float yawCos = MathHelper.cos(-raycastRotation.yaw * (float) (Math.PI / 180.0));
            float yawSin = MathHelper.sin(-raycastRotation.yaw * (float) (Math.PI / 180.0));
            float pitchCos = MathHelper.cos(raycastRotation.pitch * (float) (Math.PI / 180.0));
            float pitchSin = MathHelper.sin(raycastRotation.pitch * (float) (Math.PI / 180.0));
            Vec3d lookDirection = new Vec3d((double)(yawSin * pitchCos), (double)(-pitchSin), (double)(yawCos * pitchCos));
            Vec3d rayEnd = cameraEyePosition.add(lookDirection.x * entityRaycastRange, lookDirection.y * entityRaycastRange, lookDirection.z * entityRaycastRange);
            Box raycastBounds = cameraEntity.getBoundingBox().stretch(lookDirection.multiply(entityRaycastRange)).expand(1.0, 1.0, 1.0);
            EntityHitResult computedEntityHit = ProjectileUtil.raycast(cameraEntity, cameraEyePosition, rayEnd, raycastBounds, RayCastUtils::isHittable, entityRaycastRange * entityRaycastRange);
            entityHit = computedEntityHit;
         }

         double maximumAcceptanceRange = Math.max(directAcceptanceRange, entityRaycastRange);
         return entityHit != null && entityHit.getEntity() == target && entityHit.getPos().subtract(playerEyePosition).lengthSquared() <= maximumAcceptanceRange * maximumAcceptanceRange ? aimRotation : null;
      }
   }

   public static float[] getRotationAnglesToPoint(double targetX, double targetY, double targetZ) {
      double deltaX = targetX - client.player.getX();
      double deltaY = targetY - client.player.getY() - (double)client.player.getEyeHeight(client.player.getPose());
      double deltaZ = targetZ - client.player.getZ();
      double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
      float yaw = (float)Math.toDegrees(-Math.atan2(deltaX, deltaZ));
      float pitch = (float)Math.toDegrees(-Math.atan2(deltaY, horizontalDistance));
      return new float[]{yaw, pitch};
   }

   public static void applyYawToBlendArgs2(Args args) {
      if (rotation != null && lastRotation != null) {
         args.set(1, lastRotation.yaw);
         args.set(2, rotation.yaw);
      }
   }

   public static List<Vec3d> getAimPointsOnBox(Box bounds, Direction face, Vec3d origin, float yaw) {
      ArrayList<Vec3d> points = new ArrayList<>();
      double edgeInset = (double)RandomUtils.generateRandomFloat(0.1F, 0.15F);
      if (face.getAxis() == Axis.Y) {
         double horizontalFaceY = face == Direction.UP ? bounds.maxY : bounds.minY;

         double clampedX = MathHelper.clamp(origin.x, bounds.minX + edgeInset, bounds.maxX - edgeInset);
         double clampedZ = MathHelper.clamp(origin.z, bounds.minZ + edgeInset, bounds.maxZ - edgeInset);
         points.add(new Vec3d(clampedX, horizontalFaceY, clampedZ));
         double centerX = (bounds.minX + bounds.maxX) * 0.5;
         double centerZ = (bounds.minZ + bounds.maxZ) * 0.5;
         points.add(new Vec3d(centerX, horizontalFaceY, centerZ));
      } else {
         double sideCenterX;
         if (face.getAxis() == Axis.X) {
            if (face == Direction.EAST) {
               sideCenterX = bounds.maxX;
            } else {
               sideCenterX = bounds.minX;
            }
         } else {
            sideCenterX = (bounds.minX + bounds.maxX) * 0.5;
         }

         double sideCenterY = (bounds.minY + bounds.maxY) * 0.5;
         double sideCenterZ;
         if (face.getAxis() == Axis.Z) {
            if (face == Direction.SOUTH) {
               sideCenterZ = bounds.maxZ;
            } else {
               sideCenterZ = bounds.minZ;
            }
         } else {
            sideCenterZ = (bounds.minZ + bounds.maxZ) * 0.5;
         }

         points.add(new Vec3d(sideCenterX, sideCenterY, sideCenterZ));
         double yawRadians = Math.toRadians((double)yaw);
         double directionX = -Math.sin(yawRadians);
         double directionZ = Math.cos(yawRadians);
         double columnX = sideCenterX;
         double columnZ = sideCenterZ;
         if (face.getAxis() == Axis.Z) {
            double faceZ = face == Direction.SOUTH ? bounds.maxZ : bounds.minZ;

            if (Math.abs(directionZ) > 1.0E-4) {
               double zPlaneParameter = (faceZ - origin.z) / directionZ;
               if (zPlaneParameter > 0.0) {
                  double projectedX = origin.x + zPlaneParameter * directionX;
                  columnX = MathHelper.clamp(projectedX, bounds.minX + edgeInset, bounds.maxX - edgeInset);
                  columnZ = faceZ;
               }
            }
         } else if (face.getAxis() == Axis.X) {
            double faceX = face == Direction.EAST ? bounds.maxX : bounds.minX;

            if (Math.abs(directionX) > 1.0E-4) {
               double xPlaneParameter = (faceX - origin.x) / directionX;
               if (xPlaneParameter > 0.0) {
                  double projectedZ = origin.z + xPlaneParameter * directionZ;
                  columnZ = MathHelper.clamp(projectedZ, bounds.minZ + edgeInset, bounds.maxZ - edgeInset);
                  columnX = faceX;
               }
            }
         }

         for (double sampleY = bounds.minY + 0.1; sampleY < bounds.maxY; sampleY += 0.4) {
            points.add(new Vec3d(columnX, sampleY, columnZ));
         }

         points.add(new Vec3d(columnX, bounds.maxY - 0.1, columnZ));
         points.add(new Vec3d(columnX, bounds.minY + 0.1, columnZ));
      }

      return points;
   }

   @Generated
   public static Rotation getLastRotation() {
      return lastRotation;
   }

   public static Vec3d getLookVector(float yawDegrees, float pitchDegrees) {
      float shiftedYawCos = MathHelper.cos(-yawDegrees * (float) (Math.PI / 180.0) - (float) Math.PI);
      float shiftedYawSin = MathHelper.sin(-yawDegrees * (float) (Math.PI / 180.0) - (float) Math.PI);
      float negativePitchCos = -MathHelper.cos(-pitchDegrees * (float) (Math.PI / 180.0));
      float pitchSin = MathHelper.sin(-pitchDegrees * (float) (Math.PI / 180.0));
      return new Vec3d((double)(shiftedYawSin * negativePitchCos), (double)pitchSin, (double)(shiftedYawCos * negativePitchCos));
   }

   public static Vec3d getBoxFaceCenter(Box box, Direction face) {
      double x = (box.minX + box.maxX) * 0.5;
      double y = (box.minY + box.maxY) * 0.5;
      double z = (box.minZ + box.maxZ) * 0.5;
      switch (face) {
         case EAST:
            x = box.maxX;
            break;
         case WEST:
            x = box.minX;
            break;
         case UP:
            y = box.maxY;
            break;
         case DOWN:
            y = box.minY;
            break;
         case SOUTH:
            z = box.maxZ;
            break;
         case NORTH:
            z = box.minZ;
      }

      return new Vec3d(x, y, z);
   }

   public static record WeightedBox(Box box, double weight) {
   }
}
