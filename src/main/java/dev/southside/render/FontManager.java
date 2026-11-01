package dev.southside.render;

import java.util.ArrayList;
import java.util.List;

public class FontManager {
   public static List<FontRenderer2> fonts = new ArrayList<>();
   public static FontRenderer2 defaultFont;

   public static String[] getFontNames() {
      String[] fontNames = new String[fonts.size()];

      for (int fontIndex = 0; fontIndex < fonts.size(); fontIndex++) {
         FontRenderer2 fontRenderer = fonts.get(fontIndex);
         fontNames[fontIndex] = fontRenderer.getFontKey();
      }

      return fontNames;
   }
}
