package dev.southside.module.impl.client;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.module.Category;
import dev.southside.module.Module;

public class Theme extends Module {
   public static final Dropdown colorMode = new Dropdown("Color", "Sky", "Sky");
   public static final Slider colorSpeed = new Slider("Color Speed", 18, 1, 54, 1);

   public Theme() {
      super(Category.Client, "Theme", "主题");
   }

   @Override
   public void onEnable() {
      setEnabled(false);
   }
}
