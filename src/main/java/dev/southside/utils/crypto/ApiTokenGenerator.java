package dev.southside.utils.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

public class ApiTokenGenerator {
   public static String sha256Hex(String str) {
      try {
         MessageDigest instance = MessageDigest.getInstance("SHA-256");
         byte[] bs = instance.digest(str.getBytes(StandardCharsets.UTF_8));
         StringBuilder stringBuilder = new StringBuilder();

         for (byte b : bs) {
            stringBuilder.append(String.format("%02x", b));
         }

         return stringBuilder.toString();
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new RuntimeException("SHA-256 not supported", noSuchAlgorithmException);
      }
   }

   public static String generateToken() {
      String str = "testkey";
      long epochSecond = Instant.now().getEpochSecond();
      String str2 = Long.toString(epochSecond);
      String str3 = str + str2;
      String str4 = sha256Hex(str3);
      String str5 = str2 + ":" + str4;
      return Base64.getEncoder().encodeToString(str5.getBytes(StandardCharsets.UTF_8));
   }
}
