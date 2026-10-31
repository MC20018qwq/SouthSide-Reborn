package dev.southside.util.render;

import dev.southside.gui.render.Font;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.hud.ArrayListRenderer;
import java.util.Comparator;

public class TextWidthComparator implements Comparator<ArrayListRenderer.ArrayListEntry> {
   public final Font font;

   public TextWidthComparator(Font font) {
      this.font = font;
   }

   public int compare(ArrayListRenderer.ArrayListEntry arrayListEntry, ArrayListRenderer.ArrayListEntry arrayListEntry2) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float[] fs = new float[2];
      instance.beginFrame(74081765030516L, true, var5 -> this.measureWidths(fs, instance, arrayListEntry, arrayListEntry2, var5));
      if (fs[0] <= fs[1]) {
         byte b;
         if (fs[0] != fs[1]) {
            b = 1;
         } else {
            b = 0;
         }

         return b;
      } else {
         return -1;
      }
   }

   public void measureWidths(float[] fs, NanoVGRenderer nanoVGRenderer, ArrayListRenderer.ArrayListEntry arrayListEntry, ArrayListRenderer.ArrayListEntry arrayListEntry2, long l) {
      fs[0] = nanoVGRenderer.getTextWidth(l, arrayListEntry.getModule().getDisplayName(), 20.0F, this.font);
      fs[1] = nanoVGRenderer.getTextWidth(l, arrayListEntry2.getModule().getDisplayName(), 20.0F, this.font);
   }
}
