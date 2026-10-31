package dev.southside.util.math;

public class DeltaThreshold {
   public static final double epsilon = 1.0E-5;
   public static final double largeDelta = 1.0;

   public static boolean isSuspicious(double d, double d2) {
      boolean flag;
      if (d < 1.0E-5 && d2 > 1.0) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
