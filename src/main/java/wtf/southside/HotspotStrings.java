package wtf.southside;

import java.lang.reflect.Field;
import java.nio.ByteOrder;
import sun.misc.Unsafe;

final class HotspotStrings {
   private static Unsafe UNSAFE;
   private static long VALUE_FIELD_OFFSET;
   private static long CODER_FIELD_OFFSET;
   private static boolean NATIVE_LITTLE_ENDIAN;

   private HotspotStrings() {
   }

   static String createUtf16String(String sourceString, char[] utf16Chars) {
      if (UNSAFE.getByte(sourceString, CODER_FIELD_OFFSET) == 1) {
         return sourceString;
      } else {
         byte[] utf16Bytes = new byte[Math.multiplyExact(utf16Chars.length, 2)];

         int lowByteIndex = NATIVE_LITTLE_ENDIAN ? 0 : 1;
         int highByteIndex = 1 - lowByteIndex;
         for (int characterIndex = 0; characterIndex < utf16Chars.length; characterIndex++) {
            utf16Bytes[2 * characterIndex + lowByteIndex] = (byte)utf16Chars[characterIndex];
            utf16Bytes[2 * characterIndex + highByteIndex] = (byte)(utf16Chars[characterIndex] >>> 8);
         }

         try {
            String utf16String = (String)UNSAFE.allocateInstance(String.class);
            UNSAFE.putObject(utf16String, VALUE_FIELD_OFFSET, utf16Bytes);
            UNSAFE.putByte(utf16String, CODER_FIELD_OFFSET, (byte)1);
            UNSAFE.storeFence();
            return utf16String;
         } catch (InstantiationException instantiationException) {
            throw new IllegalStateException(instantiationException);
         }
      }
   }

   static {
      initializeStringLayout();
   }

   private static void initializeStringLayout() {
      NATIVE_LITTLE_ENDIAN = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN;

      try {
         Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
         unsafeField.setAccessible(true);
         UNSAFE = (Unsafe)unsafeField.get(null);
         Field valueField = String.class.getDeclaredField("value");
         Field coderField = String.class.getDeclaredField("coder");
         if (valueField.getType() == byte[].class && coderField.getType() == byte.class) {
            VALUE_FIELD_OFFSET = UNSAFE.objectFieldOffset(valueField);
            CODER_FIELD_OFFSET = UNSAFE.objectFieldOffset(coderField);
         } else {
            throw new IllegalStateException("Unsupported String representation");
         }
      } catch (ReflectiveOperationException reflectiveOperationException) {
         throw new ExceptionInInitializerError(reflectiveOperationException);
      }
   }
}
