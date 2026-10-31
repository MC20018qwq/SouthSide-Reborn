package dev.southside.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.southside.config.ConfigField;

public class DoubleSettingValue extends ConfigField<Double> {
   public double minValue;
   public double maxValue;
   public double stepValue;

   public double getStepValue() {
      return this.stepValue;
   }

   public void setStepValue(double d) {
      this.stepValue = d;
   }

   public DoubleSettingValue(String str, Number number, Number number2, Number number3, Number number4) {
      super(str);
      this.setRawValue(Double.valueOf(number.doubleValue()));
      this.minValue = number2.doubleValue();
      this.maxValue = number3.doubleValue();
      this.stepValue = number4.doubleValue();
   }

   public double getMinValue() {
      return this.minValue;
   }

   @Override
   public void fromJson(JsonElement jsonElement, long l) {
      if (jsonElement.isJsonPrimitive()) {
         this.setRawValue(Double.valueOf(jsonElement.getAsDouble()));
      }
   }

   public void setMaxValue(double d) {
      this.maxValue = d;
   }

   public double getMaxValue() {
      return this.maxValue;
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive((Number)this.getValue());
   }

   public void setMinValue(double d) {
      this.minValue = d;
   }

   public DoubleSettingValue(String str, double d, double d2, double d3, double d4) {
      super(str);
      this.setRawValue(Double.valueOf(d));
      this.minValue = d2;
      this.maxValue = d3;
      this.stepValue = d4;
   }
}
