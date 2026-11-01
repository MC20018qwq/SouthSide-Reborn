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
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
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
         return this.rgb == namedColor.rgb;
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
      this.rgb = n & decodeIntConstant(11220, 606381584859372394L ^ l);
      this.name = null;
   }

   public static NamedColor fromRgb(int n, long l) {
      long l2 = 5539576912345L ^ l;
      long l3 = l2 ^ 71472172059529L;
      return new NamedColor(l3, n);
   }

   public static int decodeIntConstant(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 12543;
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
         Object[] cipherContext = CIPHER_CACHE.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               CIPHER_CACHE.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/C0", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public String getDisplayName() {
      return this.name != null ? this.name : this.toHexString();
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
      encryptedIntConstants = new long[]{3004673203232727207L, 6184241557962188124L};
      decodedIntConstants = new Integer[2];
   }
}
