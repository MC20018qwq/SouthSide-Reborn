package dev.southside.gui.render;

import dev.southside.data.NoticeType;
import dev.southside.util.render.PngTexture;
import dev.southside.util.render.RenderServiceProvider;
import java.awt.Color;
import java.util.function.LongConsumer;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.nanovg.NVGColor;

public interface NanoVGRenderer {
   NanoVGRenderer instance = RenderServiceProvider.instance.getRenderer();

   void drawSvgIcon(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4);

   void drawArcStroke(long l, float f, float f2, float f3, float f4, float f5, float f6);

   void drawTextCenteredTop(long l, String str, float f, float f2, int n, float f3, Font font);

   void drawRoundedGlowShadow(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7, Color color);

   void drawRoundedRectVarying(long l, float f, float f2, float f3, float f4, int n, float f5, float f6, float f7, float f8);

   float getTextBoxWidth(long l, String str, float f, float f2, float f3, Font font);

   NVGColor getNVGColor(long l, int n);

   void drawLine(long l, float f, float f2, float f3, float f4, long l2, float f5, int n);

   void drawRect(long l, float f, long l2, float f2, float f3, float f4, int n);

   @Deprecated
   void drawSvg(long l, String str, float f, float f2, float f3, float f4);

   void drawColorPickerCircle(long l, float f, float f2, float f3, float f4, int n);

   void drawSvg(long l, String str, float f, float f2, float f3, float f4, Class clazz);

   void fillRoundedRect(long l, float f, float f2, float f3, float f4, int n, float f5);

