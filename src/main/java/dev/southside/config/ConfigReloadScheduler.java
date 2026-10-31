package dev.southside.config;

import dev.southside.hud.HudManager;
import dev.southside.module.ModuleDescriptor;
import dev.southside.util.KeybindManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ConfigReloadScheduler {
   public static List<ModuleDescriptor> trackedModules = new ArrayList<>();
   public static int autoSaveIntervalSeconds;

   public static void scheduledSave() {
      for (ModuleDescriptor moduleDescriptor : trackedModules) {
         moduleDescriptor.configurable.save();
      }
   }

   public static void saveConfigs() {
      for (ModuleDescriptor moduleDescriptor : trackedModules) {
         if (moduleDescriptor.configurable.supportsConfigPersistence()) {
            moduleDescriptor.configurable.saveSingleConfig();
         }
      }

      HudManager.rebuildHudElements();
      KeybindManager.instance.refresh();
   }

   public static void setAutoSaveIntervalSeconds(int n) {
      autoSaveIntervalSeconds = n;
   }

   public static boolean isFavoriteModule(ModuleDescriptor moduleDescriptor) {
      return ConfigProfile.favoriteModuleNames.contains(moduleDescriptor.name);
   }

   public static void reloadConfigs() {
      for (ModuleDescriptor moduleDescriptor : trackedModules) {
         if (moduleDescriptor.configurable.supportsConfigPersistence()) {
            moduleDescriptor.configurable.reloadSelf();
         }
      }

      HudManager.rebuildHudElements();
      KeybindManager.instance.refresh();
   }

   static {
      Executors.newSingleThreadScheduledExecutor().scheduleAtFixedRate(ConfigReloadScheduler::scheduledSave, 0L, 30L, TimeUnit.SECONDS);
   }

   public static void reorderConfigs() {
      ArrayList<ModuleDescriptor> moduleDescriptors = new ArrayList<>(trackedModules);
      trackedModules = moduleDescriptors.stream().filter(ConfigReloadScheduler::isFavoriteModule).sorted().collect(Collectors.toList());
      moduleDescriptors.removeAll(trackedModules);
      trackedModules.addAll(moduleDescriptors.stream().sorted().collect(Collectors.toList()));
      ConfigProfile.getInstance().save();
   }
}
