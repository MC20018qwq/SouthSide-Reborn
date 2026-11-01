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
   public static long[] encryptedLongConstants;
   public static Long[] decodedLongConstants;
   public static Map<Object, Object[]> cipherCache;

   public boolean hasElapsed(long l) {
      return System.currentTimeMillis() - this.lastTime > l;
   }

   public long getRemaining(long l) {
      return l + this.lastTime - System.currentTimeMillis();
   }

   public boolean hasElapsedNanos(double d, long l) {
      long l2 = 123851395617331L ^ l;
      long l3 = l2 ^ 2396188185441L;
      return (double)(this.nanoMillis(l3) - this.nanoMark) >= d;
   }

   public static long decryptLong(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 19313;
      if (decodedLongConstants[constantIndex] == null) {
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
         long encryptedBlock = encryptedLongConstants[constantIndex];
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
            throw new RuntimeException("dev/southside/y1", exception);
         }

         long decodedValue = ((long)decryptedBytes[0] & 255L) << 56
            | ((long)decryptedBytes[1] & 255L) << 48
            | ((long)decryptedBytes[2] & 255L) << 40
            | ((long)decryptedBytes[3] & 255L) << 32
            | ((long)decryptedBytes[4] & 255L) << 24
            | ((long)decryptedBytes[5] & 255L) << 16
            | ((long)decryptedBytes[6] & 255L) << 8
            | (long)decryptedBytes[7] & 255L;
         decodedLongConstants[constantIndex] = decodedValue;
      }

      return decodedLongConstants[constantIndex];
   }

   @Generated
   public void setLastTime(long l) {
      this.lastTime = l;
   }

   public boolean hasPassed(long l) {
      return System.currentTimeMillis() >= this.lastTime + l;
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
      encryptedLongConstants = new long[]{-6706356951719315489L, -4657598222867657067L};
      decodedLongConstants = new Long[2];
   }
}
