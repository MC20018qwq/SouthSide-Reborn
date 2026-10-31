package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.impl.UpdateHeldItemsEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.render.ItemPhysics;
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
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemRenderer.class})
public abstract class HeldItemRendererMixin {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   private ItemStack offHand;

   @Shadow
   public abstract void renderItem(
      LivingEntity livingEntity, ItemStack itemStack, ModelTransformationMode modelTransformationMode, boolean flag, MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n
   );

   private boolean L(AbstractClientPlayerEntity abstractClientPlayerEntity) {
      ItemStack offHandStack = abstractClientPlayerEntity.getOffHandStack();
      boolean flag;
      if (offHandStack.isEmpty()
         || !(offHandStack.getItem() instanceof SnowballItem)
            && !(offHandStack.getItem() instanceof EggItem)
            && !(offHandStack.getItem() instanceof EnderPearlItem)
            && !(offHandStack.getItem() instanceof ExperienceBottleItem)
            && !(offHandStack.getItem() instanceof PotionItem)
            && !(offHandStack.getItem() instanceof LingeringPotionItem)
            && !(offHandStack.getItem() instanceof SplashPotionItem)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @Inject(
      method = {"Lnet/minecraft/client/render/item/HeldItemRenderer;renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderFirstPersonItemHead(
      AbstractClientPlayerEntity abstractClientPlayerEntity,
      float f,
      float f2,
      Hand hand,
      float f3,
      ItemStack itemStack,
      float f4,
      MatrixStack matrixStack,
      VertexConsumerProvider vertexConsumerProvider,
      int n,
      CallbackInfo callbackInfo
   ) {
      if (!abstractClientPlayerEntity.isUsingSpyglass()) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<OldHitting> clazz = OldHitting.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         OldHitting oldHitting = (OldHitting)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
         boolean flag;
         if (hand == Hand.MAIN_HAND) {
            flag = true;
         } else {
            flag = false;
         }

         Arm arm;
         if (flag) {
            arm = abstractClientPlayerEntity.getMainArm();
         } else {
            arm = abstractClientPlayerEntity.getMainArm().getOpposite();
         }

         boolean flag2;
         if (arm == Arm.RIGHT) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         byte b;
         if (flag2) {
            b = 1;
         } else {
            b = -1;
         }

         matrixStack.push();
         if (itemStack.isEmpty()) {
            if (flag && !abstractClientPlayerEntity.isInvisible()) {
               this.renderArmHoldingItem(matrixStack, vertexConsumerProvider, n, f4, f3, arm);
            }
         } else if (itemStack.contains(DataComponentTypes.MAP_ID)) {
            if (flag && this.offHand.isEmpty()) {
               this.renderMapInBothHands(matrixStack, vertexConsumerProvider, n, f2, f4, f3);
            } else {
               this.renderMapInOneHand(matrixStack, vertexConsumerProvider, n, f4, arm, f3, itemStack);
            }
         } else if (itemStack.isOf(Items.CROSSBOW)) {
            boolean flag3 = CrossbowItem.isCharged(itemStack);
            if (abstractClientPlayerEntity.isUsingItem() && abstractClientPlayerEntity.getItemUseTimeLeft() > 0 && abstractClientPlayerEntity.getActiveHand() == hand) {
               this.applyEquipOffset(matrixStack, arm, f4);
               matrixStack.translate((float)b * -0.4785682F, -0.094387F, 0.05731531F);
               matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-11.935F));
               matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * 65.3F));
               matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)b * -9.785F));
               float f5 = (float)itemStack.getMaxUseTime(abstractClientPlayerEntity) - ((float)abstractClientPlayerEntity.getItemUseTimeLeft() - f + 1.0F);
               float pullTime = f5 / (float)CrossbowItem.getPullTime(itemStack, abstractClientPlayerEntity);
               if (pullTime > 1.0F) {
                  pullTime = 1.0F;
               }

               if (pullTime > 0.1F) {
                  float f6 = MathHelper.sin((f5 - 0.1F) * 1.3F);
                  float f7 = pullTime - 0.1F;
                  float f8 = f6 * f7;
                  matrixStack.translate(f8 * 0.0F, f8 * 0.004F, f8 * 0.0F);
               }

               matrixStack.translate(pullTime * 0.0F, pullTime * 0.0F, pullTime * 0.04F);
               matrixStack.scale(1.0F, 1.0F, 1.0F + pullTime * 0.2F);
               matrixStack.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees((float)b * 45.0F));
            } else {
               this.swingArm(f3, f4, matrixStack, b, arm);
               if (flag3 && f3 < 0.001F && flag) {
                  matrixStack.translate((float)b * -0.641864F, 0.0F, 0.0F);
                  matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * 10.0F));
               }
            }

            AbstractClientPlayerEntity abstractClientPlayerEntity2;
            ItemStack itemStack2;
            ModelTransformationMode modelTransformationMode;
            if (!flag2) {
               modelTransformationMode = ModelTransformationMode.FIRST_PERSON_LEFT_HAND;
               itemStack2 = itemStack;
               abstractClientPlayerEntity2 = abstractClientPlayerEntity;
            } else {
               modelTransformationMode = ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
               itemStack2 = itemStack;
               abstractClientPlayerEntity2 = abstractClientPlayerEntity;
            }

            AbstractClientPlayerEntity abstractClientPlayerEntity3;
            ItemStack itemStack3;
            ModelTransformationMode modelTransformationMode2;
            boolean flag4;
            if (flag2) {
               flag4 = false;
               modelTransformationMode2 = modelTransformationMode;
               itemStack3 = itemStack2;
               abstractClientPlayerEntity3 = abstractClientPlayerEntity2;
            } else {
               flag4 = true;
               modelTransformationMode2 = modelTransformationMode;
               itemStack3 = itemStack2;
               abstractClientPlayerEntity3 = abstractClientPlayerEntity2;
            }

            this.renderItem(abstractClientPlayerEntity3, itemStack3, modelTransformationMode2, flag4, matrixStack, vertexConsumerProvider, n);
         } else {
            boolean flag5 = this.L(abstractClientPlayerEntity);
            boolean flag6;
            if (abstractClientPlayerEntity.getMainHandStack().getUseAction() != UseAction.EAT && abstractClientPlayerEntity.getMainHandStack().getUseAction() != UseAction.DRINK) {
               flag6 = false;
            } else {
               flag6 = true;
            }

            boolean flag7;
            if (abstractClientPlayerEntity.getOffHandStack().getUseAction() != UseAction.EAT && abstractClientPlayerEntity.getOffHandStack().getUseAction() != UseAction.DRINK) {
               flag7 = false;
            } else {
               flag7 = true;
            }

            boolean flag8;
            if (flag || !this.client.options.useKey.isPressed() || !flag5 && (!flag7 || abstractClientPlayerEntity.getActiveHand() != Hand.OFF_HAND)) {
               flag8 = false;
            } else {
               flag8 = true;
            }

            boolean flag9 = false;
            if (flag) {
               boolean flag10;
               if (!ItemPhysics.isItemPhysicsEnabled()
                  && (
                     !this.client.options.useKey.isPressed()
                        || abstractClientPlayerEntity.currentScreenHandler != abstractClientPlayerEntity.playerScreenHandler
                        || flag5
                        || flag6 && abstractClientPlayerEntity.getActiveHand() == Hand.MAIN_HAND
                        || flag7 && abstractClientPlayerEntity.getActiveHand() == Hand.OFF_HAND
                  )) {
                  flag10 = false;
               } else {
                  flag10 = true;
               }

               flag9 = flag10;
            }

            boolean flag11 = itemStack.getItem() instanceof SwordItem;
            if (oldHitting.axeItemTransform.getValue()) {
               boolean flag12;
               if (!(itemStack.getItem() instanceof SwordItem) && !(itemStack.getItem() instanceof AxeItem)) {
                  flag12 = false;
               } else {
                  flag12 = true;
               }

               flag11 = flag12;
            }

            if (oldHitting.isEnabled() && flag11 && flag9 && !flag8) {
               float f9 = (float)b;
               oldHitting.applyModeTransform(matrixStack, f9, f4, f3, arm);
            } else {
               if (oldHitting.isEnabled() && flag) {
                  matrixStack.translate(oldHitting.mouseXOffset.asDouble(), oldHitting.mouseYOffset.asDouble(), oldHitting.mouseZOffset.asDouble());
               }

               if (abstractClientPlayerEntity.isUsingItem() && abstractClientPlayerEntity.getItemUseTimeLeft() > 0 && abstractClientPlayerEntity.getActiveHand() == hand) {
                  UseAction useAction = itemStack.getUseAction();
                  if (useAction == UseAction.NONE) {
                     this.applyEquipOffset(matrixStack, arm, f4);
                  } else if (useAction != UseAction.EAT && useAction != UseAction.DRINK) {
                     if (useAction == UseAction.BLOCK) {
                        this.applyEquipOffset(matrixStack, arm, f4);
                        if (!(itemStack.getItem() instanceof ShieldItem)) {
                           matrixStack.translate((float)b * -0.14142136F, 0.08F, 0.14142136F);
                           matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-102.25F));
                           matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * 13.365F));
                           matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)b * 78.05F));
                        }
                     } else if (useAction == UseAction.BOW) {
                        this.applyEquipOffset(matrixStack, arm, f4);
                        matrixStack.translate((float)b * -0.2785682F, 0.18344387F, 0.15731531F);
                        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-13.935F));
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * 35.3F));
                        matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)b * -9.785F));
                        float f10 = (float)itemStack.getMaxUseTime(abstractClientPlayerEntity) - ((float)abstractClientPlayerEntity.getItemUseTimeLeft() - f + 1.0F);
                        float f11 = f10 / 20.0F;
                        f11 = (f11 * f11 + f11 * 2.0F) / 3.0F;
                        if (f11 > 1.0F) {
                           f11 = 1.0F;
                        }

                        if (f11 > 0.1F) {
                           float f12 = MathHelper.sin((f10 - 0.1F) * 1.3F);
                           float f13 = f11 - 0.1F;
                           float f14 = f12 * f13;
                           matrixStack.translate(f14 * 0.0F, f14 * 0.004F, f14 * 0.0F);
                        }

                        matrixStack.translate(f11 * 0.0F, f11 * 0.0F, f11 * 0.04F);
                        matrixStack.scale(1.0F, 1.0F, 1.0F + f11 * 0.2F);
                        matrixStack.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees((float)b * 45.0F));
                     } else if (useAction == UseAction.SPEAR) {
                        this.applyEquipOffset(matrixStack, arm, f4);
                        matrixStack.translate((float)b * -0.5F, 0.7F, 0.1F);
                        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-55.0F));
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * 35.3F));
                        matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)b * -9.785F));
                        float f15 = (float)itemStack.getMaxUseTime(abstractClientPlayerEntity) - ((float)abstractClientPlayerEntity.getItemUseTimeLeft() - f + 1.0F);
                        float f16 = f15 / 10.0F;
                        if (f16 > 1.0F) {
                           f16 = 1.0F;
                        }

                        if (f16 > 0.1F) {
                           float f17 = MathHelper.sin((f15 - 0.1F) * 1.3F);
                           float f18 = f16 - 0.1F;
                           float f19 = f17 * f18;
                           matrixStack.translate(f19 * 0.0F, f19 * 0.004F, f19 * 0.0F);
                        }

                        matrixStack.translate(0.0F, 0.0F, f16 * 0.2F);
                        matrixStack.scale(1.0F, 1.0F, 1.0F + f16 * 0.2F);
                        matrixStack.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees((float)b * 45.0F));
                     } else if (useAction == UseAction.BRUSH) {
                        this.applyBrushTransformation(matrixStack, f, arm, itemStack, abstractClientPlayerEntity, f4);
                     } else if (useAction == UseAction.BUNDLE) {
                        this.swingArm(f3, f4, matrixStack, b, arm);
                     }
                  } else if (oldHitting.isEnabled()) {
                     if (f3 != 0.0F) {
                        matrixStack.translate((double)b * 0.56, -0.52 + (double)f4 * -0.6, -0.72);
                        float f20 = MathHelper.sin(f3 * f3 * (float) Math.PI);
                        matrixStack.multiply(RotationAxis.NEGATIVE_Y.rotationDegrees(f20 * 20.0F));
                        matrixStack.multiply(RotationAxis.NEGATIVE_Z.rotationDegrees(f20 * 20.0F));
                        matrixStack.multiply(RotationAxis.NEGATIVE_X.rotationDegrees(f20 * 80.0F));
                        matrixStack.translate(-0.8F, 0.2F, 0.0F);
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(30.0F));
                        matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-80.0F));
                        matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(60.0F));
                        matrixStack.scale(1.4F, 1.4F, 1.4F);
                     } else {
                        this.applyEatOrDrinkTransformation(matrixStack, f, arm, itemStack, abstractClientPlayerEntity);
                        this.applyEquipOffset(matrixStack, arm, f4);
                        this.A(matrixStack, f3);
                     }
                  } else {
                     this.applyEatOrDrinkTransformation(matrixStack, f, arm, itemStack, abstractClientPlayerEntity);
                     this.applyEquipOffset(matrixStack, arm, f4);
                  }
               } else if (abstractClientPlayerEntity.isUsingRiptide()) {
                  this.applyEquipOffset(matrixStack, arm, f4);
                  matrixStack.translate((float)b * -0.4F, 0.8F, 0.3F);
                  matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees((float)b * 65.0F));
                  matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float)b * -85.0F));
               } else {
                  this.swingArm(f3, f4, matrixStack, b, arm);
               }
            }

            AbstractClientPlayerEntity abstractClientPlayerEntity4;
            ItemStack itemStack4;
            ModelTransformationMode modelTransformationMode3;
            if (!flag2) {
               modelTransformationMode3 = ModelTransformationMode.FIRST_PERSON_LEFT_HAND;
               itemStack4 = itemStack;
               abstractClientPlayerEntity4 = abstractClientPlayerEntity;
            } else {
               modelTransformationMode3 = ModelTransformationMode.FIRST_PERSON_RIGHT_HAND;
               itemStack4 = itemStack;
               abstractClientPlayerEntity4 = abstractClientPlayerEntity;
            }

            AbstractClientPlayerEntity abstractClientPlayerEntity5;
            ItemStack itemStack5;
            ModelTransformationMode modelTransformationMode4;
            boolean flag13;
            if (flag2) {
               flag13 = false;
               modelTransformationMode4 = modelTransformationMode3;
               itemStack5 = itemStack4;
               abstractClientPlayerEntity5 = abstractClientPlayerEntity4;
            } else {
               flag13 = true;
               modelTransformationMode4 = modelTransformationMode3;
               itemStack5 = itemStack4;
               abstractClientPlayerEntity5 = abstractClientPlayerEntity4;
            }

            this.renderItem(abstractClientPlayerEntity5, itemStack5, modelTransformationMode4, flag13, matrixStack, vertexConsumerProvider, n);
         }

         matrixStack.pop();
         callbackInfo.cancel();
      }
   }

   @Shadow
   protected abstract void renderMapInBothHands(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, float f, float f2, float f3);

   @Shadow
   protected abstract void swingArm(float f, float f2, MatrixStack matrixStack, int n, Arm arm);

   @Shadow
   protected abstract void applyEatOrDrinkTransformation(MatrixStack matrixStack, float f, Arm arm, ItemStack itemStack, PlayerEntity playerEntity);

   private void A(MatrixStack matrixStack, float f) {
      float f2 = MathHelper.sin(f * f * (float) Math.PI);
      float f3 = MathHelper.sin(MathHelper.sqrt(f) * (float) Math.PI);
      matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f2 * -20.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f3 * -20.0F));
      matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f3 * -80.0F));
   }

   @Shadow
   protected abstract void applyEquipOffset(MatrixStack matrixStack, Arm arm, float f);

   @Redirect(
      method = {"Lnet/minecraft/client/render/item/HeldItemRenderer;updateHeldItems()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;"
      )
   )
   public ItemStack redirectUpdateHeldItems(ClientPlayerEntity clientPlayerEntity) {
      UpdateHeldItemsEvent updateHeldItemsEvent = new UpdateHeldItemsEvent(Hand.MAIN_HAND, clientPlayerEntity.getMainHandStack());
      if (clientPlayerEntity == MinecraftClient.getInstance().player) {
         Southside.INSTANCE.getEventBus().postCancellable(updateHeldItemsEvent);
      }

      return updateHeldItemsEvent.getItemStack();
   }

   @Shadow
   protected abstract void applyBrushTransformation(MatrixStack matrixStack, float f, Arm arm, ItemStack itemStack, PlayerEntity playerEntity, float f2);

   @Redirect(
      method = {"Lnet/minecraft/client/render/item/HeldItemRenderer;updateHeldItems()V"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getOffHandStack()Lnet/minecraft/item/ItemStack;"
      )
   )
   public ItemStack redirectUpdateHeldItems2(ClientPlayerEntity clientPlayerEntity) {
      UpdateHeldItemsEvent updateHeldItemsEvent = new UpdateHeldItemsEvent(Hand.OFF_HAND, clientPlayerEntity.getOffHandStack());
      if (clientPlayerEntity == MinecraftClient.getInstance().player) {
         Southside.INSTANCE.getEventBus().postCancellable(updateHeldItemsEvent);
      }

      return updateHeldItemsEvent.getItemStack();
   }

   @Shadow
   protected abstract void renderArmHoldingItem(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, float f, float f2, Arm arm);

   @Shadow
   protected abstract void renderMapInOneHand(MatrixStack matrixStack, VertexConsumerProvider vertexConsumerProvider, int n, float f, Arm arm, float f2, ItemStack itemStack);
}
