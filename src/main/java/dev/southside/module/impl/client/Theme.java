package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;

public class Theme extends Module {
   public static ModeSetting modeSetting;
   public static NumberSetting numberSetting;
   public static final String[] STRING_ARRAY = new String[]{"Sky", "主题", "Theme", "Sky", "Color", "Color Speed"};

   @Override
   public void onEnable$k() {
      this.setEnabledSilently(false);
   }

   public Theme() {
      super(Category.Client, "Theme", "主题");
   }

   static {
      String[] strs = STRING_ARRAY;
      modeSetting = new ModeSetting(strs[4], strs[0], strs[3]);
      numberSetting = new NumberSetting(strs[5], 18, 1, 54, 1);
   }
}
