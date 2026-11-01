package dev.southside.module.impl.render;

import dev.southside.hud.PotionEffectsElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;

public class PotionEffects extends Module {
   public static final Dropdown modeSetting;
   public final HudSetting potionHUD = new HudSetting("Potion HUD", new PotionEffectsElement(10.0F, 80.0F, 1.0F));

   static {
      modeSetting = new Dropdown("Style", "Default", "Default", "Simple");
   }

   public PotionEffects() {
      super(Category.Render, "PotionEffects", "药水显示");
   }
}
