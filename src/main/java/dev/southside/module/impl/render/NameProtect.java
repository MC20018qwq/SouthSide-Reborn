package dev.southside.module.impl.render;

import dev.southside.Southside;
import cc.polyfrost.oneconfig.config.core.OneColor;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Color;
import cc.polyfrost.oneconfig.config.options.impl.Text;

public class NameProtect extends Module {
   public final Text replacementName = new Text("Name", "请输入文本", false, false, "", 1, "Hidden");
   public final Color replacementColor = new Color("Color", new OneColor(-10878977));
   public final Switch protectIrc = new Switch("Protect IRC", "保护irc用户", true);
   public static final Color ircColor = new Color("IRC Color", new OneColor(-10878977));

   public static boolean isIrcProtectionActive() {
      NameProtect nameProtect = Southside.INSTANCE.getModuleManager().getModuleByClass(NameProtect.class);
      return nameProtect.isEnabled() && nameProtect.protectIrc.getValue();
   }

   public NameProtect() {
      super(Category.Render, "NameProtect", "Protects your name from being seen by yourself");
   }
}
