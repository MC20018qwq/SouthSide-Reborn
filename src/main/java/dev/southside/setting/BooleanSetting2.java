package dev.southside.setting;

import org.jetbrains.annotations.NotNull;

public class BooleanSetting2 extends Setting<Boolean> {
   public final String description;
   public final int width;

   public BooleanSetting2(@NotNull String str, @NotNull Boolean booleanValue, String str2, int n) {
      super(str, booleanValue);
      this.description = str2;
      this.width = n;
   }

   public int getWidth() {
      return this.width;
   }

   public String getDescription() {
      return this.description;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.CHECKBOX;
   }
}
