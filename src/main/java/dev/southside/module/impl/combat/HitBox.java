package dev.southside.module.impl.combat;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;

public class HitBox extends Module {
   public NumberSetting XZExpand = new NumberSetting("XZExpand", 1.0, 0.0, 20288, 6821, 10986, 5.0, 0.01);
   public NumberSetting YExpand = new NumberSetting("YExpand", 0.0, 0.0, 20288, 6821, 10986, 5.0, 0.01);

   public HitBox() {
      super(Category.Combat, "HitBox", "HitBox");
   }
}
