package dev.southside.config;

import dev.southside.module.ModuleDescriptor;
import java.util.LinkedHashMap;

public class ModuleSettings {
   public final String name;
   public final ModuleDescriptor owner;
   public final LinkedHashMap<String, OptionGroupList> groups = new LinkedHashMap<>();

   public ModuleSettings(String name, ModuleDescriptor owner) {
      this.name = name;
      this.owner = owner;
   }
}
