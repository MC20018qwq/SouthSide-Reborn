package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import dev.southside.module.Keybind;
import org.jetbrains.annotations.NotNull;

public class BindSetting extends Option<Keybind> {
   public final String description;
   public final int width;

   @Override
   public SettingType widgetType() {
      return SettingType.KEYBIND;
   }

   public String getDescription() {
      return this.description;
   }

   public BindSetting(@NotNull String str, String str2, int n, @NotNull Keybind keybind) {
      super(str, keybind);
      this.description = str2;
      this.width = n;
   }

   public int getWidth() {
      return this.width;
   }
}
