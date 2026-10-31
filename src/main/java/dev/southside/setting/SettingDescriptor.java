package dev.southside.setting;

public interface SettingDescriptor {
   SettingType widgetType();

   default String category() {
      return "General";
   }

   default String group() {
      return "";
   }
}
