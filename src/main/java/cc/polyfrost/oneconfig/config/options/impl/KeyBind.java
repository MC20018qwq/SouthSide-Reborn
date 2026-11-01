package cc.polyfrost.oneconfig.config.options.impl;

import cc.polyfrost.oneconfig.config.data.OptionType;
import cc.polyfrost.oneconfig.config.options.Option;

import dev.southside.module.Keybind;
import org.jetbrains.annotations.NotNull;

public class KeyBind extends Option<Keybind> {
   private final String description;
   private final int size;

   @Override
   public OptionType widgetType() {
      return OptionType.KEYBIND;
   }

   public String getDescription() {
      return this.description;
   }

   public KeyBind(@NotNull String label, String description, int size, @NotNull Keybind defaultValue) {
      super(label, defaultValue);
      this.description = description;
      this.size = size;
   }

   public int getSize() {
      return this.size;
   }
}
