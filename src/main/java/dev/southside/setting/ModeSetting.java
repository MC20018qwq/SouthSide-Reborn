package dev.southside.setting;

import java.util.Arrays;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.NotNull;

public class ModeSetting extends Setting<Integer> {
   public final String[] options;
   public final String description;
   public final int columnSpan;

   public ModeSetting(@NotNull String str, String[] strs, String str2, int n, @NotNull Integer integer) {
      super(str, integer);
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

   public ModeSetting(String str, String str2, String... strs) {
      super(str, Arrays.asList(strs).indexOf(str2));
      this.options = strs;
      this.description = "";
      this.columnSpan = 1;
   }

   public String getCurrentValue() {
      return this.options[this.getValue()];
   }

   public void setValue(Integer integer) {
      if (this.options != null) {
         super.setValue(MathHelper.clamp(integer, 0, this.options.length - 1));
      }
   }

   @Override
   public SettingType widgetType() {
      return SettingType.DROPDOWN;
   }

   public int getColumnSpan() {
      return this.columnSpan;
   }
}
