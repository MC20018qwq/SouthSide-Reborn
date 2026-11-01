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

   public Object readValue(JsonPrimitive primitive) {
      if (primitive.isJsonNull()) {
         return null;
      } else if (primitive.isBoolean()) {
         return primitive.getAsBoolean();
      } else if (primitive.isNumber()) {
         Number number = primitive.getAsNumber();
         if (number.floatValue() % 1.0F != 0.0F) {
            return number.floatValue();
         } else {
            return number.intValue();
         }
      } else {
         return primitive.getAsString();
      }
   }

   @Override
   public Object readFieldValue(Field field, @Nullable short guard, @Nullable String unusedName, @Nullable String unusedCategory, String unusedSubcategory) {
      int[] markerArray = IniConfigSource.getIntValueArrayForge();
      if (this.jsonRoot == null) {
         return null;
      } else {
         if (this.flatValues == null) {
            this.readValue();
         }

         String path;
         if (field.isAnnotationPresent(ConfigKey.class)) {
            ConfigKey configKey = field.getAnnotation(ConfigKey.class);
            path = configKey.value();
            if (guard < 0) {
               return markerArray;
            }
         } else {
            path = field.getName();
         }

         return this.flatValues.get(this.normalizePath(path));
      }
   }

   public void readValue() {
      if (this.jsonRoot != null) {
         this.flatValues = new HashMap<>();

         for (Entry rootEntry : this.jsonRoot.entrySet()) {
            this.flattenObject((String)rootEntry.getKey(), ((JsonElement)rootEntry.getValue()).getAsJsonObject());
         }
      }
   }

   public String normalizePath(@NotNull String path) {
      if (path.startsWith("/") || path.startsWith(".")) {
         path = path.substring(1);
      }

      return path.replaceAll("/", ".");
   }

   public void putValue(String path, JsonElement value) {
      IniConfigSource.getIntValueArrayForge();
      if (value.isJsonNull()) {
         this.flatValues.put(path, null);
      } else if (value.isJsonPrimitive()) {
         this.flatValues.put(path, this.readValue(value.getAsJsonPrimitive()));
      } else if (value.isJsonArray()) {
         JsonArray array = value.getAsJsonArray();
         Iterator<JsonElement> elements = array.iterator();
         Object[] values = new Object[array.size()];

         while (elements.hasNext()) {
            byte destinationIndex = 0;
            values[destinationIndex] = this.readValue(elements.next().getAsJsonPrimitive());
         }

         this.flatValues.put(path, values);
      } else {
         this.flatValues.put(path, value);
      }
   }

   public JsonReflectiveConfigReader(String filePath) {
      File file = new File(filePath);

      try {
         this.jsonRoot = new JsonParser().parse(new FileReader(file)).getAsJsonObject();
      } catch (Exception exception) {
         exception.printStackTrace();
         this.jsonRoot = null;
      }
   }

   public void flattenObject(String parentPath, JsonObject object) {
      IniConfigSource.getIntValueArrayForge();

      for (Entry property : object.entrySet()) {
         String path = parentPath + "." + (String)property.getKey();
         if (((JsonElement)property.getValue()).isJsonObject()) {
            this.flattenObject(path, ((JsonElement)property.getValue()).getAsJsonObject());
         } else {
            this.putValue(path, (JsonElement)property.getValue());
         }
      }
   }
}
