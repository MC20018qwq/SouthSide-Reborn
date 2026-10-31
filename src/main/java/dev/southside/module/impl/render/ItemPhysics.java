package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ItemEntityRenderEvent;
import dev.southside.event.impl.ItemTransformEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.render.EntityRenderStateAccessor;
import lombok.SneakyThrows;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;

public class ItemPhysics extends Module {
   public final BooleanSetting randomRotation = new BooleanSetting("RandomRotation", true);
   public final Random random = Random.createLocal();
   public static final float FLOAT_VALUE = 0.0625F;
   public boolean cancelVanillaTransform;

   public void applyWaterOffset(MatrixStack matrixStack, ItemEntityRenderState itemEntityRenderState) {
      if (itemEntityRenderState instanceof EntityRenderStateAccessor entityRenderStateAccessor && entityRenderStateAccessor.getEntity() instanceof ItemEntity itemEntity && itemEntity.isTouchingWater()) {
         matrixStack.translate(0.0F, 0.333F, 0.0F);
      }
   }

   @EventTarget
   public void onItemTransform(ItemTransformEvent itemTransformEvent) {
      if (this.cancelVanillaTransform) {
         itemTransformEvent.cancel();
      }
   }

   public ItemPhysics() {
      super(Category.Render, "ItemPhysics");
   }

   @EventTarget
   @SneakyThrows
   public void onItemEntityRender(ItemEntityRenderEvent itemEntityRenderEvent) {
      ItemEntityRenderState renderState = (ItemEntityRenderState)itemEntityRenderEvent.renderState;
      MatrixStack matrixStack = itemEntityRenderEvent.matrixStack;
      VertexConsumerProvider vertexConsumerProvider = itemEntityRenderEvent.vertexConsumerProvider;
      int n = itemEntityRenderEvent.number.intValue();
      ItemRenderState itemRenderState = renderState.itemRenderState;
      if (!itemRenderState.isEmpty()) {
         boolean flag;
         if (!itemRenderState.hasDepth()) {
            flag = true;
         } else {
            flag = false;
         }

         boolean flag2 = flag;
         Transformation transformation = itemRenderState.getTransformation();
         matrixStack.push();

         try {
            this.random.setSeed((long)renderState.seed);
            this.applyTransformationFlat(matrixStack, transformation);
            float f = transformation.scale.y();
            matrixStack.translate(0.0F, 0.25F * f, 0.0F);
            this.applyWaterOffset(matrixStack, renderState);
            matrixStack.translate(0.0F, 0.001F, 0.0F);
            if (flag2) {
               matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            }

            if (this.randomRotation.getValue()) {
               RotationAxis rotationAxis;
               if (flag2) {
                  rotationAxis = RotationAxis.POSITIVE_Z;
               } else {
                  rotationAxis = RotationAxis.POSITIVE_Y;
               }

               float f2 = (this.random.nextFloat() * 2.0F - 1.0F) * 90.0F;
               matrixStack.multiply(rotationAxis.rotationDegrees(f2));
            }

            this.cancelVanillaTransform = true;
            int renderedAmount = renderState.renderedAmount;

            for (int i = 0; i < renderedAmount; i++) {
               matrixStack.push();
               if (i > 0) {
                  float f3 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  float f4 = (this.random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  if (flag2) {
                     matrixStack.translate(f3, f4, 0.0F);
                  } else {
                     matrixStack.translate(f3, 0.0F, f4);
                  }
               }

               itemRenderState.render(matrixStack, vertexConsumerProvider, n, OverlayTexture.DEFAULT_UV);
               matrixStack.pop();
               float f5 = Math.max(this.random.nextFloat() * 0.0625F, 0.03125F);
               if (flag2) {
                  matrixStack.translate(0.0F, 0.0F, -f5);
               } else {
                  matrixStack.translate(0.0F, f5, 0.0F);
               }
            }

            this.cancelVanillaTransform = false;
         } finally {
            this.cancelVanillaTransform = false;
            matrixStack.pop();
         }

         itemEntityRenderEvent.cancel();
      }
   }

   public void applyTransformationFlat(MatrixStack matrixStack, Transformation transformation) {
      float f = transformation.translation.y;
      transformation.translation.y = 0.0F;
      transformation.apply(false, matrixStack);
      transformation.translation.y = f;
   }
}
