package wtf.southside;

import java.io.ByteArrayOutputStream;

public final class NativeStrings {
   private NativeStrings() {
   }

   public static byte[] encode(String str) {
      ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream(str.length());

      for (int i = 0; i < str.length(); i++) {
         char c = str.charAt(i);
         if (c > 0 && c < 128) {
            byteArrayOutputStream.write(c);
         } else if (c < 2048) {
            byteArrayOutputStream.write(192 | c >>> 6);
            byteArrayOutputStream.write(128 | c & '?');
         } else {
            byteArrayOutputStream.write(224 | c >>> '\f');
            byteArrayOutputStream.write(128 | c >>> 6 & 63);
            byteArrayOutputStream.write(128 | c & '?');
         }
      }

      return byteArrayOutputStream.toByteArray();
   }

   public static String decode(byte[] bs) {
      int n = 0;
      int n2 = 0;
      int n3 = 0;
      boolean flag = true;

      while (n < bs.length && bs[n] != 0) {
         int n4 = bs[n++] & 255;
         if ((n4 & 192) == 128) {
            if (n3 > 195) {
               flag = false;
            }
         } else {
            n2++;
         }

         n3 = n4;
      }

      char[] cs = new char[n2];
      int n5 = 0;
      boolean flag2 = true;

      for (int i = 0; i < n2; i++) {
         int n6 = bs[n5++] & 255;
         if ((n6 & 224) == 192 && n5 < n && (bs[n5] & 192) == 128) {
            cs[i] = (char)((n6 & 31) << 6 | bs[n5++] & 63);
         } else if ((n6 & 240) == 224 && n5 + 1 < n && (bs[n5] & 192) == 128 && (bs[n5 + 1] & 192) == 128) {
            cs[i] = (char)((n6 & 15) << 12 | (bs[n5] & 63) << 6 | bs[n5 + 1] & 63);
            n5 += 2;
         } else {
            cs[i] = (char)n6;
         }

         if (cs[i] > 255) {
            flag2 = false;
         }
      }

      String str = new String(cs);
      return !flag && flag2 ? HotspotStrings.createUtf16String(str, cs) : str;
   }
}
