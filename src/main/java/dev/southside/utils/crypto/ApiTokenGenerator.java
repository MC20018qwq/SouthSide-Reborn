package dev.southside.utils.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;

public class ApiTokenGenerator {
   public static String sha256Hex(String input) {
      try {
         MessageDigest digest = MessageDigest.getInstance("SHA-256");
         byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
         StringBuilder hex = new StringBuilder();

         for (byte value : hash) {
            hex.append(String.format("%02x", value));
         }

         return hex.toString();
      } catch (NoSuchAlgorithmException exception) {
         throw new RuntimeException("SHA-256 not supported", exception);
      }
   }

   public static String generateToken() {
      String prefix = "testkey";
      long epochSecond = Instant.now().getEpochSecond();
      String timestamp = Long.toString(epochSecond);
      String signatureInput = prefix + timestamp;
      String signature = sha256Hex(signatureInput);
      String token = timestamp + ":" + signature;
      return Base64.getEncoder().encodeToString(token.getBytes(StandardCharsets.UTF_8));
   }
}
