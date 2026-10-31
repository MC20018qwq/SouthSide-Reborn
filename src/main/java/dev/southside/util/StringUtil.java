package dev.southside.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringUtil {
   public static final Pattern colorCodePattern = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");

   public static Matcher matcher(String str, String str2) {
      Pattern pattern = Pattern.compile(str2);
      return pattern.matcher(str);
   }

   public static String replaceAll(String str, String str2, String str3) {
      String str4 = str;

      while (str4.contains(str2)) {
         str4 = str4.replaceFirst(str2, str3);
      }

      return str4;
   }

   public static String stripColors(String str) {
      return colorCodePattern.matcher(str).replaceAll("");
   }
}
