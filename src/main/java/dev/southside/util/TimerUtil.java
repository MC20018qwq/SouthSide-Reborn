package dev.southside.util;

import java.util.HashMap;
import java.util.Map;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.Generated;

public final class TimerUtil {
   public long lastTime = -1L;
   public long nanoMark;
   public static int decryptStack;
   public static long[] LONG_VALUE_ARRAY;
   public static Long[] LONG_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public boolean hasElapsed(long l) {
      boolean flag;
      if (System.currentTimeMillis() - this.lastTime > l) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public long getRemaining(long l) {
      return l + this.lastTime - System.currentTimeMillis();
   }

   public boolean hasElapsedNanos(double d, long l) {
      long l2 = 123851395617331L ^ l;
      long l3 = l2 ^ 2396188185441L;
      boolean flag;
      if ((double)(this.nanoMillis(l3) - this.nanoMark) >= d) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static long decryptLong(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 19313;
      if (LONG_ARRAY[n2] == null) {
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
            throw new RuntimeException("dev/southside/y1", exception);
         }

         long l3 = ((long)bs3[0] & 255L) << 56
            | ((long)bs3[1] & 255L) << 48
            | ((long)bs3[2] & 255L) << 40
            | ((long)bs3[3] & 255L) << 32
            | ((long)bs3[4] & 255L) << 24
            | ((long)bs3[5] & 255L) << 16
            | ((long)bs3[6] & 255L) << 8
            | (long)bs3[7] & 255L;
         LONG_ARRAY[n2] = l3;
      }

      return LONG_ARRAY[n2];
   }

   @Generated
   public void setLastTime(long l) {
      this.lastTime = l;
   }

   public boolean hasPassed(long l) {
      boolean flag;
      if (System.currentTimeMillis() >= this.lastTime + l) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public long nanoMillis(long l) {
      long l2 = 123851395617331L ^ l;
      return System.nanoTime() / decryptLong(28538, 1832040606692493537L ^ l2);
   }

   public void markNano(long l) {
      long l2 = 123851395617331L ^ l;
      long l3 = l2 ^ 61911474195699L;
      this.nanoMark = this.nanoMillis(l3);
   }

   public static int getDecryptOffset() {
      int decryptState = getDecryptState();
      return decryptState == 0 ? 68 : 0;
   }

   public static void resetDecryptState() {
      decryptStack = 0;
   }

   public static int getDecryptState() {
      return decryptStack;
   }

   public void reset() {
      this.lastTime = System.currentTimeMillis();
   }

   static {
      clinit$body();
   }

   public long getElapsedMillis() {
      return System.currentTimeMillis() - this.lastTime;
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      resetDecryptState();
      LONG_VALUE_ARRAY = new long[]{-6706356951719315489L, -4657598222867657067L};
      LONG_ARRAY = new Long[2];
   }
}
