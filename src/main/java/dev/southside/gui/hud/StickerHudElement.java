package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.hud.Hud;
import cc.polyfrost.oneconfig.libs.universal.UMatrixStack;
import dev.southside.Southside;
import dev.southside.render.StickerManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;

public class StickerHudElement extends Hud {
   private static final float PREVIEW_SIZE = 64.0F;

   @Override
   public float getHeight(float scale, boolean preview) {
      StickerManager.StickerRenderInfo sticker = getSelectedSticker();
      return (sticker == null ? PREVIEW_SIZE : sticker.getHeight()) * scale;
   }

   @Override
   public float getWidth(float scale, boolean preview) {
      StickerManager.StickerRenderInfo sticker = getSelectedSticker();
      return (sticker == null ? PREVIEW_SIZE : sticker.getWidth()) * scale;
   }

   private StickerManager.StickerRenderInfo getSelectedSticker() {
      StickerManager manager = Southside.INSTANCE.getStickerManager();
      return manager == null ? null : manager.getSelectedRenderInfo();
   }

   @Override
   public void draw(DrawContext context, UMatrixStack matrixStack, float x, float y, float scale, boolean preview) {
      StickerManager manager = Southside.INSTANCE.getStickerManager();
      if (manager == null) {
         return;
      }
      StickerManager.StickerRenderInfo sticker = manager.getSelectedRenderInfo();
      if (sticker == null) {
         if (preview) {
            context.fill((int) x, (int) y, (int) (x + PREVIEW_SIZE * scale),
               (int) (y + PREVIEW_SIZE * scale), 0x40FFFFFF);
         }
         return;
      }
      int width = (int) (sticker.getWidth() * scale);
      int height = (int) (sticker.getHeight() * scale);
      context.drawTexture(RenderLayer::getGuiTextured, sticker.getIdentifier(),
         (int) x, (int) y, 0.0F, 0.0F, width, height, width, height);
   }
}
