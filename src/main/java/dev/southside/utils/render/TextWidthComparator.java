package dev.southside.utils.render;

import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.hud.ArrayListRenderer;
import java.util.Comparator;

public class TextWidthComparator implements Comparator<ArrayListRenderer.ArrayListEntry> {
   public final Font font;

   public TextWidthComparator(Font font) {
      this.font = font;
   }

   public int compare(ArrayListRenderer.ArrayListEntry arrayListEntry, ArrayListRenderer.ArrayListEntry arrayListEntry2) {
      NanoVGHelper instance = NanoVGHelper.INSTANCE;
      float[] fs = new float[2];
      instance.beginFrame(true, var5 -> this.measureWidths(fs, instance, arrayListEntry, arrayListEntry2, var5));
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

   public void measureWidths(float[] fs, NanoVGHelper nanoVGRenderer, ArrayListRenderer.ArrayListEntry arrayListEntry, ArrayListRenderer.ArrayListEntry arrayListEntry2, long l) {
      fs[0] = nanoVGRenderer.getTextWidth(l, arrayListEntry.getModule().getDisplayName(), 20.0F, this.font);
      fs[1] = nanoVGRenderer.getTextWidth(l, arrayListEntry2.getModule().getDisplayName(), 20.0F, this.font);
   }
}
