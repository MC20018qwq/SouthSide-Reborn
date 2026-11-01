/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2023 Polyfrost.
 *   <https://polyfrost.cc> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.cc/legal/oneconfig/additional-terms>
 */

package cc.polyfrost.oneconfig.internal.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.data.Mod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.southside.Southside;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class InternalConfig extends Config {
    protected final transient Gson gson;
    protected final File configFile;

    public InternalConfig(String title, String configFile) {
        super(new Mod(title, null));
        this.gson = addGsonOptions(new GsonBuilder()).create();
        this.configFile = Southside.DIRECTORY.toPath().resolve(configFile).toFile();
    }

    @Override
    public void initialize() {
        if (configFile.exists()) {
            load(null);
        } else {
            save();
        }
        generateOptionList(this, mod.defaultPage, mod);
        mod.config = this;
    }

    @Override
    public JsonObject save() {
        try {
            if (!configFile.exists()) {
                configFile.createNewFile();
            }
        } catch (IOException ignored) {
        }

        try (BufferedWriter writer = Files.newBufferedWriter(configFile.toPath(), StandardCharsets.UTF_8)) {
            writer.write(gson.toJson(saveConfig(new JsonObject(), this)));
        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return new JsonObject();
    }

    @Override
    public void reset() {
    }

    @Override
    public void load(JsonObject ignored) {
        Path path = configFile.toPath();
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            JsonObject config = JsonParser.parseReader(reader).getAsJsonObject();
            parseConfig(config, this);
        } catch (Exception exception) {
            exception.printStackTrace();
            File file = path.toFile();
            file.renameTo(new File(file.getParentFile(), file.getName() + ".corrupted"));
        }
    }
}
