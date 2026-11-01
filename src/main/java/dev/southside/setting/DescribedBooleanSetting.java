package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class DescribedBooleanSetting extends Option<Boolean> {
   public final String description;
   public final String onLabel;
   public final String offLabel;
   public final int columnSpan;

   public String getOnLabel() {
      return this.onLabel;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.DUAL_OPTION;
   }

   public String getOffLabel() {
      return this.offLabel;
   }

   public String getDescription() {
      return this.description;
   }

   public int getColumnSpan() {
      return this.columnSpan;
   }

   public DescribedBooleanSetting(@NotNull String str, String str2, String str3, String str4, int n, @NotNull Boolean booleanValue) {
      super(str, booleanValue);
      this.description = str2;
      this.onLabel = str3;
      this.offLabel = str4;
      this.columnSpan = n;
   }
}
