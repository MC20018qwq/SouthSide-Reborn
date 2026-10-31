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

   void drawSvgIcon(long context, SvgIcon svgIcon, float x, float y, float width, float height);

   void drawArcStroke(long context, float centerX, float centerY, float radius, float startAngleRadians, float endAngleRadians, float baseStrokeWidth);

   void drawTextCenteredTop(long context, String text, float x, float y, int initialArgb, float fontSize, Font font);

   void drawRoundedGlowShadow(long context, float x, float y, float width, float height, float f5, float f6, float radius, Color color);

   void drawRoundedRectVarying(long context, float x, float y, float width, float height, int argb, float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius);

   float getTextBoxWidth(long context, String text, float wrapWidth, float fontSize, float lineHeightMultiplier, Font font);

   NVGColor getNVGColor(long context, int argb);

   void drawLine(long context, float startX, float startY, float endX, float endY, float strokeWidth, int argb);

   void drawRect(long context, float x, float y, float width, float height, int argb);

   @Deprecated
   void drawSvg(long context, String resourcePath, float x, float y, float width, float height);

   void drawColorPickerCircle(long context, float x, float y, float width, float height, int argb);

   void drawSvg(long context, String resourcePath, float x, float y, float width, float height, Class clazz);

   void fillRoundedRect(long context, float x, float y, float width, float height, int argb, float radius);

   @Deprecated
   void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, float scale);


   void beginFrameScaled(long l, float f, LongConsumer longConsumer);

   @Deprecated
   void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb);

   void drawTextBox(long context, String text, float x, float y, float wrapWidth, int argb, long l2, float fontSize, Font font);

   float getLineHeight(long context, float fontSize, Font font);

   @Deprecated
   void drawSvgScaled(long context, String resourcePath, float x, float y, float width, float height, float scale);

   float getTextBoxHeight(long context, String text, float wrapWidth, float fontSize, float lineHeightMultiplier, Font font);

   int[] readBackPixel(int n, int n2);

   float[] getTextBoxBounds(long context, String text, float wrapWidth, float fontSize, Font font);

   void drawImageRounded(long context, String resourcePath, float x, float y, float width, float height, float radius, Class clazz);

   void saveState(long context);

   void fillEllipse(long context, float centerX, float centerY, float radiusX, float radiusY, int argb);

   float getGlobalAlpha();

   float getTextWidth(long context, String text, float fontSize, Font font);

   @Deprecated
   int drawOutlinedString(String str, float f, float f2, int n, int n2);

   void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, Class clazz);

   void setAlpha(long context, float requestedAlpha);

   void setNVGColor(float red, float green, float blue, float alpha, NVGColor nvgColor);

   void drawRoundedRect(long context, float x, float y, float width, float height, int argb, float radius);

   void drawColorCodedText(long context, String text, float x, float y, int initialArgb, float fontSize, Font font);

   void renderEasterEggWatermark(long context, float x, float y, float fontSize, Font font, RenderContext renderContext);

   void drawNoticeBadge(long context, NoticeType noticeType, float f, float f2, float f3);

   void renderFrame(LongConsumer longConsumer);

   void drawImageTinted(long context, PngTexture pngTexture, float x, float y, float width, float height, int argb);

   void drawGlowShadow(long context, float x, float y, float width, float height, float f5, float f6, float radius);

   void scale(long context, float scaleX, float scaleY);

   float getWrappedTextBoxWidth(long context, String text, float wrapWidth, float fontSize, Font font);

   @Deprecated
   void drawShadowedString(String str, float f, float f2, int n, NanoVGRenderer.TextShadowMode textShadowMode, float f3);

   @Deprecated
   void drawImage2(long context, String resourcePath, float x, float y, float width, float height);

   void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, float scale, Class clazz);

   @Deprecated
   void drawImageRounded(long context, String resourcePath, float x, float y, float width, float height, float radius);

   void drawSvgIconScaled(long context, SvgIcon svgIcon, float x, float y, float width, float height, float scale);

   void fillCircle(long context, float centerX, float centerY, float radius, int argb);

   void fillRectGradient(long context, float x, float y, float width, float height, int startArgb, int endArgb, NanoVGRenderer.GradientDirection gradientDirection);

   void drawImage(long context, PngTexture pngTexture, float x, float y, float width, float height);

   void fillRectD(long context, double x, double y, double width, double height, int argb);

   void strokeLineD(long context, double x1, double y1, double x2, double y2, int argb);

   void beginFrame(boolean flag, LongConsumer longConsumer);

   void drawImageTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, Class clazz);

   void drawSvgScaled(long context, String resourcePath, float x, float y, float width, float height, float scale, Class clazz);

   void restoreState(long context);

   void drawSvgIconTinted(long context, SvgIcon svgIcon, float x, float y, float width, float height, int argb);

   float[] getWrappedTextBoxBounds(long context, String text, float wrapWidth, float fontSize, float lineHeightMultiplier, Font font);

   void drawImage(long context, String resourcePath, float x, float y, float width, float height, Class clazz);

   void fillRoundedRectVarying(long context, float x, float y, float width, float height, float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius, int argb);

   void strokeEllipse(long context, float centerX, float centerY, float radiusX, float radiusY, int argb, float baseStrokeWidth);

   void strokeRoundedRectCornersD(long context, double x, double y, double width, double height, double borderThickness, int argb);

   void rotate(long context, double angleDegrees);

   void drawRoundedOutline(long context, float x, float y, float width, float height, int argb, float radius, float strokeInset);

   boolean isFrameActive();

   void resetTransform(long context);

   void drawTextLeft(long context, String text, float x, float y, int argb, float fontSize, Font font);

   void drawRectOutline(long context, float x, float y, float width, float height, float borderThickness, int argb);

   void renderFrameScaled(long l, float f, LongConsumer longConsumer);

   void fillRoundedRectGradient(
      long context, float x, float y, float width, float height, int startArgb, int endArgb, float radius, NanoVGRenderer.GradientDirection gradientDirection
   );

   void drawTextLeftTop(long context, String text, float x, float y, int argb, float fontSize, Font font);

   void translate(long context, float offsetX, float offsetY);

   void drawTextCenterTop(long context, String text, float x, float y, int argb, float fontSize, Font font);

   void drawImageRoundedTexture(long context, PngTexture pngTexture, float x, float y, float width, float height, float radius);

   void drawSvgIconTinted(long context, SvgIcon svgIcon, float x, float y, float width, float height, int argb, float scale);

   void drawText(long context, String text, float x, float y, float wrapWidth, int argb, float fontSize, float lineHeightMultiplier, Font font);

   @Deprecated
   void drawImage(long context, String resourcePath, float x, float y, float width, float height);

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
