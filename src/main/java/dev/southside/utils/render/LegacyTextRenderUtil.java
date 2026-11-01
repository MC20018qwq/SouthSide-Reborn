package dev.southside.utils.render;

@Deprecated
public class LegacyTextRenderUtil {
   public static void drawStringWithShadow(String text, float x, float y, int argb, LegacyTextRenderUtil.TextShadowStyle shadowStyle, float scale) {
      TextRenderUtil.drawString(text, x, y, argb, TextRenderUtil.TextShadowType.fromOrdinal(shadowStyle.ordinal()), scale);
   }

   public static int drawStringOutlined(String text, float x, float y, int argb, int outlineAlpha) {
      return TextRenderUtil.drawStringOutlined(text, x, y, argb, outlineAlpha);
   }

   public static enum TextShadowStyle {
      NONE,
      SHADOW,
      FULL;

      public static final LegacyTextRenderUtil.TextShadowStyle[] VALUES = values();

      public static LegacyTextRenderUtil.TextShadowStyle byOrdinal(int ordinal) {
         return getCachedValues()[ordinal];
      }

      public static LegacyTextRenderUtil.TextShadowStyle[] getCachedValues() {
         return VALUES;
      }

      public static LegacyTextRenderUtil.TextShadowStyle byName(String name) {
         return Enum.valueOf(LegacyTextRenderUtil.TextShadowStyle.class, name);
      }
   }
}
