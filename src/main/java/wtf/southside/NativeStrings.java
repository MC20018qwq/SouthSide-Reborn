package wtf.southside;

import java.io.ByteArrayOutputStream;

public final class NativeStrings {
   private NativeStrings() {
   }

   public static byte[] encode(String text) {
      ByteArrayOutputStream encoded = new ByteArrayOutputStream(text.length());

      for (int charIndex = 0; charIndex < text.length(); charIndex++) {
         char character = text.charAt(charIndex);
         if (character > 0 && character < 0x80) {
            encoded.write(character);
         } else if (character < 0x800) {
            encoded.write(0xC0 | character >>> 6);
            encoded.write(0x80 | character & 0x3F);
         } else {
            encoded.write(0xE0 | character >>> 12);
            encoded.write(0x80 | character >>> 6 & 0x3F);
            encoded.write(0x80 | character & 0x3F);
         }
      }

      return encoded.toByteArray();
   }

   public static String decode(byte[] encoded) {
      int payloadLength = 0;
      int charCount = 0;
      int previousByte = 0;
      boolean usesLatin1Encoding = true;

      while (payloadLength < encoded.length && encoded[payloadLength] != 0) {
         int currentByte = encoded[payloadLength++] & 0xFF;
         if ((currentByte & 0xC0) == 0x80) {
            if (previousByte > 0xC3) {
               usesLatin1Encoding = false;
            }
         } else {
            charCount++;
         }

         previousByte = currentByte;
      }

      char[] characters = new char[charCount];
      int byteIndex = 0;
      boolean usesLatin1Characters = true;

      for (int charIndex = 0; charIndex < charCount; charIndex++) {
         int leadingByte = encoded[byteIndex++] & 0xFF;
         if ((leadingByte & 0xE0) == 0xC0 && byteIndex < payloadLength && (encoded[byteIndex] & 0xC0) == 0x80) {
            characters[charIndex] = (char)((leadingByte & 0x1F) << 6 | encoded[byteIndex++] & 0x3F);
         } else if ((leadingByte & 0xF0) == 0xE0 && byteIndex + 1 < payloadLength
            && (encoded[byteIndex] & 0xC0) == 0x80 && (encoded[byteIndex + 1] & 0xC0) == 0x80) {
            characters[charIndex] = (char)((leadingByte & 0x0F) << 12 | (encoded[byteIndex] & 0x3F) << 6 | encoded[byteIndex + 1] & 0x3F);
            byteIndex += 2;
         } else {
            characters[charIndex] = (char)leadingByte;
         }

         if (characters[charIndex] > 0xFF) {
            usesLatin1Characters = false;
         }
      }

      String decoded = new String(characters);
      return !usesLatin1Encoding && usesLatin1Characters ? HotspotStrings.createUtf16String(decoded, characters) : decoded;
   }
}
