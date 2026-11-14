package dev.southside.mixin.render;

import dev.southside.Southside;
import dev.southside.module.impl.render.MotionCamera;
import dev.southside.module.impl.render.ViewClip;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Camera.class})
public abstract class MixinCamera {
   @Shadow protected abstract void setPos(Vec3d pos);
   @Shadow protected abstract void moveBy(float x, float y, float z);
   @Shadow public abstract Vec3d getPos();

   @Shadow
   private float clipToSpace(float distance) {
      throw new AssertionError();
   }

   @Unique private float southside$motionDistance = -1.0F;

   @Inject(method = "update", at = {
      @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setPos(DDD)V", shift = At.Shift.AFTER),
      @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setPos(Lnet/minecraft/util/math/Vec3d;)V", shift = At.Shift.AFTER)
   }, require = 2)
   private void updateMotionCamera(BlockView world, Entity focus, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
      southside$motionDistance = -1.0F;
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.gameRenderer == null || (Object)this != client.gameRenderer.getCamera()) {
         return;
      }
      MotionCamera motionCamera = southside$motionCamera();
      if (motionCamera == null || !motionCamera.isEnabled()) {
         return;
      }
      if (world != client.world || !(focus instanceof ClientPlayerEntity player) || player != client.player || player.isSleeping()) {
         motionCamera.reset();
         return;
      }

      Vec3d anchor = motionCamera.update(world, focus, getPos(), thirdPerson);
      southside$motionDistance = motionCamera.getCurrentDistance();
      if (thirdPerson) {
         // Keep vanilla rotation and run its collision check from the smoothed anchor.
         setPos(anchor);
      } else if (southside$motionDistance > 0.0F) {
         moveBy(-clipToSpace(southside$motionDistance), 0.0F, 0.0F);
      }
   }

   @ModifyArg(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;clipToSpace(F)F"))
   private float applyMotionDistance(float vanillaDistance) {
      return southside$motionDistance >= 0.0F ? southside$motionDistance : vanillaDistance;
   }

   @Inject(method = "reset", at = @At("RETURN"))
   private void resetMotionCamera(CallbackInfo ci) {
      southside$motionDistance = -1.0F;
      MinecraftClient client = MinecraftClient.getInstance();
      if (client.gameRenderer != null && (Object)this == client.gameRenderer.getCamera()) {
         MotionCamera motionCamera = southside$motionCamera();
         if (motionCamera != null) {
            motionCamera.reset();
         }
      }
   }

   @Unique
   private static MotionCamera southside$motionCamera() {
      Southside client = Southside.INSTANCE;
      return client == null || client.getModuleManager() == null ? null
         : client.getModuleManager().getModuleByClass(MotionCamera.class);
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/Camera;clipToSpace(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onClipToSpaceHead(float desiredDistance, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      ViewClip viewClip = Southside.INSTANCE.getModuleManager().getModuleByClass(ViewClip.class);
      if (viewClip.isEnabled()) {
         float distance = desiredDistance * viewClip.scale.getValue().floatValue();
         callbackInfoReturnable.setReturnValue(distance);
         callbackInfoReturnable.cancel();
      }
   }
}
