package dev.southside.obf;

import dev.southside.config.Configurable;

public class ZkmException extends RuntimeException {
   public static int code;

   public ZkmException(String str, Throwable throwable) {
      super(str, throwable);
   }

   public ZkmException() {
   }

   public static void resetCode() {
      code = 52;
   }

   public ZkmException(String str) {
      super(str);
   }

   public static int getCode() {
      return code;
   }

   public ZkmException(Throwable throwable) {
      super(throwable);
   }

   static {
      clinit$body();
   }

   protected ZkmException(String str, Throwable throwable, boolean flag, boolean flag2) {
      super(str, throwable, flag, flag2);
      int n = computeGuard();
      int n2 = n;
      if (n2 != 0) {
         Configurable.setGlobalFlag(false);
      }
   }

   public static int computeGuard() {
      int code = getCode();
      return code == 0 ? 108 : 0;
   }

   private static void clinit$body() {
      if (computeGuard() != 0) {
         resetCode();
      }
   }
}
