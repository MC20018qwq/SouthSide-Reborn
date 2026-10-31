package dev.southside.module.impl.render;

import dev.southside.hud.RenderTestElement;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.HudSetting;

public class RenderTest extends Module {
   public final HudSetting potionHUD = new HudSetting("Potion HUD", new RenderTestElement(10.0F, 80.0F, 1.0F));

   public RenderTest() {
      super(Category.Render, "RenderTest", "绘制测试。");
   }
}
