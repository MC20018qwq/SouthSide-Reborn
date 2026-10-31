package dev.southside.util.color;

import java.awt.Color;

public class GradientUtil {
   public static Color animatedGradient(int n, int n2, Color color, Color color2, boolean flag) {
      int n3 = (int)((System.currentTimeMillis() / (long)n + (long)n2) % 360L);
      int n4;
      if (n3 >= 180) {
         n4 = 360 - n3;
      } else {
         n4 = n3;
      }

      n3 = n4 * 2;
      Color color3;
      if (flag) {
         color3 = mixHsb(color, color2, (float)n3 / 360.0F);
      } else {
         color3 = mixRgb(color, color2, (float)n3 / 360.0F);
      }

      return color3;
   }

   public static Color mixHalf(Color color, Color color2) {
      return mixUnclamped(color, color2, 0.5);
   }

   public static Color withAlphaFactor(Color color, float f) {
      return withAlpha(color, (int)(f * 255.0F));
   }

   public static Double lerpDouble(double d, double d2, double d3) {
      return d + (d2 - d) * d3;
   }

   public static Color rainbow(int n, float f, int n2, int n3) {
      int n4 = (int)((System.currentTimeMillis() / (long)n + (long)n3) % 360L);
      float f2 = (float)n4 / 360.0F;
      Color color = new Color(Color.HSBtoRGB(f2, f, 1.0F));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n2);
   }

   public static Color withAlpha(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
   }

   public static float lerpFloat(float f, float f2, double d) {
      return lerpDouble((double)f, (double)f2, (double)((float)d)).floatValue();
   }

   public static Color withAlphaFromArgb(int n, float f) {
      return withAlphaFactor(new Color(n), f);
   }

   public static int lerpInt(int n, int n2, double d) {
      return lerpDouble((double)n, (double)n2, (double)((float)d)).intValue();
   }

   public static Color withAlphaInt(int n, int n2) {
      return withAlpha(new Color(n), n2);
   }

   public static Color mixHsb(Color color, Color color2, float f) {
      f = Math.min(1.0F, Math.max(0.0F, f));
      float[] fs = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
      float[] fs2 = Color.RGBtoHSB(color2.getRed(), color2.getGreen(), color2.getBlue(), null);
      Color color3 = Color.getHSBColor(
         lerpFloat(fs[0], fs2[0], (double)f), lerpFloat(fs[1], fs2[1], (double)f), lerpFloat(fs[2], fs2[2], (double)f)
      );
      return withAlphaFactor(color3, (float)lerpInt(color.getAlpha(), color2.getAlpha(), (double)f) / 255.0F);
   }

   public static Color mixUnclamped(Color color, Color color2, double d) {
      float f = (float)d;
      float f2 = 1.0F - f;
      float[] fs = new float[3];
      float[] fs2 = new float[3];
      color.getColorComponents(fs);
      color2.getColorComponents(fs2);
      return new Color(fs[0] * f + fs2[0] * f2, fs[1] * f + fs2[1] * f2, fs[2] * f + fs2[2] * f2);
   }

   public static Color mixRgb(Color color, Color color2, float f) {
      f = Math.min(1.0F, Math.max(0.0F, f));
      return new Color(
         lerpInt(color.getRed(), color2.getRed(), (double)f),
         lerpInt(color.getGreen(), color2.getGreen(), (double)f),
         lerpInt(color.getBlue(), color2.getBlue(), (double)f),
         lerpInt(color.getAlpha(), color2.getAlpha(), (double)f)
      );
   }
}
