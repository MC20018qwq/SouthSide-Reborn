package dev.southside.util.render;

import dev.southside.gui.render.MinecraftRenderer;
import dev.southside.render.ModelView;
import dev.southside.util.ClientPlatform;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class TextRenderUtil {
   public static final Pattern formatCodePattern = Pattern.compile("(?i)§[0-9a-f]");
   public static boolean outlinedRendering = false;
   public static final Map map = new HashMap(13);

   public static void drawString(String str, float f, float f2, int n, TextRenderUtil.TextShadowType textShadowType, float f3) {
      ModelView.ModelViewStack.pushMatrix();
      ModelView.ModelViewStack.scale(f3, f3, 1.0F);
      switch (textShadowType) {
         case NONE:
            ClientPlatform.getRenderer().qy(str, f * (1.0F / f3), f2 * (1.0F / f3), n, false);
            break;
         case SHADOW:
            ClientPlatform.getRenderer().qy(str, f * (1.0F / f3), f2 * (1.0F / f3), n, true);
            break;
         case FULL:
            drawStringOutlined(str, f * (1.0F / f3), f2 * (1.0F / f3), n, 255);
      }

      ModelView.ModelViewStack.popMatrix();
   }

   public static float getTextWidth(String str) {
      return (float)ClientPlatform.getRenderer().qy(str);
   }

   public static boolean isOutlinedRendering() {
      return outlinedRendering;
   }

   public static int drawStringOutlined(String str, float f, float f2, int n, int n2) {
      String str2 = formatCodePattern.matcher(str).replaceAll("§r");
      outlinedRendering = true;
      int n3 = 0;
      if (n2 / 4 > 3) {
         for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
               if (i * i != j * j) {
                  float f3 = (float)n3;
                  MinecraftRenderer renderer = ClientPlatform.getRenderer();
                  float f4 = (float)i / 2.0F + f;
                  float f5 = (float)j / 2.0F + f2;
                  int n4 = n2 / 4 << 24;
                  long l = 205932165270L;
                  int n5 = n4;
                  float f6 = f5;
                  float f7 = f4;
                  n3 = (int)(f3 + renderer.qy(str2, f7, f6, n5, false));
               }
            }
         }
      }

      n3 += (int)ClientPlatform.getRenderer().qy(str, f, f2, n, false);
      outlinedRendering = false;
      return n3;
   }

   public static enum TextShadowType {
      NONE,
      SHADOW,
      FULL;

      public static final TextRenderUtil.TextShadowType[] VALUES = allValues();
      public static int intValue = 89;

      public static TextRenderUtil.TextShadowType fromName(String str) {
         return Enum.valueOf(TextRenderUtil.TextShadowType.class, str);
      }

      public static void setIntValue(int n) {
         intValue = n;
      }

      public static TextRenderUtil.TextShadowType[] allValues() {
         return new TextRenderUtil.TextShadowType[]{NONE, SHADOW, FULL};
      }

      public static TextRenderUtil.TextShadowType fromOrdinal(int n) {
         return values()[n];
      }
   }
}
