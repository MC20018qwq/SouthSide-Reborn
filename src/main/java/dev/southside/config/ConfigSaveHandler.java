package dev.southside.config;

import dev.southside.event.EventManager;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ShutdownEvent;
import dev.southside.gui.ScreenManager;
import dev.southside.hud.HudManager;
import dev.southside.hud.NotificationManager;
import dev.southside.manager.ModuleGeneratorRegistry;
import dev.southside.module.ModuleDescriptor;
import dev.southside.util.KeybindManager;
import dev.southside.util.render.BlurRenderer;
import java.util.Objects;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfigSaveHandler {
   public static final ConfigSaveHandler instance = new ConfigSaveHandler();
   public static final Logger logger = LogManager.getLogger("OneConfig");
   public static boolean initialized = false;

   public ConfigSaveHandler() {
      EventManager.instance.register(this);
   }

   public void onClientInit() {
      if (initialized) {
         return;
      }

      ConfigProfile.getInstance();
      ClientPreferences.getInstance();
      for (ModuleDescriptor descriptor : ModuleGeneratorRegistry.factories.keySet()) {
         ConfigReloadScheduler.trackedModules.add(descriptor);
      }

      NotificationManager notificationListener = Objects.requireNonNull(NotificationManager.instance);
      EventManager.instance.register(notificationListener);
      ScreenManager.getFrameDelta();

      try {
         EventManager.instance.register(BlurRenderer.blurManager);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      finish();
   }

   @EventTarget
   public void onShutdown(ShutdownEvent event) {
      ConfigReloadScheduler.scheduledSave();
   }

   private static void finish() {
      EventManager.instance.register(new HudManager());
      EventManager.instance.register(KeybindManager.instance);
      ConfigReloadScheduler.reorderConfigs();
      initialized = true;
   }
}
