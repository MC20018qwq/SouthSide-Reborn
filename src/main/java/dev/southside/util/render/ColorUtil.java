package dev.southside.util.render;

import java.awt.Color;
import net.minecraft.util.math.MathHelper;

public class ColorUtil {
   public static Color withAlpha(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), MathHelper.clamp(n, 0, 255));
   }

   public static Color blend(Color color, Color color2, float f) {
      float f2 = 1.0F - f;
      float[] colorComponents = color.getColorComponents(null);
      float[] colorComponents2 = color2.getColorComponents(null);
      float f3 = colorComponents[0] * f + colorComponents2[0] * f2;
      float f4 = colorComponents[1] * f + colorComponents2[1] * f2;
      float f5 = colorComponents[2] * f + colorComponents2[2] * f2;
      f3 = Math.min(255.0F, Math.max(0.0F, f3));
      f4 = Math.min(255.0F, Math.max(0.0F, f4));
      f5 = Math.min(255.0F, Math.max(0.0F, f5));
      return new Color(f3, f4, f5);
   }

   public static int[] findGradientSegment(float[] fs, float f) {
      int[] ns = new int[2];
      int n = 0;

      while (n < fs.length && fs[n] <= f) {
         n++;
      }

      if (n >= fs.length) {
         n = fs.length - 1;
      }

      ns[0] = n - 1;
      ns[1] = n;
      return ns;
   }

   public static Color withAlphaScaled(Color color, float f) {
      f = Math.min(1.0F, Math.max(0.0F, f));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)((float)color.getAlpha() * f));
   }

   public static int withAlphaScaledRgb(int n, float f) {
      Color color = new Color(n);
      return withAlphaScaled(color, f).getRGB();
   }
}