   @Deprecated
   void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n, float f5);

   void beginFrame(long l, boolean flag, LongConsumer longConsumer);

   void beginFrameScaled(long l, float f, LongConsumer longConsumer);

   @Deprecated
   void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n);

   void drawTextBox(long l, String str, float f, float f2, float f3, int n, long l2, float f4, Font font);

   float getLineHeight(long l, float f, Font font);

   @Deprecated
   void drawSvgScaled(long l, String str, float f, float f2, float f3, float f4, float f5);

   float getTextBoxHeight(long l, String str, float f, float f2, float f3, Font font);

   int[] readBackPixel(int n, int n2);

   float[] getTextBoxBounds(long l, String str, float f, float f2, Font font);

   void drawImageRounded(long l, String str, float f, float f2, float f3, float f4, float f5, Class clazz);

   void saveState(long l);

   void fillEllipse(long l, float f, float f2, float f3, float f4, int n);

   float getGlobalAlpha();

   float getTextWidth(long l, String str, float f, Font font);

   @Deprecated
   int drawOutlinedString(String str, float f, float f2, int n, int n2);

   void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n, Class clazz);

   void setAlpha(long l, float f);

   void setNVGColor(float f, float f2, float f3, float f4, NVGColor nvgColor);

   void drawRoundedRect(long l, float f, float f2, float f3, long l2, float f4, int n, float f5);

   void drawColorCodedText(long l, String str, float f, float f2, int n, float f3, Font font);

   void renderEasterEggWatermark(Object[] objs);

   void drawNoticeBadge(long l, NoticeType noticeType, float f, float f2, float f3);

   void renderFrame(LongConsumer longConsumer);

   void drawImageTinted(long l, PngTexture pngTexture, float f, float f2, float f3, float f4, int n);

   void drawGlowShadow(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7);

   void scale(long l, float f, float f2);

   float getWrappedTextBoxWidth(long l, String str, float f, float f2, Font font);

   @Deprecated
   void drawShadowedString(String str, float f, float f2, int n, NanoVGRenderer.TextShadowMode textShadowMode, float f3);

   @Deprecated
   void drawImage2(long l, String str, float f, float f2, float f3, float f4);

   void drawSvgTinted(long l, String str, float f, float f2, float f3, float f4, int n, float f5, Class clazz);

   @Deprecated
   void drawImageRounded(long l, String str, float f, float f2, float f3, float f4, float f5);

   void drawSvgIconScaled(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, float f5);

   void fillCircle(long l, float f, float f2, float f3, int n);

   void fillRectGradient(long l, float f, float f2, float f3, float f4, int n, int n2, NanoVGRenderer.GradientDirection gradientDirection);

   void drawImage(long l, PngTexture pngTexture, float f, float f2, float f3, float f4);

   void fillRectD(long l, double d, double d2, double d3, double d4, int n);

   void strokeLineD(long l, double d, double d2, double d3, double d4, int n);

   void beginFrame(boolean flag, LongConsumer longConsumer);

   void drawImageTinted(long l, String str, float f, float f2, float f3, float f4, int n, Class clazz);

   void drawSvgScaled(long l, String str, float f, float f2, float f3, float f4, float f5, Class clazz);

   void restoreState(long l);

   void drawSvgIconTinted(long l, SvgIcon svgIcon, float f, float f2, float f3, float f4, int n);

   float[] getWrappedTextBoxBounds(long l, String str, float f, float f2, float f3, Font font);

   void drawImage(long l, String str, float f, float f2, float f3, float f4, Class clazz);

   void fillRoundedRectVarying(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n);

   void strokeEllipse(long l, float f, float f2, float f3, float f4, int n, float f5);

   void strokeRoundedRectCornersD(long l, double d, double d2, double d3, double d4, double d5, int n);

   void rotate(long l, double d);

   void drawRoundedOutline(long l, float f, float f2, float f3, long l2, float f4, int n, float f5, float f6);

   boolean isFrameActive();

   void resetTransform(long l);

   void drawTextLeft(long l, String str, float f, float f2, int n, float f3, Font font);

   void drawRectOutline(long l, float f, float f2, float f3, float f4, float f5, int n);

   void renderFrameScaled(long l, float f, LongConsumer longConsumer);

   void fillRoundedRectGradient(
      long l, float f, float f2, float f3, float f4, int n, int n2, float f5, NanoVGRenderer.GradientDirection gradientDirection
   );

   void drawTextLeftTop(long l, String str, float f, float f2, int n, float f3, Font font);

   void translate(long l, float f, float f2);

   void drawTextCenterTop(long l, String str, float f, float f2, int n, float f3, Font font);

   void drawImageRoundedTexture(long l, PngTexture pngTexture, float f, float f2, float f3, float f4, float f5);

   void drawSvgIconTinted(long l, SvgIcon svgIcon, float f, float f2, long l2, float f3, float f4, int n, float f5);

   void drawText(long l, String str, float f, float f2, float f3, int n, float f4, float f5, Font font);

   @Deprecated
   void drawImage(long l, String str, float f, float f2, float f3, float f4);

   public static enum GradientDirection {
      DOWN,
      UP,
      LEFT,
      RIGHT,
      DIAGONAL_DOWN,
      DIAGONAL_UP;

      static {
         values();
      }

      public static NanoVGRenderer.GradientDirection byName(String str) {
         return Enum.valueOf(NanoVGRenderer.GradientDirection.class, str);
      }

      public static float[] getGradientLine(float f, float f2, float f3, float f4, @NotNull NanoVGRenderer.GradientDirection gradientDirection) {
         switch (gradientDirection) {
            case DOWN:
            default:
               return new float[]{f, f2, f, f2 + f4};
            case UP:
               return new float[]{f, f2 + f4, f, f2};
            case LEFT:
               return new float[]{f + f3, f2, f, f2};
            case RIGHT:
               return new float[]{f, f2, f + f3, f2};
            case DIAGONAL_DOWN:
               return new float[]{f, f2, f + f3, f2 + f4};
            case DIAGONAL_UP:
               return new float[]{f, f2 + f4, f + f3, f2};
         }
      }
   }

   public static enum TextShadowMode {
      NONE,
      SHADOW,
      FULL;

      public static final NanoVGRenderer.TextShadowMode[] VALUES = values();

      public static NanoVGRenderer.TextShadowMode byName(String str) {
         return Enum.valueOf(NanoVGRenderer.TextShadowMode.class, str);
      }

      public static NanoVGRenderer.TextShadowMode byIndex(int n) {
         return values2()[n];
      }

      public static NanoVGRenderer.TextShadowMode[] values2() {
         return VALUES;
      }
   }
}
