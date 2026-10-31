package dev.southside.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.southside.Southside;
import dev.southside.event.impl.JumpEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.PositionAccess;
import dev.southside.util.player.RotationUtil;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.SneakyThrows;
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
public abstract class LivingEntityMixin extends Entity {
   @Unique
   public boolean t = false;
   @Unique
   private TrackedPosition r;
   @Unique
   private Vec3d i = Vec3d.ZERO;
   @Unique
   public int L = 0;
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
   private JumpEvent T;

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;updateTrackedPositionAndAngles(DDDFFI)V"},
      at = {@At("TAIL")}
   )
   @SneakyThrows
   public void onUpdateTrackedPositionAndAnglesTail(double d, double d2, double d3, float f, float f2, int n, CallbackInfo callbackInfo) {
      if ((Object)this instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
         PositionAccess positionAccess = (PositionAccess)otherClientPlayerEntity;
         if (OutboundPacketQueue.holding) {
            LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
            synchronized (packetQueue) {
               OutboundPacketQueue.packetQueue.add((Runnable) () -> {
                  positionAccess.setPrevPosition(new Vec3d(d, d2, d3));
                  positionAccess.setTicks(n);
               });
            }
         } else {
            positionAccess.setPrevPosition(new Vec3d(d, d2, d3));
            positionAccess.setTicks(n);
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;getHandSwingDuration()I"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetHandSwingDurationReturn(CallbackInfoReturnable<Integer> callbackInfoReturnable) {
      if ((Object)this == MinecraftClient.getInstance().player) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<OldHitting> clazz = OldHitting.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Class clazz3 = clazz2;
         if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<OldHitting> clazz4 = OldHitting.class;
            moduleManager2 = moduleManager;
            Class clazz5 = clazz4;
            OldHitting oldHitting = (OldHitting)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x)).findFirst().orElseThrow();
            double d = oldHitting.speed.asDouble();
            if (d != 0.0) {
               callbackInfoReturnable.setReturnValue((int)Math.max(1.0, (double)((Integer)callbackInfoReturnable.getReturnValue()).intValue() / Math.abs(d)));
            }
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;jump()V"},
      at = {@At("HEAD")}
   )
   private void onJumpHead(CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().player != null && (LivingEntity)(Object)this == MinecraftClient.getInstance().player) {
         this.T = new JumpEvent(this.getYaw());
         Southside.INSTANCE.getEventBus().dispatch(this.T);
      }
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;jump()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
      )}
   )
   private float modifyJump(float f) {
      float f2;
      if (this.T != null) {
         f2 = this.T.getYaw();
      } else {
         f2 = f;
      }

      return f2;
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;calcGlidingVelocity(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getPitch()F"
      )}
   )
   private float modifyCalcGlidingVelocity(float f) {
      if ((Object)this != MinecraftClient.getInstance().player) {
         return f;
      } else {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> clazz = StrafeFix.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         boolean flag;
         if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
            flag = false;
         } else if (RotationUtil.getMoveFixMode() == MoveFixMode.Off || RotationUtil.getMoveFixMode() == MoveFixMode.Strict) {
            flag = false;
         } else if (RotationUtil.getCurrentRotation() != null) {
            flag = true;
         } else {
            flag = false;
         }

         if (!flag) {
            return f;
         } else {
            float f2;
            if (RotationUtil.getCurrentRotation() != null) {
               f2 = RotationUtil.getCurrentRotation().pitch;
            } else {
               f2 = f;
            }

            return f2;
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;resetLerp()V"},
      at = {@At("HEAD")}
   )
   @SneakyThrows
   private void onResetLerpHead(CallbackInfo callbackInfo) {
      if ((Object)this instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
         PositionAccess positionAccess = (PositionAccess)otherClientPlayerEntity;
         if (OutboundPacketQueue.holding) {
            LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
            synchronized (packetQueue) {
               OutboundPacketQueue.packetQueue.add((Runnable) () -> positionAccess.setTicks(0));
            }
         } else {
            positionAccess.setTicks(0);
         }
      }
   }

   public LivingEntityMixin() {
      super(null, null);
   }

   @Inject(
      method = {"Lnet/minecraft/entity/LivingEntity;tickMovement()V"},
      at = {@At("HEAD")}
   )
   public void onTickMovementHead(CallbackInfo callbackInfo) {
      if (this.r == null) {
         this.r = new TrackedPosition();
      }

      this.r.setPos(this.getTrackedPosition().getPos());
      if (OutboundPacketQueue.holding && !this.t) {
         this.L = this.bodyTrackingIncrements;
      }

      if (OutboundPacketQueue.holding && this.L > 0) {
         this.L--;
      }

      this.t = OutboundPacketQueue.holding;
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
   private float modifyTick(float f) {
      if ((Object)this != MinecraftClient.getInstance().player) {
         return f;
      } else {
         float f2;
         if (RotationUtil.getCurrentRotation() != null) {
            f2 = RotationUtil.getCurrentRotation().yaw;
         } else {
            f2 = f;
         }

         return f2;
      }
   }

   @Shadow
   @Override
   public abstract float getYaw(float f);

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;turnHead(FF)F"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
      )}
   )
   private float modifyTurnHead(float f) {
      if ((Object)this != MinecraftClient.getInstance().player) {
         return f;
      } else {
         float f2;
         if (RotationUtil.getCurrentRotation() != null) {
            f2 = RotationUtil.getCurrentRotation().yaw;
         } else {
            f2 = f;
         }

         return f2;
      }
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/LivingEntity;calcGlidingVelocity(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getRotationVector()Lnet/minecraft/util/math/Vec3d;"
      )}
   )
   private Vec3d modifyCalcGlidingVelocity(Vec3d vec3d) {
      if ((Object)this != MinecraftClient.getInstance().player) {
         return vec3d;
      } else {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<StrafeFix> clazz = StrafeFix.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         boolean flag;
         if (!((StrafeFix)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
            flag = false;
         } else if (RotationUtil.getMoveFixMode() == MoveFixMode.Off || RotationUtil.getMoveFixMode() == MoveFixMode.Strict) {
            flag = false;
         } else if (RotationUtil.getCurrentRotation() != null) {
            flag = true;
         } else {
            flag = false;
         }

         if (!flag) {
            return vec3d;
         } else {
            Vec3d vec3d2;
            if (RotationUtil.getCurrentRotation() != null) {
               Rotation currentRotation = RotationUtil.getCurrentRotation();
               float f = MathHelper.cos(-currentRotation.yaw * (float) (Math.PI / 180.0));
               float f2 = MathHelper.sin(-currentRotation.yaw * (float) (Math.PI / 180.0));
               Rotation.getMarker();
               float f3 = MathHelper.cos(currentRotation.pitch * (float) (Math.PI / 180.0));
               float f4 = MathHelper.sin(currentRotation.pitch * (float) (Math.PI / 180.0));
               vec3d2 = new Vec3d((double)(f2 * f3), (double)(-f4), (double)(f * f3));
            } else {
               vec3d2 = vec3d;
            }

            return vec3d2;
         }
      }
   }
}
