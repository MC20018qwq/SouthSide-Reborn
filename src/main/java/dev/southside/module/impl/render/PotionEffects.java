package dev.southside.module.impl.render;

import dev.southside.hud.PotionEffectsElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;

public class PotionEffects extends Module {
   public static final ModeSetting modeSetting;
   public final HudSetting potionHUD = new HudSetting("Potion HUD", new PotionEffectsElement(10.0F, 80.0F, 1.0F));
   public static final String[] STRING_ARRAY = new String[]{"药水显示", "Default", "Default", "Simple", "Style", "PotionEffects", "Potion HUD"};

   static {
      String[] strs = STRING_ARRAY;
      modeSetting = new ModeSetting(strs[4], strs[1], strs[2], strs[3]);
   }

   public PotionEffects() {
      super(Category.Render, "PotionEffects", "药水显示");
   }
}
