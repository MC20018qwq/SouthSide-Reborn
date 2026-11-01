package dev.southside.util.render;

import dev.southside.gui.render.MinecraftRenderer;
import dev.southside.render.ModelView;
import dev.southside.util.ClientPlatform;
import java.util.regex.Pattern;

public class TextRenderUtil {
   public static final Pattern formatCodePattern = Pattern.compile("(?i)§[0-9a-f]");
   public static boolean outlinedRendering = false;

   public static void drawString(String text, float x, float y, int argb, TextRenderUtil.TextShadowType shadowType, float scale) {
      ModelView.ModelViewStack.pushMatrix();
      ModelView.ModelViewStack.scale(scale, scale, 1.0F);
      switch (shadowType) {
         case NONE:
            ClientPlatform.getRenderer().drawString(text, x * (1.0F / scale), y * (1.0F / scale), argb, false);
            break;
         case SHADOW:
            ClientPlatform.getRenderer().drawString(text, x * (1.0F / scale), y * (1.0F / scale), argb, true);
            break;
         case FULL:
            drawStringOutlined(text, x * (1.0F / scale), y * (1.0F / scale), argb, 255);
      }

      ModelView.ModelViewStack.popMatrix();
   }

   public static float getTextWidth(String text) {
      return (float)ClientPlatform.getRenderer().getTextWidth(text);
   }

   public static boolean isOutlinedRendering() {
      return outlinedRendering;
   }

   public static int drawStringOutlined(String text, float x, float y, int argb, int outlineAlpha) {
      String outlineText = formatCodePattern.matcher(text).replaceAll("§r");
      outlinedRendering = true;
      int renderResult = 0;
      if (outlineAlpha / 4 > 3) {
         for (int offsetX = -2; offsetX <= 2; offsetX++) {
            for (int offsetY = -2; offsetY <= 2; offsetY++) {
               if (offsetX * offsetX != offsetY * offsetY) {
                  float previousResult = (float)renderResult;
                  MinecraftRenderer renderer = ClientPlatform.getRenderer();
                  float outlineX = (float)offsetX / 2.0F + x;
                  float outlineY = (float)offsetY / 2.0F + y;
                  int outlineArgb = outlineAlpha / 4 << 24;
                  renderResult = (int)(previousResult + renderer.drawString(outlineText, outlineX, outlineY, outlineArgb, false));
               }
            }
         }
      }

      renderResult += (int)ClientPlatform.getRenderer().drawString(text, x, y, argb, false);
      outlinedRendering = false;
      return renderResult;
   }

   public static enum TextShadowType {
      NONE,
      SHADOW,
      FULL;

      public static final TextRenderUtil.TextShadowType[] VALUES = allValues();
      public static int intValue = 89;

      public static TextRenderUtil.TextShadowType fromName(String name) {
         return Enum.valueOf(TextRenderUtil.TextShadowType.class, name);
      }

      public static void setIntValue(int value) {
         intValue = value;
      }

      public static TextRenderUtil.TextShadowType[] allValues() {
         return new TextRenderUtil.TextShadowType[]{NONE, SHADOW, FULL};
      }

      public static TextRenderUtil.TextShadowType fromOrdinal(int ordinal) {
         return values()[ordinal];
      }
   }
}
