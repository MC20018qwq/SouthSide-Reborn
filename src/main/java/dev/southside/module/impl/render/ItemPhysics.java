package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.ItemEntityRenderEvent;
import dev.southside.event.events.ItemTransformEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.render.EntityRenderStateAccessor;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.json.Transformation;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;

public class ItemPhysics extends Module {
   public final Switch randomRotation = new Switch("RandomRotation", true);
   private final Random random = Random.createLocal();
   private boolean cancelVanillaTransform;

   public ItemPhysics() {
      super(Category.Render, "ItemPhysics");
   }

   @EventHandler
   public void onItemTransform(ItemTransformEvent event) {
      if (cancelVanillaTransform) {
         event.cancel();
      }
   }

   @EventHandler
   public void onItemEntityRender(ItemEntityRenderEvent event) {
      if (!(event.renderState instanceof ItemEntityRenderState state) || state.itemRenderState.isEmpty()) {
         return;
      }
      ItemRenderState item = state.itemRenderState;
      MatrixStack matrices = event.matrixStack;
      boolean flat = !item.hasDepth();
      boolean previousTransformState = cancelVanillaTransform;
      matrices.push();
      try {
         random.setSeed(state.seed);
         Transformation transformation = item.getTransformation();
         applyFlatTransformation(matrices, transformation);
         matrices.translate(0.0F, 0.25F * transformation.scale.y(), 0.0F);
         if (state instanceof EntityRenderStateAccessor accessor
            && accessor.getEntity() instanceof ItemEntity entity && entity.isTouchingWater()) {
            matrices.translate(0.0F, 0.333F, 0.0F);
         }
         matrices.translate(0.0F, 0.001F, 0.0F);
         if (flat) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
         }
         if (randomRotation.getValue()) {
            RotationAxis axis = flat ? RotationAxis.POSITIVE_Z : RotationAxis.POSITIVE_Y;
            matrices.multiply(axis.rotationDegrees((random.nextFloat() * 2.0F - 1.0F) * 90.0F));
         }
         cancelVanillaTransform = true;
         for (int copy = 0; copy < state.renderedAmount; copy++) {
            matrices.push();
            try {
               if (copy > 0) {
                  float offsetX = (random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  float offsetOther = (random.nextFloat() * 2.0F - 1.0F) * 0.15F;
                  matrices.translate(offsetX, flat ? offsetOther : 0.0F, flat ? 0.0F : offsetOther);
               }
               item.render(matrices, event.vertexConsumerProvider, event.number.intValue(), OverlayTexture.DEFAULT_UV);
            } finally {
               matrices.pop();
            }
            float spacing = Math.max(random.nextFloat() * 0.0625F, 0.03125F);
            matrices.translate(0.0F, flat ? 0.0F : spacing, flat ? -spacing : 0.0F);
         }
      } finally {
         cancelVanillaTransform = previousTransformState;
         matrices.pop();
      }
      event.cancel();
   }

   private void applyFlatTransformation(MatrixStack matrices, Transformation transformation) {
      float translationY = transformation.translation.y;
      try {
         transformation.translation.y = 0.0F;
         transformation.apply(false, matrices);
      } finally {
         transformation.translation.y = translationY;
      }
   }
}
