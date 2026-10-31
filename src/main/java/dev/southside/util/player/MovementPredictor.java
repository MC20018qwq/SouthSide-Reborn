package dev.southside.util.player;

import dev.southside.util.math.Rotation;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class MovementPredictor {
   public double posX;
   public double posY;
   public double posZ;
   public Vec3d velocity;
   public Vec3d eyePos;
   public float yaw;
   public float movementSideways;
   public float movementForward;
   public float acceleration;
   public float movementSpeed;
   public boolean onGround;
   public final MinecraftClient minecraftClient;

   @Generated
   public float getMovementSideways() {
      return this.movementSideways;
   }

   @Generated
   public double getZ() {
      return this.posZ;
   }

   public BlockPos findTopFacePos(Vec3d vec3d, Vec3d vec3d2) {
      BlockHitResult blockHitResult = this.raycastFromCamera(vec3d, vec3d2);
      return blockHitResult != null && blockHitResult.getType() == Type.BLOCK && blockHitResult.getSide() == Direction.UP ? blockHitResult.getBlockPos() : null;
   }

   public void applyMovementInput(float f, Vec3d vec3d) {
      double d = vec3d.lengthSquared();
      if (!(d < 1.0E-7)) {
         Vec3d vec3d2;
         if (d > 1.0) {
            vec3d2 = vec3d.normalize();
         } else {
            vec3d2 = vec3d;
         }

         Vec3d vec3d3 = vec3d2.multiply((double)f);
         float f2 = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0));
         float f3 = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0));
         double d2 = vec3d3.x * (double)f3 - vec3d3.z * (double)f2;
         double d3 = vec3d3.z * (double)f3 + vec3d3.x * (double)f2;
         this.velocity = this.velocity.add(d2, 0.0, d3);
      }
   }

   public MovementPredictor(PlayerEntity playerEntity) {
      super();
      float f;
      label26: {
         this.minecraftClient = MinecraftClient.getInstance();
         this.posX = playerEntity.getX();
         this.posY = playerEntity.getY();
         this.posZ = playerEntity.getZ();
         this.velocity = playerEntity.getVelocity();
         Integer integer = 1;
         Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         int n = integer;
         this.yaw = rotation.yaw;
         int n2 = n;
         this.movementSideways = this.minecraftClient.player.input.movementSideways;
         this.movementForward = this.minecraftClient.player.input.movementForward;
         float movementSpeed = playerEntity.getMovementSpeed();
         float f2;
         if (n2 == 0) {
            f2 = movementSpeed;
         } else {
            this.movementSpeed = movementSpeed;
            this.onGround = playerEntity.isOnGround();
            if (!playerEntity.isSprinting()) {
               f = 0.02F;
               break label26;
            }

            f2 = 0.026F;
         }

         f = f2;
      }

      this.acceleration = f;
      this.eyePos = this.minecraftClient.player.getEyePos();
   }

   @Generated
   public MinecraftClient getMinecraftClient() {
      return this.minecraftClient;
   }

   @Generated
   public void setZ(double d) {
      this.posZ = d;
   }

   public BlockPos predictPlacementPos(int n) {
      float f;
      if (this.minecraftClient.player != null) {
         f = this.minecraftClient.player.getWidth() / 2.0F;
      } else {
         f = 0.3F;
      }

      float f2 = f;

      for (int i = 0; i < n; i++) {
         Vec3d vec3d = new Vec3d(this.posX, this.posY, this.posZ);
         float f3 = 0.91F;
         float f4 = 0.98F;
         float acceleration = this.acceleration;
         this.applyMovementInput(acceleration, new Vec3d((double)this.movementSideways, 0.0, (double)this.movementForward));
         this.posX = this.posX + this.velocity.x;
         this.posY = this.posY + this.velocity.y;
         this.posZ = this.posZ + this.velocity.z;
         this.updateOnGround();
         double d = 0.08;
         this.velocity = this.velocity.add(0.0, -d, 0.0);
         this.eyePos = new Vec3d(this.posX, this.posY + (double)this.minecraftClient.player.dimensions.eyeHeight(), this.posZ);
         this.velocity = new Vec3d(this.velocity.x * (double)f3, this.velocity.y * (double)f4, this.velocity.z * (double)f3);
         Vec3d vec3d2 = new Vec3d(this.posX, this.posY, this.posZ);
         BlockPos blockPos = this.findTopFacePos(vec3d, vec3d2);
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add((double)f2, 0.0, (double)f2), vec3d2.add((double)f2, 0.0, (double)f2));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add((double)(-f2), 0.0, (double)f2), vec3d2.add((double)(-f2), 0.0, (double)f2));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add((double)f2, 0.0, (double)(-f2)), vec3d2.add((double)f2, 0.0, (double)(-f2)));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add((double)(-f2), 0.0, (double)(-f2)), vec3d2.add((double)(-f2), 0.0, (double)(-f2)));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add((double)f2, 0.0, 0.0), vec3d2.add((double)f2, 0.0, 0.0));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add((double)(-f2), 0.0, 0.0), vec3d2.add((double)(-f2), 0.0, 0.0));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add(0.0, 0.0, (double)f2), vec3d2.add(0.0, 0.0, (double)f2));
         if (blockPos != null) {
            return blockPos;
         }

         blockPos = this.findTopFacePos(vec3d.add(0.0, 0.0, (double)(-f2)), vec3d2.add(0.0, 0.0, (double)(-f2)));
         if (blockPos != null) {
            return blockPos;
         }
      }

      return null;
   }

   @Generated
   public void setMovementSpeed(float f) {
      this.movementSpeed = f;
   }

   @Generated
   public double getX() {
      return this.posX;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public float getMovementSpeed() {
      return this.movementSpeed;
   }

   @Generated
   public void setAcceleration(float f) {
      this.acceleration = f;
   }

   @Generated
   public void setYaw(float f) {
      this.yaw = f;
   }

   public BlockHitResult raycastFromCamera(Vec3d vec3d, Vec3d vec3d2) {
      double d = vec3d.distanceTo(vec3d2);
      if (d < 1.0E-7) {
         return null;
      } else {
         Rotation rotationToPoint = RotationUtil.getRotationToPoint(83660468427462L, vec3d, vec3d2, false);
         float f = 1.0F;
         Rotation rotation = rotationToPoint;
         Rotation rotation2 = rotation;
         boolean flag = false;
         Entity cameraEntity = RaytraceUtil.client.cameraEntity;
         BlockHitResult blockHitResult;
         if (cameraEntity == null) {
            blockHitResult = null;
         } else {
            Vec3d cameraPosVec = RaytraceUtil.client.player.getCameraPosVec(f);
            float f2 = MathHelper.cos(-rotation2.yaw * (float) (Math.PI / 180.0));
            float f3 = MathHelper.sin(-rotation2.yaw * (float) (Math.PI / 180.0));
            Rotation.getMarker();
            float f4 = MathHelper.cos(rotation2.pitch * (float) (Math.PI / 180.0));
            float f5 = MathHelper.sin(rotation2.pitch * (float) (Math.PI / 180.0));
            Vec3d vec3d3 = new Vec3d((double)(f3 * f4), (double)(-f5), (double)(f2 * f4));
            Vec3d vec3d4 = cameraPosVec.add(vec3d3.x * d, vec3d3.y * d, vec3d3.z * d);
            ClientWorld clientWorld;
            Vec3d vec3d5;
            Vec3d vec3d6;
            ShapeType shapeType;
            FluidHandling fluidHandling;
            if (!flag) {
               ShapeType shapeType2 = ShapeType.OUTLINE;
               ClientWorld world = RaytraceUtil.client.world;
               fluidHandling = FluidHandling.NONE;
               shapeType = shapeType2;
               vec3d6 = vec3d4;
               vec3d5 = cameraPosVec;
               clientWorld = world;
            } else {
               fluidHandling = FluidHandling.ANY;
               shapeType = ShapeType.OUTLINE;
               vec3d6 = vec3d4;
               vec3d5 = cameraPosVec;
               clientWorld = RaytraceUtil.client.world;
            }

            blockHitResult = clientWorld.raycast(new RaycastContext(vec3d5, vec3d6, shapeType, fluidHandling, cameraEntity));
         }

         return blockHitResult;
      }
   }

   @Generated
   public void setOnGround(boolean flag) {
      this.onGround = flag;
   }

   public Vec3d getEyePosition() {
      return this.eyePos.add(0.0);
   }

   @Generated
   public void setY(double d) {
      this.posY = d;
   }

   public Vec3d getPosition() {
      return new Vec3d(this.posX, this.posY, this.posZ);
   }

   @Generated
   public double getY() {
      return this.posY;
   }

   public void updateOnGround() {
      Vec3d vec3d = new Vec3d(this.posX, this.posY, this.posZ);
      Vec3d vec3d2 = vec3d.add(0.0, -0.2, 0.0);
      BlockHitResult blockHitResult = this.raycastFromCamera(vec3d, vec3d2);
      if (blockHitResult != null && blockHitResult.getType() == Type.BLOCK && blockHitResult.getSide() == Direction.UP) {
         this.onGround = true;
      } else {
         this.onGround = false;
      }
   }

   @Generated
   public void setEyePosition(Vec3d vec3d) {
      this.eyePos = vec3d;
   }

   @Generated
   public void setVelocity(Vec3d vec3d) {
      this.velocity = vec3d;
   }

   @Generated
   public void setX(double d) {
      this.posX = d;
   }

   @Generated
   public void setMovementSideways(float f) {
      this.movementSideways = f;
   }

   @Generated
   public Vec3d getVelocity() {
      return this.velocity;
   }

   @Generated
   public boolean isOnGround() {
      return this.onGround;
   }

   @Generated
   public float getAcceleration() {
      return this.acceleration;
   }

   @Generated
   public void setMovementForward(float f) {
      this.movementForward = f;
   }

   @Generated
   public float getMovementForward() {
      return this.movementForward;
   }
}
