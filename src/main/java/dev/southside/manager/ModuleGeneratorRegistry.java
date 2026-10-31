package dev.southside.manager;

import com.google.gson.JsonObject;
import dev.southside.config.ConfigSource;
import dev.southside.config.Configurable;
import dev.southside.module.Category;
import dev.southside.module.ModuleDescriptor;
import java.util.HashMap;
import org.jetbrains.annotations.Nullable;

public class ModuleGeneratorRegistry {
   public static final HashMap<ModuleDescriptor, Runnable> factories = new HashMap<>();

   static {
      int[] ns = new int[3];
      setRegistryState(ns);
   }

   public static void setRegistryState(int[] ns) {
   }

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

      ActionConfig(ModuleGeneratorRegistry.ActionModuleDescriptor actionModuleDescriptor, ModuleDescriptor moduleDescriptor, boolean flag, boolean flag2) {
         super(moduleDescriptor, flag, flag2);
      }

      @Override
      public void load(JsonObject jsonObject) {
      }
   }

   public static class ActionModuleDescriptor extends ModuleDescriptor {
      public ActionModuleDescriptor(String str, Category category, String str2) {
         this(str, category, str2, null);
      }

      private ActionModuleDescriptor(String str, Category category, @Nullable String str2, @Nullable ConfigSource configSource) {
         super(str, category, str2, configSource, 0L ^ 23473882420559L);
         this.configurable = new ModuleGeneratorRegistry.ActionConfig(this, this, true, false);
      }

      public ActionModuleDescriptor(String str, Category category) {
         this(str, category, null, null);
      }
   }
}
