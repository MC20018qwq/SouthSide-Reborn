package dev.southside.render;

import dev.southside.util.color.ColorUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.MathHelper;

public class ColorGradients {
   public static class ColorGradient {
      public final Color startColor;
      public final Color endColor;
      public final int colorCount;
      public final List<Color> colorTable;
      public static final double DOUBLE_VALUE = 18.0;
      public static final double DOUBLE_VALUE2 = 0.95047;
      public static final double DOUBLE_VALUE3 = 1.0;
      public static final double DOUBLE_VALUE4 = 1.08883;
      public static final double DOUBLE_VALUE5 = 0.137931034;
      public static final double DOUBLE_VALUE6 = 0.206896552;
      public static final double DOUBLE_VALUE7 = 0.12841855;
      public static final double DOUBLE_VALUE8 = 0.008856452;

      public int[] labToRgb(double lightness, double a, double b) {
         double y = (lightness + 16.0) / 116.0;
         double xComponent = Double.isNaN(a) ? y : y + a / 500.0;

         double zComponent = Double.isNaN(b) ? y : y - b / 200.0;

         y = 1.0 * this.inverseLabTransfer(y);
         double x = 0.95047 * this.inverseLabTransfer(xComponent);
         double z = 1.08883 * this.inverseLabTransfer(zComponent);
         double red = this.linearToSrgb(3.2404542 * x - 1.5371385 * y - 0.4985314 * z);
         double green = this.linearToSrgb(-0.969266 * x + 1.8760108 * y + 0.041556 * z);
         double blue = this.linearToSrgb(0.0556434 * x - 0.2040259 * y + 1.0572252 * z);
         return new int[]{(int)Math.round(red), (int)Math.round(green), (int)Math.round(blue), 255};
      }

      public static float[] rgbToHcl(Color color) {
         float[] lab = new float[3];
         rgbToLab(color.getRed(), color.getGreen(), color.getBlue(), lab);
         float[] hcl = new float[3];
         labToHcl(lab[0], lab[1], lab[2], hcl);
         return hcl;
      }

      public Color hclToColor(float[] hcl) {
         int[] rgba = this.lchToRgb((double)hcl[2], (double)hcl[1], (double)hcl[0]);

         for (int channelIndex = 0; channelIndex < 3; channelIndex++) {
            rgba[channelIndex] = MathHelper.clamp(rgba[channelIndex], 0, 255);
         }

         return new Color(rgba[0], rgba[1], rgba[2]);
      }

      public int[] lchToRgb(double lightness, double chroma, double hueDegrees) {
         double[] lab = this.lchToLab(lightness, chroma, hueDegrees);
         double labLightness = lab[0];
         double a = lab[1];
         double b = lab[2];
         return this.labToRgb(labLightness, a, b);
      }

      public static void rgbToLab(int red, int green, int blue, float[] lab) {
         float[] xyzComponents = new float[3];
         float[] rgbComponents = new float[]{(float)red / 255.0F, (float)green / 255.0F, (float)blue / 255.0F};

         for (int rgbIndex = 0; rgbIndex < 3; rgbIndex++) {
            if (!(rgbComponents[rgbIndex] > 0.04045F)) {
               rgbComponents[rgbIndex] = rgbComponents[rgbIndex] / 12.92F;
            } else {
               rgbComponents[rgbIndex] = (float)Math.pow(((double)rgbComponents[rgbIndex] + 0.055) / 1.055, 2.4);
            }

            rgbComponents[rgbIndex] = (float)((double)rgbComponents[rgbIndex] * 100.0);
         }

         xyzComponents[0] = rgbComponents[0] * 0.4124564F + rgbComponents[1] * 0.3575761F + rgbComponents[2] * 0.1804375F;
         xyzComponents[1] = rgbComponents[0] * 0.2126729F + rgbComponents[1] * 0.7151522F + rgbComponents[2] * 0.072175F;
         xyzComponents[2] = rgbComponents[0] * 0.0193339F + rgbComponents[1] * 0.119192F + rgbComponents[2] * 0.9503041F;
         xyzComponents[0] /= 95.047F;
         xyzComponents[1] /= 100.0F;
         xyzComponents[2] /= 108.883F;

         for (int xyzIndex = 0; xyzIndex < 3; xyzIndex++) {
            if (!(xyzComponents[xyzIndex] > 0.008856F)) {
               xyzComponents[xyzIndex] = 7.787F * xyzComponents[xyzIndex] + 0.13793103F;
            } else {
               xyzComponents[xyzIndex] = (float)Math.pow((double)xyzComponents[xyzIndex], 0.3333333333333333);
            }
         }

         lab[0] = 116.0F * xyzComponents[1] - 16.0F;
         lab[1] = 500.0F * (xyzComponents[0] - xyzComponents[1]);
         lab[2] = 200.0F * (xyzComponents[1] - xyzComponents[2]);
      }

