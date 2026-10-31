package dev.southside.render;

import dev.southside.render.nanovg.NanoVgCleanup;
import dev.southside.util.misc.StreamUtil;
import dev.southside.util.render.FontAssetLoader;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import lombok.SneakyThrows;
import org.lwjgl.nanovg.NVGColor;
import org.lwjgl.nanovg.NVGPaint;
import org.lwjgl.nanovg.NanoVG;
import org.lwjgl.system.MemoryUtil;

public class FontRenderer2 {
   public final String fontKey;
   public int fontHandle;
   public float fontSize;

   public void ala$k(String str, float f, float f2, float f3, Color color) {
      NanoVG.nvgTextAlign(NanoVgCleanup.nvgContextHandle, 9);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      this.drawTextRaw(str, f, f2 + 1.0F, f3);
   }

   public void drawTextWithAlignment(String str, float f, float f2, float f3, float f4, int n, Color color) {
      NanoVG.nvgTextAlign(NanoVgCleanup.nvgContextHandle, n);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFontBlur(NanoVgCleanup.nvgContextHandle, f4);
      this.drawTextRaw(str, f, f2 + 1.0F, f3);
   }

   public void drawGradientText2(
      String str, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n, Color color, Color color2
   ) {
      NanoVG.nvgTextAlign(NanoVgCleanup.nvgContextHandle, n);
      float textWidth = this.getTextWidth(str, f7);
      f5 = f + textWidth;
      f4 = f2 - f7 / 2.0F;
      Color color3 = Color.WHITE;
      Color color4 = Color.YELLOW;
      NVGPaint nvgPaint = NVGPaint.calloc();
      long nvgContextHandle = NanoVgCleanup.nvgContextHandle;
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color3.getRed() / 255.0F).g((float)color3.getGreen() / 255.0F).b((float)color3.getBlue() / 255.0F).a((float)color3.getAlpha() / 255.0F);
      NVGColor nvgColor2 = NVGColor.calloc();
      nvgColor2.r((float)color4.getRed() / 255.0F).g((float)color4.getGreen() / 255.0F).b((float)color4.getBlue() / 255.0F).a((float)color4.getAlpha() / 255.0F);
      NanoVG.nvgLinearGradient(nvgContextHandle, f, f4, f5, f4, nvgColor, nvgColor2, nvgPaint);
      NanoVG.nvgFillPaint(NanoVgCleanup.nvgContextHandle, nvgPaint);
      NanoVG.nvgRect(NanoVgCleanup.nvgContextHandle, f, f2, textWidth, f7);
      this.drawTextRaw(str, f, f2, f7);
      NanoVG.nvgFill(NanoVgCleanup.nvgContextHandle);
      nvgPaint.free();
   }

   public void drawTextShadowed(String str, float f, float f2, Color color, boolean flag) {
      this.drawTextShadowed(str, f, f2, this.fontSize, color, flag);
   }

   public void drawTextLeftAligned(String str, float f, float f2, Color color) {
      this.ala$k(str, f, f2, this.fontSize, color);
   }

   public float getTextWidth(String str, float f) {
      if (str == null) {
         return 0.0F;
      } else {
         NanoVG.nvgFontFaceId(NanoVgCleanup.nvgContextHandle, this.fontHandle);
         NanoVG.nvgFontSize(NanoVgCleanup.nvgContextHandle, f);
         float[] fs = new float[4];
         NanoVG.nvgTextBounds(NanoVgCleanup.nvgContextHandle, 0.0F, 0.0F, str, fs);
         return (fs[2] - fs[0]) / 2.0F;
      }
   }

   public void drawTextAlignedShadowed(String str, float f, float f2, float f3, float f4, int n, Color color, boolean flag) {
      if (flag) {
         this.drawTextWithAlignment(str, f + 0.5F, f2 + 0.5F, f3, f4, n, new Color(20, 20, 20, color.getAlpha()));
      }

      this.drawTextWithAlignment(str, f, f2, f3, f4, n, color);
   }

   public String getFontKey() {
      return this.fontKey;
   }

   public float getCurrentFontHeight() {
      NanoVG.nvgFontFaceId(NanoVgCleanup.nvgContextHandle, this.fontHandle);
      NanoVG.nvgFontSize(NanoVgCleanup.nvgContextHandle, this.fontSize);
      float[] fs = new float[4];
      NanoVG.nvgTextBounds(NanoVgCleanup.nvgContextHandle, 0.0F, 0.0F, "AaBbCcDdEeFfGgJjYy", fs);
      return (fs[3] - fs[1]) / 2.0F;
   }

   public String truncateToWidth(String str, float f, float f2, boolean flag, boolean flag2) {
      if (str == null) {
         return "";
      } else {
         StringBuilder stringBuilder = new StringBuilder();
         int n;
         if (flag) {
            n = str.length() - 1;
         } else {
            n = 0;
         }

         byte b;
         if (flag) {
            b = -1;
         } else {
            b = 1;
         }

         byte b2 = b;
         String str2 = "";

         for (int i = n; i <= str.length() - 1 && i >= 0 && this.getTextWidth(stringBuilder + str2, f2) <= f; i += b2) {
            stringBuilder.append(str.charAt(i));
            String str3;
            if (flag) {
               if (i == 0) {
                  str3 = "";
               } else {
                  str3 = String.valueOf(str.charAt(i + b2));
               }
            } else if (i == str.length() - 1) {
               str3 = "";
            } else {
               str3 = String.valueOf(str.charAt(i + b2));
            }

            str2 = str3;
         }

         if (flag) {
            stringBuilder.reverse();
         }

         String string = stringBuilder.toString();
         if (flag2 && !str.equals(string)) {
            String str4;
            if (flag) {
               str4 = "..." + string;
            } else {
               str4 = string + "...";
            }

            string = str4;
         }

         return string;
      }
   }

   public void drawTextLeftAligned(String str, float f, float f2, float f3, Color color) {
      this.ala$k(str, f, f2, f3, color);
   }

   public void drawTextCentered(String str, float f, float f2, float f3, Color color) {
      float f4 = f - this.getTextWidth(str, f3) / 2.0F;
      float fontHeight = f2 - this.getFontHeight(f3);
      float f5 = f4;
      int rgb = color.getRGB();
      rgb = (rgb & 16579836) >> 2 | rgb & 0xFF000000;
      this.ala$k(str, f5 + 0.5F, fontHeight + 0.5F, f3, new Color(rgb));
      this.ala$k(str, f5, fontHeight, f3, color);
   }

   public void aky$k(String str, float f, float f2, Color color, boolean flag) {
      this.drawTextShadowed(str, f, f2, this.fontSize, color, flag);
   }

   public float measureWrappedHeight(String str, float f, int n, float f2, float f3) {
      float f4 = 0.0F;

      for (int i = 1; i <= n; i++) {
         String str2;
         float f5;
         float f6;
         boolean flag;
         boolean flag2;
         if (i != n) {
            boolean flag3 = false;
            flag2 = false;
            flag = flag3;
            f6 = f3;
            f5 = f;
            str2 = str;
         } else {
            flag2 = true;
            flag = false;
            f6 = f3;
            f5 = f;
            str2 = str;
         }

         String str3 = this.truncateToWidth(str2, f5, f6, flag, flag2);
         str = str.replace(str3.replace("...", ""), "");
         float f7;
         float f8;
         if (!str3.isEmpty()) {
            f8 = this.getTextHeight(str3, f3) + f2;
            f7 = f4;
         } else {
            f8 = 0.0F;
            f7 = f4;
         }

         f4 = f7 + f8;
      }

      return f4;
   }

   public String truncateToWidth(String str, float f, float f2) {
      return this.truncateToWidth(str, f, f2, false, false);
   }

   public void aky$k(String str, float f, float f2, Color color) {
      this.ala$k(str, f, f2, this.fontSize, color);
   }

   public void drawGradientText(String str, float f, float f2, float f3, int n, Color color, Color color2) {
      this.drawGradientText2(str, f, f2, f, f2, f + this.getTextWidth(str, f3), f2 + this.getTextHeight(str, f3), f3, n, color, color2);
   }

   public void drawTextRaw(String str, float f, float f2, float f3) {
      NanoVG.nvgFontFaceId(NanoVgCleanup.nvgContextHandle, this.fontHandle);
      NanoVG.nvgFontSize(NanoVgCleanup.nvgContextHandle, f3 / 2.0F);
      NanoVG.nvgText(NanoVgCleanup.nvgContextHandle, f, f2, str);
   }

   public void drawGlowText(String str, float f, float f2, float f3, Color color) {
      this.drawGlowTextColored(str, f, f2, f3, 3.0F, color, color);
   }

   public float drawWrappedLines(String str, float f, float f2, float f3, int n, float f4, float f5, Color color) {
      float f6 = f2;

      for (int i = 1; i <= n; i++) {
         String str2;
         float f7;
         float f8;
         boolean flag;
         boolean flag2;
         if (i != n) {
            boolean flag3 = false;
            flag2 = false;
            flag = flag3;
            f8 = f5;
            f7 = f3;
            str2 = str;
         } else {
            flag2 = true;
            flag = false;
            f8 = f5;
            f7 = f3;
            str2 = str;
         }

         String str3 = this.truncateToWidth(str2, f7, f8, flag, flag2);
         str = str.replace(str3.replace("...", ""), "");
         this.ala$k(str3, f, f6, f5, color);
         float f9;
         float f10;
         if (!str3.isEmpty()) {
            f10 = this.getTextHeight(str3, f5) + f4;
            f9 = f6;
         } else {
            f10 = 0.0F;
            f9 = f6;
         }

         f6 = f9 + f10;
      }

      return f6 - f2;
   }

   public void setLetterSpacing(float f) {
      NanoVG.nvgTextLetterSpacing(NanoVgCleanup.nvgContextHandle, f);
   }

   public void drawWrappedLinesAligned(String str, float f, float f2, float f3, int n, float f4, float f5, float f6, int n2, Color color) {
      float f7 = f2;

      for (int i = 1; i <= n; i++) {
         float f8 = f3 + 2.0F;
         String str2;
         float f9;
         float f10;
         boolean flag;
         boolean flag2;
         if (i != n) {
            boolean flag3 = false;
            float f11 = f8;
            flag2 = false;
            flag = flag3;
            f10 = f5;
            f9 = f11;
            str2 = str;
         } else {
            flag2 = true;
            flag = false;
            f10 = f5;
            f9 = f8;
            str2 = str;
         }

         String str3 = this.truncateToWidth(str2, f9, f10, flag, flag2);
         str = str.replace(str3.replace("...", ""), "");
         this.drawTextWithAlignment(str3, f, f7, f5, f6, n2, color);
         float f12;
         float f13;
         if (!str3.isEmpty()) {
            f13 = this.getTextHeight(str3, f5) + f4;
            f12 = f7;
         } else {
            f13 = 0.0F;
            f12 = f7;
         }

         f7 = f12 + f13;
      }
   }

   public void drawGlowText(String str, float f, float f2, float f3, float f4, Color color) {
      this.drawGlowTextColored(str, f, f2, f3, f4, color, color);
   }

   public void akz$k(String str, float f, float f2, float f3, Color color) {
      this.drawGlowTextColored(str, f, f2, f3, 3.0F, color, color);
   }

   public String truncateToWidth(String str, float f, boolean flag) {
      return this.truncateToWidth(str, f, this.fontSize, flag, false);
   }

   public float getTextWidth(String str) {
      return this.getTextWidth(str, this.fontSize);
   }

   public void aky$k(String str, float f, float f2, float f3, Color color) {
      this.ala$k(str, f, f2, f3, color);
   }

   public void drawTextCentered(String str, float f, float f2, Color color) {
      float f3 = f - this.getTextWidth(str, this.fontSize) / 2.0F;
      float fontHeight = f2 - this.getFontHeight(this.fontSize);
      float fontSize = this.fontSize;
      float f4 = fontHeight;
      float f5 = f3;
      int rgb = color.getRGB();
      rgb = (rgb & 16579836) >> 2 | rgb & 0xFF000000;
      this.ala$k(str, f5 + 0.5F, f4 + 0.5F, fontSize, new Color(rgb));
      this.ala$k(str, f5, f4, fontSize, color);
   }

   public void setFontSize(float f) {
      this.fontSize = f;
   }

   public void aky$k(String str, float f, float f2, float f3, Color color, Color color2) {
      this.drawGlowTextColored(str, f, f2, f3, 3.0F, color, color2);
   }

   @SneakyThrows
   public FontRenderer2(String str, String str2) {
      this.fontKey = str;

      try {
         try (InputStream inputStream = FontAssetLoader.openFontStream(str2 + ".ttf")) {
            byte[] bs = StreamUtil.readAllBytes(inputStream);
            ByteBuffer byteBuffer = MemoryUtil.memAlloc(bs.length);
            byteBuffer.put(bs).flip();
            this.fontHandle = NanoVG.nvgCreateFontMem(NanoVgCleanup.nvgContextHandle, str, byteBuffer, false);
            this.fontSize = 16.0F;
         }
      } catch (IOException ioException) {
         throw new RuntimeException(ioException);
      }
   }

   public void drawTextShadowed(String str, float f, float f2, float f3, Color color, boolean flag) {
      if (flag) {
         this.ala$k(str, f + 0.5F, f2 + 0.5F, f3, new Color(20, 20, 20, color.getAlpha()));
      }

      this.ala$k(str, f, f2, f3, color);
   }

   public void drawTextShadowed2(String str, float f, float f2, Color color, boolean flag) {
      int rgb = color.getRGB();
      if (flag) {
         rgb = (rgb & 16579836) >> 2 | rgb & 0xFF000000;
      }

      this.ala$k(str, f + 0.5F, f2 + 0.5F, this.fontSize, new Color(rgb));
      this.drawGlowText(str, f, f2, color);
   }

   public void drawGradientText(
      String str, float f, float f2, float f3, float f4, float f5, float f6, float f7, int n, Color color, Color color2
   ) {
      this.drawGradientText2(str, f, f2, f3, f4, f5, f6, f7, n, color, color2);
   }

   public float getFontHeight(float f) {
      NanoVG.nvgFontFaceId(NanoVgCleanup.nvgContextHandle, this.fontHandle);
      NanoVG.nvgFontSize(NanoVgCleanup.nvgContextHandle, f);
      float[] fs = new float[4];
      NanoVG.nvgTextBounds(NanoVgCleanup.nvgContextHandle, 0.0F, 0.0F, "AaBbCcDdEeFfGgJjYy", fs);
      return (fs[3] - fs[1]) / 2.0F;
   }

   public String truncateToWidth(String str, float f) {
      return this.truncateToWidth(str, f, this.fontSize, false, false);
   }

   public void drawGlowTextColored(String str, float f, float f2, float f3, Color color, Color color2) {
      this.drawGlowTextColored(str, f, f2, f3, 3.0F, color, color2);
   }

   public float getTextHeight(String str, float f) {
      if (str == null) {
         return 0.0F;
      } else if (str.isEmpty()) {
         return this.getFontHeight(f);
      } else {
         NanoVG.nvgFontFaceId(NanoVgCleanup.nvgContextHandle, this.fontHandle);
         NanoVG.nvgFontSize(NanoVgCleanup.nvgContextHandle, f);
         float[] fs = new float[4];
         NanoVG.nvgTextBounds(NanoVgCleanup.nvgContextHandle, 0.0F, 0.0F, str, fs);
         return (fs[3] - fs[1]) / 2.0F;
      }
   }

   public void drawGlowTextColored(String str, float f, float f2, float f3, float f4, Color color, Color color2) {
      NanoVG.nvgTextAlign(NanoVgCleanup.nvgContextHandle, 9);
      NVGColor nvgColor = NVGColor.calloc();
      nvgColor.r((float)color2.getRed() / 255.0F).g((float)color2.getGreen() / 255.0F).b((float)color2.getBlue() / 255.0F).a((float)color2.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFontBlur(NanoVgCleanup.nvgContextHandle, f4);
      this.drawTextRaw(str, f, f2 + 1.0F, f3);
      nvgColor = NVGColor.calloc();
      nvgColor.r((float)color.getRed() / 255.0F).g((float)color.getGreen() / 255.0F).b((float)color.getBlue() / 255.0F).a((float)color.getAlpha() / 255.0F);
      NanoVG.nvgFillColor(NanoVgCleanup.nvgContextHandle, nvgColor);
      nvgColor.free();
      NanoVG.nvgFontBlur(NanoVgCleanup.nvgContextHandle, 0.0F);
      this.drawTextRaw(str, f, f2 + 1.0F, f3);
   }

   public void drawGlowText(String str, float f, float f2, Color color) {
      this.drawGlowTextColored(str, f, f2, this.fontSize, 3.0F, color, color);
   }
}
