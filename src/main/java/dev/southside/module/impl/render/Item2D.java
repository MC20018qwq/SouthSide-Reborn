package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ItemEntityRenderEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

public class Item2D extends Module {
   public final NumberSetting scale = new NumberSetting("Scale", 1.0F, 0.3F, 20288, 6821, 10986, 3.0F, 0.1F);
   public final BooleanSetting bobbing = new BooleanSetting("Bobbing", true);

   @EventTarget
   public void onItemEntityRender(ItemEntityRenderEvent itemEntityRenderEvent) {
      ItemEntityRenderState renderState = (ItemEntityRenderState)itemEntityRenderEvent.renderState;
      MatrixStack matrixStack = itemEntityRenderEvent.matrixStack;
      VertexConsumerProvider vertexConsumerProvider = itemEntityRenderEvent.vertexConsumerProvider;
      int n = itemEntityRenderEvent.number.intValue();
      ItemRenderState itemRenderState = renderState.itemRenderState;
      if (!itemRenderState.isEmpty()) {
         Camera camera = Module.minecraftClient.gameRenderer.getCamera();
         matrixStack.push();
         float f;
         if (this.bobbing.getValue()) {
            f = MathHelper.sin(renderState.age / 10.0F + renderState.uniqueOffset) * 0.1F + 0.1F;
         } else {
            f = 0.05F;
         }

         float f2 = itemRenderState.getTransformation().scale.y();
         matrixStack.translate(0.0F, f + 0.25F * f2, 0.0F);
         matrixStack.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - camera.getYaw()));
         matrixStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-camera.getPitch()));
         float f3 = this.scale.getValue().floatValue();
         matrixStack.scale(f3, f3, 0.01F);
         itemRenderState.render(matrixStack, vertexConsumerProvider, n, OverlayTexture.DEFAULT_UV);
         matrixStack.pop();
         itemEntityRenderEvent.cancel();
      }
   }

   public Item2D() {
      super(Category.Render, "Item2D", "Render dropped items as flat 2D sprites facing the camera");
   }
}
