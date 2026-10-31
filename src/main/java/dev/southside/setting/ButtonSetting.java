package dev.southside.setting;

import org.jetbrains.annotations.NotNull;

public class ButtonSetting extends Setting<Runnable> {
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

   public ButtonSetting(@NotNull String str, String str2, short s, String str3, @NotNull int n, int n2, char c, @NotNull Runnable runnable) {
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
