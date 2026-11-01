package dev.southside.utils.color;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.MathHelper;

public class ColorGradient {
   private static final double D65_WHITE_X = 0.95047;
   private static final double D65_WHITE_Y = 1.0;
   private static final double D65_WHITE_Z = 1.08883;
   private static final double LAB_TRANSFER_THRESHOLD = 0.206896552;
   private static final double LAB_LINEAR_SCALE = 0.12841855;
   private static final double LAB_LINEAR_OFFSET = 0.137931034;

   public final Color startColor;
   public final Color endColor;
   public final int colorCount;
   public final List<Color> colorTable;

   public ColorGradient(Color startColor, Color endColor, int colorCount) {
      this.startColor = startColor;
      this.endColor = endColor;
      this.colorCount = colorCount;
      this.colorTable = new ArrayList<>();
      this.buildColorTable();
   }

   public Color getColorAt(double position) {
      double progress = Math.min(1.0, Math.max(0.0, position));
      if (progress <= 0.0) {
         return this.startColor;
      }
      if (progress >= 1.0) {
         return this.endColor;
      }
      if (progress > 0.0 && progress < 1.0) {
         return this.mixLch(this.startColor, this.endColor, (float)progress);
      }
      return null;
   }

   public void buildColorTable() {
      for (int sampleIndex = 0; sampleIndex < this.colorCount; sampleIndex++) {
         this.colorTable.add(this.getColorAt((double)sampleIndex / (this.colorCount - 1)));
      }
   }

   public int getInterpolatedArgb(double position) {
      double progress = MathHelper.clamp(position, 0.0, 1.0);
      int intervals = this.colorCount - 1;
      int lowerIndex = (int)Math.floor(Math.max(0.0, progress * intervals - 0.001));
      float fraction = (float)((progress - (double)lowerIndex / intervals) * intervals);
      return ColorUtil.mixRgbInt(this.colorTable.get(lowerIndex), this.colorTable.get(lowerIndex + 1), fraction);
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

   public static float[] rgbToHcl(Color color) {
      float[] lab = new float[3];
      rgbToLab(color.getRed(), color.getGreen(), color.getBlue(), lab);
      float[] hcl = new float[3];
      labToHcl(lab[0], lab[1], lab[2], hcl);
      return hcl;
   }

   public Color hclToColor(float[] hcl) {
      int[] rgba = this.lchToRgb(hcl[2], hcl[1], hcl[0]);
      for (int channelIndex = 0; channelIndex < 3; channelIndex++) {
         rgba[channelIndex] = MathHelper.clamp(rgba[channelIndex], 0, 255);
      }
      return new Color(rgba[0], rgba[1], rgba[2]);
   }

   public static void rgbToLab(int red, int green, int blue, float[] lab) {
      float[] xyzComponents = new float[3];
      float[] rgbComponents = {(float)red / 255.0F, (float)green / 255.0F, (float)blue / 255.0F};
      for (int rgbIndex = 0; rgbIndex < 3; rgbIndex++) {
         if (!(rgbComponents[rgbIndex] > 0.04045F)) {
            rgbComponents[rgbIndex] /= 12.92F;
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
            xyzComponents[xyzIndex] = (float)Math.pow(xyzComponents[xyzIndex], 0.3333333333333333);
         }
      }

      lab[0] = 116.0F * xyzComponents[1] - 16.0F;
      lab[1] = 500.0F * (xyzComponents[0] - xyzComponents[1]);
      lab[2] = 200.0F * (xyzComponents[1] - xyzComponents[2]);
   }

   public int[] labToRgb(double lightness, double a, double b) {
      double y = (lightness + 16.0) / 116.0;
      double xComponent = Double.isNaN(a) ? y : y + a / 500.0;
      double zComponent = Double.isNaN(b) ? y : y - b / 200.0;
      y = D65_WHITE_Y * this.inverseLabTransfer(y);
      double x = D65_WHITE_X * this.inverseLabTransfer(xComponent);
      double z = D65_WHITE_Z * this.inverseLabTransfer(zComponent);
      double red = this.linearToSrgb(3.2404542 * x - 1.5371385 * y - 0.4985314 * z);
      double green = this.linearToSrgb(-0.969266 * x + 1.8760108 * y + 0.041556 * z);
      double blue = this.linearToSrgb(0.0556434 * x - 0.2040259 * y + 1.0572252 * z);
      return new int[]{(int)Math.round(red), (int)Math.round(green), (int)Math.round(blue), 255};
   }

   public static void labToHcl(float lightness, float a, float b, float[] hcl) {
      float chroma = (float)Math.sqrt(a * a + b * b);
      float hueDegrees = (float)Math.toDegrees(Math.atan2(b, a));
      if (hueDegrees < 0.0F) {
         hueDegrees += 360.0F;
      }
      hcl[0] = hueDegrees;
      hcl[1] = chroma;
      hcl[2] = lightness;
   }

   public int[] lchToRgb(double lightness, double chroma, double hueDegrees) {
      double[] lab = this.lchToLab(lightness, chroma, hueDegrees);
      return this.labToRgb(lab[0], lab[1], lab[2]);
   }

   public double[] lchToLab(double lightness, double chroma, double hueDegrees) {
      double hueRadians = Math.toRadians(Double.isNaN(hueDegrees) ? 0.0 : hueDegrees);
      return new double[]{lightness, Math.cos(hueRadians) * chroma, Math.sin(hueRadians) * chroma};
   }

   public double linearToSrgb(double linearComponent) {
      double encodedComponent = linearComponent <= 0.00304
         ? 12.92 * linearComponent : Math.pow(linearComponent, 0.4166666666666667) * 1.055 - 0.055;
      return 255.0 * encodedComponent;
   }

   public double inverseLabTransfer(double component) {
      return component > LAB_TRANSFER_THRESHOLD
         ? component * component * component : LAB_LINEAR_SCALE * (component - LAB_LINEAR_OFFSET);
   }
}
