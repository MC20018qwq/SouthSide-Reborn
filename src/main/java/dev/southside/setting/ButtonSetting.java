package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class ButtonSetting extends Option<Runnable> {
   public final String description;
   public final String buttonLabel;
   public final int width;

   public String getButtonLabel() {
      return this.buttonLabel;
   }

   public String getDescription() {
      return this.description;
   }

   public int getWidth() {
      return this.width;
   }

   public ButtonSetting(@NotNull String str, String str2, String str3, @NotNull int n, @NotNull Runnable runnable) {
      super(str, runnable);
      this.description = str2;
      this.buttonLabel = str3;
      this.width = n;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.BUTTON;
   }
}
