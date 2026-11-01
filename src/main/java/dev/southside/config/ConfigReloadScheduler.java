package dev.southside.config;

import dev.southside.hud.HudManager;
import dev.southside.module.ModuleDescriptor;
import dev.southside.utils.KeybindManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ConfigReloadScheduler {
   public static List<ModuleDescriptor> trackedModules = new ArrayList<>();
   public static int autoSaveIntervalSeconds;

   public static void scheduledSave() {
      for (ModuleDescriptor module : trackedModules) {
         module.configurable.save();
      }
   }

   public static void saveConfigs() {
      for (ModuleDescriptor module : trackedModules) {
         if (module.configurable.supportsConfigPersistence()) {
            module.configurable.saveSingleConfig();
         }
      }

      HudManager.rebuildHudElements();
      KeybindManager.instance.refresh();
   }

   public static void setAutoSaveIntervalSeconds(int seconds) {
      autoSaveIntervalSeconds = seconds;
   }

   public static boolean isFavoriteModule(ModuleDescriptor module) {
      return ConfigProfile.favoriteModuleNames.contains(module.name);
   }

   public static void reloadConfigs() {
      for (ModuleDescriptor module : trackedModules) {
         if (module.configurable.supportsConfigPersistence()) {
            module.configurable.reloadSelf();
         }
      }

      HudManager.rebuildHudElements();
      KeybindManager.instance.refresh();
   }

   static {
      Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(ConfigReloadScheduler::scheduledSave, 0L, 30L, TimeUnit.SECONDS);
   }

   public static void reorderConfigs() {
      ArrayList<ModuleDescriptor> remainingModules = new ArrayList<>(trackedModules);
      trackedModules = remainingModules.stream().filter(ConfigReloadScheduler::isFavoriteModule).sorted().collect(Collectors.toList());
      remainingModules.removeAll(trackedModules);
      trackedModules.addAll(remainingModules.stream().sorted().collect(Collectors.toList()));
      ConfigProfile.getInstance().save();
   }
}
