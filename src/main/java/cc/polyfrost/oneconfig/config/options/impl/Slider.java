package cc.polyfrost.oneconfig.config.options.impl;

import cc.polyfrost.oneconfig.config.options.Option;
import dev.southside.setting.SettingType;

import org.jetbrains.annotations.NotNull;

public class Slider extends Option<Number> {
   public final float min;
   public final float max;
   public final int decimalPlaces;
   public final String suffix;
   public final boolean decimalValue;
   public final float stepSize;

   public Slider(String name, Number value, Number min, Number max, Number step) {
      this(name, min.floatValue(), max.floatValue(), "", false, step.floatValue(), value);
   }


   public String getSuffix() {
      return this.suffix;
   }

   public double asDouble() {
      return this.getValue().doubleValue();
   }

   public boolean isDecimalValue() {
      return this.decimalValue;
   }

   public float getStepSize() {
      return this.stepSize;
   }

   @Override
   public SettingType widgetType() {
      return SettingType.SLIDER;
   }

   public float getMax() {
      return this.max;
   }

   public float getMin() {
      return this.min;
   }

   public int getDecimalPlaces() {
      return this.decimalPlaces;
   }

   public Slider(String name, float min, float max, String suffix, @NotNull boolean decimalValue, Number value) {
      this(name, min, max, suffix, decimalValue, 0.1F, value);
   }

   public Slider(@NotNull String name, float min, float max, String suffix, boolean decimalValue, float step, Number value) {
      super(name, value);
      this.min = min;
      this.max = max;
      this.decimalPlaces = 0;
      this.suffix = suffix;
      this.decimalValue = decimalValue;
      this.stepSize = step;
   }

   public Slider(String name, int value, int min, int max, int step) {
      this(name, value, min, max, (double)step);
   }

   public Slider(String name, Number value, Number min, Number max) {
      this(name, min.floatValue(), max.floatValue(), "", false, 0.1F, value);
   }
}
