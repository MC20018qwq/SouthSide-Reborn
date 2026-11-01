package dev.southside.util.render;

import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import org.lwjgl.nanovg.NanoVG;

public class FontManager implements NanoVg {
   @Override
   public void init(long context) {
      for (Font font : FontRegistry.fonts) {
         try {
            this.initFont(context, font);
         } catch (Exception exception) {
            exception.printStackTrace();
            throw new RuntimeException("Could not initialize fonts");
         }
      }
   }

   @Override
   public void initFont(long context, Font font) {
      if (!font.isInitialized()) {
         font.setHandle(NanoVG.nvgCreateFontMem(context, font.getName(), font.getData(), false));
         if (font.getHandle() == -1) {
            throw new RuntimeException("Failed to initialize font " + font.getName());
         } else {
            font.setInitialized(true);
         }
      }
   }
}
