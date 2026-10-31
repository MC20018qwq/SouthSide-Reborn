package dev.southside.util.search;

import dev.southside.config.ClientPreferences;
import dev.southside.gui.render.RenderContext;
import java.util.Locale;
import org.apache.commons.lang3.StringUtils;

public class FuzzySearch {
   public static boolean matches(String str, String str2, int n) {
      RenderContext.getStringArray();
      String str3 = str.toLowerCase(Locale.ENGLISH);
      String str4 = str2.toLowerCase(Locale.ENGLISH);
      if (str3.length() <= n) {
         return str3.contains(str4);
      } else {
         boolean flag = false;

         for (String str5 : StringUtils.split(str3)) {
            boolean flag2;
            if (!str5.contains(str4) && StringUtils.getLevenshteinDistance(str5, str4) > n) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            flag = flag2;
            if (flag2) {
               break;
            }
         }

         boolean flag3;
         if (!flag && !str3.contains(str4) && StringUtils.getLevenshteinDistance(str3, str4) > n) {
            flag3 = false;
         } else {
            flag3 = true;
         }

         return flag3;
      }
   }

   public static boolean if_(String str, String str2) {
      return matches(str, str2, ClientPreferences.instance.searchDistance.getValue().intValue());
   }
}
