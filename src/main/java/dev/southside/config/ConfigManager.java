package dev.southside.config;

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

public class ConfigManager {
    private static final String FILE_EXTENSION = ".json";
    public static final File configDirectory = Southside.DIRECTORY.toPath().resolve("configs").toFile();
    public final List<ConfigFile> configs = new ArrayList<>();

    public ConfigManager() {
        if (!configDirectory.exists()) {
            configDirectory.mkdirs();
        }
    }

    public void saveConfig(String name) throws IOException {
        File file = new File(configDirectory, name + FILE_EXTENSION);
        if (!file.exists() || !file.isFile()) {
            file.createNewFile();
        }

        JsonObject configuration = new JsonObject();
        for (Module module : Southside.INSTANCE.getModuleManager().getConfigModules()) {
            configuration.add(module.mod.name, module.serialize());
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
            writer.println(Southside.GSON.toJson(configuration));
        }
        refreshConfigList();
    }

    public void deleteConfig(String name) {
        File file = new File(configDirectory, name + FILE_EXTENSION);
        if (file.exists() && file.isFile() && file.delete()) {
            configs.removeIf(config -> config.file.getName().equals(name + FILE_EXTENSION));
        }
    }

    public void refreshConfigList() {
        configs.clear();
        try (Stream<Path> paths = Files.list(configDirectory.toPath())) {
            paths.forEach(this::registerConfigFile);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    private void registerConfigFile(Path path) {
        File file = path.toFile();
        if (file.isFile() && file.getName().endsWith(FILE_EXTENSION)) {
            configs.add(new ConfigFile(file.getName().replace(FILE_EXTENSION, ""), file));
        }
    }

    public void loadConfig(String name) throws IOException {
        for (ConfigFile config : configs) {
            if (config.name.equals(name)) {
                config.loadFromDisk();
                return;
            }
        }
    }

    public boolean configFileExists(String name) {
        File file = new File(configDirectory, name + FILE_EXTENSION);
        return file.exists() && file.isFile();
    }
}
