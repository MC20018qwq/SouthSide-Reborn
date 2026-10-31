package dev.southside.module.impl.render;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.TextSetting;

public class NameProtect extends Module {
   public final TextSetting name = new TextSetting("Name", "请输入文本", false, false, "", 1, "Hidden");
   public final ColorSetting color = new ColorSetting("Color", new OneColor(-10878977));
   public final BooleanSetting protectIRC = new BooleanSetting("Protect IRC", "保护irc用户", true);
   public static final ColorSetting colorSetting = new ColorSetting("IRC Color", new OneColor(-10878977));

   public static boolean isIrcProtectionActive() {
      NoRender.getConfigurables();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<NameProtect> clazz = NameProtect.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      NameProtect nameProtect = (NameProtect)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      boolean flag;
      if (nameProtect.isEnabled() && nameProtect.protectIRC.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public NameProtect() {
      super(Category.Render, "NameProtect", "Protects your name from being seen by yourself");
   }
}
