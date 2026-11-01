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

public class ColorUtil {
   public static Pattern formatCodePattern;
   public static long LONG_VALUE;
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   public static Color scaleRgb(Color color, float rgbFactor) {
      return new Color(
         Math.max((int)((float)color.getRed() * rgbFactor), 0),
         Math.max((int)((float)color.getGreen() * rgbFactor), 0),
         Math.max((int)((float)color.getBlue() * rgbFactor), 0),
         color.getAlpha()
      );
   }

   static {
      clinit$body();
   }

   public static int extractChannel(int packedValue, int shift, long decryptionKey) {
      long constantKey = 77733338795661L ^ decryptionKey;
      return packedValue >> shift & decryptInt(6910, 7339465436437221413L ^ constantKey);
   }

   public static Color fromHsl(float[] hsl) {
      float red;
      float green;
      float blue;
      if (hsl[1] == 0.0F) {
         blue = 1.0F;
         green = blue;
         red = blue;
      } else {
         float upperComponent = (double)hsl[2] < 0.5 ? hsl[2] * (1.0F + hsl[1]) : hsl[2] + hsl[1] - hsl[2] * hsl[1];

         float lowerComponent = 2.0F * hsl[2] - upperComponent;
         red = hueToRgb(lowerComponent, upperComponent, hsl[0] + 0.33333334F);
         green = hueToRgb(lowerComponent, upperComponent, hsl[0]);
         blue = hueToRgb(lowerComponent, upperComponent, hsl[0] - 0.33333334F);
      }

      red *= 255.0F;
      green *= 255.0F;
      blue *= 255.0F;
      return new Color((int)red, (int)green, (int)blue);
   }

   public static float lerpFloat(float start, float end, double progress) {
      return lerpDouble((double)start, (double)end, (double)((float)progress)).floatValue();
   }

   public static Double lerpDouble(double start, double end, double progress) {
      return start + (end - start) * progress;
   }

   public static Color mixRgbUnclamped(Color startColor, Color endColor, float progress) {
      return new Color(
         startColor.getRed() + (int)((float)(endColor.getRed() - startColor.getRed()) * progress),
         startColor.getGreen() + (int)((float)(endColor.getGreen() - startColor.getGreen()) * progress),
         startColor.getBlue() + (int)((float)(endColor.getBlue() - startColor.getBlue()) * progress),
         startColor.getAlpha() + (int)((float)(endColor.getAlpha() - startColor.getAlpha()) * progress)
      );
   }

