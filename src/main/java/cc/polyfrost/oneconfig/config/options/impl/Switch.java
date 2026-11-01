package cc.polyfrost.oneconfig.config.options.impl;

import cc.polyfrost.oneconfig.config.options.Option;
import dev.southside.setting.SettingType;

public class Switch extends Option<Boolean> {
   public final String description;
   public final int width;
   public static String globalString;

   public Switch(String str, boolean flag) {
      this(str, "", 1, flag);
   }

   public static void setGlobalString(String str) {
      globalString = str;
   }

   public Switch(String str, String str2, boolean flag) {
      this(str, str2, 1, flag);
   }

   @Override
   public SettingType widgetType() {
      return SettingType.SWITCH;
   }

   public Switch(String str, String str2, int n, boolean flag) {
      super(str, flag);
      String str3 = str2 != null ? str2 : "";

      this.description = str3;
      this.width = n;
   }

   public String getDescription() {
      return this.description;
   }

   public int getWidth() {
      return this.width;
   }
}
