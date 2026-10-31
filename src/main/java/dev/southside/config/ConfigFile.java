package dev.southside.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.module.Module;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import lombok.Generated;

public class ConfigFile {
   public final String name;
   public final File file;
   public static String lastLoadedConfigName;

   public void loadFromDisk() {
      try {
         if (!this.file.exists()) {
            boolean file = this.file.isFile();
            if (!file) {
               return;
            }
         }

         JsonElement jsonElement = JsonParser.parseReader(new BufferedReader(new FileReader(this.file)));
         if (jsonElement instanceof JsonNull) {
            return;
         }

         JsonObject asJsonObject = jsonElement.getAsJsonObject();
         Southside.INSTANCE.getModuleManager().modules.forEach(var1 -> loadFromDisk(asJsonObject, var1));
         Southside.INSTANCE.getModuleManager().saveToFile();
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   @Generated
   public ConfigFile(String str, File file) {
      this.name = str;
      this.file = file;
   }

   public static void loadFromDisk(JsonObject jsonObject, Module module) {
      JsonObject jsonObject2 = jsonObject;
      boolean flag = jsonObject2.has(module.descriptor.name);
      if (flag) {
         module.load(jsonObject2);
      }
   }

   public static void loadFromDisk(String str) {
      lastLoadedConfigName = str;
   }
}
