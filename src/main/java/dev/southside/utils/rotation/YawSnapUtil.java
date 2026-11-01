package dev.southside.utils.rotation;

import dev.southside.utils.math.AngleAdjustment;

public class YawSnapUtil {
   public static final int[] yawOffsets = new int[]{0, -45, 45, -90, 90, -180};

   public static AngleAdjustment snapYaw(double d, double d2) {
      double d3 = wrapDegrees(d);
      double d4 = wrapDegrees(d2);
      double d5 = Double.POSITIVE_INFINITY;
      int n = 0;
      double d6 = d4;

      for (int n2 : yawOffsets) {
         double d7 = wrapDegrees(d4 + (double)n2);
         double d8 = angleDifference(d7, d3);
         if (d8 < d5) {
            d5 = d8;
            n = n2;
            d6 = d7;
         } else if (Math.abs(d8 - d5) < 1.0E-9 && Math.abs(n2) < Math.abs(n)) {
            n = n2;
            d6 = d7;
         }
      }

      return new AngleAdjustment(d6, n, d5);
   }

   public static double wrapDegrees(double d) {
      return ((d + 180.0) % 360.0 + 360.0) % 360.0 - 180.0;
   }

   public static double angleDifference(double d, double d2) {
      return Math.abs(wrapDegrees(d - d2));
   }
}
