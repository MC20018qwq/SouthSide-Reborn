package dev.southside.util.render;

import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import org.lwjgl.nanovg.NanoVG;

public class FontManager implements NanoVg {
   @Override
   public void init(long l) {
      for (Font font : FontRegistry.fonts) {
         try {
            this.initFont(l, font);
         } catch (Exception exception) {
            exception.printStackTrace();
            throw new RuntimeException("Could not initialize fonts");
         }
      }
   }

   @Override
   public void initFont(long l, Font font2) {
      if (!font2.isInitialized()) {
         font2.setHandle(NanoVG.nvgCreateFontMem(l, font2.getName(), font2.getData(), false));
         if (font2.getHandle() == -1) {
            throw new RuntimeException("Failed to initialize font " + font2.getName());
         } else {
            font2.setInitialized(true);
         }
      }
   }
}
