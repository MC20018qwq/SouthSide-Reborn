package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.ItemEntityRenderEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class Item2D extends Module {
   public final Slider scale = new Slider("Scale", 1.0F, 0.3F, 3.0F, 0.1F);
   public final Switch bobbing = new Switch("Bobbing", true);

   public Item2D() {
      super(Category.Render, "Item2D", "Render dropped items as flat 2D sprites facing the camera");
   }

   @EventHandler
   public void onItemEntityRender(ItemEntityRenderEvent event) {
      if (!(event.renderState instanceof ItemEntityRenderState state) || state.itemRenderState.isEmpty()) {
         return;
      }
      ItemRenderState item = state.itemRenderState;
      MatrixStack matrices = event.matrixStack;
      Camera camera = mc.gameRenderer.getCamera();
      matrices.push();
      try {
         float bob = bobbing.getValue() ? MathHelper.sin(state.age / 10.0F + state.uniqueOffset) * 0.1F + 0.1F : 0.05F;
         matrices.translate(0.0F, bob + 0.25F * item.getTransformation().scale.y(), 0.0F);
         matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - camera.getYaw()));
         matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-camera.getPitch()));
         float itemScale = scale.getValue().floatValue();
         matrices.scale(itemScale, itemScale, 0.01F);
         item.render(matrices, event.vertexConsumerProvider, event.number.intValue(), OverlayTexture.DEFAULT_UV);
      } finally {
         matrices.pop();
      }
      event.cancel();
   }
}
