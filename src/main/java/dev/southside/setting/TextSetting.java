package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class TextSetting extends Option<String> {
   public final String placeholder;
   public final boolean password;
   public final boolean multiline;
   public final String description;
   public final int maxLength;

   public int getMaxLength() {
      return this.maxLength;
   }

   public boolean isPassword() {
      return this.password;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.TEXT;
   }

   public TextSetting(
      @NotNull String label, String placeholder, boolean password, boolean multiline,
      String description, int maxLength, @NotNull String value
   ) {
      super(label, value);
      this.placeholder = placeholder;
      this.password = password;
      this.multiline = multiline;
      this.description = description;
      this.maxLength = maxLength;
   }

   public String getDescription() {
      return this.description;
   }

   public String getPlaceholder() {
      return this.placeholder;
   }

   public boolean isMultiline() {
      return this.multiline;
   }

}
