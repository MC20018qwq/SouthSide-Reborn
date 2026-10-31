package dev.southside.render;

import java.util.ArrayList;
import java.util.List;

public class FontManager {
   public static List<FontRenderer2> fonts = new ArrayList<>();
   public static FontRenderer2 defaultFont;

   public static String[] getFontNames() {
      String[] strs = new String[fonts.size()];

      for (int i = 0; i < fonts.size(); i++) {
         FontRenderer2 fontRenderer2 = fonts.get(i);
         strs[i] = fontRenderer2.getFontKey();
      }

      return strs;
   }
}
