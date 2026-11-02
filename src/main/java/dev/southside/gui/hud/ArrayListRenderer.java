package dev.southside.gui.hud;

import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.asset.AssetHelper;
import cc.polyfrost.oneconfig.renderer.asset.NVGAsset;
import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.Southside;
import dev.southside.gui.animation.EasedValue;
import dev.southside.gui.animation.Easing;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.MinecraftInstance;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;

public class ArrayListRenderer implements MinecraftInstance {
   private static final String SHADOW_TEXTURE = "/assets/southside/textures/gui/hud/arraylist/shadow.png";
   private static Font font = Fonts.REGULAR;
   private final List<ArrayListEntry> entries = new ArrayList<>();

   public ArrayListRenderer() {
      for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
         if (module.getCategory() != Category.Render) {
            entries.add(new ArrayListEntry(module, this));
         }
      }
   }

   public float getListWidth() {
      return entries.isEmpty() ? 0.0F : entries.getFirst().getTextWidth() / (float) client.getWindow().getScaleFactor();
   }

   public float getVisibleListHeight() {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      float[] lineHeight = new float[1];
      renderer.setupAndDraw(true, vg -> lineHeight[0] = renderer.getTextHeight(vg, 20.0F, font));
      return (entries.stream().filter(entry -> entry.module.isEnabled()).count() * (lineHeight[0] + 5.0F) + 10.0F)
         / (float) client.getWindow().getScaleFactor();
   }

   public void renderList(Font selectedFont) {
      font = selectedFont;
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      float[] lineHeight = new float[1];
      renderer.setupAndDraw(true, vg -> {
         for (ArrayListEntry entry : entries) {
            entry.textWidth = renderer.getTextWidth(vg, entry.module.getDisplayName(), 20.0F, selectedFont);
         }
         entries.sort((first, second) -> Float.compare(second.textWidth, first.textWidth));
         lineHeight[0] = renderer.getTextHeight(vg, 20.0F, selectedFont);
      });
      float x = (float) ((client.getWindow().getScaledWidth() - getListWidth()) * client.getWindow().getScaleFactor() - 10.0);
      float rowOffset = 0.0F;
      for (ArrayListEntry entry : entries) {
         boolean enabled = entry.module.isEnabled();
         entry.updateBounds(enabled, x, 20.0F, rowOffset);
         if (enabled) {
            rowOffset += lineHeight[0] + 5.0F;
         }
      }
      for (ArrayListEntry entry : entries) {
         if (entry.module.isEnabled() || !entry.fadeAnim.isFinished()) {
            renderer.setupAndDraw(true, vg -> entry.drawEntry(renderer, vg, lineHeight[0]));
         }
      }
   }

   private static void drawShadowTexture(long vg, float x, float y, float width, float height, float opacity) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      AssetHelper assets = AssetHelper.INSTANCE;
      AtomicBoolean loaded = new AtomicBoolean();
      renderer.setupAndDraw(context -> loaded.set(assets.loadImage(context, SHADOW_TEXTURE, ArrayListRenderer.class)));
      if (loaded.get()) {
         NVGAsset image = assets.getNVGImage(SHADOW_TEXTURE);
         drawImagePattern(vg, image, x, y, 0.0F, 0.0F, width, height, image.getWidth(), image.getHeight(), opacity);
      }
   }

   private static void drawImagePattern(long vg, NVGAsset image, float x, float y, float sourceX, float sourceY,
                                        float width, float height, float sourceWidth, float sourceHeight, float opacity) {
      float textureWidth = image.getWidth();
      float textureHeight = image.getHeight();
      float startU = sourceX / textureWidth;
      float startV = sourceY / textureHeight;
      float scaleU = (sourceX + sourceWidth) / textureWidth - startU;
      float scaleV = (sourceY + sourceHeight) / textureHeight - startV;
      try (NVGPaint paint = NVGPaint.calloc()) {
         NanoVG.nvgImagePattern(vg, x, y, width, height, 0.0F, image.getImage(), opacity, paint);
         FloatBuffer transform = paint.xform();
         transform.put(0, scaleU * transform.get(0));
         transform.put(1, scaleV * transform.get(1));
         transform.put(2, scaleU * transform.get(2));
         transform.put(3, scaleV * transform.get(3));
         transform.put(4, scaleU * transform.get(4) + startU);
         transform.put(5, scaleV * transform.get(5) + startV);
         NanoVG.nvgBeginPath(vg);
         NanoVG.nvgRect(vg, x, y, width, height);
         NanoVG.nvgFillPaint(vg, paint);
         NanoVG.nvgFill(vg);
      }
   }

   public static class ArrayListEntry {
      private final Module module;
      private final ArrayListRenderer owner;
      private final EasedValue fadeAnim = new EasedValue(Easing.EASE_OUT_EXPO, 500L);
      private final EasedValue slideAnim = new EasedValue(Easing.EASE_OUT_EXPO, 500L);
      private float entryX;
      private float entryY;
      private float textWidth;

      private ArrayListEntry(Module module, ArrayListRenderer owner) {
         this.module = module;
         this.owner = owner;
      }

      public Module getModule() {
         return module;
      }

      public float getTextWidth() {
         return textWidth;
      }

      private void updateBounds(boolean visible, float x, float y, float rowOffset) {
         entryX = x;
         entryY = y;
         fadeAnim.getValueAnimated(visible ? 1.0 : 0.0);
         slideAnim.getValueAnimated(rowOffset);
      }

      private void drawEntry(NanoVGHelper renderer, long vg, float lineHeight) {
         float x = entryX + owner.getListWidth() * (float) client.getWindow().getScaleFactor() - textWidth;
         float centerX = x + textWidth / 2.0F;
         float y = entryY + (float) slideAnim.getValue();
         float centerY = y + lineHeight / 2.0F;
         if (module.isEnabled()) {
            drawShadowTexture(vg, x - 24.0F, y - 24.0F, textWidth + 64.0F, lineHeight + 48.0F, 0.57F);
         }
         renderer.translate(vg, centerX, centerY);
         renderer.scale(vg, (float) fadeAnim.getValue(), (float) fadeAnim.getValue());
         renderer.translate(vg, -centerX, -centerY);
         int color = new Color(1.0F, 1.0F, 1.0F, (float) fadeAnim.getValue() * 0.95F).getRGB();
         renderer.drawText(vg, module.getDisplayName(), x, y, color, 20.0F, font);
      }
   }
}
