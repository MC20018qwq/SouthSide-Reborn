package dev.southside.manager;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.data.Mod;
import com.google.gson.JsonObject;
import dev.southside.module.Category;
import java.util.HashMap;
import org.jetbrains.annotations.Nullable;

public class ModuleGeneratorRegistry {
   public static final HashMap<Mod, Runnable> factories = new HashMap<>();

   public static class ActionConfig extends Config {
      @Override
      public boolean supportsProfiles() {
         return false;
      }

      @Override
      public void openGui() {
         ModuleGeneratorRegistry.factories.get(this.mod).run();
      }

      @Override
      public void initialize() {
      }

      @Override
      public JsonObject save() {
         return new JsonObject();
      }

      ActionConfig(Mod descriptor) {
         super(descriptor, true, false);
      }

      @Override
      public void load(JsonObject jsonObject) {
      }
   }

   public static class ActionModuleDescriptor extends Mod {
      public ActionModuleDescriptor(String name, Category category, @Nullable String iconPath) {
         super(name, category, iconPath);
         this.config = new ActionConfig(this);
      }

      public ActionModuleDescriptor(String name, Category category) {
         this(name, category, null);
      }
   }
}
