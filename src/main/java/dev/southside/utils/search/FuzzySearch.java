package dev.southside.utils.search;

import dev.southside.config.ClientPreferences;
import java.util.Locale;
import org.apache.commons.lang3.StringUtils;

public class FuzzySearch {
   public static boolean matches(String text, String query, int maxEditDistance) {
      String normalizedText = text.toLowerCase(Locale.ENGLISH);
      String normalizedQuery = query.toLowerCase(Locale.ENGLISH);
      if (normalizedText.length() <= maxEditDistance) {
         return normalizedText.contains(normalizedQuery);
      } else {
         boolean tokenMatched = false;

         for (String token : StringUtils.split(normalizedText)) {
            boolean matchesToken = (token.contains(normalizedQuery) || StringUtils.getLevenshteinDistance(token, normalizedQuery) <= maxEditDistance);

            tokenMatched = matchesToken;
            if (matchesToken) {
               break;
            }
         }

         return (tokenMatched || normalizedText.contains(normalizedQuery) || StringUtils.getLevenshteinDistance(normalizedText, normalizedQuery) <= maxEditDistance);
      }
   }

   public static boolean matches(String text, String query) {
      return matches(text, query, ClientPreferences.instance.searchDistance.getValue().intValue());
   }
}
