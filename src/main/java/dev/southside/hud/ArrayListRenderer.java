package dev.southside.hud;

import dev.southside.Southside;
import dev.southside.gui.animation.EasedValue;
import dev.southside.gui.animation.Easing;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.render.NvgTexture;
import dev.southside.util.render.TextWidthComparator;
import dev.southside.util.render.TextureCache;
import java.awt.Color;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.Generated;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;

public class ArrayListRenderer implements MinecraftInstance {
   public static Font font = FontRegistry.interRegular;
   public final List<ArrayListRenderer.ArrayListEntry> entries = new ArrayList<>();

   public static void drawShadowTexture(Object[] objs) {
      long l = (Long)objs[0];
      String str = "shadow.png";
      float f = (Float)objs[2];
      float f2 = (Float)objs[4];
      float f3 = (Float)objs[5];
      float f4 = (Float)objs[6];
      float f5 = (Float)objs[7];
      NanoVGRenderer instance = NanoVGRenderer.instance;
      TextureCache textureCache = TextureCache.ge;
      AtomicBoolean atomicBoolean = new AtomicBoolean(false);
      String str2 = "/assets/southside/textures/gui/hud/arraylist/" + str;
      instance.renderFrame(var3 -> loadTexture(atomicBoolean, textureCache, str2, var3));
      if (atomicBoolean.get()) {
         NvgTexture image = textureCache.getImage(str2);
         float width = (float)image.getWidth();
         float height = (float)image.getHeight();
         drawImagePattern(l, image, f, f2, 0.0F, 0.0F, f3, f4, width, height, f5);
      }
   }

   public static boolean isEntryVisible(ArrayListRenderer.ArrayListEntry arrayListEntry) {
      return arrayListEntry.getModule().isEnabled();
   }

   public static void measureLineHeight(float[] fs, NanoVGRenderer nanoVGRenderer, Font font, long l) {
      fs[0] = nanoVGRenderer.getLineHeight(l, 20.0F, font);
   }

   @Generated
   public List<ArrayListRenderer.ArrayListEntry> getEntries() {
      return this.entries;
   }

   public float getEntryHeight() {
      return this.entries.get(0).getTextWidth() / (float)client.getWindow().getScaleFactor();
   }

   public static void measureTextHeight(float[] fs, NanoVGRenderer nanoVGRenderer, long l) {
      fs[0] = nanoVGRenderer.getLineHeight(l, 20.0F, font);
   }

   public static void loadTexture(AtomicBoolean atomicBoolean, TextureCache textureCache, String str, long l) {
      atomicBoolean.set(textureCache.loadImage(l, str, ArrayListRenderer.class));
   }

   public static void drawImagePattern(
      long l, NvgTexture nvgTexture, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9
   ) {
      float width = (float)nvgTexture.getWidth();
      float height = (float)nvgTexture.getHeight();
      float f10 = f3 / width;
      float f11 = f4 / height;
      float f12 = (f3 + f7) / width;
      float f13 = (f4 + f8) / height;
      float f14 = f12 - f10;
      float f15 = f13 - f11;
      NVGPaint nvgPaint = NVGPaint.calloc();
      NanoVG.nvgImagePattern(l, f, f2, f5, f6, 0.0F, nvgTexture.getImageHandle(), f9, nvgPaint);
      FloatBuffer floatBuffer = nvgPaint.xform();
      float f16 = floatBuffer.get(0);
      float f17 = floatBuffer.get(1);
      float f18 = floatBuffer.get(2);
      float f19 = floatBuffer.get(3);
      float f20 = floatBuffer.get(4);
      float f21 = floatBuffer.get(5);
      floatBuffer.put(0, f14 * f16);
      floatBuffer.put(1, f15 * f17);
      floatBuffer.put(2, f14 * f18);
      floatBuffer.put(3, f15 * f19);
      floatBuffer.put(4, f14 * f20 + f10);
      floatBuffer.put(5, f15 * f21 + f11);
      NanoVG.nvgBeginPath(l);
      NanoVG.nvgRect(l, f, f2, f5, f6);
      NanoVG.nvgFillPaint(l, nvgPaint);
      NanoVG.nvgFill(l);
      nvgPaint.free();
   }

   public void renderList(Font font2) {
      this.entries.sort(new TextWidthComparator(font2));
      font = font2;
      ArrayListRenderer.ArrayListEntry.getFontNames();
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float[] fs = new float[1];
      instance.beginFrame(74081765030516L, true, var3 -> measureLineHeight(fs, instance, font2, var3));
      int n = 0;
      float f = (float)((double)((float)client.getWindow().getScaledWidth() - this.getEntryHeight()) * client.getWindow().getScaleFactor() - 10.0);
      float f2 = 20.0F;
      float f3 = 0.0F;

      for (ArrayListRenderer.ArrayListEntry arrayListEntry : this.entries) {
         if (arrayListEntry.module.isEnabled()) {
            arrayListEntry.updateBounds(n, f, f2, f3);
            f3 += fs[0] + 5.0F;
            n++;
         } else {
            arrayListEntry.updateBounds(-1, f, f2, f3);
         }
      }

      for (ArrayListRenderer.ArrayListEntry arrayListEntry2 : this.entries) {
         if (arrayListEntry2.module.isEnabled() || !arrayListEntry2.fadeAnim.isFinished()) {
            arrayListEntry2.scheduleRender();
         }
      }
   }

