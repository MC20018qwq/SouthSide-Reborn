package dev.southside.hud;

import dev.southside.Southside;
import dev.southside.render.StickerManager;
import dev.southside.utils.render.MatrixStackWrapper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;

public class StickerHudElement extends HudElement {
   @Override
   public float getContentHeight(float f, boolean flag) {
      StickerManager stickerManager = Southside.INSTANCE.getStickerManager();
      if (stickerManager != null) {
         StickerManager.StickerRenderInfo stickerRenderInfo = stickerManager.getSelectedRenderInfo();
         if (stickerRenderInfo != null) {
            return (float)stickerRenderInfo.getHeight() * f;
         }
      }

      return 64.0F * f;
   }

   @Override
   public float getContentWidth(float f, boolean flag) {
      StickerManager stickerManager = Southside.INSTANCE.getStickerManager();
      if (stickerManager != null) {
         StickerManager.StickerRenderInfo stickerRenderInfo = stickerManager.getSelectedRenderInfo();
         if (stickerRenderInfo != null) {
            return (float)stickerRenderInfo.getWidth() * f;
         }
      }

      return 64.0F * f;
   }

   @Override
   public void renderContent(DrawContext drawContext, MatrixStackWrapper matrixStackWrapper, float f, float f2, float f3, boolean flag) {
      StickerManager stickerManager = Southside.INSTANCE.getStickerManager();
      if (stickerManager != null) {
         StickerManager.StickerRenderInfo stickerRenderInfo = stickerManager.getSelectedRenderInfo();
         if (stickerRenderInfo == null) {
            if (flag) {
               drawContext.fill((int)f, (int)f2, (int)(f + 64.0F * f3), (int)(f2 + 64.0F * f3), 1090519039);
            }
         } else {
            int n = (int)((float)stickerRenderInfo.getWidth() * f3);
            int n2 = (int)((float)stickerRenderInfo.getHeight() * f3);
            drawContext.drawTexture(RenderLayer::getGuiTextured, stickerRenderInfo.getIdentifier(), (int)f, (int)f2, 0.0F, 0.0F, n, n2, n, n2);
         }
      }
   }
}
