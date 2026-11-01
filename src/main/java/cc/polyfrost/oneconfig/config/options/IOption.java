package cc.polyfrost.oneconfig.config.options;

import dev.southside.setting.SettingType;

public interface IOption {
   SettingType widgetType();

   default String category() {
      return "General";
   }

   default String group() {
      return "";
   }
}
