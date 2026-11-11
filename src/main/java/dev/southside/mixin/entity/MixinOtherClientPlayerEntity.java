package dev.southside.mixin.entity;

import com.mojang.authlib.GameProfile;
import dev.southside.mixininterfaces.PositionAccess;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({OtherClientPlayerEntity.class})
public abstract class MixinOtherClientPlayerEntity extends Entity implements PositionAccess {
   @Unique
   private int interpolationTicks;
   @Unique
   private Vec3d interpolatedPosition;
   @Unique
   private Vec3d targetPosition;

   @Override
   public Vec3d getInterpolatedPosition() {
      return this.interpolatedPosition;
   }

   @Override
   public void setTargetPosition(Vec3d position) {
      this.targetPosition = position;
   }

   @Override
   @Unique
   public void setInterpolatedPosition(Vec3d position) {
      this.interpolatedPosition = position;
   }

   public MixinOtherClientPlayerEntity() {
      super(null, null);
   }

   @Override
   public Vec3d getTargetPosition() {
      return this.targetPosition;
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/OtherClientPlayerEntity;tickMovement()V"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/network/OtherClientPlayerEntity;headTrackingIncrements:I",
         opcode = 180,
         ordinal = 0,
         shift = Shift.BEFORE
      )}
   )
   private void interpolateBoundingBox(CallbackInfo callbackInfo) {
      if (this.interpolationTicks > 0) {
         double fraction = 1.0 / (double)this.interpolationTicks;
         double x = MathHelper.lerp(fraction, this.interpolatedPosition.x, this.targetPosition.x);
         double y = MathHelper.lerp(fraction, this.interpolatedPosition.y, this.targetPosition.y);
         double z = MathHelper.lerp(fraction, this.interpolatedPosition.z, this.targetPosition.z);
         this.interpolatedPosition = new Vec3d(x, y, z);
         this.setBoundingBox(this.dimensions.getBoxAt(this.interpolatedPosition));
         this.interpolationTicks--;
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/OtherClientPlayerEntity;<init>(Lnet/minecraft/client/world/ClientWorld;Lcom/mojang/authlib/GameProfile;)V"},
      at = {@At("TAIL")}
   )
   private void onInitTail(ClientWorld world, GameProfile profile, CallbackInfo callbackInfo) {
      this.interpolatedPosition = this.targetPosition = Vec3d.ZERO;
   }

   @Redirect(
      method = {"Lnet/minecraft/client/network/OtherClientPlayerEntity;tickMovement()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/OtherClientPlayerEntity;lerpPosAndRotation(IDDDDD)V"
      )
   )
   private void redirectTickMovement(OtherClientPlayerEntity player, int steps, double targetX, double targetY, double targetZ, double targetYaw, double targetPitch) {
      double fraction = 1.0 / (double)steps;
      double x = MathHelper.lerp(fraction, this.getX(), targetX);
      double y = MathHelper.lerp(fraction, this.getY(), targetY);
      double z = MathHelper.lerp(fraction, this.getZ(), targetZ);
      float yaw = (float)MathHelper.lerpAngleDegrees(fraction, (double)this.getYaw(), targetYaw);
      float pitch = (float)MathHelper.lerp(fraction, (double)this.getPitch(), targetPitch);
      this.setPos(x, y, z);
      this.setRotation(yaw, pitch);
   }

   @Override
   public void setInterpolationTicks(int ticks) {
      this.interpolationTicks = ticks;
   }

   @Override
   public int getInterpolationTicks() {
      return this.interpolationTicks;
   }
}
