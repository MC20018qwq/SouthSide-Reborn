package dev.southside.utils.trajectory;

import dev.southside.utils.ChatUtils;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.types.Rotation;
import java.util.Optional;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class LandingAssessor {
      public double startX;
      public double startY;
      public double startZ;
      public double minVelocityY;
      public double maxVelocityY;

      public double getBounceFactor(BlockPos basePos) {
         for (int verticalOffset = 0; verticalOffset >= -5; verticalOffset--) {
            BlockPos sampledPos = basePos.add(0, verticalOffset, 0);
            BlockState sampledState = MinecraftInstance.client.world.getBlockState(sampledPos);
            if (sampledState.isSolidBlock(MinecraftInstance.client.world, sampledPos)) {
               return verticalOffset == 0 ? 0.4 : 1.0;
            }

            if (sampledState.isOpaque()) {
               return 0.99;
            }
         }

         return 0.05;
      }

      public ProjectileSimulationResult simulateProjectile(Rotation rotation, double inheritedVelocityY) {
         if (rotation.pitch > 90.0F) {
            rotation.pitch = 90.0F;
         }

         if (rotation.pitch < -90.0F) {
            rotation.pitch = -90.0F;
         }

         double launchX = this.startX - (double)(MathHelper.cos(rotation.yaw / 180.0F * (float) Math.PI) * 0.16F);
         double launchY = this.startY + (double)MinecraftInstance.client.player.getEyeHeight(MinecraftInstance.client.player.getPose()) - 0.1F;
         double launchZ = this.startZ - (double)(MathHelper.sin(rotation.yaw / 180.0F * (float) Math.PI) * 0.16F);
         double initialVelocityX = (double)(-MathHelper.sin(rotation.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotation.pitch / 180.0F * (float) Math.PI)) * 0.4;
         double initialVelocityY = (double)(-MathHelper.sin(rotation.pitch / 180.0F * (float) Math.PI)) * 0.4;
         double initialVelocityZ = (double)(MathHelper.cos(rotation.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(rotation.pitch / 180.0F * (float) Math.PI)) * 0.4;
         float directionLength = MathHelper.sqrt((float)(initialVelocityX * initialVelocityX + initialVelocityY * initialVelocityY + initialVelocityZ * initialVelocityZ));
         initialVelocityX /= (double)directionLength;
         initialVelocityY /= (double)directionLength;
         initialVelocityZ /= (double)directionLength;
         initialVelocityX *= 1.5;
         initialVelocityY *= 1.5;
         initialVelocityZ *= 1.5;
         initialVelocityY += inheritedVelocityY;
         double gravity = 0.03F;
         double collisionRadius = 0.25;
         double airDrag = 0.99F;
         double simulatedX = launchX;
         double simulatedY = launchY;
         double simulatedZ = launchZ;
         double simulatedVelocityX = initialVelocityX;
         double simulatedVelocityY = initialVelocityY;
         double simulatedVelocityZ = initialVelocityZ;
         double simulatedAirDrag = airDrag;
         double simulatedRadius = collisionRadius;
         double simulatedGravity = gravity;
         BlockHitResult collisionResult = null;
         boolean collisionDetected = false;
         boolean hitEntity = false;
         int ticks = 0;

         while (!collisionDetected && simulatedY > -60.0) {
            ticks++;
            Vec3d segmentStart = new Vec3d(simulatedX, simulatedY, simulatedZ);
            Vec3d segmentEnd = new Vec3d(simulatedX + simulatedVelocityX, simulatedY + simulatedVelocityY, simulatedZ + simulatedVelocityZ);
            BlockHitResult blockTrace = MinecraftInstance.client
               .world
               .raycast(new RaycastContext(segmentStart, segmentEnd, ShapeType.COLLIDER, FluidHandling.ANY, MinecraftInstance.client.player));
            if (blockTrace != null && blockTrace.getType() == Type.BLOCK) {
               collisionDetected = true;
               collisionResult = blockTrace;
               segmentEnd = blockTrace.getPos();
            }

            Box projectileBounds = new Box(simulatedX - simulatedRadius, simulatedY - simulatedRadius, simulatedZ - simulatedRadius, simulatedX + simulatedRadius, simulatedY + simulatedRadius, simulatedZ + simulatedRadius);

            for (Entity entity : MinecraftInstance.client.world.getOtherEntities(null, projectileBounds.expand(simulatedVelocityX, simulatedVelocityY, simulatedVelocityZ).expand(1.0, 1.0, 1.0))) {
               if (entity.canHit() && entity != MinecraftInstance.client.player) {
                  Box expandedEntityBounds = entity.getBoundingBox().expand(simulatedRadius, simulatedRadius, simulatedRadius);
                  Optional<Vec3d> entityIntersection = expandedEntityBounds.raycast(segmentStart, segmentEnd);
                  if (entityIntersection.isPresent()) {
                     hitEntity = true;
                     collisionDetected = true;
                     collisionResult = new BlockHitResult(entityIntersection.get(), null, BlockPos.ORIGIN, false);
                  }
               }
            }

            simulatedX += simulatedVelocityX;
            simulatedY += simulatedVelocityY;
            simulatedZ += simulatedVelocityZ;
            BlockPos tickBlockPos = new BlockPos((int)Math.floor(simulatedX), (int)Math.floor(simulatedY), (int)Math.floor(simulatedZ));
            BlockState tickBlockState = MinecraftInstance.client.world.getBlockState(tickBlockPos);
            if (tickBlockState.isOf(Blocks.WATER)) {
               simulatedVelocityX *= 0.6;
               simulatedVelocityY *= 0.6;
               simulatedVelocityZ *= 0.6;
            } else {
               simulatedVelocityX *= simulatedAirDrag;
               simulatedVelocityY *= simulatedAirDrag;
               simulatedVelocityZ *= simulatedAirDrag;
            }

            simulatedVelocityY -= simulatedGravity;
         }

         return new ProjectileSimulationResult(
            simulatedX, simulatedY, simulatedZ, hitEntity, collisionDetected, collisionResult, ticks
         );
      }

      public double evaluate(Rotation rotation, double inheritedVelocityY, boolean debug) {
         ProjectileSimulationResult simulationResult = simulateProjectile(rotation, inheritedVelocityY);
         if (!simulationResult.hasHitBlock()) {
            if (debug) {
               sendDebugMessage(String.format(
                  "§7[assess] yaw=%.0f pitch=%.0f → §cNO LANDING§7 endPos=(%.0f, %.0f, %.0f) ticks=%d",
                  rotation.yaw,
                  rotation.pitch,
                  simulationResult.getEndX(),
                  simulationResult.getEndY(),
                  simulationResult.getEndZ(),
                  simulationResult.getSteps()
               ));
            }

            return 0.05;
         } else {
            BlockHitResult hitResult = simulationResult.getHitResult();
            if (hitResult != null && !simulationResult.hasHitEntity()) {
               BlockPos collidedBlockPos = hitResult.getBlockPos();
               BlockPos adjacentBlockPos = collidedBlockPos.offset(hitResult.getSide());
               Direction side = hitResult.getSide();
               double landingScore;
               if (side == Direction.UP) {
                  landingScore = this.getBounceFactor(adjacentBlockPos) * this.getTimeFactor((double)simulationResult.steps);
               } else {
                  double surfaceFactor = this.getSurfaceFactor(collidedBlockPos, adjacentBlockPos);
                  landingScore = surfaceFactor * this.getTimeFactor((double)simulationResult.steps);
               }

               if (debug) {
                  sendDebugMessage(String.format(
                     "§7[assess] yaw=%.0f pitch=%.0f → §a%s§7 at (%d,%d,%d) ticks=%d finalScore=%.3f",
                     rotation.yaw, rotation.pitch, side == Direction.UP ? "TOP" : side.name(),
                     adjacentBlockPos.getX(), adjacentBlockPos.getY(), adjacentBlockPos.getZ(),
                     simulationResult.getSteps(), landingScore
                  ));
               }

               return landingScore;
            } else {
               if (debug) {
                  sendDebugMessage(String.format(
                     "§7[assess] yaw=%.0f pitch=%.0f → §eHIT ENTITY§7 ticks=%d",
                     rotation.yaw, rotation.pitch, simulationResult.getSteps()
                  ));
               }

               return 0.05 * this.getTimeFactor((double)simulationResult.steps);
            }
         }
      }

      public double evaluateQuiet(Rotation rotation, double inheritedVelocityY) {
         return this.evaluate(rotation, inheritedVelocityY, false);
      }

      public double getTimeFactor(double ticks) {
         double normalizedTicks = ticks / 1000.0;
         return (normalizedTicks + 3.0) / (normalizedTicks + 2.0) / 1.5;
      }

      public LandingAssessor(double startX, double startY, double startZ, double minVelocityY, double maxVelocityY) {
         this.startX = startX;
         this.startY = startY;
         this.startZ = startZ;
         this.minVelocityY = minVelocityY;
         this.maxVelocityY = maxVelocityY;
      }

      public double getSurfaceFactor(BlockPos hitBlockPos, BlockPos adjacentBlockPos) {
         if (MinecraftInstance.client.world.getBlockState(hitBlockPos).isSolidBlock(MinecraftInstance.client.world, hitBlockPos)
            && MinecraftInstance.client.world.getBlockState(hitBlockPos.up()).isAir()) {
            return 0.85;
         } else if (MinecraftInstance.client.world.getBlockState(hitBlockPos).isSolidBlock(MinecraftInstance.client.world, hitBlockPos)) {
            for (int aboveOffset = 1; aboveOffset <= 5; aboveOffset++) {
               BlockPos abovePos = hitBlockPos.up(aboveOffset);
               if (MinecraftInstance.client.world.getBlockState(abovePos).isAir()) {
                  return 0.75;
               }
            }

            return 0.6;
         } else {
            for (int belowOffset = 0; belowOffset >= -5; belowOffset--) {
               BlockPos belowPos = adjacentBlockPos.add(0, belowOffset, 0);
               if (MinecraftInstance.client.world.getBlockState(belowPos).isSolidBlock(MinecraftInstance.client.world, belowPos)) {
                  return belowOffset == 0 ? 0.3 : 0.7;
               }
            }

            for (int offsetX = -1; offsetX <= 1; offsetX++) {
               for (int offsetZ = -1; offsetZ <= 1; offsetZ++) {
                  if (offsetX != 0 || offsetZ != 0) {
                     for (int offsetY = -1; offsetY <= 2; offsetY++) {
                        BlockPos neighborPos = adjacentBlockPos.add(offsetX, offsetY, offsetZ);
                        if (MinecraftInstance.client.world.getBlockState(neighborPos).isSolidBlock(MinecraftInstance.client.world, neighborPos)) {
                           return 0.55;
                        }
                     }
                  }
               }
            }

            return 0.4;
         }
      }

      public double evaluateRotationGrid(Rotation rotation) {
         double totalScore = 0.0;
         int sampleCount = 0;

         for (int velocitySample = 0; velocitySample <= 3; velocitySample++) {
            double velocityFraction = (double)velocitySample / 3.0;

            for (int yawSample = -1; yawSample <= 1; yawSample++) {
               for (int pitchSample = -1; pitchSample <= 1; pitchSample++) {
                  Rotation sampleRotation = new Rotation(rotation.yaw + (float)yawSample * 0.5F, rotation.pitch + (float)pitchSample * 0.5F);
                  double maximumYVelocity = this.maxVelocityY;
                  double minimumYVelocity = this.minVelocityY;
                  totalScore += this.evaluateQuiet(sampleRotation, minimumYVelocity + (maximumYVelocity - minimumYVelocity) * velocityFraction);
                  sampleCount++;
               }
            }

            if (this.minVelocityY == this.maxVelocityY) {
               break;
            }
         }

         return totalScore / (double)sampleCount;
      }

   private static void sendDebugMessage(String message) {
      MinecraftClient.getInstance().execute(() -> ChatUtils.info(message));
   }

   public static record ProjectileSimulationResult(
      double endX, double endY, double endZ, boolean hitEntity, boolean hitBlock, BlockHitResult blockHitResult, int steps
   ) {

      public boolean hasHitEntity() {
         return this.hitEntity;
      }

      public int getSteps() {
         return this.steps;
      }

      public double getEndZ() {
         return this.endZ;
      }

      public boolean hasHitBlock() {
         return this.hitBlock;
      }

      public double getEndY() {
         return this.endY;
      }

      public BlockHitResult getHitResult() {
         return this.blockHitResult;
      }

      public double getEndX() {
         return this.endX;
      }
   }
}
