package dev.southside.util.player;

import dev.southside.gui.BlurScreen;
import dev.southside.gui.GuiScreenBase;
import dev.southside.gui.render.NanoVGRenderer;

public class AntiVoidCheck {
   public static String[] stringArray;

   public static boolean isScreenBlurred() {
      getStringArray();
      boolean flag;
      if (!NanoVGRenderer.instance.isFrameActive()
         && (!(GuiScreenBase.getCurrentScreen() instanceof BlurScreen) || !((BlurScreen)GuiScreenBase.getCurrentScreen()).shouldBlur())) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static String[] getStringArray() {
      return stringArray;
   }
}
