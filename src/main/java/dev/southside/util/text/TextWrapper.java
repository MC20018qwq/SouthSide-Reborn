package dev.southside.util.text;

import dev.southside.gui.render.Font;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import java.util.ArrayList;

@Deprecated
public final class TextWrapper {
   @Deprecated
   public static ArrayList<String> wrapText(long l, String str, float f, float f2, Font font) {
      ArrayList<String> strings = new ArrayList<>();
      String str2 = str + " ";
      RenderContext.getStringArray();
      int n = 0;

      for (int i = str2.indexOf(" "); i >= 0; i = str2.indexOf(" ", i + 1)) {
         String str3 = str2.substring(0, i);
         float textWidth = NanoVGRenderer.instance.getTextWidth(l, str3, f2, font);
         if (!(textWidth < f)) {
            strings.add(str2.substring(0, n) + " ");
            strings.addAll(wrapText(l, str2.substring(n + 1), f, f2, font));
            break;
         }

         n = i;
      }

      if (strings.size() == 0) {
         strings.add(str2);
      }

      String str4 = strings.get(strings.size() - 1);
      if (str4.length() != 0) {
         strings.remove(strings.size() - 1);
         strings.add(str4.substring(0, str4.length() - 1));
      }

      return strings;
   }
}
