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

   public ModuleDescriptor(@NotNull String str, Category category, @Nullable String str2, ConfigSource configSource) {
      this.name = str;
      this.category = category;
      this.description = str2;
      this.sortIndex = -1;
      this.orderIndex = -1;
      this.factory = configSource;
      this.settings = new ModuleSettings(str, this);
   }

   public ModuleDescriptor(String str, Category category, @Nullable ConfigSource configSource) {
      this(str, category, null, configSource);
   }

   public ModuleDescriptor(String str, Category category, @Nullable String str2, ConfigSource configSource, long l) {
      this(str, category, str2, null);
   }

   public ModuleDescriptor(String str, long l, @Nullable Category category, @Nullable String str2, int n, int n2) {
      this(str, category, str2, null);
   }

   public ModuleDescriptor(String str, Category category) {
      this(str, category, null, null);
   }

   public ModuleDescriptor(String str, Category category, @Nullable String str2) {
      this(str, category, str2, null);
   }

   public int compareTo(@NotNull ModuleDescriptor moduleDescriptor) {
      return this.name.compareTo(moduleDescriptor.name);
   }
}
