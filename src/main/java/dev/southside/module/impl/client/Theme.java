package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;

public class Theme extends Module {
   public static Dropdown modeSetting;
   public static Slider numberSetting;

   @Override
   public void onEnable() {
      this.setEnabled(false);
   }

   public Theme() {
      super(Category.Client, "Theme", "主题");
   }

   static {
      modeSetting = new Dropdown("Color", "Sky", "Sky");
      numberSetting = new Slider("Color Speed", 18, 1, 54, 1);
   }
}
