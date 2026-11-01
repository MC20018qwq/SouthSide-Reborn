package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class TextSetting extends Option<String> {
   public final String placeholder;
   public final boolean password;
   public final boolean multiline;
   public final String description;
   public final int maxLength;
   public static int guardState;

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

   public TextSetting(@NotNull String str, String str2, boolean flag, boolean flag2, String str3, int n, @NotNull String str4) {
      super(str, str4);
      this.placeholder = str2;
      this.password = flag;
      this.multiline = flag2;
      this.description = str3;
      this.maxLength = n;
   }

   public static int getGuardState() {
      return guardState;
   }

   public static int getGuardSentinel() {
      int guardState = getGuardState();
      return guardState == 0 ? 95 : 0;
   }

   static {
      clinit$body();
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

   public static void initGuardState() {
      guardState = 96;
   }

   private static void clinit$body() {
      if (getGuardState() == 0) {
         initGuardState();
      }
   }
}
