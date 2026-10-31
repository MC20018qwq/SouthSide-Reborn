package dev.southside.util.color;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;

public class ColorUtil {
   public static Pattern formatCodePattern;
   public static long LONG_VALUE;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;
   public static long[] LONG_VALUE_ARRAY2;
   public static Long[] LONG_ARRAY;
   public static Map<Object, Object[]> cipherCache2;

   public static Color scaleRgb(Color color, float f) {
      return new Color(
         Math.max((int)((float)color.getRed() * f), 0),
         Math.max((int)((float)color.getGreen() * f), 0),
         Math.max((int)((float)color.getBlue() * f), 0),
         color.getAlpha()
      );
   }

   static {
      clinit$body();
   }

   public static int extractChannel(int n, int n2, long l) {
      long l2 = 77733338795661L ^ l;
      return n >> n2 & decryptInt(6910, 7339465436437221413L ^ l2);
   }

   public static Color fromHsb(float[] fs) {
      float f;
      float f2;
      float f3;
      if (fs[1] == 0.0F) {
         f3 = 1.0F;
         f2 = f3;
         f = f3;
      } else {
         float f4;
         if ((double)fs[2] < 0.5) {
            f4 = fs[2] * (1.0F + fs[1]);
         } else {
            f4 = fs[2] + fs[1] - fs[2] * fs[1];
         }

         float f5 = 2.0F * fs[2] - f4;
         f = hueToRgb(f5, f4, fs[0] + 0.33333334F);
         f2 = hueToRgb(f5, f4, fs[0]);
         f3 = hueToRgb(f5, f4, fs[0] - 0.33333334F);
      }

      f *= 255.0F;
      f2 *= 255.0F;
      f3 *= 255.0F;
      return new Color((int)f, (int)f2, (int)f3);
   }

   public static float lerpFloat(float f, float f2, double d) {
      return lerpDouble((double)f, (double)f2, (double)((float)d)).floatValue();
   }

   public static Double lerpDouble(double d, double d2, double d3) {
      return d + (d2 - d) * d3;
   }

   public static Color mixRgbUnclamped(Color color, Color color2, float f) {
      return new Color(
         color.getRed() + (int)((float)(color2.getRed() - color.getRed()) * f),
         color.getGreen() + (int)((float)(color2.getGreen() - color.getGreen()) * f),
         color.getBlue() + (int)((float)(color2.getBlue() - color.getBlue()) * f),
         color.getAlpha() + (int)((float)(color2.getAlpha() - color.getAlpha()) * f)
      );
   }

   public static int withAlphaInt(int n, int n2) {
      int n3 = n >> 16 & 0xFF;
      int n4 = n >> 8 & 0xFF;
      int n5 = n & 0xFF;
      return (n2 & 0xFF) << 24 | (n3 & 0xFF) << 16 | (n4 & 0xFF) << 8 | n5 & 0xFF;
   }

   public static int invertArgbInt(int n, long l) {
      long l2 = 77733338795661L ^ l;
      long l3 = l2 ^ 1771506658149L;
      int n2 = extractChannel(n, 0, l3);
      int n3 = extractChannel(n, decryptInt(5779, 8888829622763305388L ^ l2), l3);
      int n4 = extractChannel(n, decryptInt(24335, 8015144642059694130L ^ l2), l3);
      int n5 = extractChannel(n, decryptInt(27696, 1619857799289520927L ^ l2), l3);
      n2 = decryptInt(6910, 7339534524240672205L ^ l2) - n2;
      n3 = decryptInt(6910, 7339534524240672205L ^ l2) - n3;
      n4 = decryptInt(6910, 7339534524240672205L ^ l2) - n4;
      return n2
         + (n3 << decryptInt(5779, 8888829622763305388L ^ l2))
         + (n4 << decryptInt(24335, 8015144642059694130L ^ l2))
         + (n5 << decryptInt(27696, 1619857799289520927L ^ l2));
   }

   public static int toArgbFloat(float f, float f2, float f3, float f4, long l) {
      long l2 = 77733338795661L ^ l;
      long l3 = l2 ^ 115119098936295L;
      return toArgb((int)(f * 255.0F), (int)(f2 * 255.0F), (int)(f3 * 255.0F), (int)(f4 * 255.0F), l3);
   }

   public static int blendRgb(int n, int n2, float f) {
      float f2 = Math.min(1.0F, Math.max(0.0F, f));
      Color color = new Color(n);
      Color color2 = new Color(n2);
      return mixRgb(color, color2, f2).getRGB();
   }

   public static Color invertArgb(Color color, long l) {
      long l2 = 77733338795661L ^ l;
      long l3 = l2 ^ 64094393906588L;
      return new Color(invertArgbInt(color.getRGB(), l3));
   }

