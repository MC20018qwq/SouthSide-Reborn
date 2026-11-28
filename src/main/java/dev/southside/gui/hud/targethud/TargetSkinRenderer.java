package dev.southside.gui.hud.targethud;

import dev.southside.render.nanovg.ContinuousCorners;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.nanovg.NanoVGGL3;

public final class TargetSkinRenderer {
   private int imageHandle = -1;
   private int cachedTextureId = -1;
   private int cachedImageSize = -1;

   public void draw(long vg, AbstractClientPlayer player, float x, float y, float size, float radius) {
      Identifier skin = player.getSkin().body().texturePath();
      if (skin == null) {
         return;
      }
      AbstractTexture texture = Minecraft.getInstance().getTextureManager().getTexture(skin);
      if (texture == null) {
         return;
      }

      int textureId = dev.southside.utils.render.OpenGlTargets.textureId(texture.getTexture());
      int imageSize = Math.max(1, Math.round(size));
      if (imageHandle == -1 || cachedTextureId != textureId || cachedImageSize != imageSize) {
         imageHandle = NanoVGGL3.nvglCreateImageFromHandle(vg, textureId, imageSize, -imageSize, 0);
         cachedTextureId = textureId;
         cachedImageSize = imageSize;
      }
      if (imageHandle == -1) {
         return;
      }

      try (NVGPaint paint = NVGPaint.calloc()) {
         float textureScale = 8.0F;
         float patternY = y - size / 4.0F * textureScale / 2.0F + 0.1F;
         float patternSize = size * textureScale;
         NanoVG.nvgImagePattern(vg, x - size / 4.0F * textureScale / 2.0F, patternY,
            patternSize, patternSize, 0.0F, imageHandle, 1.0F, paint);
         drawLayer(vg, x, y, size, radius, paint);
         NanoVG.nvgImagePattern(vg, x - size * 3.25F * textureScale / 2.0F, patternY,
            patternSize, patternSize, 0.0F, imageHandle, 1.0F, paint);
         drawLayer(vg, x, y - 0.1F, size, radius, paint);
      }
   }

   private static void drawLayer(long vg, float x, float y, float size, float radius, NVGPaint paint) {
      NanoVG.nvgBeginPath(vg);
      ContinuousCorners.rect(vg, x, y, size, size, radius);
      NanoVG.nvgFillPaint(vg, paint);
      NanoVG.nvgFill(vg);
      NanoVG.nvgClosePath(vg);
   }
}
