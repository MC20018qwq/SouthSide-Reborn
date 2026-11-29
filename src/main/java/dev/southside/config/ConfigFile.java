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
import java.nio.charset.StandardCharsets;

public class ConfigFile {
    public final String name;
    public final File file;
    public static String lastLoadedConfigName;

    public ConfigFile(String name, File file) {
        this.name = name;
        this.file = file;
    }

    public void loadFromDisk() {
        if (!file.isFile()) {
            return;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8))) {
            JsonElement data = JsonParser.parseReader(reader);
            if (data instanceof JsonNull) {
                return;
            }

            JsonObject configuration = data.getAsJsonObject();
            for (Module module : Southside.INSTANCE.getModuleManager().modules) {
                if (configuration.has(module.mod.name)) {
                    module.load(configuration);
                }
            }
            Southside.INSTANCE.getModuleManager().saveToFile();
        } catch (IOException exception) {
            Southside.LOGGER.error("Unexpected error in ConfigFile", exception);
        }
    }

    public static void setLastLoadedConfigName(String name) {
        lastLoadedConfigName = name;
    }
}
