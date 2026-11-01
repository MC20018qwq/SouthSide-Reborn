package dev.southside.utils.color;

import java.awt.Color;

public class GradientUtil {
   public static Color animatedGradient(int millisPerDegree, int phaseOffset, Color firstColor, Color secondColor, boolean useHsb) {
      int cycleDegrees = (int)((System.currentTimeMillis() / (long)millisPerDegree + (long)phaseOffset) % 360L);
      int foldedDegrees = cycleDegrees >= 180 ? 360 - cycleDegrees : cycleDegrees;

      cycleDegrees = foldedDegrees * 2;
      return useHsb ? mixHsb(firstColor, secondColor, (float)cycleDegrees / 360.0F) : mixRgb(firstColor, secondColor, (float)cycleDegrees / 360.0F);
   }

   public static Color mixHalf(Color firstColor, Color secondColor) {
      return mixUnclamped(firstColor, secondColor, 0.5);
   }

   public static Color withAlphaFactor(Color color, float alphaFraction) {
      return withAlpha(color, (int)(alphaFraction * 255.0F));
   }

   public static Double lerpDouble(double start, double end, double progress) {
      return start + (end - start) * progress;
   }

   public static Color rainbow(int millisPerDegree, float saturation, int alpha, int phaseOffset) {
      int hueDegrees = (int)((System.currentTimeMillis() / (long)millisPerDegree + (long)phaseOffset) % 360L);
      float hue = (float)hueDegrees / 360.0F;
      Color hueColor = new Color(Color.HSBtoRGB(hue, saturation, 1.0F));
      return new Color(hueColor.getRed(), hueColor.getGreen(), hueColor.getBlue(), alpha);
   }

   public static Color withAlpha(Color color, int alpha) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   public static float lerpFloat(float start, float end, double progress) {
      return lerpDouble((double)start, (double)end, (double)((float)progress)).floatValue();
   }

   public static Color withAlphaFromArgb(int rgb, float alphaFraction) {
      return withAlphaFactor(new Color(rgb), alphaFraction);
   }

   public static int lerpInt(int start, int end, double progress) {
      return lerpDouble((double)start, (double)end, (double)((float)progress)).intValue();
   }

   public static Color withAlphaInt(int rgb, int alpha) {
      return withAlpha(new Color(rgb), alpha);
   }

   public static Color mixHsb(Color startColor, Color endColor, float progress) {
      progress = Math.min(1.0F, Math.max(0.0F, progress));
      float[] startHsb = Color.RGBtoHSB(startColor.getRed(), startColor.getGreen(), startColor.getBlue(), null);
      float[] endHsb = Color.RGBtoHSB(endColor.getRed(), endColor.getGreen(), endColor.getBlue(), null);
      Color mixedColor = Color.getHSBColor(
         lerpFloat(startHsb[0], endHsb[0], (double)progress), lerpFloat(startHsb[1], endHsb[1], (double)progress), lerpFloat(startHsb[2], endHsb[2], (double)progress)
      );
      return withAlphaFactor(mixedColor, (float)lerpInt(startColor.getAlpha(), endColor.getAlpha(), (double)progress) / 255.0F);
   }

   public static Color mixUnclamped(Color firstColor, Color secondColor, double firstColorWeight) {
      float firstWeight = (float)firstColorWeight;
      float secondWeight = 1.0F - firstWeight;
      float[] firstComponents = new float[3];
      float[] secondComponents = new float[3];
      firstColor.getColorComponents(firstComponents);
      secondColor.getColorComponents(secondComponents);
      return new Color(firstComponents[0] * firstWeight + secondComponents[0] * secondWeight, firstComponents[1] * firstWeight + secondComponents[1] * secondWeight, firstComponents[2] * firstWeight + secondComponents[2] * secondWeight);
   }

   public static Color mixRgb(Color startColor, Color endColor, float progress) {
      progress = Math.min(1.0F, Math.max(0.0F, progress));
      return new Color(
         lerpInt(startColor.getRed(), endColor.getRed(), (double)progress),
         lerpInt(startColor.getGreen(), endColor.getGreen(), (double)progress),
         lerpInt(startColor.getBlue(), endColor.getBlue(), (double)progress),
         lerpInt(startColor.getAlpha(), endColor.getAlpha(), (double)progress)
      );
   }
}
