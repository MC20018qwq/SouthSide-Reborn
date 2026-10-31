package dev.southside.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.southside.Southside;
import dev.southside.event.impl.PlayerEntityTickEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.KeepSprint;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.util.player.MoveFixMode;
import dev.southside.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({PlayerEntity.class})
public abstract class PlayerEntityMixin extends Entity {
   @Inject(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;getAttackCooldownProgressPerTick()F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetAttackCooldownProgressPerTickHead(CallbackInfoReturnable<Float> callbackInfoReturnable) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<OldHitting> clazz = OldHitting.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Class clazz3 = clazz2;
      if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
         callbackInfoReturnable.setReturnValue(1.0F);
      }
   }

   @ModifyArgs(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;attack(Lnet/minecraft/entity/Entity;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V"
      )
   )
   private void modifyAttack2(Args args) {
      if ((Object)this == MinecraftClient.getInstance().player) {
         if (KeepSprint.shouldKeepSprint()) {
            args.set(0, this.getVelocity());
         }
      }
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;attack(Lnet/minecraft/entity/Entity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;getYaw()F"
      )}
   )
   private float modifyAttack(float f) {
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
               f2 = RotationUtil.getCurrentRotation().yaw;
            } else {
               f2 = f;
            }

            return f2;
         }
      }
   }

   public PlayerEntityMixin(EntityType<?> entityType, World world) {
      super(entityType, world);
   }

   @ModifyArgs(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;attack(Lnet/minecraft/entity/Entity;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V"
      )
   )
   private void modifyAttack(Args args) {
      if ((Object)this == MinecraftClient.getInstance().player) {
         if (KeepSprint.shouldKeepSprint() || KillAura.booleanSetting.getValue()) {
            args.set(0, true);
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;getAttackCooldownProgress(F)F"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetAttackCooldownProgressHead(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<OldHitting> clazz = OldHitting.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Class clazz3 = clazz2;
      if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
         callbackInfoReturnable.setReturnValue(1.0F);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;tick()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onTickHead(CallbackInfo callbackInfo) {
      PlayerEntityTickEvent playerEntityTickEvent = new PlayerEntityTickEvent();
      Southside.INSTANCE.getEventBus().postCancellable(playerEntityTickEvent);
      if (playerEntityTickEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @WrapWithCondition(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;attack(Lnet/minecraft/entity/Entity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;setSprinting(Z)V",
         ordinal = 0
      )}
   )
   private boolean wrapAttack(PlayerEntity playerEntity, boolean flag) {
      if ((Object)this != MinecraftClient.getInstance().player) {
         return true;
      } else {
         boolean flag2;
         if (KeepSprint.shouldKeepSprint() && !flag) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         return flag2;
      }
   }

   @WrapWithCondition(
      method = {"Lnet/minecraft/entity/player/PlayerEntity;attack(Lnet/minecraft/entity/Entity;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/player/PlayerEntity;setVelocity(Lnet/minecraft/util/math/Vec3d;)V",
         ordinal = 0
      )}
   )
   private boolean wrapAttack(PlayerEntity playerEntity, Vec3d vec3d) {
      boolean flag;
      if ((Object)this == MinecraftClient.getInstance().player && KeepSprint.shouldKeepSprint()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }
}
