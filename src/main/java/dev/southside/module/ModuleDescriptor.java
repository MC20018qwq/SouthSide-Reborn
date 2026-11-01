package dev.southside.module;

import dev.southside.config.ConfigSource;
import dev.southside.config.Configurable;
import dev.southside.config.ModuleSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ModuleDescriptor implements Comparable<ModuleDescriptor> {
   @NotNull
   public final String name;
   public final Category category;
   @Nullable
   public final String description;
   public final int sortIndex;
   public final int orderIndex;
   @Nullable
   public final ConfigSource factory;
   @NotNull
   public final ModuleSettings settings;
   public Configurable configurable;

   @Override
   public boolean equals(Object obj) {
      if (obj == null) {
         return false;
      } else if (obj == this) {
         return true;
      } else {
         return obj instanceof ModuleDescriptor moduleDescriptor ? this.name.equals(moduleDescriptor.name) : false;
      }
   }

   public ModuleDescriptor(@NotNull String name, Category category, @Nullable String description, ConfigSource configSource) {
      this.name = name;
      this.category = category;
      this.description = description;
      this.sortIndex = -1;
      this.orderIndex = -1;
      this.factory = configSource;
      this.settings = new ModuleSettings(name, this);
   }

   public ModuleDescriptor(String name, Category category, @Nullable ConfigSource configSource) {
      this(name, category, null, configSource);
   }

   public ModuleDescriptor(String name, Category category) {
      this(name, category, null, null);
   }

   public ModuleDescriptor(String name, Category category, @Nullable String description) {
      this(name, category, description, null);
   }

   public int compareTo(@NotNull ModuleDescriptor moduleDescriptor) {
      return this.name.compareTo(moduleDescriptor.name);
   }
}
