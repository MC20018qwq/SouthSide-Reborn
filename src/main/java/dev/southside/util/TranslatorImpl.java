package dev.southside.util;

import net.minecraft.client.resource.language.I18n;

public class TranslatorImpl implements Translator {
   @Override
   public String translate(String str, Object... objs) {
      return I18n.translate(str, objs);
   }

   @Override
   public String getKeyName(int n) {
      if (n <= -96) {
         int n2 = n + 100;

         return switch (n2) {
            case 0 -> "Mouse Left";
            case 1 -> "Mouse Right";
            case 2 -> "Mouse Middle";
            default -> "Mouse " + (n2 + 1);
         };
      } else {
         String keyDisplayName = KeyUtil.getKeyDisplayName(n, 28);
         String str;
         if (keyDisplayName == null) {
            str = "Unknown";
         } else {
            str = keyDisplayName;
         }

         return str;
      }
   }
}
