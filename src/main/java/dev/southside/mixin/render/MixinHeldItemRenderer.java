package dev.southside.mixin.render;

import dev.southside.Southside;
import dev.southside.event.events.UpdateHeldItemEvent;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.render.LegacyBlockingAnimation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EggItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ExperienceBottleItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.LingeringPotionItem;
import net.minecraft.item.ModelTransformationMode;
import net.minecraft.item.PotionItem;
import net.minecraft.item.ShieldItem;
import net.minecraft.item.SnowballItem;
import net.minecraft.item.SplashPotionItem;
import net.minecraft.item.SwordItem;
import net.minecraft.item.consume.UseAction;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public abstract class MixinHeldItemRenderer {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private ItemStack offHand;

   @Shadow
   public abstract void renderItem(
      LivingEntity entity, ItemStack stack, ModelTransformationMode mode, boolean leftHand,
      MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light
   );

   @Inject(
      method = {"Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderFirstPersonItemHead(
      AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
      ItemStack stack, float equipProgress, MatrixStack matrices, VertexConsumerProvider vertexConsumers,
      int light, CallbackInfo callbackInfo
   ) {
      if (player.isUsingSpyglass()) {
         return;
      }

      OldHitting oldHitting = Southside.INSTANCE.getModuleManager().getModuleByClass(OldHitting.class);
      boolean mainHand = hand == Hand.MAIN_HAND;
      Arm arm = mainHand ? player.getMainArm() : player.getMainArm().getOpposite();
      boolean rightArm = arm == Arm.RIGHT;
      int armDirection = rightArm ? 1 : -1;

      matrices.push();
      if (stack.isEmpty()) {
         if (mainHand && !player.isInvisible()) {
            this.renderArmHoldingItem(matrices, vertexConsumers, light, equipProgress, swingProgress, arm);
         }
      } else if (stack.contains(DataComponentTypes.MAP_ID)) {
         if (mainHand && this.offHand.isEmpty()) {
            this.renderMapInBothHands(matrices, vertexConsumers, light, pitch, equipProgress, swingProgress);
         } else {
            this.renderMapInOneHand(matrices, vertexConsumers, light, equipProgress, arm, swingProgress, stack);
         }
      } else {
         if (stack.isOf(Items.CROSSBOW)) {
            this.applyCrossbowTransform(player, hand, stack, tickDelta, swingProgress, equipProgress, matrices, arm);
         } else if (this.shouldRenderLegacyBlocking(player, mainHand, stack, oldHitting)) {
            oldHitting.applyModeTransform(matrices, armDirection, equipProgress, swingProgress, arm);
         } else {
            if (oldHitting.isEnabled() && mainHand) {
               matrices.translate(oldHitting.mouseXOffset.asDouble(), oldHitting.mouseYOffset.asDouble(), oldHitting.mouseZOffset.asDouble());
            }

            if (player.isUsingItem() && player.getItemUseTimeLeft() > 0 && player.getActiveHand() == hand) {
               this.applyItemUseTransform(player, stack, arm, tickDelta, swingProgress, equipProgress, matrices, oldHitting);
            } else if (player.isUsingRiptide()) {
               this.applyEquipOffset(matrices, arm, equipProgress);
               matrices.translate(armDirection * -0.4F, 0.8F, 0.3F);
               matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(armDirection * 65.0F));
               matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(armDirection * -85.0F));
            } else {
               this.swingArm(swingProgress, equipProgress, matrices, armDirection, arm);
            }
         }

         ModelTransformationMode mode = rightArm ? ModelTransformationMode.FIRST_PERSON_RIGHT_HAND : ModelTransformationMode.FIRST_PERSON_LEFT_HAND;
         this.renderItem(player, stack, mode, !rightArm, matrices, vertexConsumers, light);
      }
      matrices.pop();
      callbackInfo.cancel();
   }

   @Unique
   private boolean hasOffHandProjectileOrPotion(AbstractClientPlayerEntity player) {
      ItemStack stack = player.getOffHandStack();
      return !stack.isEmpty()
         && (stack.getItem() instanceof SnowballItem
            || stack.getItem() instanceof EggItem
            || stack.getItem() instanceof EnderPearlItem
            || stack.getItem() instanceof ExperienceBottleItem
            || stack.getItem() instanceof PotionItem
            || stack.getItem() instanceof LingeringPotionItem
            || stack.getItem() instanceof SplashPotionItem);
   }

   @Unique
   private boolean shouldRenderLegacyBlocking(AbstractClientPlayerEntity player, boolean mainHand, ItemStack stack, OldHitting oldHitting) {
      boolean offHandProjectile = this.hasOffHandProjectileOrPotion(player);
      boolean mainHandConsumable = player.getMainHandStack().getUseAction() == UseAction.EAT
         || player.getMainHandStack().getUseAction() == UseAction.DRINK;
      boolean offHandConsumable = player.getOffHandStack().getUseAction() == UseAction.EAT
         || player.getOffHandStack().getUseAction() == UseAction.DRINK;
      boolean blocking = false;
      if (mainHand) {
         blocking = LegacyBlockingAnimation.isActive()
            || this.client.options.useKey.isPressed()
               && player.currentScreenHandler == player.playerScreenHandler
               && !offHandProjectile
               && !(mainHandConsumable && player.getActiveHand() == Hand.MAIN_HAND)
               && !(offHandConsumable && player.getActiveHand() == Hand.OFF_HAND);
      }

      boolean blockingItem = stack.getItem() instanceof SwordItem;
      if (oldHitting.axeItemTransform.getValue()) {
         blockingItem = stack.getItem() instanceof SwordItem || stack.getItem() instanceof AxeItem;
      }
      return oldHitting.isEnabled() && blockingItem && blocking;
   }

   @Unique
   private void applyCrossbowTransform(
      AbstractClientPlayerEntity player, Hand hand, ItemStack stack, float tickDelta,
      float swingProgress, float equipProgress, MatrixStack matrices, Arm arm
   ) {
      int armDirection = arm == Arm.RIGHT ? 1 : -1;
      boolean charged = CrossbowItem.isCharged(stack);
      if (player.isUsingItem() && player.getItemUseTimeLeft() > 0 && player.getActiveHand() == hand) {
         this.applyEquipOffset(matrices, arm, equipProgress);
         matrices.translate(armDirection * -0.4785682F, -0.094387F, 0.05731531F);
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-11.935F));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(armDirection * 65.3F));
         matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(armDirection * -9.785F));
         float useTicks = (float)stack.getMaxUseTime(player) - ((float)player.getItemUseTimeLeft() - tickDelta + 1.0F);
         float chargeProgress = useTicks / (float)CrossbowItem.getPullTime(stack, player);
         if (chargeProgress > 1.0F) {
            chargeProgress = 1.0F;
         }
         this.applyChargeShake(matrices, useTicks, chargeProgress);
         matrices.translate(chargeProgress * 0.0F, chargeProgress * 0.0F, chargeProgress * 0.04F);
         matrices.scale(1.0F, 1.0F, 1.0F + chargeProgress * 0.2F);
         matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(armDirection * 45.0F));
      } else {
         this.swingArm(swingProgress, equipProgress, matrices, armDirection, arm);
         if (charged && swingProgress < 0.001F && hand == Hand.MAIN_HAND) {
            matrices.translate(armDirection * -0.641864F, 0.0F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(armDirection * 10.0F));
         }
      }
   }

   @Unique
   private void applyItemUseTransform(
      AbstractClientPlayerEntity player, ItemStack stack, Arm arm, float tickDelta,
      float swingProgress, float equipProgress, MatrixStack matrices, OldHitting oldHitting
   ) {
      int armDirection = arm == Arm.RIGHT ? 1 : -1;
      UseAction action = stack.getUseAction();
      if (action == UseAction.NONE) {
         this.applyEquipOffset(matrices, arm, equipProgress);
      } else if (action == UseAction.EAT || action == UseAction.DRINK) {
         this.applyConsumableTransform(player, stack, arm, tickDelta, swingProgress, equipProgress, matrices, oldHitting);
      } else if (action == UseAction.BLOCK) {
         this.applyEquipOffset(matrices, arm, equipProgress);
         if (!(stack.getItem() instanceof ShieldItem)) {
            matrices.translate(armDirection * -0.14142136F, 0.08F, 0.14142136F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-102.25F));
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(armDirection * 13.365F));
            matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(armDirection * 78.05F));
         }
      } else if (action == UseAction.BOW) {
         this.applyBowTransform(player, stack, arm, tickDelta, equipProgress, matrices);
      } else if (action == UseAction.SPEAR) {
         this.applySpearTransform(player, stack, arm, tickDelta, equipProgress, matrices);
      } else if (action == UseAction.BRUSH) {
         this.applyBrushTransformation(matrices, tickDelta, arm, stack, player, equipProgress);
      } else if (action == UseAction.BUNDLE) {
         this.swingArm(swingProgress, equipProgress, matrices, armDirection, arm);
      }
   }

   @Unique
   private void applyBowTransform(AbstractClientPlayerEntity player, ItemStack stack, Arm arm, float tickDelta, float equipProgress, MatrixStack matrices) {
      int armDirection = arm == Arm.RIGHT ? 1 : -1;
      this.applyEquipOffset(matrices, arm, equipProgress);
      matrices.translate(armDirection * -0.2785682F, 0.18344387F, 0.15731531F);
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-13.935F));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(armDirection * 35.3F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(armDirection * -9.785F));
      float useTicks = (float)stack.getMaxUseTime(player) - ((float)player.getItemUseTimeLeft() - tickDelta + 1.0F);
      float chargeProgress = useTicks / 20.0F;
      chargeProgress = (chargeProgress * chargeProgress + chargeProgress * 2.0F) / 3.0F;
      if (chargeProgress > 1.0F) {
         chargeProgress = 1.0F;
      }
      this.applyChargeShake(matrices, useTicks, chargeProgress);
      matrices.translate(chargeProgress * 0.0F, chargeProgress * 0.0F, chargeProgress * 0.04F);
      matrices.scale(1.0F, 1.0F, 1.0F + chargeProgress * 0.2F);
      matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(armDirection * 45.0F));
   }

   @Unique
   private void applySpearTransform(AbstractClientPlayerEntity player, ItemStack stack, Arm arm, float tickDelta, float equipProgress, MatrixStack matrices) {
      int armDirection = arm == Arm.RIGHT ? 1 : -1;
      this.applyEquipOffset(matrices, arm, equipProgress);
      matrices.translate(armDirection * -0.5F, 0.7F, 0.1F);
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-55.0F));
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(armDirection * 35.3F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(armDirection * -9.785F));
      float useTicks = (float)stack.getMaxUseTime(player) - ((float)player.getItemUseTimeLeft() - tickDelta + 1.0F);
      float chargeProgress = useTicks / 10.0F;
      if (chargeProgress > 1.0F) {
         chargeProgress = 1.0F;
      }
      this.applyChargeShake(matrices, useTicks, chargeProgress);
      matrices.translate(0.0F, 0.0F, chargeProgress * 0.2F);
      matrices.scale(1.0F, 1.0F, 1.0F + chargeProgress * 0.2F);
      matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(armDirection * 45.0F));
   }

   @Unique
   private void applyChargeShake(MatrixStack matrices, float useTicks, float chargeProgress) {
      if (chargeProgress > 0.1F) {
         float wave = MathHelper.sin((useTicks - 0.1F) * 1.3F);
         float shake = wave * (chargeProgress - 0.1F);
         matrices.translate(shake * 0.0F, shake * 0.004F, shake * 0.0F);
      }
   }

   @Unique
   private void applyConsumableTransform(
      AbstractClientPlayerEntity player, ItemStack stack, Arm arm, float tickDelta,
      float swingProgress, float equipProgress, MatrixStack matrices, OldHitting oldHitting
   ) {
      boolean legacyAnimation = oldHitting.isEnabled();
      if (legacyAnimation && swingProgress != 0.0F) {
         int armDirection = arm == Arm.RIGHT ? 1 : -1;
         matrices.translate((double)armDirection * 0.56, -0.52 + (double)equipProgress * -0.6, -0.72);
         float swing = MathHelper.sin(swingProgress * swingProgress * (float)Math.PI);
         matrices.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(swing * 20.0F));
         matrices.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees(swing * 20.0F));
         matrices.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(swing * 80.0F));
         matrices.translate(-0.8F, 0.2F, 0.0F);
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30.0F));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(60.0F));
         matrices.scale(1.4F, 1.4F, 1.4F);
      } else {
         this.applyEatOrDrinkTransformation(matrices, tickDelta, arm, stack, player);
         this.applyEquipOffset(matrices, arm, equipProgress);
         if (legacyAnimation) {
            this.applyConsumableSwingTransform(matrices, swingProgress);
         }
      }
   }

   @Unique
   private void applyConsumableSwingTransform(MatrixStack matrices, float swingProgress) {
      float squaredSwing = MathHelper.sin(swingProgress * swingProgress * (float)Math.PI);
      float rootedSwing = MathHelper.sin(MathHelper.sqrt(swingProgress) * (float)Math.PI);
      matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(squaredSwing * -20.0F));
      matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rootedSwing * -20.0F));
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rootedSwing * -80.0F));
   }

   @Shadow
   protected abstract void renderMapInBothHands(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float pitch, float equipProgress, float swingProgress);

   @Shadow
   protected abstract void swingArm(float swingProgress, float equipProgress, MatrixStack matrices, int armDirection, Arm arm);

   @Shadow
   protected abstract void applyEatOrDrinkTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack stack, PlayerEntity player);

   @Shadow
   protected abstract void applyEquipOffset(MatrixStack matrices, Arm arm, float equipProgress);

   @Redirect(
      method = {"Lnet/minecraft/client/render/item/HeldItemRenderer;updateHeldItems()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;"
      )
   )
   public ItemStack redirectUpdateMainHandItem(ClientPlayerEntity player) {
      UpdateHeldItemEvent event = new UpdateHeldItemEvent(Hand.MAIN_HAND, player.getMainHandStack());
      if (player == MinecraftClient.getInstance().player) {
         Southside.INSTANCE.getEventBus().postCancellable(event);
      }
      return event.getItemStack();
   }

   @Shadow
   protected abstract void applyBrushTransformation(MatrixStack matrices, float tickDelta, Arm arm, ItemStack stack, PlayerEntity player, float equipProgress);

   @Redirect(
      method = {"Lnet/minecraft/client/render/item/HeldItemRenderer;updateHeldItems()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getOffHandStack()Lnet/minecraft/item/ItemStack;"
      )
   )
   public ItemStack redirectUpdateOffHandItem(ClientPlayerEntity player) {
      UpdateHeldItemEvent event = new UpdateHeldItemEvent(Hand.OFF_HAND, player.getOffHandStack());
      if (player == MinecraftClient.getInstance().player) {
         Southside.INSTANCE.getEventBus().postCancellable(event);
      }
      return event.getItemStack();
   }

   @Shadow
   protected abstract void renderArmHoldingItem(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float equipProgress, float swingProgress, Arm arm);

   @Shadow
   protected abstract void renderMapInOneHand(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, float equipProgress, Arm arm, float swingProgress, ItemStack stack);
}