      public static void labToHcl(float lightness, float a, float b, float[] hcl) {
         float chroma = (float)Math.sqrt((double)(a * a + b * b));
         float hueDegrees = (float)Math.toDegrees(Math.atan2((double)b, (double)a));
         if (hueDegrees < 0.0F) {
            hueDegrees += 360.0F;
         }

         hcl[0] = hueDegrees;
         hcl[1] = chroma;
         hcl[2] = lightness;
      }

      public ColorGradient(Color startColor, Color endColor, int colorCount) {
         this.startColor = startColor;
         this.endColor = endColor;
         this.colorCount = colorCount;
         this.colorTable = new ArrayList<>();
         this.buildColorTable();
      }

      public Color getColorAt(double position) {
         double progress = (position - 0.0) / 1.0;
         progress = Math.min(1.0, Math.max(0.0, progress));
         Math.floor(progress * 10000.0);

         if (progress <= 0.0) {
            return this.startColor;
         }

         if (progress >= 1.0) {
            return this.endColor;
         }

         if (progress > 0.0 && progress < 1.0) {
            progress = (progress - 0.0) / 1.0;
            return this.mixLch(this.startColor, this.endColor, (float)progress);
         }

         return null;
      }

      public double[] lchToLab(double lightness, double chroma, double hueDegrees) {
         double hueRadians = hueDegrees;
         if (Double.isNaN(hueDegrees)) {
            hueRadians = 0.0;
         }

         hueRadians = Math.toRadians(hueRadians);
         return new double[]{lightness, Math.cos(hueRadians) * chroma, Math.sin(hueRadians) * chroma};
      }

      public double linearToSrgb(double linearComponent) {
         double scale;
         double encodedComponent;
         if (!(linearComponent <= 0.00304)) {
            double byteScale = 255.0;
            encodedComponent = Math.pow(linearComponent, 0.4166666666666667) * 1.055 - 0.055;
            scale = byteScale;
         } else {
            encodedComponent = 12.92 * linearComponent;
            scale = 255.0;
         }

         return scale * encodedComponent;
      }

      public double inverseLabTransfer(double component) {
         return component > 0.206896552 ? component * component * component : 0.12841855 * (component - 0.137931034);
      }

      public void buildColorTable() {
         for (int sampleIndex = 0; sampleIndex < this.colorCount; sampleIndex++) {
            this.colorTable.add(this.getColorAt((double)0 + (double)sampleIndex / (double)(this.colorCount - 1) * (double)1));
         }
      }

      public Color mixLch(Color startColor, Color endColor, float progress) {
         float[] startHcl = rgbToHcl(startColor);
         float[] endHcl = rgbToHcl(endColor);
         float startHue = startHcl[0];
         float endHue = endHcl[0];
         float startChroma = startHcl[1];
         float endChroma = endHcl[1];
         float startLightness = startHcl[2];
         float endLightness = endHcl[2];
         float mixedChroma = -1.0F;
         float mixedHue;
         if (!Float.isNaN(startHue) && !Float.isNaN(endHue)) {
            float hueDelta;
            if (endHue > startHue && endHue - startHue > 180.0F) {
               hueDelta = endHue - (startHue + 360.0F);
            } else if (endHue < startHue && startHue - endHue > 180.0F) {
               hueDelta = endHue + 360.0F - startHue;
            } else {
               hueDelta = endHue - startHue;
            }

            mixedHue = startHue + progress * hueDelta;
         } else if (!Float.isNaN(startHue)) {
            mixedHue = startHue;
            if (endLightness == 1.0F || endLightness == 0.0F) {
               mixedChroma = startChroma;
            }
         } else if (!Float.isNaN(endHue)) {
            mixedHue = endHue;
            if (startLightness == 1.0F || startLightness == 0.0F) {
               mixedChroma = endChroma;
            }
         } else {
            mixedHue = Float.NaN;
         }

         if (mixedChroma == -1.0F) {
            mixedChroma = startChroma + progress * (endChroma - startChroma);
         }

         float mixedLightness = startLightness + progress * (endLightness - startLightness);
         return this.hclToColor(new float[]{mixedHue, mixedChroma, mixedLightness});
      }

      public int getInterpolatedArgb(double position) {
         double progress = MathHelper.clamp(position, 0.0, 1.0);
         int lowerIndex = (int)Math.floor(Math.max(0.0, progress * (double)(this.colorCount - 1) - 0.001));
         return ColorUtil.mixRgbInt(
            this.colorTable.get(lowerIndex), this.colorTable.get(lowerIndex + 1), (float)((progress - (double)lowerIndex / (double)(this.colorCount - 1)) * (double)(this.colorCount - 1))
         );
      }
   }
}
