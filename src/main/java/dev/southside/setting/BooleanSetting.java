package dev.southside.setting;

public class BooleanSetting extends Setting<Boolean> {
   public final String description;
   public final int width;
   public static String globalString;

   public BooleanSetting(String str, boolean flag) {
      this(str, "", 1, flag);
   }

   public static void setGlobalString(String str) {
      globalString = str;
   }

   public BooleanSetting(String str, String str2, boolean flag) {
      this(str, str2, 1, flag);
   }

   @Override
   public SettingType widgetType() {
      return SettingType.SWITCH;
   }

   public BooleanSetting(String str, String str2, int n, boolean flag) {
      super(str, flag);
      String str3;
      if (str2 != null) {
         str3 = str2;
      } else {
         str3 = "";
      }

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
