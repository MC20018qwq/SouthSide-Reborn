package dev.southside.module.impl.misc;

import dev.southside.gui.GobangScreen;
import dev.southside.module.Category;
import dev.southside.module.Module;

public class MineGame extends Module {
   public MineGame() {
      super(Category.Misc, "MineGame");
   }

   @Override
   public void onEnable$k() {
      Module.minecraftClient.setScreen(new GobangScreen());
      this.setEnabledSilently(false);
      super.onEnable$k();
   }
}
