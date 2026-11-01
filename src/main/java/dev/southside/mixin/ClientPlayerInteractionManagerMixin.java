package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.utils.types.Rotation;
import dev.southside.manager.PacketOrderManager;
import dev.southside.utils.rotation.RotationUtils;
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
         Rotation rotation = RotationUtils.client.player == null && RotationUtils.rotation != null
            ? RotationUtils.rotation
            : (
               RotationUtils.client.player == null && RotationUtils.rotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtils.rotation == null
                        ? new Rotation(RotationUtils.client.player.getYaw(), RotationUtils.client.player.getPitch())
                        : RotationUtils.rotation
                  )
            );
         playerEntity.setYaw(Disabler.wrapAngleTo(rotation.yaw, RotationUtils.getServerRotation().yaw));
         Rotation rotation2 = RotationUtils.client.player == null && RotationUtils.rotation != null
            ? RotationUtils.rotation
            : (
               RotationUtils.client.player == null && RotationUtils.rotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtils.rotation == null
                        ? new Rotation(RotationUtils.client.player.getYaw(), RotationUtils.client.player.getPitch())
                        : RotationUtils.rotation
                  )
            );
         playerEntity.setPitch(rotation2.pitch);
         Disabler.setRotationAdjustmentsSuppressed(true);
      }
   }

   @Unique
   private void v(PlayerEntity playerEntity) {
      if (this.client.player != null) {
         playerEntity.setYaw(this.K);
         playerEntity.setPitch(this.p);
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