   public static Color scaleAlpha(Color color, float f) {
      float f2 = Math.min(1.0F, Math.max(0.0F, f));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)((float)color.getAlpha() * f2));
   }

   public static int withAlphaFactor(int n, float f) {
      Color color = new Color(n);
      return scaleAlpha(color, f).getRGB();
   }

   public static Color withAlpha2(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
   }

   public static int lerpInt(int n, int n2, double d) {
      return lerpDouble((double)n, (double)n2, (double)((float)d)).intValue();
   }

   public static Color mixRgb(Color color, Color color2, float f) {
      float f2 = Math.min(1.0F, Math.max(0.0F, f));
      return new Color(
         lerpInt(color.getRed(), color2.getRed(), (double)f2),
         lerpInt(color.getGreen(), color2.getGreen(), (double)f2),
         lerpInt(color.getBlue(), color2.getBlue(), (double)f2),
         lerpInt(color.getAlpha(), color2.getAlpha(), (double)f2)
      );
   }

   public static int mixRgbInt(Color color, Color color2, float f) {
      float f2 = Math.min(1.0F, Math.max(0.0F, f));
      return mixRgb(color, color2, f2).getRGB();
   }

   public static Color grayWithAlpha(int n, float f) {
      float f2 = Math.min(1.0F, Math.max(0.0F, f));
      return new Color(n, n, n, (int)(255.0F * f2));
   }

   public static Color mixRgbToColor(Color color, Color color2, float f) {
      return new Color(mixRgbInt(color, color2, 255.0F * f / 255.0F));
   }

   public static Color withAlphaFraction(Color color, float f) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.round(f * 255.0F));
   }

   public static Color rainbowColor(long l, int n, float f, float f2) {
      Color color = new Color(Color.HSBtoRGB(((float)l + (float)n * -3000000.0F) / 2.0F / 1.0E9F, f, f2));
      return new Color(
         (float)color.getRed() / 255.0F * 1.0F,
         (float)color.getGreen() / 255.0F * 1.0F,
         (float)color.getBlue() / 255.0F * 1.0F,
         (float)color.getAlpha() / 255.0F
      );
   }

   public static float hueToRgb(float f, float f2, float f3) {
      float f4 = f3;
      if (f3 < 0.0F) {
         f4 = f3 + 1.0F;
      }

      if (f4 > 1.0F) {
         f4--;
      }

      if (f4 < 0.16666667F) {
         return f + (f2 - f) * 6.0F * f4;
      } else if (f4 < 0.5F) {
         return f2;
      } else {
         return f4 < 0.6666667F ? f + (f2 - f) * (0.6666667F - f4) * 6.0F : f;
      }
   }

   public static String stripFormatCodes(String str) {
      return formatCodePattern.matcher(str).replaceAll("");
   }

   public static Color[] rotateHuePair(Color color) {
      Color[] colors = new Color[2];
      float[] fs = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
      float f = 0.083333336F;
      float f2 = fs[0] + f;
      colors[0] = new Color(Color.HSBtoRGB(f2, fs[1], fs[2]));
      float f3 = fs[0] - f;
      colors[1] = new Color(Color.HSBtoRGB(f3, fs[1], fs[2]));
      return colors;
   }

   public static Color toArgbFloat(BufferedImage bufferedImage, int n, int n2) {
      int[] ns = new int[3];

      while (0 < n) {
         while (0 < n2) {
            Color color = new Color(bufferedImage.getRGB(0, 0));
            ns[0] += color.getRed();
            ns[1] += color.getGreen();
            ns[2] += color.getBlue();
         }
      }

      int n3 = n * n2 / 0;
      return new Color(ns[0] / 0, ns[1] / 0, ns[2] / 0);
   }

   public static Color randomColor() {
      return new Color(Color.HSBtoRGB((float)Math.random(), (float)(0.5 + Math.random() / 2.0), (float)(0.5 + Math.random() / 2.0)));
   }

   public static int decryptInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 11107;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/Co", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public static Color withAlpha(Color color, int n) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), n);
   }

   public static int toArgb(int n, int n2, int n3, int n4, long l) {
      long l2 = 77733338795661L ^ l;
      return (n4 & decryptInt(6910, 7339541490086044800L ^ l2)) << decryptInt(27696, 1619868477186183762L ^ l2)
         | (n3 & decryptInt(6910, 7339541490086044800L ^ l2)) << decryptInt(24335, 8015152037393244543L ^ l2)
         | (n2 & decryptInt(6910, 7339541490086044800L ^ l2)) << decryptInt(5779, 8888837550656186593L ^ l2)
         | n & decryptInt(6910, 7339541490086044800L ^ l2);
   }

   public static Color gray(int n) {
      return grayWithAlpha(n, 1.0F);
   }

   @SneakyThrows
   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         -6908883949870845550L,
         -1276059647788628614L,
         6025132213776059218L,
         -1564491556322688478L,
         7154569450298551322L,
         -96131455366097774L,
         6446866963953126273L,
         -8754882985023543242L,
         -825579121552298940L,
         1632164353699062396L,
         1302394772091925231L,
         7619231576794111124L,
         -7552833158240752470L,
         755665805596310949L,
         -7311618977197526293L,
         5993059629589980473L,
         -866578315356150800L,
         5929924288749679711L,
         3315408039406288519L,
         -1492125288042114049L,
         8029741041303713939L,
         -36054298786696801L,
         -1060558031069236337L,
         -4730686348985082641L,
         -8175618769854568287L,
         5838380054556790511L,
         -276305959726143642L,
         -5532157380986873635L
      };
      INTEGER_ARRAY = new Integer[28];
      cipherCache2 = new HashMap<>(13);
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(24630798730382L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      long[] ls = new long[5];
      int n2 = 0;
      String str = "eWB@'J²¿ù\u0098½¦fô¹ô\u009aÓqõ\u008dYÄ¬";
      int n3 = str.length();
      byte b2 = 0;

      label42:
      while (true) {
         int n4 = b2;
         b2 += 8;
         byte[] bytes = str.substring(n4, b2).getBytes("ISO-8859-1");
         n4 = n2++;
         long l = ((long)bytes[0] & 255L) << 56
            | ((long)bytes[1] & 255L) << 48
            | ((long)bytes[2] & 255L) << 40
            | ((long)bytes[3] & 255L) << 32
            | ((long)bytes[4] & 255L) << 24
            | ((long)bytes[5] & 255L) << 16
            | ((long)bytes[6] & 255L) << 8
            | (long)bytes[7] & 255L;
         byte b3 = -1;
         long l2 = l;
         int n5 = n4;
         long[] ls2 = ls;

         while (true) {
            byte[] bs3 = instance.doFinal(
               new byte[]{
                  (byte)((int)(l2 >>> 56)),
                  (byte)((int)(l2 >>> 48)),
                  (byte)((int)(l2 >>> 40)),
                  (byte)((int)(l2 >>> 32)),
                  (byte)((int)(l2 >>> 24)),
                  (byte)((int)(l2 >>> 16)),
                  (byte)((int)(l2 >>> 8)),
                  (byte)((int)l2)
               }
            );
            long l3 = ((long)bs3[0] & 255L) << 56
               | ((long)bs3[1] & 255L) << 48
               | ((long)bs3[2] & 255L) << 40
               | ((long)bs3[3] & 255L) << 32
               | ((long)bs3[4] & 255L) << 24
               | ((long)bs3[5] & 255L) << 16
               | ((long)bs3[6] & 255L) << 8
               | (long)bs3[7] & 255L;
            switch (b3) {
               case 0:
                  long l4 = l3;
                  ls2[n5] = l4;
                  if (b2 >= n3) {
                     LONG_VALUE_ARRAY2 = ls;
                     LONG_ARRAY = new Long[5];
                     formatCodePattern = Pattern.compile("(?i)§[0-9A-FK-OR]");
                     LONG_VALUE = System.currentTimeMillis();
                     int[] ns = new int[16];

                     for (int j = 0; j < 16; j++) {
                        int n6 = (j >> 3 & 1) * 85;
                        int n7 = (j >> 2 & 1) * 170 + n6;
                        if (j != 6) {
                           boolean flag = false;
                        } else {
                           byte b4 = 85;
                        }
                     }

                     return;
                  }
                  break;
               default:
                  long l5 = l3;
                  ls2[n5] = l5;
                  if (b2 < n3) {
                     continue label42;
                  }

                  str = "\u001bô}\u0088sè\u0006>\u0004Ë\u0006 ÷\u0086¯\u008b";
                  n3 = str.length();
                  b2 = 0;
            }

            int n8 = b2;
            b2 += 8;
            bytes = str.substring(n8, b2).getBytes("ISO-8859-1");
            n8 = n2++;
            long l6 = ((long)bytes[0] & 255L) << 56
               | ((long)bytes[1] & 255L) << 48
               | ((long)bytes[2] & 255L) << 40
               | ((long)bytes[3] & 255L) << 32
               | ((long)bytes[4] & 255L) << 24
               | ((long)bytes[5] & 255L) << 16
               | ((long)bytes[6] & 255L) << 8
               | (long)bytes[7] & 255L;
            b3 = 0;
            l2 = l6;
            n5 = n8;
            ls2 = ls;
         }
      }
   }
}
