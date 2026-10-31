package dev.southside.util.render;

import java.io.InputStream;

public class FontAssetLoader {
   public static InputStream openFontStream(String str) {
      try {
         String str2 = "/assets/southside/fonts/ui/" + str;
         return FontAssetLoader.class.getResourceAsStream(str2);
      } catch (Exception exception) {
         return null;
      }
   }
}
