package dev.southside.util;

import java.util.HashMap;
import java.util.Map;

public final class ColorUtil {
   public static String obfuscationState;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public static void setString(String str) {
      obfuscationState = str;
   }

   public static int blue(int n) {
      return n & 0xFF;
   }

   public static int packAlphaRgb(int n, int n2) {
      return n & 16777215 | n2 << 24;
   }

   public static int alpha(int n) {
      return n >> 24 & 0xFF;
   }

   public static int packArgbClamped(int n, int n2, int n3, int n4) {
      int n5 = n & 0xFF;
      long l = 133876302704569L;
      int n6 = n2 & 0xFF;
      int n7 = n3 & 0xFF;
      int n8 = n4 & 0xFF;
      int n9 = n7;
      int n10 = n6;
      int n11 = n5;
      return packArgb(n11, n10, n9, n8);
   }

   public static int fromFloats(float f, float f2, float f3, float f4) {
      int n = (int)(f * 255.0F);
      long l = 4475062732680L;
      int n2 = (int)(f2 * 255.0F);
      int n3 = (int)(f3 * 255.0F);
      int n4 = (int)(f4 * 255.0F);
      int n5 = n3;
      int n6 = n2;
      int n7 = n;
      return packArgb(n7, n6, n5, n4);
   }

   public static int green(int n) {
      return n >> 8 & 0xFF;
   }

   public static int red(int n) {
      return n >> 16 & 0xFF;
   }

   static {
      clinit$body();
   }

   public static int fromRgb(int n, int n2, int n3) {
      return packArgb(n, n2, n3, 255);
   }

   public static int packArgb(int n, int n2, int n3, int n4) {
      return n4 << 24 | n << 16 | n2 << 8 | n3;
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      setString(null);
      LONG_VALUE_ARRAY = new long[]{
         -5232106019042601311L,
         8612218628910507369L,
         -3454473847894309352L,
         -8348353719287981070L,
         -5098914185110099789L,
         -1139817451279753035L,
         5902461010783089401L,
         -5030636968640359000L,
         3578713194570229051L,
         -3494086168382024970L,
         -3636729196362020219L,
         -4770394994397861131L
      };
      INTEGER_ARRAY = new Integer[12];
   }
}
