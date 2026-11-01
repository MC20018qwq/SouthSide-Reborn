package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class ObjectSetting extends Option<Object> {
   public final OptionPlacement placement;
   public final String description;

   public String getDescription() {
      return this.description;
   }

   public OptionPlacement getPlacement() {
      return this.placement;
   }

   @Override
   public SettingType widgetType() {
      return null;
   }

   public ObjectSetting(@NotNull String str, OptionPlacement optionPlacement, String str2, @NotNull Object obj) {
      super(str, obj);
      this.placement = optionPlacement;
      this.description = str2;
   }
}
