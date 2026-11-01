package dev.southside.setting;

import cc.polyfrost.oneconfig.config.options.Option;

import org.jetbrains.annotations.NotNull;

public class SliderSetting extends Option<Number> {
   public final float min;
   public final float max;
   public final int columnSpan;
   public final int stepSize;
   public final String suffix;

   public float getMax() {
      return this.max;
   }

   public int getColumnSpan() {
      return this.columnSpan;
   }

   public float getMin() {
      return this.min;
   }

   public int getStepSize() {
      return this.stepSize;
   }

   public String getSuffix() {
      return this.suffix;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.NUMBER;
   }

   public SliderSetting(@NotNull String str, float f, float f2, String str2, Number number) {
      super(str, number);
      this.min = f;
      this.max = f2;
      this.columnSpan = 0;
      this.stepSize = 2;
      this.suffix = str2;
   }
}
