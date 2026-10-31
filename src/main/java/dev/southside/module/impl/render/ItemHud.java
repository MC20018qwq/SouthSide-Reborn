package dev.southside.module.impl.render;

import dev.southside.hud.ItemCounterHudElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;

public class ItemHud extends Module {
   public final HudSetting itemHUD = new HudSetting("Item HUD", new ItemCounterHudElement(20.0F, 120.0F, 1.0F));

   public ItemHud() {
      super(Category.Render, "ItemHud", "物资统计HUD");
   }
}
