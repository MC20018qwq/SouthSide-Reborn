package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class StringSetting extends Option<String> {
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
