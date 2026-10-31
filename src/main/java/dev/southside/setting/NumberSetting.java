package dev.southside.setting;

import org.jetbrains.annotations.NotNull;

public class NumberSetting extends Setting<Number> {
   public final float min;
   public final float max;
   public final int decimalPlaces;
   public final String suffix;
   public final boolean decimalValue;
   public final float stepSize;

   public NumberSetting(String str, Number number, Number number2, int n, int n2, int n3, Number number3, Number number4) {
      this(str, number2.floatValue(), number3.floatValue(), "", false, number4.floatValue(), number);
   }

   public NumberSetting(String str, Number number, long l, Number number2, Number number3) {
      this(str, number2.floatValue(), number3.floatValue(), "", false, 0.1F, number);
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

   public NumberSetting(@NotNull char c, String str, char c2, float f, float f2, String str2, @NotNull boolean flag, int n, Number number) {
      this(str, f, f2, str2, flag, 0.1F, number);
   }

   public NumberSetting(@NotNull String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
      super(str, number);
      this.min = f;
      this.max = f2;
      this.decimalPlaces = 0;
      this.suffix = str2;
      this.decimalValue = flag;
      this.stepSize = f3;
   }

   public NumberSetting(String str, int n, int n2, int n3, int n4) {
      this(str, n, n2, 20288, 6821, 10986, n3, (double)n4);
   }

   public NumberSetting(String str, Number number, Number number2, Number number3) {
      this(str, number2.floatValue(), number3.floatValue(), "", false, 0.1F, number);
   }
}
