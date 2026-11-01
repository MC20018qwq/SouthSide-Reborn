package dev.southside.manager;

import com.google.gson.JsonObject;
import dev.southside.config.Configurable;
import dev.southside.module.Category;
import dev.southside.module.ModuleDescriptor;
import java.util.HashMap;
import org.jetbrains.annotations.Nullable;

public class ModuleGeneratorRegistry {
   public static final HashMap<ModuleDescriptor, Runnable> factories = new HashMap<>();

   public static class ActionConfig extends Configurable {
      @Override
      public boolean supportsConfigPersistence() {
         return false;
      }

      @Override
      public void openSettingsScreen() {
         ModuleGeneratorRegistry.factories.get(this.descriptor).run();
      }

      @Override
      public void queueConfigReload() {
      }

      @Override
      public JsonObject save() {
         return new JsonObject();
      }

      ActionConfig(ModuleDescriptor descriptor) {
         super(descriptor, true, false);
      }

      @Override
      public void load(JsonObject jsonObject) {
      }
   }

   public static class ActionModuleDescriptor extends ModuleDescriptor {
      public ActionModuleDescriptor(String name, Category category, @Nullable String description) {
         super(name, category, description);
         this.configurable = new ActionConfig(this);
      }

      public ActionModuleDescriptor(String name, Category category) {
         this(name, category, null);
      }
   }
}
