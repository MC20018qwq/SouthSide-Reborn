package dev.southside.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import dev.southside.module.ModuleDescriptor;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import lombok.SneakyThrows;

public abstract class JsonConfig extends Configurable {
   public final transient Gson gson;
   public final File configFile;
   public static String elementCodec = null;

   @SneakyThrows
   @Override
   public JsonObject save() {
      try {
         if (!this.configFile.exists()) {
            boolean newFile = this.configFile.createNewFile();
         }
      } catch (IOException ioException) {
      }

      try (BufferedWriter bufferedWriter = new BufferedWriter(new OutputStreamWriter(Files.newOutputStream(this.configFile.toPath()), StandardCharsets.UTF_8))) {
         JsonObject jsonObject = new JsonObject();
         bufferedWriter.write(this.gson.toJson((JsonElement)writeToJson(jsonObject, this)));
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      return new JsonObject();
   }

   public static String getElementCodec() {
      return elementCodec;
   }

   @Override
   public void queueConfigReload() {
      if (this.configFile.exists()) {
         this.load(null);
      } else {
         this.save();
      }

      this.buildOptionsFor(this, this.descriptor.settings, this.descriptor, false);
      this.descriptor.configurable = this;
   }

   @SneakyThrows
   @Override
   public void load(JsonObject jsonObject) {
      long l = 0L ^ 69299315647218L;
      Path path = this.configFile.toPath();

      try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(Files.newInputStream(path), StandardCharsets.UTF_8))) {
         JsonObject asJsonObject = JsonParser.parseReader(bufferedReader).getAsJsonObject();
         readFromJson(l, asJsonObject, this);
      } catch (Exception exception) {
         exception.printStackTrace();
         File file = path.toFile();
         file.renameTo(new File(file.getParentFile(), file.getName() + ".corrupted"));
      }
   }

   @Override
   public void saveSingleConfig() {
   }

   public JsonConfig(String str, String str2) {
      super(new ModuleDescriptor(str, null));
      this.gson = this.configureGson(new GsonBuilder()).create();
      this.configFile = Southside.DIRECTORY.toPath().resolve(str2).toFile();
   }
}
