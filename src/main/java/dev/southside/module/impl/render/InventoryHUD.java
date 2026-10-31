package dev.southside.module.impl.render;

import dev.southside.hud.InventoryHudElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ModeSetting;

public class InventoryHUD extends Module {
   public static final ModeSetting modeSetting;
   public final HudSetting inventory = new HudSetting("Inventory", new InventoryHudElement());

   public InventoryHUD() {
      super(Category.Render, "InventoryHUD", "Display inventory on screen");
   }

   static {
      modeSetting = new ModeSetting("Style", "Default", "Default", "Simple");
   }
}
