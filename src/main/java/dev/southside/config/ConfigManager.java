package dev.southside.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.southside.Southside;
import dev.southside.module.Module;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import lombok.SneakyThrows;

public class ConfigManager {
   public final List<ConfigFile> configs = new ArrayList<>();
   public static final File configDirectory = Southside.DIRECTORY.toPath().resolve("configs").toFile();

   @SneakyThrows
   public void saveConfig(String str) throws IOException {
      File file = new File(configDirectory, str + ".json");
      if (!file.exists() || !file.isFile()) {
         file.createNewFile();
      }

      JsonObject jsonObject = new JsonObject();
      Southside.INSTANCE.getModuleManager().getConfigModules().forEach(var1x -> writeModuleToJson(jsonObject, var1x));
      PrintWriter printWriter = new PrintWriter(new FileWriter(file));
      printWriter.println(Southside.GSON.toJson((JsonElement)jsonObject));
      printWriter.close();
      this.configs.add(new ConfigFile(str, file));
      this.refreshConfigList();
   }

   public ConfigManager() {
      if (!configDirectory.exists()) {
         configDirectory.mkdirs();
      }
   }

   public void deleteConfig(String str) {
      File file = new File(configDirectory, str + ".json");
      if (file.exists() && file.isFile() && file.delete()) {
         this.configs.removeIf(var1x -> matchesConfigFileName(str, var1x));
      }
   }

   public void registerConfigFile(Path path) {
      File file = path.toFile();
      if (file.isFile() && file.getName().endsWith(".json")) {
         this.configs.add(new ConfigFile(file.getName().replace(".json", ""), file));
      }
   }

   @SneakyThrows
   public void refreshConfigList() {
      this.configs.clear();

      try (Stream<Path> pathStream = Files.list(configDirectory.toPath())) {
         pathStream.forEach(this::registerConfigFile);
      } catch (IOException ioException) {
         ioException.printStackTrace();
      }
   }

   public static boolean matchesConfigFileName(String str, ConfigFile configFile) {
      return configFile.file.getName().equals(str + ".json");
   }

   public void loadConfig(String str) throws IOException {
      for (ConfigFile configFile : this.configs) {
         if (configFile.name.equals(str)) {
            configFile.loadFromDisk();
            return;
         }
      }
   }

   public boolean configFileExists(String str) {
      File file = new File(configDirectory, str + ".json");
      return file.exists() && file.isFile();
   }

   public static void writeModuleToJson(JsonObject jsonObject, Module module) {
      jsonObject.add(module.descriptor.name, module.serialize());
   }
}
