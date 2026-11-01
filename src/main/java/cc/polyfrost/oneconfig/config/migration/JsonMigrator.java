package cc.polyfrost.oneconfig.config.migration;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.File;
import java.io.FileReader;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map.Entry;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class JsonMigrator implements Migrator {
   public JsonObject jsonRoot;
   public HashMap<String, Object> flatValues = null;

   public Object readPrimitive(JsonPrimitive primitive) {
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
   public Object getValue(Field field, @Nullable String unusedName, @Nullable String unusedCategory, String unusedSubcategory) {
      if (this.jsonRoot == null) {
         return null;
      } else {
         if (this.flatValues == null) {
            this.generateValues();
         }

         String path;
         if (field.isAnnotationPresent(JsonName.class)) {
            JsonName migrationName = field.getAnnotation(JsonName.class);
            path = migrationName.value();
         } else {
            path = field.getName();
         }

         return this.flatValues.get(this.normalizePath(path));
      }
   }

   public void generateValues() {
      if (this.jsonRoot != null) {
         this.flatValues = new HashMap<>();

         for (Entry<String, JsonElement> rootEntry : this.jsonRoot.entrySet()) {
            this.flattenObject(rootEntry.getKey(), rootEntry.getValue().getAsJsonObject());
         }
      }
   }

   public String normalizePath(@NotNull String path) {
      if (path.startsWith("/") || path.startsWith(".")) {
         path = path.substring(1);
      }

      return path.replace('/', '.');
   }

   public void putValue(String path, JsonElement value) {
      if (value.isJsonNull()) {
         this.flatValues.put(path, null);
      } else if (value.isJsonPrimitive()) {
         this.flatValues.put(path, this.readPrimitive(value.getAsJsonPrimitive()));
      } else if (value.isJsonArray()) {
         JsonArray array = value.getAsJsonArray();
         Object[] values = new Object[array.size()];
         for (int index = 0; index < array.size(); index++) {
            values[index] = this.readPrimitive(array.get(index).getAsJsonPrimitive());
         }

         this.flatValues.put(path, values);
      } else {
         this.flatValues.put(path, value);
      }
   }

   public JsonMigrator(String filePath) {
      File file = new File(filePath);

      try (FileReader reader = new FileReader(file)) {
         this.jsonRoot = JsonParser.parseReader(reader).getAsJsonObject();
      } catch (Exception exception) {
         exception.printStackTrace();
         this.jsonRoot = null;
      }
   }

   public void flattenObject(String parentPath, JsonObject object) {
      for (Entry<String, JsonElement> property : object.entrySet()) {
         String path = parentPath + "." + property.getKey();
         if (property.getValue().isJsonObject()) {
            this.flattenObject(path, property.getValue().getAsJsonObject());
         } else {
            this.putValue(path, property.getValue());
         }
      }
   }
}
