package dev.southside.module.impl.render;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;

public class ViewClip extends Module {
   public NumberSetting scale = new NumberSetting("Scale", 1.0F, 0.1F, 10.0F, 0.1F);

   public ViewClip() {
      super(Category.Render, "ViewClip", "无视方块阻挡的相机");
   }
}
