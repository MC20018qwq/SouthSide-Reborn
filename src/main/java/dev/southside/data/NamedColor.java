package dev.southside.data;

import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.text.TextColor;
import net.minecraft.util.Formatting;

public class NamedColor {
   public final int rgb;
   public final String name;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> CIPHER_CACHE;

   static {
      clinit$body();
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.rgb, this.name);
   }

   public static NamedColor fromFormatting(Formatting formatting) {
      return new NamedColor(formatting.getColorValue(), 67870257816629L, formatting.name());
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj != null && this.getClass() == obj.getClass()) {
         NamedColor namedColor = (NamedColor)obj;
         boolean flag;
         if (this.rgb == namedColor.rgb) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      } else {
         return false;
      }
   }

   public final String toHexString() {
      return String.format(Locale.ROOT, "#%06X", this.rgb);
   }

   public int getRgb() {
      return this.rgb;
   }

   public static NamedColor fromJson(JsonObject jsonObject) {
      String asString = jsonObject.get("1").getAsString();
      int asInt = jsonObject.get("2").getAsInt();
      return new NamedColor(asInt, 126339739910960L, asString);
   }

   private NamedColor(int n, long l, String str) {
      this.rgb = n & 16777215;
      this.name = str;
   }

   private NamedColor(long l, int n) {
      l = 5539576912345L ^ l;
      this.rgb = n & getCachedColor(11220, 606381584859372394L ^ l);
      this.name = null;
   }

   public static NamedColor fromRgb(int n, long l) {
      long l2 = 5539576912345L ^ l;
      long l3 = l2 ^ 71472172059529L;
      return new NamedColor(l3, n);
   }

   public static int getCachedColor(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 12543;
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
         Object[] objs = CIPHER_CACHE.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               CIPHER_CACHE.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/C0", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public String getDisplayName() {
      String str;
      if (this.name != null) {
         str = this.name;
      } else {
         str = this.toHexString();
      }

      return str;
   }

   @Override
   public String toString() {
      return this.getDisplayName();
   }

   public NamedColor(NamedColor namedColor) {
      this(namedColor.rgb, 128218050559076L, namedColor.name);
   }

   public TextColor toTextColor() {
      return TextColor.fromRgb(this.rgb);
   }

   private static void clinit$body() {
      CIPHER_CACHE = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{3004673203232727207L, 6184241557962188124L};
      INTEGER_ARRAY = new Integer[2];
   }
}
