package dev.southside.util.render;

@Deprecated
public class LegacyTextRenderUtil {
   public static void drawStringWithShadow(String str, float f, float f2, int n, LegacyTextRenderUtil.TextShadowStyle textShadowStyle, float f3) {
      TextRenderUtil.drawString(str, f, f2, n, TextRenderUtil.TextShadowType.fromOrdinal(textShadowStyle.ordinal()), f3);
   }

   public static int drawStringOutlined(String str, float f, float f2, int n, int n2) {
      return TextRenderUtil.drawStringOutlined(str, f, f2, n, n2);
   }

   public static enum TextShadowStyle {
      NONE,
      SHADOW,
      FULL;

      public static final LegacyTextRenderUtil.TextShadowStyle[] VALUES = values();

      public static LegacyTextRenderUtil.TextShadowStyle byOrdinal(int n) {
         return values2()[n];
      }

      public static LegacyTextRenderUtil.TextShadowStyle[] values2() {
         return VALUES;
      }

      public static LegacyTextRenderUtil.TextShadowStyle byName(String str) {
         return Enum.valueOf(LegacyTextRenderUtil.TextShadowStyle.class, str);
      }
   }
}
