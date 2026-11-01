package dev.southside.utils.player;

import dev.southside.gui.BlurScreen;
import dev.southside.gui.GuiScreenBase;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;

public class AntiVoidCheck {

   public static boolean isScreenBlurred() {
      return (NanoVGHelper.INSTANCE.isFrameActive()
         || GuiScreenBase.getCurrentScreen() instanceof BlurScreen && ((BlurScreen)GuiScreenBase.getCurrentScreen()).shouldBlur());
   }

}
