package dev.southside.config;

import com.google.gson.JsonObject;

public class ConfigValue<V> {
   public final String name;
   public final Class<?> type;
   public V value;
   public V defaultValue;
   public static int registryFlushFlag;

   static {
      clinit$body();
   }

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

   public static int getRegistryFlushInterval() {
      int registryFlushIntervalRaw = getRegistryFlushIntervalRaw();
      return registryFlushIntervalRaw == 0 ? 114 : 0;
   }

   public static void initRegistryFlushInterval() {
      registryFlushFlag = 99;
   }

   public ConfigValue(String str, long l, Object obj) {
      this.type = obj.getClass();
      this.name = str;
      this.defaultValue = (V)obj;
      this.setValue(obj);
      this.registerWithParent();
   }

   public void registerWithParent() {
      long l = 0L;
      l = 123989437321578L ^ l;
      long l2 = l ^ 10849796873803L;

      try {
         Configurable.readFromJson(l2, Configurable.writeToJson(new JsonObject(), this), this);
      } catch (Exception exception) {
         throw new RuntimeException(exception);
      }
   }

   public static int getRegistryFlushIntervalRaw() {
      return registryFlushFlag;
   }

   public String getName() {
      return this.name;
   }

   public Object getValue() {
      return this.value;
   }

   private static void clinit$body() {
      if (getRegistryFlushIntervalRaw() == 0) {
         initRegistryFlushInterval();
      }
   }
}
