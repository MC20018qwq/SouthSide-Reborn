package dev.southside.util.player;

import dev.southside.gui.BlurScreen;
import dev.southside.gui.GuiScreenBase;
import dev.southside.gui.render.NanoVGRenderer;

public class AntiVoidCheck {

   public static boolean isScreenBlurred() {
      return (NanoVGRenderer.instance.isFrameActive()
         || GuiScreenBase.getCurrentScreen() instanceof BlurScreen && ((BlurScreen)GuiScreenBase.getCurrentScreen()).shouldBlur());
   }

}