   public ArrayListRenderer() {
      for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
         if (module.getCategory() != Category.Render) {
            this.entries.add(new ArrayListRenderer.ArrayListEntry(module, this));
         }
      }
   }

   public float getVisibleListHeight() {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float[] fs = new float[1];
      instance.beginFrame(111626628952666L, true, var2 -> measureTextHeight(fs, instance, var2));
      return ((float)this.entries.stream().filter(ArrayListRenderer::isEntryVisible).count() * (fs[0] + 5.0F) + 10.0F)
         / (float)client.getWindow().getScaleFactor();
   }

   public static class ArrayListEntry {
      public final Module module;
      public final EasedValue fadeAnim = new EasedValue(Easing.EASE_OUT_EXPO, 500L);
      public final EasedValue slideAnim = new EasedValue(Easing.EASE_OUT_EXPO, 500L);
      public float entryX = 0.0F;
      public float entryY = 0.0F;
      public float textWidth;
      public final ArrayListRenderer owner;
      public static String[] fontNames = null;

      @Generated
      public float getX() {
         return this.entryX;
      }

      @Generated
      public Module getModule() {
         return this.module;
      }

      public void drawEntry(NanoVGRenderer nanoVGRenderer, long l) {
         getFontNames();
         this.textWidth = nanoVGRenderer.getTextWidth(l, this.module.getDisplayName(), 20.0F, ArrayListRenderer.font);
         float lineHeight = nanoVGRenderer.getLineHeight(l, 20.0F, ArrayListRenderer.font);
         float textWidth = this.entryX + this.owner.getEntryHeight() * (float)MinecraftInstance.client.getWindow().getScaleFactor() - this.textWidth;
         float f = textWidth + this.textWidth / 2.0F;
         float slideAnim = this.entryY + (float)this.slideAnim.getValue();
         float f2 = slideAnim + lineHeight / 2.0F;
         if (this.module.isEnabled()) {
            float f3 = textWidth - 24.0F;
            float f4 = slideAnim - 24.0F;
            float f5 = this.textWidth + 64.0F;
            float f6 = lineHeight + 48.0F;
            Object[] objs = new Object[]{null, null, null, null, null, null, null, 0.57F};
            objs[6] = f6;
            objs[5] = f5;
            objs[4] = f4;
            objs[3] = 113699712382694L;
            objs[2] = f3;
            objs[1] = "shadow.png";
            objs[0] = l;
            ArrayListRenderer.drawShadowTexture(objs);
         }

         nanoVGRenderer.translate(l, f, f2);
         nanoVGRenderer.scale(l, (float)this.fadeAnim.getValue(), (float)this.fadeAnim.getValue());
         nanoVGRenderer.translate(l, -f, -f2);
         nanoVGRenderer.drawTextLeftTop(
            l,
            this.module.getDisplayName(),
            textWidth,
            slideAnim,
            new Color(1.0F, 1.0F, 1.0F, (float)this.fadeAnim.getValue() * 0.95F).getRGB(),
            20.0F,
            ArrayListRenderer.font
         );
      }

      @Generated
      public float getTextWidth() {
         return this.textWidth;
      }

      public ArrayListEntry(Module module, ArrayListRenderer arrayListRenderer) {
         this.module = module;
         this.owner = arrayListRenderer;
      }

      public static String[] getFontNames() {
         return fontNames;
      }

      @Generated
      public EasedValue getSlideAnim() {
         return this.slideAnim;
      }

      public void updateBounds(int n, float f, float f2, float f3) {
         this.entryX = f;
         this.entryY = f2;
         EasedValue easedValue;
         double d;
         if (n == -1) {
            EasedValue fadeAnim = this.fadeAnim;
            d = 0.0;
            easedValue = fadeAnim;
         } else {
            d = 1.0;
            easedValue = this.fadeAnim;
         }

         easedValue.getValueAnimated(d);
         this.slideAnim.getValueAnimated((double)f3);
      }

      @Generated
      public EasedValue getFadeAnim() {
         return this.fadeAnim;
      }

      @Generated
      public ArrayListRenderer getArrayList() {
         return this.owner;
      }

      @Generated
      public float getY() {
         return this.entryY;
      }

      public static void setFontNames(String[] strs) {
         fontNames = strs;
      }

      public void scheduleRender() {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var2 -> this.drawEntry(instance, var2));
      }
   }
}
