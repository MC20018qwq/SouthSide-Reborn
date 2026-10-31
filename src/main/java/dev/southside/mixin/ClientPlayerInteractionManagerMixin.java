package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.StateFlags;
import dev.southside.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerMixin {
   @Unique
   private float K;
   @Unique
   private float p;
   @Shadow
   @Final
   public MinecraftClient client;

   @Unique
   private void s(PlayerEntity playerEntity) {
      if (this.client.player != null) {
         this.K = playerEntity.getYaw();
         this.p = playerEntity.getPitch();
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
         playerEntity.setYaw(Disabler.wrapAngleTo(rotation.yaw, RotationUtil.getServerRotation().yaw));
         Rotation rotation2 = RotationUtil.client.player == null && RotationUtil.currentRotation != null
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
         playerEntity.setPitch(rotation2.pitch);
         Disabler.flag6 = true;
      }
   }

   @Unique
   private void v(PlayerEntity playerEntity) {
      if (this.client.player != null) {
         playerEntity.setYaw(this.K);
         playerEntity.setPitch(this.p);
         Disabler.flag6 = false;
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAttackEntityHead(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
      AttackEntityEvent attackEntityEvent = new AttackEntityEvent(entity, EventPhase.PRE);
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
      if (StateFlags.skipSlotSync) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;attackEntity(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/entity/Entity;)V"},
      at = {@At("TAIL")}
   )
   private void onAttackEntityTail(PlayerEntity playerEntity, Entity entity, CallbackInfo callbackInfo) {
      AttackEntityEvent attackEntityEvent = new AttackEntityEvent(entity, EventPhase.POST);
      Southside.INSTANCE.getEventBus().postCancellable(attackEntityEvent);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void onInteractItemHead(PlayerEntity playerEntity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == playerEntity) {
         this.s(playerEntity);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void onInteractBlockHead(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == clientPlayerEntity) {
         this.s(clientPlayerEntity);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractBlockReturn(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == clientPlayerEntity) {
         this.v(clientPlayerEntity);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerInteractionManager;interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractItemReturn(PlayerEntity playerEntity, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (MinecraftClient.getInstance().player == playerEntity) {
         this.v(playerEntity);
      }
   }
}
