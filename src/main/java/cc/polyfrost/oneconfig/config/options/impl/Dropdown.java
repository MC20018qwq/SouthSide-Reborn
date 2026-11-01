package cc.polyfrost.oneconfig.config.options.impl;

import cc.polyfrost.oneconfig.config.options.Option;
import dev.southside.setting.SettingType;

import java.util.Arrays;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.NotNull;

public class Dropdown extends Option<Integer> {
   public final String[] options;
   public final String description;
   public final int columnSpan;

   public Dropdown(@NotNull String str, String[] strs, String str2, int n, @NotNull Integer integer) {
      super(str, normalizeIndex(strs, integer));
      this.options = strs;
      this.description = str2;
      this.columnSpan = n;
   }

   public String getDescription() {
      return this.description;
   }

   public String[] getAllOptions() {
      return this.options;
   }

   public Dropdown(String str, String str2, String... strs) {
      this(str, strs, "", 1, Arrays.asList(strs).indexOf(str2));
   }

   public String getCurrentValue() {
      return this.options[this.getValue()];
   }

   @Override
   public Integer getValue() {
      // Configuration fields can be assigned reflectively without using the setter.
      if (this.options != null) {
         this.value = normalizeIndex(this.options, this.value);
      }
      return this.value;
   }

   @Override
   public void setValue(Object value) {
      this.setValue((Integer)value);
   }

   public void setValue(Integer index) {
      if (this.options != null) {
         super.setValue(normalizeIndex(this.options, index));
      }
   }

   private static int normalizeIndex(String[] options, Integer index) {
      if (options == null || options.length == 0) {
         throw new IllegalArgumentException("A mode setting must have at least one option");
      }
      return MathHelper.clamp(index == null ? 0 : index, 0, options.length - 1);
   }

   @Override
   public SettingType widgetType() {
      return SettingType.DROPDOWN;
   }

   public int getColumnSpan() {
      return this.columnSpan;
   }
}
