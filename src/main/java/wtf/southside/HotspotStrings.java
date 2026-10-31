package wtf.southside;

import java.lang.invoke.MethodHandles.Lookup;
import java.lang.reflect.Field;
import java.nio.ByteOrder;
import sun.misc.Unsafe;

final class HotspotStrings {
   private static Unsafe MEMORY;
   private static long VALUE;
   private static long CODER;
   private static boolean LITTLE_ENDIAN;

   private HotspotStrings() {
   }

   static Lookup trustedLookup() {
      try {
         Field declaredField = Lookup.class.getDeclaredField("IMPL_LOOKUP");
         return (Lookup)MEMORY.getObject(MEMORY.staticFieldBase(declaredField), MEMORY.staticFieldOffset(declaredField));
      } catch (ReflectiveOperationException reflectiveOperationException) {
         throw new IllegalStateException(reflectiveOperationException);
      }
   }

   static String createUtf16String(String str, char[] cs) {
      if (MEMORY.getByte(str, CODER) == 1) {
         return str;
      } else {
         byte[] bs = new byte[Math.multiplyExact(cs.length, 2)];

         int lowByteIndex = LITTLE_ENDIAN ? 0 : 1;
         int highByteIndex = 1 - lowByteIndex;
         for (int i = 0; i < cs.length; i++) {
            bs[2 * i + lowByteIndex] = (byte)cs[i];
            bs[2 * i + highByteIndex] = (byte)(cs[i] >>> 8);
         }

         try {
            String str2 = (String)MEMORY.allocateInstance(String.class);
            MEMORY.putObject(str2, VALUE, bs);
            MEMORY.putByte(str2, CODER, (byte)1);
            MEMORY.storeFence();
            return str2;
         } catch (InstantiationException instantiationException) {
            throw new IllegalStateException(instantiationException);
         }
      }
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;

      try {
         Field declaredField = Unsafe.class.getDeclaredField("theUnsafe");
         declaredField.setAccessible(true);
         MEMORY = (Unsafe)declaredField.get(null);
         Field declaredField2 = String.class.getDeclaredField("value");
         Field declaredField3 = String.class.getDeclaredField("coder");
         if (declaredField2.getType() == byte[].class && declaredField3.getType() == byte.class) {
            VALUE = MEMORY.objectFieldOffset(declaredField2);
            CODER = MEMORY.objectFieldOffset(declaredField3);
         } else {
            throw new IllegalStateException("Unsupported String representation");
         }
      } catch (ReflectiveOperationException reflectiveOperationException) {
         throw new ExceptionInInitializerError(reflectiveOperationException);
      }
   }
}
