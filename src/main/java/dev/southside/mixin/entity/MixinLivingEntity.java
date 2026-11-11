package dev.southside.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.southside.Southside;
import dev.southside.event.events.JumpEvent;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.utils.types.Rotation;
import dev.southside.manager.ServerPacketManager;
import dev.southside.mixininterfaces.PositionAccess;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({LivingEntity.class})
public abstract class MixinLivingEntity extends Entity {
   @Unique
   public boolean wasDesyncing = false;
   @Unique
   private TrackedPosition trackedPositionSnapshot;
   @Unique
   public int remainingInterpolationTicks = 0;
   @Shadow
   protected double serverX;
   @Shadow
   protected double serverY;
   @Shadow
   protected double serverZ;
   @Shadow
   protected double serverYaw;
   @Shadow
   protected double serverPitch;
   @Shadow
   protected int bodyTrackingIncrements;
   @Unique
   private JumpEvent jumpEvent;

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;updateTrackedPositionAndAngles(DDDFFI)V"},
      at = {@At("TAIL")}
   )
   public void onUpdateTrackedPositionAndAnglesTail(
      double x, double y, double z, float yaw, float pitch, int interpolationTicks, CallbackInfo callbackInfo
   ) {
      if ((Object) this instanceof OtherClientPlayerEntity player) {
         PositionAccess position = (PositionAccess) player;
         if (ServerPacketManager.deSyncing) {
            synchronized (ServerPacketManager.packetQueue) {
               ServerPacketManager.packetQueue.add((Runnable) () -> {
                  position.setTargetPosition(new Vec3d(x, y, z));
                  position.setInterpolationTicks(interpolationTicks);
               });
            }
         } else {
            position.setTargetPosition(new Vec3d(x, y, z));
            position.setInterpolationTicks(interpolationTicks);
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;getHandSwingDuration()I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetHandSwingDurationReturn(CallbackInfoReturnable<Integer> callbackInfo) {
      if ((Object) this != MinecraftClient.getInstance().player) {
         return;
      }
      OldHitting oldHitting = Southside.INSTANCE.getModuleManager().getModuleByClass(OldHitting.class);
      if (oldHitting.isEnabled()) {
         double swingSpeed = oldHitting.speed.asDouble();
         if (swingSpeed != 0.0) {
            callbackInfo.setReturnValue((int) Math.max(1.0, callbackInfo.getReturnValue() / Math.abs(swingSpeed)));
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;jump()V"},
      at = {@At("HEAD")}
   )
   private void onJumpHead(CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().player != null && (LivingEntity)(Object)this == MinecraftClient.getInstance().player) {
         this.jumpEvent = new JumpEvent(this.getYaw());
         Southside.INSTANCE.getEventBus().dispatch(this.jumpEvent);
      }
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;jump()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
      )}
   )
   private float modifyJumpYaw(float originalYaw) {
      return this.jumpEvent == null ? originalYaw : this.jumpEvent.getYaw();
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;calcGlidingVelocity(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getPitch()F"
      )}
   )
   private float modifyGlidingPitch(float originalPitch) {
      if ((Object) this != MinecraftClient.getInstance().player || !RotationUtils.isSilentMoveFixActive()) {
         return originalPitch;
      }
      Rotation rotation = RotationUtils.getRotation();
      return rotation == null ? originalPitch : rotation.pitch;
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;resetLerp()V"},
      at = {@At("HEAD")}
   )
   private void onResetLerpHead(CallbackInfo callbackInfo) {
      if ((Object) this instanceof OtherClientPlayerEntity player) {
         PositionAccess position = (PositionAccess) player;
         if (ServerPacketManager.deSyncing) {
            synchronized (ServerPacketManager.packetQueue) {
               ServerPacketManager.packetQueue.add((Runnable) () -> position.setInterpolationTicks(0));
            }
         } else {
            position.setInterpolationTicks(0);
         }
      }
   }

   public MixinLivingEntity() {
      super(null, null);
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;tickMovement()V"},
      at = {@At("HEAD")}
   )
   public void onTickMovementHead(CallbackInfo callbackInfo) {
      if (this.trackedPositionSnapshot == null) {
         this.trackedPositionSnapshot = new TrackedPosition();
      }

      this.trackedPositionSnapshot.setPos(this.getTrackedPosition().getPos());
      if (ServerPacketManager.deSyncing && !this.wasDesyncing) {
         this.remainingInterpolationTicks = this.bodyTrackingIncrements;
      }

      if (ServerPacketManager.deSyncing && this.remainingInterpolationTicks > 0) {
         this.remainingInterpolationTicks--;
      }

      this.wasDesyncing = ServerPacketManager.deSyncing;
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
      )},
      slice = {@Slice(
         to = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/LivingEntity;getYaw()F",
            ordinal = 1
         )
      )}
   )
   private float modifyTickYaw(float originalYaw) {
      if ((Object) this != MinecraftClient.getInstance().player) {
         return originalYaw;
      }
      Rotation rotation = RotationUtils.getRotation();
      return rotation == null ? originalYaw : rotation.yaw;
   }

   @Shadow
   @Override
   public abstract float getYaw(float tickDelta);

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;turnHead(FF)F"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
      )}
   )
   private float modifyHeadYaw(float originalYaw) {
      if ((Object) this != MinecraftClient.getInstance().player) {
         return originalYaw;
      }
      Rotation rotation = RotationUtils.getRotation();
      return rotation == null ? originalYaw : rotation.yaw;
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;calcGlidingVelocity(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"
      )}
   )
   private Vec3d modifyGlidingDirection(Vec3d originalDirection) {
      if ((Object) this != MinecraftClient.getInstance().player || !RotationUtils.isSilentMoveFixActive()) {
         return originalDirection;
      }
      Rotation rotation = RotationUtils.getRotation();
      if (rotation == null) {
         return originalDirection;
      }
      float cosYaw = MathHelper.cos(-rotation.yaw * (float) (Math.PI / 180.0));
      float sinYaw = MathHelper.sin(-rotation.yaw * (float) (Math.PI / 180.0));
      float cosPitch = MathHelper.cos(rotation.pitch * (float) (Math.PI / 180.0));
      float sinPitch = MathHelper.sin(rotation.pitch * (float) (Math.PI / 180.0));
      return new Vec3d(sinYaw * cosPitch, -sinPitch, cosYaw * cosPitch);
   }
}
