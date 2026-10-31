package dev.southside.render;

import dev.southside.util.color.ColorUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.MathHelper;

public class ColorGradients {
   public static class ColorGradient {
      public final Color color;
      public final Color color2;
      public final int colorCount;
      public final List<Color> colors;
      public static final double DOUBLE_VALUE = 18.0;
      public static final double DOUBLE_VALUE2 = 0.95047;
      public static final double DOUBLE_VALUE3 = 1.0;
      public static final double DOUBLE_VALUE4 = 1.08883;
      public static final double DOUBLE_VALUE5 = 0.137931034;
      public static final double DOUBLE_VALUE6 = 0.206896552;
      public static final double DOUBLE_VALUE7 = 0.12841855;
      public static final double DOUBLE_VALUE8 = 0.008856452;

      public int[] labToRgb(double d, double d2, double d3) {
         double d4 = (d + 16.0) / 116.0;
         double d5;
         if (Double.isNaN(d2)) {
            d5 = d4;
         } else {
            d5 = d4 + d2 / 500.0;
         }

         double d6;
         if (Double.isNaN(d3)) {
            d6 = d4;
         } else {
            d6 = d4 - d3 / 200.0;
         }

         d4 = 1.0 * this.srgbToLinear(d4);
         double d7 = 0.95047 * this.srgbToLinear(d5);
         double d8 = 1.08883 * this.srgbToLinear(d6);
         double d9 = this.linearToSrgb(3.2404542 * d7 - 1.5371385 * d4 - 0.4985314 * d8);
         double d10 = this.linearToSrgb(-0.969266 * d7 + 1.8760108 * d4 + 0.041556 * d8);
         double d11 = this.linearToSrgb(0.0556434 * d7 - 0.2040259 * d4 + 1.0572252 * d8);
         return new int[]{(int)Math.round(d9), (int)Math.round(d10), (int)Math.round(d11), 255};
      }

      public static float[] rgbToLchFloat(Color color) {
         float[] fs = new float[3];
         rgbToXyz(color.getRed(), color.getGreen(), color.getBlue(), fs);
         float[] fs2 = new float[3];
         xyzToLch(fs[0], 125682146727071L, fs[1], fs[2], fs2);
         return fs2;
      }

      public Color lchToColor(float[] fs) {
         int[] ns = this.lchToRgb((double)fs[2], (double)fs[1], (double)fs[0]);

         for (int i = 0; i < 3; i++) {
            ns[i] = MathHelper.clamp(ns[i], 0, 255);
         }

         return new Color(ns[0], ns[1], ns[2]);
      }

      public int[] lchToRgb(double d, double d2, double d3) {
         double[] ds = this.lchToLab(d, d2, d3);
         double d4 = ds[0];
         double d5 = ds[1];
         long l = 88617111007762L;
         double d6 = ds[2];
         double d7 = d5;
         double d8 = d4;
         return this.labToRgb(d8, d7, d6);
      }

      public static void rgbToXyz(int n, int n2, int n3, float[] fs) {
         float[] fs2 = new float[3];
         float[] fs3 = new float[]{(float)n / 255.0F, (float)n2 / 255.0F, (float)n3 / 255.0F};

         for (int i = 0; i < 3; i++) {
            float[] fs4;
            int n4;
            float f;
            if (!(fs3[i] > 0.04045F)) {
               f = fs3[i] / 12.92F;
               n4 = i;
               fs4 = fs3;
            } else {
               f = (float)Math.pow(((double)fs3[i] + 0.055) / 1.055, 2.4);
               n4 = i;
               fs4 = fs3;
            }

            fs4[n4] = f;
            fs3[i] = (float)((double)fs3[i] * 100.0);
         }

         fs2[0] = fs3[0] * 0.4124564F + fs3[1] * 0.3575761F + fs3[2] * 0.1804375F;
         fs2[1] = fs3[0] * 0.2126729F + fs3[1] * 0.7151522F + fs3[2] * 0.072175F;
         fs2[2] = fs3[0] * 0.0193339F + fs3[1] * 0.119192F + fs3[2] * 0.9503041F;
         fs2[0] /= 95.047F;
         fs2[1] /= 100.0F;
         fs2[2] /= 108.883F;

         for (int j = 0; j < 3; j++) {
            float[] fs5;
            int n5;
            float f2;
            if (!(fs2[j] > 0.008856F)) {
               f2 = 7.787F * fs2[j] + 0.13793103F;
               n5 = j;
               fs5 = fs2;
            } else {
               f2 = (float)Math.pow((double)fs2[j], 0.3333333333333333);
               n5 = j;
               fs5 = fs2;
            }

            fs5[n5] = f2;
         }

         fs[0] = 116.0F * fs2[1] - 16.0F;
         fs[1] = 500.0F * (fs2[0] - fs2[1]);
         fs[2] = 200.0F * (fs2[1] - fs2[2]);
      }

