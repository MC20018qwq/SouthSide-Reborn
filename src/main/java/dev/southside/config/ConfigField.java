package dev.southside.config;

import com.google.gson.JsonElement;
import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import lombok.Generated;

public abstract class ConfigField<T> {
   public ArrayList<BooleanSupplier> conditions;
   public String name;
   public T value;
   public static Configurable[] configurableArray;

   public void addCondition(BooleanSupplier booleanSupplier) {
      this.conditions.add(booleanSupplier);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   public void isVisible(String str) {
      this.name = str;
   }

   @Generated
   public Object getValue() {
      return this.value;
   }

   public abstract JsonElement toJson();

   public abstract void fromJson(JsonElement jsonElement, long l);

   public void applyValue(Object obj) {
      this.value = (T)obj;
   }

   protected ConfigField(String str) {
      this.name = str;
   }

   @Generated
   public ArrayList<BooleanSupplier> getConditions() {
      return this.conditions;
   }

   public boolean isVisible() {
      getConfigurables();

      for (BooleanSupplier booleanSupplier : this.conditions) {
         if (!booleanSupplier.getAsBoolean()) {
            return false;
         }
      }

      return true;
   }

   public void setRawValue(Object obj) {
      this.value = (T)obj;
   }
}
