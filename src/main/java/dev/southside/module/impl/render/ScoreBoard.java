package dev.southside.module.impl.render;

import dev.southside.hud.ScoreboardElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;

public class ScoreBoard extends Module {
   public final ModeSetting style = new ModeSetting("Style", "Modern", "Modern", "Vanilla", "Simple");
   public final HudSetting scoreBoard = new HudSetting("ScoreBoard", new ScoreboardElement(20.0F, 20.0F, 1.0F));

   public ScoreBoard() {
      super(Category.Render, "ScoreBoard", "计分板");
   }
}
