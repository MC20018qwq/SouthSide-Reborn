package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import dev.southside.data.OneColor;
import org.jetbrains.annotations.NotNull;

public class ColorSetting extends Option<OneColor> {
   public final String description;
   public final boolean alphaEnabled;
   public final int columnSpan;

   public boolean isAlphaEnabled() {
      return this.alphaEnabled;
   }

   public ColorSetting(@NotNull String str, String str2, boolean flag, OneColor oneColor) {
      super(str, oneColor);
      this.description = str2;
      this.alphaEnabled = flag;
      this.columnSpan = 1;
   }

   public ColorSetting(@NotNull String str, String str2, long l, @NotNull boolean flag, @NotNull OneColor oneColor) {
      this(str, str2, flag, oneColor);
   }

   public ColorSetting(@NotNull String str, String str2, @NotNull OneColor oneColor) {
      this(str, str2, true, oneColor);
   }

   public String getDescription() {
      return this.description;
   }

   public ColorSetting(@NotNull String str, @NotNull OneColor oneColor) {
      this(str, "", true, oneColor);
   }

   public ColorSetting(@NotNull String str, boolean flag, @NotNull OneColor oneColor) {
      this(str, "", flag, oneColor);
   }

   @Override
   public SettingType widgetType() {
      return SettingType.COLOR;
   }

   public int getColumnSpan() {
      return this.columnSpan;
   }
}
