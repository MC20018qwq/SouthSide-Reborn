package cc.polyfrost.oneconfig.renderer;

import dev.southside.gui.render.RenderContext;

import cc.polyfrost.oneconfig.renderer.asset.SVG;
import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.config.data.InfoType;
import cc.polyfrost.oneconfig.renderer.asset.Image;
import cc.polyfrost.oneconfig.renderer.LwjglManager;
import java.awt.Color;
import java.util.function.LongConsumer;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.nanovg.NVGColor;

public interface NanoVGHelper {
   NanoVGHelper INSTANCE = LwjglManager.INSTANCE.getRenderer();

   void setupAndDraw(boolean scaled, LongConsumer drawCallback);

   void drawText(long context, String text, float x, float y, int argb, float fontSize, Font font);

   void drawSvgIcon(long context, SVG svgIcon, float x, float y, float width, float height);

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


   void beginFrameScaled(float pixelRatio, LongConsumer drawCallback);

   @Deprecated
   void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb);

   void drawTextBox(long context, String text, float x, float y, float wrapWidth, int argb, float fontSize, Font font);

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

   void drawNoticeBadge(long context, InfoType type, float x, float y, float size);

   void renderFrame(LongConsumer longConsumer);

   void drawImageTinted(long context, Image image, float x, float y, float width, float height, int argb);

   void drawGlowShadow(long context, float x, float y, float width, float height, float f5, float f6, float radius);

   void scale(long context, float scaleX, float scaleY);

   float getWrappedTextBoxWidth(long context, String text, float wrapWidth, float fontSize, Font font);

   @Deprecated
   void drawShadowedString(String str, float f, float f2, int n, NanoVGHelper.TextShadowMode textShadowMode, float f3);

   @Deprecated
   void drawImage2(long context, String resourcePath, float x, float y, float width, float height);

   void drawSvgTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, float scale, Class clazz);

   @Deprecated
   void drawImageRounded(long context, String resourcePath, float x, float y, float width, float height, float radius);

   void drawSvgIconScaled(long context, SVG svgIcon, float x, float y, float width, float height, float scale);

   void fillCircle(long context, float centerX, float centerY, float radius, int argb);

   void fillRectGradient(long context, float x, float y, float width, float height, int startArgb, int endArgb, NanoVGHelper.GradientDirection gradientDirection);

   void drawImage(long context, Image image, float x, float y, float width, float height);

   void fillRectD(long context, double x, double y, double width, double height, int argb);

   void strokeLineD(long context, double x1, double y1, double x2, double y2, int argb);

   default void beginFrame(boolean scaled, LongConsumer drawCallback) {
      this.setupAndDraw(scaled, drawCallback);
   }

   void drawImageTinted(long context, String resourcePath, float x, float y, float width, float height, int argb, Class clazz);

   void drawSvgScaled(long context, String resourcePath, float x, float y, float width, float height, float scale, Class clazz);

   void restoreState(long context);

   void drawSvgIconTinted(long context, SVG svgIcon, float x, float y, float width, float height, int argb);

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

   void renderFrameScaled(float pixelRatio, LongConsumer drawCallback);

   void fillRoundedRectGradient(
      long context, float x, float y, float width, float height, int startArgb, int endArgb, float radius, NanoVGHelper.GradientDirection gradientDirection
   );

   default void drawTextLeftTop(long context, String text, float x, float y, int argb, float fontSize, Font font) {
      this.drawText(context, text, x, y, argb, fontSize, font);
   }

   void translate(long context, float offsetX, float offsetY);

   void drawTextCenterTop(long context, String text, float x, float y, int argb, float fontSize, Font font);

   void drawImageRoundedTexture(long context, Image image, float x, float y, float width, float height, float radius);

   void drawSvgIconTinted(long context, SVG svgIcon, float x, float y, float width, float height, int argb, float scale);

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


      public static NanoVGHelper.GradientDirection byName(String name) {
         return Enum.valueOf(NanoVGHelper.GradientDirection.class, name);
      }

      public static float[] getGradientLine(float x, float y, float width, float height, @NotNull NanoVGHelper.GradientDirection direction) {
         switch (direction) {
            case DOWN:
            default:
               return new float[]{x, y, x, y + height};
            case UP:
               return new float[]{x, y + height, x, y};
            case LEFT:
               return new float[]{x + width, y, x, y};
            case RIGHT:
               return new float[]{x, y, x + width, y};
            case DIAGONAL_DOWN:
               return new float[]{x, y, x + width, y + height};
            case DIAGONAL_UP:
               return new float[]{x, y + height, x + width, y};
         }
      }
   }

   public static enum TextShadowMode {
      NONE,
      SHADOW,
      FULL;

      public static final NanoVGHelper.TextShadowMode[] VALUES = values();

      public static NanoVGHelper.TextShadowMode byName(String str) {
         return Enum.valueOf(NanoVGHelper.TextShadowMode.class, str);
      }

      public static NanoVGHelper.TextShadowMode byIndex(int n) {
         return values2()[n];
      }

      public static NanoVGHelper.TextShadowMode[] values2() {
         return VALUES;
      }
   }
}