      public static void xyzToLch(float f, long l, float f2, float f3, float[] fs) {
         float f4 = (float)Math.sqrt((double)(f2 * f2 + f3 * f3));
         float f5 = (float)Math.toDegrees(Math.atan2((double)f3, (double)f2));
         if (f5 < 0.0F) {
            f5 += 360.0F;
         }

         fs[0] = f5;
         fs[1] = f4;
         fs[2] = f;
      }

      public ColorGradient(short s, char c, Color color, int n, Color color2, int n2) {
         this.color = color;
         this.color2 = color2;
         this.colorCount = n2;
         this.colors = new ArrayList<>();
         this.buildColorTable();
      }

      public Color getColorAt(double d) {
         double d2 = (d - 0.0) / 1.0;
         d2 = Math.min(1.0, Math.max(0.0, d2));
         Math.floor(d2 * 10000.0);
         Color color = null;

         for (int i = 0; i <= 1; i++) {
            if (d2 <= (double)i) {
               Color color2;
               if (i == 0) {
                  color2 = this.color;
               } else {
                  color2 = this.color2;
               }

               color = color2;
               break;
            }

            if (d2 >= (double)i && i == 1) {
               Color color3;
               if (i == 0) {
                  color3 = this.color;
               } else {
                  color3 = this.color2;
               }

               color = color3;
               break;
            }

            if (d2 > (double)i && d2 < (double)(i + 1)) {
               d2 = (d2 - (double)i) / (double)(i + 1 - i);
               color = this.mixLch(this.color, 13742839821789L, this.color2, (float)d2);
               break;
            }
         }

         return color;
      }

      public double[] lchToLab(double d, double d2, double d3) {
         double d4 = d3;
         if (Double.isNaN(d3)) {
            d4 = 0.0;
         }

         d4 = Math.toRadians(d4);
         return new double[]{d, Math.cos(d4) * d2, Math.sin(d4) * d2};
      }

      public double linearToSrgb(double d) {
         double d2;
         double d3;
         if (!(d <= 0.00304)) {
            double d4 = 255.0;
            d3 = Math.pow(d, 0.4166666666666667) * 1.055 - 0.055;
            d2 = d4;
         } else {
            d3 = 12.92 * d;
            d2 = 255.0;
         }

         return d2 * d3;
      }

      public double srgbToLinear(double d) {
         double d2;
         if (d > 0.206896552) {
            d2 = d * d * d;
         } else {
            d2 = 0.12841855 * (d - 0.137931034);
         }

         return d2;
      }

      public void buildColorTable() {
         for (int i = 0; i < this.colorCount; i++) {
            this.colors.add(this.getColorAt((double)0 + (double)i / (double)(this.colorCount - 1) * (double)1));
         }
      }

      public Color mixLch(Color color, long l, Color color2, float f) {
         float[] fs = rgbToLchFloat(color);
         float[] fs2 = rgbToLchFloat(color2);
         float f2 = fs[0];
         float f3 = fs2[0];
         float f4 = fs[1];
         float f5 = fs2[1];
         float f6 = fs[2];
         float f7 = fs2[2];
         float f8 = -1.0F;
         float f9;
         if (!Float.isNaN(f2) && !Float.isNaN(f3)) {
            float f10;
            if (f3 > f2 && f3 - f2 > 180.0F) {
               f10 = f3 - (f2 + 360.0F);
            } else if (f3 < f2 && f2 - f3 > 180.0F) {
               f10 = f3 + 360.0F - f2;
            } else {
               f10 = f3 - f2;
            }

            f9 = f2 + f * f10;
         } else if (!Float.isNaN(f2)) {
            f9 = f2;
            if (f7 == 1.0F || f7 == 0.0F) {
               f8 = f4;
            }
         } else if (!Float.isNaN(f3)) {
            f9 = f3;
            if (f6 == 1.0F || f6 == 0.0F) {
               f8 = f5;
            }
         } else {
            f9 = Float.NaN;
         }

         if (f8 == -1.0F) {
            f8 = f4 + f * (f5 - f4);
         }

         float f11 = f6 + f * (f7 - f6);
         return this.lchToColor(new float[]{f9, f8, f11});
      }

      public int getColorAt2(double d) {
         double d2 = MathHelper.clamp(d, 0.0, 1.0);
         int n = (int)Math.floor(Math.max(0.0, d2 * (double)(this.colorCount - 1) - 0.001));
         return ColorUtil.mixRgbInt(
            this.colors.get(n), this.colors.get(n + 1), (float)((d2 - (double)n / (double)(this.colorCount - 1)) * (double)(this.colorCount - 1))
         );
      }
   }
}
