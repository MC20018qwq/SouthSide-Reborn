package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import dev.southside.hud.HudElement;
import org.jetbrains.annotations.NotNull;

public class HudSetting extends Option<HudElement> {
   public HudSetting(@NotNull String str, @NotNull HudElement hudElement) {
      super(str, hudElement);
   }

   @Override
   public SettingType widgetType() {
      return null;
   }
}
