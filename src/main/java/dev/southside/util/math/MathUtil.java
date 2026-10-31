package dev.southside.util.math;

import java.security.SecureRandom;
import java.util.concurrent.ThreadLocalRandom;

public class MathUtil {
   public static final SecureRandom secureRandom = new SecureRandom();

   public static double randomDouble(double d, double d2) {
      return ThreadLocalRandom.current().nextDouble() * (d2 - d) + d;
   }

   public static float wrapAngle(float f) {
      float f2 = f % 360.0F;
      if (f2 >= 180.0F) {
         f2 -= 360.0F;
      }

      if (f2 < -180.0F) {
         f2 += 360.0F;
      }

      return f2;
   }

   public static float clampAngle(float f, float f2, float f3) {
      float f4 = f % 360.0F;
      if (f4 >= 180.0F) {
         f4 -= 360.0F;
      }

      if (f4 < -180.0F) {
         f4 += 360.0F;
      }

      return Math.max(f2, Math.min(f3, f4));
   }

   public static boolean approxEquals(double d, float f) {
      double d2 = (double)f;
      long l = 5908587777319L;
      double d3 = d2;
      double d4 = 1.0E-4;
      boolean flag;
      if (Math.abs(d - d3) < 1.0E-4) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static double wrapAngleDouble(double d) {
      double d2 = d % 360.0;
      if (d2 >= 180.0) {
         d2 -= 360.0;
      }

      if (d2 < -180.0) {
         d2 += 360.0;
      }

      return d2;
   }

   public static int randomInt(int n, int n2) {
      return (int)(Math.random() * (double)(n2 - n) + (double)n);
   }

   public static double cosOfAngleDifference(float f, float f2) {
      double d = Math.toRadians((double)f);
      double d2 = Math.toRadians((double)f2);
      double d3 = Math.cos(d);
      double d4 = Math.sin(d);
      double d5 = Math.cos(d2);
      double d6 = Math.sin(d2);
      return d3 * d5 + d4 * d6;
   }

   public static int clampInt(int n, int n2, int n3) {
      return Math.min(Math.max(n, n2), n3);
   }
}
