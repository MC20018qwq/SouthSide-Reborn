package dev.southside.module.impl.render;

import dev.southside.hud.InventoryHudElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;

public class InventoryHUD extends Module {
   public static final ModeSetting modeSetting;
   public final HudSetting inventory = new HudSetting("Inventory", new InventoryHudElement());
   public static final String[] STRING_ARRAY = new String[]{
      "Default", "Display inventory on screen", "Default", "Inventory", "Simple", "Style", "InventoryHUD"
   };

   public InventoryHUD() {
      super(Category.Render, "InventoryHUD", "Display inventory on screen");
   }

   static {
      String[] strs = STRING_ARRAY;
      modeSetting = new ModeSetting(strs[5], strs[2], strs[0], strs[4]);
   }
}
