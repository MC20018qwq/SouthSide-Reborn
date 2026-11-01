package dev.southside.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.southside.config.ConfigField;
import java.util.ArrayList;
import java.util.Arrays;
import lombok.Generated;

public class EnumSettingValue extends ConfigField<String> {
   public final String[] modes;

   @Override
   public JsonElement toJson() {
      return this.toJsonPrimitive();
   }

   public void applyValue(String requestedMode) {
      for (String mode : this.modes) {
         if (mode.equalsIgnoreCase(requestedMode)) {
            this.setRawValue(mode);
            break;
         }
      }
   }

   @Generated
   public String[] getModes() {
      return this.modes;
   }

   public String nextMode() {
      int currentIndex = this.getModeList().indexOf(this.getValue());
      if (currentIndex + 1 >= this.modes.length) {
         currentIndex -= this.modes.length;
      }

      return this.modes[currentIndex + 1];
   }

   public void setRawValue(String requestedMode) {
      for (String mode : this.modes) {
         if (mode.equalsIgnoreCase(requestedMode)) {
            super.setRawValue(mode);
         }
      }
   }

   public JsonPrimitive toJsonPrimitive() {
      return new JsonPrimitive((String)this.getValue());
   }

   public EnumSettingValue(String name, String defaultMode, String... modes) {
      super(name);
      this.modes = modes;
      this.setRawValue(defaultMode);
   }

   public ArrayList<String> getModeList() {
      return new ArrayList<>(Arrays.asList(this.modes));
   }

   public boolean isCurrentMode(String mode) {
      return ((String)this.getValue()).equalsIgnoreCase(mode);
   }

   public boolean isSupportedMode(String requestedMode) {
      for (String mode : this.modes) {
         if (mode.equalsIgnoreCase(requestedMode)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void fromJson(JsonElement jsonElement, long l) {
      if (jsonElement.isJsonPrimitive()) {
         String asString = jsonElement.getAsString();
         this.applyValue(asString);
      }
   }
}
