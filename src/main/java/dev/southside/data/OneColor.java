package dev.southside.data;

import dev.southside.config.Configurable;
import java.awt.Color;
import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import org.jetbrains.annotations.NotNull;

public final class OneColor implements Serializable, Cloneable, Comparable<OneColor> {
   public transient Integer integer;
   public short[] shortValueArray;
   public int chromaPeriodMillis;
   public static Configurable[] configurableArray;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public void setHsba(int n, long l, int n2, int n3, int n4) {
      this.shortValueArray[0] = (short)n;
      this.shortValueArray[1] = (short)n2;
      this.shortValueArray[2] = (short)n3;
      this.shortValueArray[3] = (short)n4;
      this.integer = gt((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
   }

   public short[] getHsbaChannels() {
      return this.shortValueArray;
   }

   public int getAlpha() {
      return this.shortValueArray[3];
   }

   public int getSaturation() {
      return this.shortValueArray[1];
   }

   public static int gt(float f, float f2, float f3, int n) {
      int n2 = Color.HSBtoRGB(f / 360.0F, f2 / 100.0F, f3 / 100.0F);
      return n2 & 16777215 | n << 24;
   }

   public void setChannelValue(int n, int n2) {
      this.shortValueArray[n] = (short)n2;
   }

   public void setFromHexString(String str) {
      String str2 = str.replace("#", "");
      if (str2.length() == 8) {
         this.shortValueArray[3] = (short)Integer.parseInt(str2.substring(6, 8), 16);
      }

      if (str2.length() > 6) {
         str2 = str2.substring(0, 6);
      }

      if (str2.length() == 3) {
         str2 = this.concatChars(str2.charAt(0), str2.charAt(0), str2.charAt(1), str2.charAt(1), str2.charAt(2), str2.charAt(2));
      }

      if (str2.length() == 1) {
         str2 = this.concatChars(str2.charAt(0), str2.charAt(0), str2.charAt(0), str2.charAt(0), str2.charAt(0), str2.charAt(0));
      }

      if (str2.length() == 2 && str2.charAt(1) == str2.charAt(0)) {
         str2 = this.concatChars(str2.charAt(0), str2.charAt(0), str2.charAt(0), str2.charAt(0), str2.charAt(0), str2.charAt(0));
      }

      StringBuilder stringBuilder = new StringBuilder(str2);

      while (stringBuilder.length() < 6) {
         stringBuilder.append("0");
      }

      str2 = stringBuilder.toString();
      int n = Integer.valueOf(str2.substring(0, 2), 16);
      int n2 = Integer.valueOf(str2.substring(2, 4), 16);
      int n3 = Integer.valueOf(str2.substring(4, 6), 16);
      this.integer = (this.getAlpha() & 0xFF) << 24 | (n & 0xFF) << 16 | (n2 & 0xFF) << 8 | n3 & 0xFF;
      this.shortValueArray = rgbToHsba(this.integer);
   }

   public static short[] rgbToHsba(int n) {
      short[] ss = new short[4];
      float[] fs = Color.RGBtoHSB(n >> 16 & 0xFF, n >> 8 & 0xFF, n & 0xFF, null);
      ss[0] = (short)((int)(fs[0] * 360.0F));
      ss[1] = (short)((int)(fs[1] * 100.0F));
      ss[2] = (short)((int)(fs[2] * 100.0F));
      ss[3] = (short)(n >> 24 & 0xFF);
      return ss;
   }

   static {
      clinit$body();
   }

   public int getHue() {
      return this.shortValueArray[0];
   }

   public OneColor(float f, float f2, float f3) {
      this(f, 126526634248979L, f2, f3, 1.0F);
   }

   public OneColor(int n, int n2, int n3) {
      this(n, '\u0000', n2, n3, 255, 35638884458910L);
   }

   public int getRgbWithFullAlpha() {
      return 0xFF000000 | this.getArgb();
   }

   public int getArgb() {
      if (this.chromaPeriodMillis == 0) {
         this.chromaPeriodMillis = -1;
      }

      if (this.chromaPeriodMillis == -1) {
         if (this.integer == null) {
            this.integer = gt((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
         }

         return this.integer;
      } else {
         int n = Color.HSBtoRGB(
            (float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis,
            (float)this.shortValueArray[1] / 100.0F,
            (float)this.shortValueArray[2] / 100.0F
         );
         this.shortValueArray[0] = (short)((int)((float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis * 360.0F));
         return n & 16777215 | this.shortValueArray[3] << 24;
      }
   }

   public OneColor(int n, char c, int n2, int n3, int n4, long l) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.integer = (n4 & 0xFF) << 24 | (n & 0xFF) << 16 | (n2 & 0xFF) << 8 | n3 & 0xFF;
      this.shortValueArray = rgbToHsba(this.integer);
   }

   public OneColor(@NotNull Color color) {
      this(color.getRGB());
   }

   public static Configurable[] gt2() {
      return configurableArray;
   }

   public OneColor(int n, int n2, int n3, int n4, long l, int n5) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      if (n5 == -1) {
         this.shortValueArray = new short[]{(short)n, (short)n2, (short)n3, (short)n4};
         this.integer = gt((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
      } else {
         this.chromaPeriodMillis = n5;
         this.shortValueArray = new short[]{(short)n, (short)n2, (short)n3, (short)n4};
      }
   }

   public OneColor(long l, String str) {
      l = 116391909445443L ^ l;
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.shortValueArray = new short[]{0, 0, 0, 0};
      if (str.length() > gt(15988, 5110734771940927737L ^ l)) {
         this.shortValueArray[3] = (short)Integer.parseInt(
            str.substring(gt(18369, 3958288464902148422L ^ l), gt(26030, 3220187022561866545L ^ l)), gt(1831, 1699621616276443554L ^ l)
         );
      }

      this.setFromHexString(str);
   }

   public int getBrightness() {
      return this.shortValueArray[2];
   }

   public void copyFrom(OneColor oneColor) {
      this.setHsba(oneColor.shortValueArray[0], 136000814605310L, oneColor.shortValueArray[1], oneColor.shortValueArray[2], oneColor.shortValueArray[3]);
   }

   public String getHexString() {
      return Integer.toHexString(0xFF000000 | this.getArgb()).toUpperCase().substring(2);
   }

   @NotNull
   public OneColor gt() {
      return new OneColor((float)this.getHue(), 32168571806828L, (float)this.getSaturation(), (float)this.getBrightness(), (float)this.getAlpha());
   }

   public void setChromaSpeed(int n) {
      int n2 = n;
      if (n == -1) {
         this.chromaPeriodMillis = -1;
      } else {
         if (n < 1) {
            n2 = 1;
         }

         if (n2 > 30) {
            n2 = 30;
         }

         this.chromaPeriodMillis = n2 * 1000;
      }
   }

   public OneColor(float f, long l, float f2, float f3, float f4) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.shortValueArray = new short[]{(short)((int)f), (short)((int)f2), (short)((int)f3), (short)((int)f4)};
      this.integer = gt((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
   }

   public int compareTo(@NotNull OneColor oneColor) {
      return this.getHue()
         - oneColor.getHue()
         + this.getSaturation()
         - oneColor.getSaturation()
         + this.getBrightness()
         - oneColor.getBrightness()
         + this.getAlpha()
         - oneColor.getAlpha();
   }

   public int getRed() {
      return this.getArgb() >> 16 & 0xFF;
   }

   public int getGreen() {
      return this.getArgb() >> 8 & 0xFF;
   }

   public OneColor(int n) {
      this.integer = null;
      this.chromaPeriodMillis = -1;
      this.integer = n;
      this.shortValueArray = rgbToHsba(this.integer);
   }

   public String concatChars(char... cs) {
      StringBuilder stringBuilder = new StringBuilder();

      for (char c : cs) {
         stringBuilder.append(c);
      }

      return stringBuilder.toString();
   }

   @Override
   public String toString() {
      int red = this.getRed();
      int green = this.getGreen();
      int blue = this.getBlue();
      int alpha = this.getAlpha();
      int hue = this.getHue();
      int saturation = this.getSaturation();
      int brightness = this.getBrightness();
      String hexString = this.getHexString();
      int alpha2 = this.getAlpha();
      int n = brightness;
      int n2 = saturation;
      int n3 = hue;
      int n4 = alpha;
      int n5 = blue;
      int n6 = green;
      int n7 = red;
      return "OneColor{rgba=[r="
         + n7
         + ", g="
         + n6
         + ", b="
         + n5
         + ", a="
         + n4
         + "], hsba=[h="
         + n3
         + ", s="
         + n2
         + ", b="
         + n
         + ", a="
         + alpha2
         + "], hex="
         + hexString
         + "}";
   }

   @NotNull
   public OneColor cloneColor() {
      return this.gt();
   }

   public int getChromaSpeedSeconds() {
      int n;
      if (this.chromaPeriodMillis == -1) {
         n = -1;
      } else {
         n = this.chromaPeriodMillis / 1000;
      }

      return n;
   }

   @Override
   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else if (!(obj instanceof OneColor oneColor)) {
         return false;
      } else {
         boolean flag;
         if (this.getHue() == oneColor.getHue()
            && this.getSaturation() == oneColor.getSaturation()
            && this.getBrightness() == oneColor.getBrightness()
            && this.getAlpha() == oneColor.getAlpha()
            && this.getChromaSpeedSeconds() == oneColor.getChromaSpeedSeconds()) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   @NotNull
   @Override
   public Object clone() throws CloneNotSupportedException {
      return this.gt();
   }

   public int getBlue() {
      return this.getArgb() & 0xFF;
   }

   public int getArgbForPicker(boolean flag) {
      if (this.chromaPeriodMillis == 0) {
         this.chromaPeriodMillis = -1;
      }

      if (this.chromaPeriodMillis == -1) {
         float f = (float)this.shortValueArray[0];
         float f2;
         float f3;
         float f4;
         if (!flag) {
            float f5 = 100.0F;
            float f6 = f;
            f4 = 0.0F;
            f3 = f5;
            f2 = f6;
         } else {
            f4 = 100.0F;
            f3 = 100.0F;
            f2 = f;
         }

         return gt(f2, f3, f4, this.shortValueArray[3]);
      } else {
         float chromaPeriodMillis = (float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis;
         float f7;
         float f8;
         float f9;
         if (!flag) {
            float f10 = 1.0F;
            float f11 = chromaPeriodMillis;
            f9 = 0.0F;
            f8 = f10;
            f7 = f11;
         } else {
            f9 = 1.0F;
            f8 = 1.0F;
            f7 = chromaPeriodMillis;
         }

         int n = Color.HSBtoRGB(f7, f8, f9);
         this.shortValueArray[0] = (short)((int)((float)(System.currentTimeMillis() % (long)this.chromaPeriodMillis) / (float)this.chromaPeriodMillis * 360.0F));
         return n & 16777215 | this.shortValueArray[3] << 24;
      }
   }

   public static int gt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 30250;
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
            throw new RuntimeException("southside/tm/Bi", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public void gt(int n) {
      this.shortValueArray[3] = (short)n;
      this.integer = gt((float)this.shortValueArray[0], (float)this.shortValueArray[1], (float)this.shortValueArray[2], this.shortValueArray[3]);
   }

   public Color toAwtColor() {
      return new Color(this.getArgb(), true);
   }

   private static void clinit$body() {
      configurableArray = null;
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{
         6778329159800215212L,
         -623676477566808359L,
         24503964786584413L,
         -7458552179503392357L,
         7074150785648405159L,
         2039345829426271456L,
         5188173710712375610L,
         -6230047827994312508L,
         7703534779310432360L,
         -354649191180892862L,
         -1438996646493627716L,
         1253790479183745191L,
         -8257565713479563738L,
         -5789088505182877869L,
         1021923797347207834L,
         -8939227850242750066L,
         2267441869846628178L,
         7420955956513055720L,
         1072383828607653387L
      };
      INTEGER_ARRAY = new Integer[19];
   }
}
