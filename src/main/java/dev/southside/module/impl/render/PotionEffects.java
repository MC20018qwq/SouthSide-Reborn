package dev.southside.module.impl.render;

import dev.southside.hud.PotionEffectsElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;

public class PotionEffects extends Module {
   public static final ModeSetting modeSetting;
   public final HudSetting potionHUD = new HudSetting("Potion HUD", new PotionEffectsElement(10.0F, 80.0F, 1.0F));

   static {
      modeSetting = new ModeSetting("Style", "Default", "Default", "Simple");
   }

   public PotionEffects() {
      super(Category.Render, "PotionEffects", "药水显示");
   }
}
