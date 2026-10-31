package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;

public class Theme extends Module {
   public static ModeSetting modeSetting;
   public static NumberSetting numberSetting;

   @Override
   public void onEnable() {
      this.setEnabled(false);
   }

   public Theme() {
      super(Category.Client, "Theme", "主题");
   }

   static {
      modeSetting = new ModeSetting("Color", "Sky", "Sky");
      numberSetting = new NumberSetting("Color Speed", 18, 1, 54, 1);
   }
}
