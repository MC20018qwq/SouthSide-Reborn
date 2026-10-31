package dev.southside.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.southside.config.ConfigField;
import dev.southside.config.StringConfigField;
import java.util.ArrayList;
import java.util.Arrays;
import lombok.Generated;

public class EnumSettingValue extends ConfigField<String> {
   public final String[] modes;
   public boolean unusedFlag;

   @Override
   public JsonElement toJson() {
      return this.toJsonPrimitive();
   }

   public void applyValue(String str) {
      StringConfigField.getDefaultConfigValue();

      for (String str2 : this.modes) {
         if (str2.equalsIgnoreCase(str)) {
            this.setRawValue(str2);
            break;
         }
      }
   }

   @Generated
   public String[] getModes() {
      return this.modes;
   }

   public String nextMode() {
      int n = this.getModeList().indexOf(this.getValue());
      if (n + 1 >= this.modes.length) {
         n -= this.modes.length;
      }

      return this.modes[n + 1];
   }

   public void setRawValue(String str) {
      String[] modes = this.modes;
      StringConfigField.getDefaultConfigValue();

      for (String str2 : modes) {
         if (str2.equalsIgnoreCase(str)) {
            super.setRawValue(str2);
         }
      }
   }

   public JsonPrimitive toJsonPrimitive() {
      return new JsonPrimitive((String)this.getValue());
   }

   public EnumSettingValue(String str, String str2, String... strs) {
      super(str);
      this.modes = strs;
      this.setRawValue(str2);
   }

   public ArrayList getModeList() {
      return new ArrayList<>(Arrays.asList(this.modes));
   }

   public boolean isOrApplyMode2(String str) {
      return ((String)this.getValue()).equalsIgnoreCase(str);
   }

   public boolean setOrCheckMode2(String str) {
      StringConfigField.getDefaultConfigValue();

      for (String str2 : this.modes) {
         if (str2.equalsIgnoreCase(str)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void fromJson(JsonElement jsonElement, long l) {
      long l2 = l ^ 12758526420917L;
      if (jsonElement.isJsonPrimitive()) {
         String asString = jsonElement.getAsString();
         this.applyValue(asString);
      }
   }
}
