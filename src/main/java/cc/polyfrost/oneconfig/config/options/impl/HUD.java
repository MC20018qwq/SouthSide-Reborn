package cc.polyfrost.oneconfig.config.options.impl;

import cc.polyfrost.oneconfig.config.data.OptionType;
import cc.polyfrost.oneconfig.config.options.Option;

import dev.southside.hud.HudElement;
import org.jetbrains.annotations.NotNull;

public class HUD extends Option<HudElement> {
   public HUD(@NotNull String label, @NotNull HudElement defaultValue) {
      super(label, defaultValue);
   }

   @Override
   public OptionType widgetType() {
      return null;
   }
}
