package cc.polyfrost.oneconfig.config.options;

import cc.polyfrost.oneconfig.config.data.OptionType;

public interface IOption {
   OptionType widgetType();

   default String category() {
      return "General";
   }

   default String group() {
      return "";
   }
}
