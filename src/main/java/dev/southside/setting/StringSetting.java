package dev.southside.setting;

import org.jetbrains.annotations.NotNull;

public class StringSetting extends Setting<String> {
   public final int columnSpan;

   public int getColumnSpan() {
      return this.columnSpan;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.HEADER;
   }

   public StringSetting(@NotNull String str, int n, @NotNull String str2) {
      super(str, str2);
      this.columnSpan = n;
   }
}
