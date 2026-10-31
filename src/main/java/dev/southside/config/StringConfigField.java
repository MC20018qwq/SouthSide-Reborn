package dev.southside.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class StringConfigField extends ConfigField<String> {
   public String defaultValue2;
   public static String defaultValue2Static;

   public static String getDefaultConfigValue() {
      return defaultValue2Static;
   }

   @Override
   public void fromJson(JsonElement jsonElement, long l) {
      if (jsonElement.isJsonPrimitive()) {
         this.setRawValue(jsonElement.getAsString());
      }
   }

   protected StringConfigField(String str, String str2) {
      super(str);
      this.defaultValue2 = str2;
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive((String)this.getValue());
   }
}
