package dev.southside.mixin.network;

import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.utils.types.Rotation;
import dev.southside.manager.PacketOrderManager;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.world.MenuIslandVisitor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class MixinClientPlayerInteractionManager {
   @Unique
   private float savedYaw;
   @Unique
   private float savedPitch;
   @Shadow
   @Final
   public MinecraftClient client;

   @Unique
   private void applyInteractionRotation(PlayerEntity playerEntity) {
      if (this.client.player != null) {
         this.savedYaw = playerEntity.getYaw();
         this.savedPitch = playerEntity.getPitch();
         Rotation yawRotation = RotationUtils.getRotationSafely();
         playerEntity.setYaw(Disabler.wrapAngleTo(yawRotation.yaw, RotationUtils.getServerRotation().yaw));
         Rotation pitchRotation = RotationUtils.getRotationSafely();
         playerEntity.setPitch(pitchRotation.pitch);
         Disabler.setRotationAdjustmentsSuppressed(true);
      }
   }

   @Unique
   private void restorePlayerRotation(PlayerEntity playerEntity) {
      if (this.client.player != null) {
         playerEntity.setYaw(this.savedYaw);
         playerEntity.setPitch(this.savedPitch);
         Disabler.setRotationAdjustmentsSuppressed(false);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAttackEntityHead(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
      AttackEntityEvent attackEntityEvent = new AttackEntityEvent(entity, Stage.PRE);
      Southside.INSTANCE.getEventBus().postCancellable(attackEntityEvent);
      if (attackEntityEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;syncSelectedSlot()V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSyncSelectedSlotHead(CallbackInfo callbackInfo) {
      if (PacketOrderManager.rightClicking) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("TAIL")}
   )
   private void onAttackEntityTail(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
      AttackEntityEvent attackEntityEvent = new AttackEntityEvent(entity, Stage.POST);
      Southside.INSTANCE.getEventBus().postCancellable(attackEntityEvent);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void onInteractItemHead(PlayerEntity playerEntity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == playerEntity) {
         this.applyInteractionRotation(playerEntity);
      }
   }

   /** A sneaking player right-clicking the seated menu figure gets its own reaction. */
   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactEntityAtLocation(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;Lnet/minecraft/util/hit/EntityHitResult;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractEntityAtLocationHead(PlayerEntity playerEntity, Entity entity, EntityHitResult hitResult,
                                               Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (hand != Hand.MAIN_HAND || !(entity instanceof MenuIslandVisitor visitor)) {
         return;
      }
      if (!playerEntity.isSneaking()) {
         return;
      }
      MenuIslandVisitor.onTouched(visitor, playerEntity);
      callbackInfoReturnable.setReturnValue(ActionResult.SUCCESS);
      callbackInfoReturnable.cancel();
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void onInteractBlockHead(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == clientPlayerEntity) {
         this.applyInteractionRotation(clientPlayerEntity);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractBlockReturn(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == clientPlayerEntity) {
         this.restorePlayerRotation(clientPlayerEntity);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractItemReturn(PlayerEntity playerEntity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == playerEntity) {
         this.restorePlayerRotation(playerEntity);
      }
   }
}
