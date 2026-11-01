package dev.southside.config;

import com.google.gson.JsonObject;

public class ConfigValue<V> {
   public final String name;
   public final Class<?> type;
   public V value;
   public V defaultValue;

   public void setValue(Object obj) {
      this.value = (V)obj;
   }

   public Class getType() {
      return this.type;
   }

   public void setDefaultValue(Object obj) {
      this.defaultValue = (V)obj;
   }

   public Object getDefaultValue() {
      return this.defaultValue;
   }

   public ConfigValue(String str, Object obj) {
      this.type = obj.getClass();
      this.name = str;
      this.defaultValue = (V)obj;
      this.setValue(obj);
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

   public Object getValue() {
      return this.value;
   }

}
