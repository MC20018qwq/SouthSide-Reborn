package dev.southside.config;

import com.google.gson.JsonObject;

public class ConfigValue<V> {
   public final String name;
   public final Class<?> type;
   public V value;
   public V defaultValue;

   public void setValue(Object value) {
      this.value = (V)value;
   }

   public Class<?> getType() {
      return this.type;
   }

   public void setDefaultValue(Object defaultValue) {
      this.defaultValue = (V)defaultValue;
   }

   public V getDefaultValue() {
      return this.defaultValue;
   }

   public ConfigValue(String name, Object defaultValue) {
      this.type = defaultValue.getClass();
      this.name = name;
      this.defaultValue = (V)defaultValue;
      this.setValue(defaultValue);
      this.registerWithParent();
   }

   public void registerWithParent() {
      try {
         Configurable.readFromJson(Configurable.writeToJson(new JsonObject(), this), this);
      } catch (Exception exception) {
         throw new RuntimeException(exception);
      }
   }

   public String getName() {
      return this.name;
   }

   public V getValue() {
      return this.value;
   }
}