   public static int withAlphaInt(int rgb, int alpha) {
      int red = rgb >> 16 & 0xFF;
      int green = rgb >> 8 & 0xFF;
      int blue = rgb & 0xFF;
      return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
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

   public static int blendRgb(int startRgb, int endRgb, float progress) {
      float clampedProgress = Math.min(1.0F, Math.max(0.0F, progress));
      Color startColor = new Color(startRgb);
      Color endColor = new Color(endRgb);
      return mixRgb(startColor, endColor, clampedProgress).getRGB();
   }

   public static Color invertArgb(Color color, long decryptionKey) {
      long constantKey = 77733338795661L ^ decryptionKey;
      long inversionKey = constantKey ^ 64094393906588L;
      return new Color(invertArgbInt(color.getRGB(), inversionKey));
   }

   public static Color scaleAlpha(Color color, float alphaFactor) {
      float clampedFactor = Math.min(1.0F, Math.max(0.0F, alphaFactor));
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), (int)((float)color.getAlpha() * clampedFactor));
   }

   public static int withAlphaFactor(int rgb, float alphaFactor) {
      Color baseColor = new Color(rgb);
      return scaleAlpha(baseColor, alphaFactor).getRGB();
   }

   public static Color withAlpha2(Color color, int alpha) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   public static int lerpInt(int start, int end, double progress) {
      return lerpDouble((double)start, (double)end, (double)((float)progress)).intValue();
   }

   public static Color mixRgb(Color startColor, Color endColor, float progress) {
      float clampedProgress = Math.min(1.0F, Math.max(0.0F, progress));
      return new Color(
         lerpInt(startColor.getRed(), endColor.getRed(), (double)clampedProgress),
         lerpInt(startColor.getGreen(), endColor.getGreen(), (double)clampedProgress),
         lerpInt(startColor.getBlue(), endColor.getBlue(), (double)clampedProgress),
         lerpInt(startColor.getAlpha(), endColor.getAlpha(), (double)clampedProgress)
      );
   }

   public static int mixRgbInt(Color startColor, Color endColor, float progress) {
      float clampedProgress = Math.min(1.0F, Math.max(0.0F, progress));
      return mixRgb(startColor, endColor, clampedProgress).getRGB();
   }

   public static Color grayWithAlpha(int gray, float alphaFraction) {
      float clampedAlpha = Math.min(1.0F, Math.max(0.0F, alphaFraction));
      return new Color(gray, gray, gray, (int)(255.0F * clampedAlpha));
   }

   public static Color mixRgbToColor(Color startColor, Color endColor, float progress) {
      return new Color(mixRgbInt(startColor, endColor, 255.0F * progress / 255.0F));
   }

   public static Color withAlphaFraction(Color color, float alphaFraction) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.round(alphaFraction * 255.0F));
   }

   public static Color rainbowColor(long timeValue, int phaseIndex, float saturation, float brightness) {
      Color rainbow = new Color(Color.HSBtoRGB(((float)timeValue + (float)phaseIndex * -3000000.0F) / 2.0F / 1.0E9F, saturation, brightness));
      return new Color(
         (float)rainbow.getRed() / 255.0F * 1.0F,
         (float)rainbow.getGreen() / 255.0F * 1.0F,
         (float)rainbow.getBlue() / 255.0F * 1.0F,
         (float)rainbow.getAlpha() / 255.0F
      );
   }

   public static float hueToRgb(float lowerComponent, float upperComponent, float hue) {
      float wrappedHue = hue;
      if (hue < 0.0F) {
         wrappedHue = hue + 1.0F;
      }

      if (wrappedHue > 1.0F) {
         wrappedHue--;
      }

      if (wrappedHue < 0.16666667F) {
         return lowerComponent + (upperComponent - lowerComponent) * 6.0F * wrappedHue;
      } else if (wrappedHue < 0.5F) {
         return upperComponent;
      } else {
         return wrappedHue < 0.6666667F ? lowerComponent + (upperComponent - lowerComponent) * (0.6666667F - wrappedHue) * 6.0F : lowerComponent;
      }
   }

   public static String stripFormatCodes(String text) {
      return formatCodePattern.matcher(text).replaceAll("");
   }

   public static Color[] rotateHuePair(Color color) {
      Color[] huePair = new Color[2];
      float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), null);
      float hueOffset = 0.083333336F;
      float positiveHue = hsb[0] + hueOffset;
      huePair[0] = new Color(Color.HSBtoRGB(positiveHue, hsb[1], hsb[2]));
      float negativeHue = hsb[0] - hueOffset;
      huePair[1] = new Color(Color.HSBtoRGB(negativeHue, hsb[1], hsb[2]));
      return huePair;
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

   public static int decryptInt(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 11107;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("southside/tm/Co", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public static Color withAlpha(Color color, int alpha) {
      return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
   }

   public static int toArgb(int n, int n2, int n3, int n4, long l) {
      long l2 = 77733338795661L ^ l;
      return (n4 & decryptInt(6910, 7339541490086044800L ^ l2)) << decryptInt(27696, 1619868477186183762L ^ l2)
         | (n3 & decryptInt(6910, 7339541490086044800L ^ l2)) << decryptInt(24335, 8015152037393244543L ^ l2)
         | (n2 & decryptInt(6910, 7339541490086044800L ^ l2)) << decryptInt(5779, 8888837550656186593L ^ l2)
         | n & decryptInt(6910, 7339541490086044800L ^ l2);
   }

   public static Color gray(int gray) {
      return grayWithAlpha(gray, 1.0F);
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{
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
      decodedIntConstants = new Integer[28];
      formatCodePattern = Pattern.compile("(?i)§[0-9A-FK-OR]");
      LONG_VALUE = System.currentTimeMillis();
   }
}
