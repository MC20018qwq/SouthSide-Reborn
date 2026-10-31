package dev.southside.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class JsonReflectiveConfigReader implements ConfigSource {
   public JsonObject jsonRoot;
   public HashMap<String, Object> flatValues = null;

   public Object readValue(JsonPrimitive jsonPrimitive) {
      if (jsonPrimitive.isJsonNull()) {
         return null;
      } else if (jsonPrimitive.isBoolean()) {
         return jsonPrimitive.getAsBoolean();
      } else if (jsonPrimitive.isNumber()) {
         Number asNumber = jsonPrimitive.getAsNumber();
         return asNumber.floatValue() % 1.0F != 0.0F ? asNumber.floatValue() : asNumber.intValue();
      } else {
         return jsonPrimitive.getAsString();
      }
   }

   @Override
   public Object readFieldValue(Field field, @Nullable short s, @Nullable String str, @Nullable String str2, String str3) {
      int[] intValueArrayForge = IniConfigSource.getIntValueArrayForge();
      if (this.jsonRoot == null) {
         return null;
      } else {
         if (this.flatValues == null) {
            this.readValue();
         }

         String str4;
         if (field.isAnnotationPresent(ConfigKey.class)) {
            ConfigKey annotation = field.getAnnotation(ConfigKey.class);
            str4 = annotation.value();
            if (s < 0) {
               return intValueArrayForge;
            }
         } else {
            str4 = field.getName();
         }

         return this.flatValues.get(this.normalizePath(str4));
      }
   }

   public void readValue() {
      if (this.jsonRoot != null) {
         this.flatValues = new HashMap<>();

         for (Entry entry : this.jsonRoot.entrySet()) {
            this.flattenObject((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsJsonObject());
         }
      }
   }

   public String normalizePath(@NotNull String str) {
      if (str.startsWith("/") || str.startsWith(".")) {
         str = str.substring(1);
      }

      return str.replaceAll("/", ".");
   }

   public void putValue(String str, JsonElement jsonElement) {
      IniConfigSource.getIntValueArrayForge();
      if (jsonElement.isJsonNull()) {
         this.flatValues.put(str, null);
      } else if (jsonElement.isJsonPrimitive()) {
         this.flatValues.put(str, this.readValue(jsonElement.getAsJsonPrimitive()));
      } else if (jsonElement.isJsonArray()) {
         JsonArray asJsonArray = jsonElement.getAsJsonArray();
         Iterator<JsonElement> jsonElementIterator = asJsonArray.iterator();
         Object[] objs = new Object[asJsonArray.size()];

         while (jsonElementIterator.hasNext()) {
            byte b = 0;
            objs[b] = this.readValue(jsonElementIterator.next().getAsJsonPrimitive());
         }

         this.flatValues.put(str, objs);
      } else {
         this.flatValues.put(str, jsonElement);
      }
   }

   public JsonReflectiveConfigReader(String str) {
      File file = new File(str);

      try {
         this.jsonRoot = new JsonParser().parse(new FileReader(file)).getAsJsonObject();
      } catch (Exception exception) {
         exception.printStackTrace();
         this.jsonRoot = null;
      }
   }

   public void flattenObject(String str, JsonObject jsonObject) {
      IniConfigSource.getIntValueArrayForge();

      for (Entry entry : jsonObject.entrySet()) {
         String key = str + "." + (String)entry.getKey();
         if (((JsonElement)entry.getValue()).isJsonObject()) {
            this.flattenObject(key, ((JsonElement)entry.getValue()).getAsJsonObject());
         } else {
            this.putValue(key, (JsonElement)entry.getValue());
         }
      }
   }
}
