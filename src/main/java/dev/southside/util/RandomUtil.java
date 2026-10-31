package dev.southside.util;

import java.util.List;
import java.util.Random;

public class RandomUtil {
   public static Random random = new Random();
   public static Random savedRandom = new Random();
   public static String defaultAlphanumeric = "SJw7gc";

   public static Object randomElement(List list) {
      return list.isEmpty() ? null : list.get(random.nextInt(list.size()));
   }

   public static long randomIntBetween(int n, int n2) {
      int n3;
      if (n2 - n <= 0) {
         n3 = n;
      } else {
         n3 = n + random.nextInt(1, n2 - n);
      }

      return (long)n3;
   }

   public static String randomDigits(int n) {
      String str = "123456789";
      char[] charArray = str.toCharArray();
      int n2 = n;
      char[] cs = charArray;
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = 0; i < n2; i++) {
         stringBuilder.append(cs[random.nextInt(cs.length)]);
      }

      return stringBuilder.toString();
   }

   public static void restoreRandom() {
      random = savedRandom;
   }

   public static void nextBytes(byte[] bs) {
      random.nextBytes(bs);
   }

   public static String getString() {
      return defaultAlphanumeric;
   }

   public static float randomOffset(float f, float f2) {
      if (!(f <= 0.0F) && !(f2 <= f)) {
         boolean flag = random.nextBoolean();
         if (flag) {
            return -f - random.nextFloat() * (f2 - f);
         } else {
            float f3;
            do {
               f3 = -f + random.nextFloat() * (f2 + f);
            } while (Math.abs(f3) < f);

            return f3;
         }
      } else {
         throw new IllegalArgumentException("minPrecision must be > 0 and maxPrecision > minPrecision");
      }
   }

   public static Object randomElement(Object[] objs) {
      return objs.length == 0 ? null : objs[random.nextInt(objs.length)];
   }

   public static String randomAlphanumeric(int n) {
      String str = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
      char[] charArray = str.toCharArray();
      int n2 = n;
      char[] cs = charArray;
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = 0; i < n2; i++) {
         stringBuilder.append(cs[random.nextInt(cs.length)]);
      }

      return stringBuilder.toString();
   }

   public static String randomLowerAlphanumeric(int n) {
      String str = "0123456789abcdefghijklmnopqrstuvwxyz";
      char[] charArray = str.toCharArray();
      int n2 = n;
      char[] cs = charArray;
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = 0; i < n2; i++) {
         stringBuilder.append(cs[random.nextInt(cs.length)]);
      }

      return stringBuilder.toString();
   }

   public static String randomLowerHex(int n) {
      String str = "0123456789abcdef";
      char[] charArray = str.toCharArray();
      int n2 = n;
      char[] cs = charArray;
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = 0; i < n2; i++) {
         stringBuilder.append(cs[random.nextInt(cs.length)]);
      }

      return stringBuilder.toString();
   }

   public static void setSeed(long l) {
      random = new Random(l);
   }

   public static double randomDouble(double d, double d2) {
      return random.nextDouble() * (d2 - d) + d;
   }

   public static void saveRandom() {
      savedRandom = random;
   }

   public static boolean nextBoolean() {
      return random.nextBoolean();
   }

   public static String randomUpperHex(int n) {
      String str = "1234567890ABCDEF";
      char[] charArray = str.toCharArray();
      int n2 = n;
      char[] cs = charArray;
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = 0; i < n2; i++) {
         stringBuilder.append(cs[random.nextInt(cs.length)]);
      }

      return stringBuilder.toString();
   }

   public static String randomLetters(int n) {
      String str = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
      char[] charArray = str.toCharArray();
      int n2 = n;
      char[] cs = charArray;
      StringBuilder stringBuilder = new StringBuilder();

      for (int i = 0; i < n2; i++) {
         stringBuilder.append(cs[random.nextInt(cs.length)]);
      }

      return stringBuilder.toString();
   }
}
