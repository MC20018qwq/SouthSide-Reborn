package dev.southside.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.southside.config.ConfigField;

public class BooleanSettingValue extends ConfigField<Boolean> {
   public BooleanSettingValue(String str, boolean flag) {
      super(str);
      this.setRawValue(Boolean.valueOf(flag));
   }

   @Override
   public void fromJson(JsonElement jsonElement, long l) {
      if (jsonElement.isJsonPrimitive()) {
         boolean flag;
         if (!jsonElement.getAsBoolean() && !jsonElement.getAsString().equals("true")) {
            flag = false;
         } else {
            flag = true;
         }

         this.setRawValue(Boolean.valueOf(flag));
      }
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive((Boolean)this.getValue());
   }
}
