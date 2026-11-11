package dev.southside.mixin.entity;

import dev.southside.Southside;
import dev.southside.event.events.EntityMoveEvent;
import dev.southside.event.events.StrafeEvent;
import dev.southside.event.events.EntityUpdateVelocityPostEvent;
import dev.southside.module.impl.combat.HitBox;
import dev.southside.module.impl.movement.NoPush;
import dev.southside.player.FakePlayerEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MovementType;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.entity.EntityChangeListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({Entity.class})
public abstract class MixinEntity {
   @Shadow
   private Vec3d pos;
   @Shadow
   private Box boundingBox;
   @Shadow
   private Vec3d velocity;
   @Shadow
   private int id;
   @Shadow
   private EntityChangeListener changeListener;

   @Shadow
   protected static Vec3d movementInputToVelocity(Vec3d movementInput, float speed, float yaw) {
      return null;
   }

   @Shadow
   public abstract void setBoundingBox(Box box);

   @Shadow
   public abstract Text getName();

   @Shadow
   public abstract boolean isFireImmune();

   @Redirect(
      method = {"Lnet/minecraft/entity/Entity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;isControlledByPlayer()Z"
      )
   )
   public boolean redirectMove(Entity entity) {
      return !(entity instanceof ClientPlayerEntity) && entity.isControlledByPlayer();
   }

   @Inject(
      method = {"Lnet/minecraft/entity/Entity;getBoundingBox()Lnet/minecraft/util/math/Box;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public final void onGetBoundingBoxHead(CallbackInfoReturnable<Box> callbackInfoReturnable) {
      HitBox hitBox = Southside.INSTANCE.getModuleManager().getModuleByClass(HitBox.class);
      if (hitBox.isEnabled()
         && MinecraftClient.getInstance() != null
         && MinecraftClient.getInstance().player != null
         && this.getId() != MinecraftClient.getInstance().player.getId()) {
         callbackInfoReturnable.setReturnValue(hitBox.expandBoundingBox(this.boundingBox));
      }
   }

   @Shadow
   protected abstract Box calculateDefaultBoundingBox(Vec3d position);

   @Shadow
   public abstract Vec3d getVelocity();

   @Inject(
      method = {"Lnet/minecraft/entity/Entity;updateVelocity(FLnet/minecraft/util/math/Vec3d;)V"},
      at = {@At("TAIL")}
   )
   public void onUpdateVelocityTail(float speed, Vec3d movementInput, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().dispatch(new EntityUpdateVelocityPostEvent());
   }

   @Shadow
   public abstract Box calculateBoundingBox();

   @ModifyArgs(
      method = {"Lnet/minecraft/entity/Entity;pushAwayFrom(Lnet/minecraft/entity/Entity;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;addVelocity(DDD)V"
      )
   )
   private void modifyPushAwayFrom(Args args, Entity entity) {
      NoPush noPush = Southside.INSTANCE.getModuleManager().getModuleByClass(NoPush.class);
      if (noPush.isEnabled()) {
         args.set(0, 0.0);
         args.set(2, 0.0);
      }

      if (entity instanceof FakePlayerEntity fakePlayerEntity && fakePlayerEntity.spawned) {
         args.set(0, 0.0);
         args.set(2, 0.0);
      }
   }

   @Shadow
   public abstract int getId();

   @Inject(
      method = {"Lnet/minecraft/entity/Entity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public void onMoveHead(MovementType movementType, Vec3d movement, CallbackInfo callbackInfo) {
      EntityMoveEvent event = new EntityMoveEvent();
      Southside.INSTANCE.getEventBus().postCancellable(event);
      if (event.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Shadow
   public abstract void setPos(double x, double y, double z);

   @Shadow
   protected abstract void setRotation(float yaw, float pitch);

   @Shadow
   public abstract float getYaw();

   @Shadow
   public abstract boolean isFrozen();

   @Redirect(
      method = {"Lnet/minecraft/entity/Entity;updateVelocity(FLnet/minecraft/util/math/Vec3d;)V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/Entity;movementInputToVelocity(Lnet/minecraft/util/math/Vec3d;FF)Lnet/minecraft/util/math/Vec3d;"
      )
   )
   public Vec3d redirectUpdateVelocity(Vec3d movementInput, float speed, float yaw) {
      if ((Entity)(Object)this == MinecraftClient.getInstance().player) {
         StrafeEvent event = (StrafeEvent)Southside.INSTANCE
            .getEventBus()
            .dispatch(new StrafeEvent(yaw));
         return movementInputToVelocity(movementInput, speed, event.getYaw());
      } else {
         return movementInputToVelocity(movementInput, speed, yaw);
      }
   }

   @Shadow
   protected abstract void updatePrevPosition();
}
