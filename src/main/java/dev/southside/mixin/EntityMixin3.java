package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.impl.EntityMoveEvent;
import dev.southside.event.impl.EntityUpdateVelocityInvokeEvent;
import dev.southside.event.impl.EntityUpdateVelocityPostEvent;
import dev.southside.module.ModuleManager;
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
public abstract class EntityMixin3 {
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
   protected static Vec3d movementInputToVelocity(Vec3d vec3d, float f, float f2) {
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
      return entity instanceof ClientPlayerEntity ? false : entity.isControlledByPlayer();
   }

   @Inject(
      method = {"Lnet/minecraft/entity/Entity;getBoundingBox()Lnet/minecraft/util/math/Box;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   public final void onGetBoundingBoxHead(CallbackInfoReturnable<Box> callbackInfoReturnable) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<HitBox> clazz = HitBox.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      HitBox hitBox = (HitBox)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      if (hitBox.isEnabled()
         && MinecraftClient.getInstance() != null
         && MinecraftClient.getInstance().player != null
         && this.getId() != MinecraftClient.getInstance().player.getId()) {
         callbackInfoReturnable.setReturnValue(
            new Box(
               this.boundingBox.minX - (double)(hitBox.XZExpand.getValue().floatValue() / 2.0F),
               this.boundingBox.minY - (double)(hitBox.YExpand.getValue().floatValue() / 2.0F),
               this.boundingBox.minZ - (double)(hitBox.XZExpand.getValue().floatValue() / 2.0F),
               this.boundingBox.maxX + (double)(hitBox.XZExpand.getValue().floatValue() / 2.0F),
               this.boundingBox.maxY + (double)(hitBox.YExpand.getValue().floatValue() / 2.0F),
               this.boundingBox.maxZ + (double)(hitBox.XZExpand.getValue().floatValue() / 2.0F)
            )
         );
      }
   }

   @Shadow
   protected abstract Box calculateDefaultBoundingBox(Vec3d vec3d);

   @Shadow
   public abstract Vec3d getVelocity();

   @Inject(
      method = {"Lnet/minecraft/entity/Entity;updateVelocity(FLnet/minecraft/util/math/Vec3d;)V"},
      at = {@At("TAIL")}
   )
   public void onUpdateVelocityTail(float f, Vec3d vec3d, CallbackInfo callbackInfo) {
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
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NoPush> clazz = NoPush.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      if (((NoPush)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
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
   public void onMoveHead(MovementType movementType, Vec3d vec3d, CallbackInfo callbackInfo) {
      EntityMoveEvent entityMoveEvent = new EntityMoveEvent();
      Southside.INSTANCE.getEventBus().postCancellable(entityMoveEvent);
      if (entityMoveEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Shadow
   public abstract void setPos(double d, double d2, double d3);

   @Shadow
   protected abstract void setRotation(float f, float f2);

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
   public Vec3d redirectUpdateVelocity(Vec3d vec3d, float f, float f2) {
      if ((Entity)(Object)this == MinecraftClient.getInstance().player) {
         EntityUpdateVelocityInvokeEvent entityUpdateVelocityInvokeEvent = (EntityUpdateVelocityInvokeEvent)Southside.INSTANCE
            .getEventBus()
            .dispatch(new EntityUpdateVelocityInvokeEvent(f2));
         return movementInputToVelocity(vec3d, f, entityUpdateVelocityInvokeEvent.getVelocityScale());
      } else {
         return movementInputToVelocity(vec3d, f, f2);
      }
   }

   @Shadow
   protected abstract void updatePrevPosition();
}
