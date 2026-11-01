package dev.southside.utils.math;

public final class InterpolationUtil {
   public static float remap(float value, float sourceMin, float sourceMax, float targetMin, float targetMax) {
      return targetMin + (targetMax - targetMin) * ((value - sourceMin) / (sourceMax - sourceMin));
   }

   public static float clamp01(float value) {
      return clamp(value, 0.0F, 1.0F);
   }

   public static float clamp(float value, float minimum, float maximum) {
      return value < minimum ? minimum : Math.min(value, maximum);
   }

   public static double roundToStep(double value, double sourceMin, double sourceMax, double targetMin, double targetMax, double step) {
      double fraction = (value - sourceMin) / (sourceMax - sourceMin);
      double scaledOffset = fraction * (targetMax - targetMin);
      return (double)Math.round(((double)Math.round(scaledOffset / step) * step + targetMin) * 10000.0) / 10000.0;
   }
}
