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

   @Override
   public int compare(ArrayListRenderer.ArrayListEntry first, ArrayListRenderer.ArrayListEntry second) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      float[] widths = new float[2];
      renderer.setupAndDraw(true, vg -> {
         widths[0] = renderer.getTextWidth(vg, first.getModule().getDisplayName(), 20.0F, this.font);
         widths[1] = renderer.getTextWidth(vg, second.getModule().getDisplayName(), 20.0F, this.font);
      });
      return widths[0] <= widths[1] ? (widths[0] != widths[1] ? 1 : 0) : -1;
   }
}
