package dev.southside.module;

import cc.polyfrost.oneconfig.config.migration.Migrator;
import dev.southside.config.Configurable;
import cc.polyfrost.oneconfig.config.elements.OptionPage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ModuleDescriptor implements Comparable<ModuleDescriptor> {
   @NotNull
   public final String name;
   public final Category category;
   @Nullable
   public final String iconPath;
   public final int iconWidth;
   public final int iconHeight;
   @Nullable
   public final Migrator migrator;
   @NotNull
   public final OptionPage settings;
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

   public ModuleDescriptor(@NotNull String name, Category category, @Nullable String iconPath, Migrator migrator) {
      this.name = name;
      this.category = category;
      this.iconPath = iconPath;
      this.iconWidth = -1;
      this.iconHeight = -1;
      this.migrator = migrator;
      this.settings = new OptionPage(name, this);
   }

   public ModuleDescriptor(String name, Category category, @Nullable Migrator migrator) {
      this(name, category, null, migrator);
   }

   public ModuleDescriptor(String name, Category category) {
      this(name, category, null, null);
   }

   public ModuleDescriptor(String name, Category category, @Nullable String iconPath) {
      this(name, category, iconPath, null);
   }

   public int compareTo(@NotNull ModuleDescriptor moduleDescriptor) {
      return this.name.compareTo(moduleDescriptor.name);
   }
}
