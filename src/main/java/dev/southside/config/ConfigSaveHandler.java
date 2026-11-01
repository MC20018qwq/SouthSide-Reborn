package dev.southside.config;

import dev.southside.event.EventManager;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.Event_gq;
import dev.southside.gui.ScreenManager;
import dev.southside.hud.HudManager;
import dev.southside.hud.NotificationManager;
import dev.southside.manager.ModuleGeneratorRegistry;
import dev.southside.module.ModuleDescriptor;
import dev.southside.module.ModuleManager;
import dev.southside.util.KeybindManager;
import dev.southside.util.render.BlurRenderer;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import lombok.SneakyThrows;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfigSaveHandler {
   public static final ConfigSaveHandler instance = new ConfigSaveHandler();
   public static final Logger logger;
   public static boolean initialized = false;
   public static final long LONG_VALUE = 104558329050887L;

   public ConfigSaveHandler() {
      EventManager.instance.register(this);
   }

   static {
      String str = "OneConfig";
      logger = LogManager.getLogger(str);
   }

   @SneakyThrows
   public void onClientInit(Object initializationToken) {
      if (initializationToken != null) {
         boolean longToken = initializationToken instanceof Long;
      }

      boolean smartResetRequired = ModuleManager.needsSmartReset();
      if (!initialized) {
         ConfigProfile configProfile = ConfigProfile.getInstance();
         if (smartResetRequired && configProfile == null) {
            ConfigProfile.getInstance();
         }

         ClientPreferences clientPreferences = ClientPreferences.getInstance();
         if (smartResetRequired && clientPreferences == null) {
            ClientPreferences.getInstance();
         }

         HashMap<ModuleDescriptor, Object> moduleFactories = (HashMap<ModuleDescriptor, Object>)(HashMap)ModuleGeneratorRegistry.factories;

         for (Entry factoryEntry : moduleFactories.entrySet()) {
            List trackedModules = ConfigReloadScheduler.trackedModules;
            trackedModules.add((ModuleDescriptor)factoryEntry.getKey());
            if (!smartResetRequired) {
               finish();
               return;
            }
         }

         NotificationManager notificationManager = NotificationManager.instance;
         notificationManager.getClass();
         EventManager eventManager = EventManager.instance;
         NotificationManager notificationListener = NotificationManager.instance;
         register(eventManager, notificationListener);
         ScreenManager.getFrameDelta();

         try {
            EventManager blurEventManager = EventManager.instance;
            BlurRenderer blurManager = BlurRenderer.blurManager;
            register(blurEventManager, blurManager);
         } catch (Exception exception) {
            exception.printStackTrace();
         }

         finish();
      }
   }

   @EventTarget
   public void onEventgq(Event_gq event) {
      ConfigReloadScheduler.scheduledSave();
   }

   private static void register(Object eventManager, Object listener) throws Throwable {
      ((EventManager)eventManager).register(listener);
   }

   private static void finish() throws Throwable {
      EventManager hudEventManager = EventManager.instance;
      HudManager hudManager = new HudManager();
      register(hudEventManager, hudManager);
      EventManager keybindEventManager = EventManager.instance;
      KeybindManager keybindManager = KeybindManager.instance;
      register(keybindEventManager, keybindManager);
      ConfigReloadScheduler.reorderConfigs();
      initialized = true;
   }
}
