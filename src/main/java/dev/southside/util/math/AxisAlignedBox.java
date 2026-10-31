package dev.southside.util.math;

public class AxisAlignedBox {
   public static boolean contains(double d, double d2, int n, int n2, int n3, int n4) {
      boolean flag;
      if (d > (double)n && d < (double)n3 && d2 > (double)n2 && d2 < (double)n4) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isInsideBoundsFloat(double d, double d2, float f, float f2, float f3, float f4) {
      boolean flag;
      if (d > (double)f && d < (double)f3 && d2 > (double)f2 && d2 < (double)f4) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
