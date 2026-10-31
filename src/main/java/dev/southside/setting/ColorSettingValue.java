package dev.southside.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.southside.config.ConfigField;
import java.awt.Color;

public class ColorSettingValue extends ConfigField<Color> {
   public Color value;

   @Override
   public void fromJson(JsonElement jsonElement, long l) {
      if (l >= 0L && jsonElement.isJsonPrimitive()) {
         this.value = new Color(jsonElement.getAsInt());
      }
   }

   public ColorSettingValue(String str, Color color) {
      super(str);
      this.value = color;
      this.setRawValue(this.value);
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.value.getRGB());
   }
}
