package cc.polyfrost.oneconfig.internal.renderer;

import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.font.FontHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import org.lwjgl.nanovg.NanoVG;

public class FontHelperImpl implements FontHelper {
   @Override
   public void initialize(long context) {
      for (Font font : Fonts.fonts) {
         try {
            this.loadFont(context, font);
         } catch (Exception exception) {
            exception.printStackTrace();
            throw new RuntimeException("Could not initialize fonts");
         }
      }
   }

   @Override
   public void loadFont(long context, Font font) {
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
