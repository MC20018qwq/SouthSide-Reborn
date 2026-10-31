package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;

public class Renders extends Module {
   public static Renders renders;
   public final BooleanSetting MSAA = new BooleanSetting("MSAA", "抗锯齿。", true);

   @Override
   public void onEnable$k() {
      this.setEnabledSilently(false);
   }

   public Renders() {
      super(Category.Client, "Renders", "渲染。");
      renders = this;
   }
}
