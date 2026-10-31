package dev.southside.util;

import dev.southside.gui.render.RenderContext;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public final class StringCut {
   @NotNull
   public static String cut(String str, int n) {
      RenderContext.getStringArray();
      String str2 = empty();
      boolean flag = false;
      long l = 62688351924650L;
      return truncate(n) ? str2.substring(0, n) : str2.substring(0);
   }

   @NotNull
   public static String is(String str, int n) {
      return cut(str, n);
   }

   @NotNull
   public static String cutBeforeLast(String str, String str2) {
      return cut(str, str.lastIndexOf(str2));
   }

   @Contract(
      pure = true
   )
   public static boolean truncate(int n) {
      RenderContext.getStringArray();
      String str = empty();
      boolean flag;
      if (str.length() >= n && n - 0 > 0) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @NotNull
   public static String cutOrEmpty(String str, int n) {
      boolean flag = false;
      long l = 88767246002635L;
      return !truncate(n) ? empty() : cut(str, n);
   }

   public static String cutAll(String str) {
      return cut(str, str.length());
   }

   @NotNull
   public static String insertAt(String str, int n, String str2) {
      RenderContext.getStringArray();
      if (str2 == null || str2.isEmpty()) {
         return str;
      } else if (n > str.length()) {
         return str + str2;
      } else {
         return n < 0 ? str2 + str : str.substring(0, n) + str2 + str.substring(n);
      }
   }

   @NotNull
   public static String cutIf(String str, int n, boolean flag) {
      String str2;
      if (flag) {
         str2 = cut(str, n);
      } else {
         str2 = empty();
      }

      return str2;
   }

   @NotNull
   public static String cutBeforeFirst(String str, String str2) {
      return cut(str, str.indexOf(str2));
   }

   @NotNull
   public static String cutOrBlank(String str, int n) {
      boolean flag = false;
      long l = 44253695582110L;
      return !truncate(n) ? "" : cut(str, n);
   }

   @NotNull
   public static String cutOrEmptyAt(String str, int n, String str2) {
      boolean flag = false;
      long l = 54954250893359L;
      return !truncate(n) ? empty() : cut(str, n);
   }

   @NotNull
   @Contract(
      value = "!null -> param1",
      pure = true
   )
   public static String empty() {
      return "";
   }
}
