package cc.polyfrost.oneconfig.config.elements;

import dev.southside.module.ModuleDescriptor;
import java.util.LinkedHashMap;

public class OptionPage {
   public final String name;
   public final ModuleDescriptor owner;
   public final LinkedHashMap<String, OptionCategory> categories = new LinkedHashMap<>();

   public OptionPage(String name, ModuleDescriptor owner) {
      this.name = name;
      this.owner = owner;
   }
}
