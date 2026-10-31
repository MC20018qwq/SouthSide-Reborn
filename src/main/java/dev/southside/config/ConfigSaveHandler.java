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
      EventManager.instance.postArray(this);
   }

   static {
      String str = "OneConfig";
      logger = LogManager.getLogger(str);
   }

   @SneakyThrows
   public void onClientInit(Object obj) {
      if (obj != null) {
         boolean flag = obj instanceof Long;
      }

      long l = LONG_VALUE;
      boolean flag2 = ModuleManager.needsSmartReset();
      if (!initialized) {
         long l2 = l ^ 117539022590551L;
         ConfigProfile configProfile = ConfigProfile.getInstance();
         if (flag2 && configProfile == null) {
            ConfigProfile.getInstance();
         }

         Long longValue = l2 ^ 1933179766525L;
         ClientPreferences clientPreferences = ClientPreferences.isSmartResetEnabled(longValue);
         if (flag2 && clientPreferences == null) {
            Long longValue2 = l2 ^ 1933179766525L;
            ClientPreferences.isSmartResetEnabled(longValue2);
         }

         HashMap<ModuleDescriptor, Object> valueMap = (HashMap<ModuleDescriptor, Object>)(HashMap)ModuleGeneratorRegistry.factories;

         for (Entry entry : valueMap.entrySet()) {
            List trackedModules = ConfigReloadScheduler.trackedModules;
            trackedModules.add((ModuleDescriptor)entry.getKey());
            if (l2 >= 0L && !flag2) {
               finish();
               return;
            }

            if (l2 < 0L) {
               while (!flag2) {
               }
            }
         }

         NotificationManager instance = NotificationManager.instance;
         instance.getClass();
         EventManager instance2 = EventManager.instance;
         NotificationManager instance3 = NotificationManager.instance;
         register(instance2, instance3);
         ScreenManager.getFrameDelta();

         try {
            EventManager instance4 = EventManager.instance;
            BlurRenderer blurManager = BlurRenderer.blurManager;
            register(instance4, blurManager);
         } catch (Exception exception) {
            exception.printStackTrace();
         }

         finish();
      }
   }

   @EventTarget
   public void onEventgq(Event_gq event_gq) {
      ConfigReloadScheduler.scheduledSave();
   }

   private static void register(Object obj, Object obj2) throws Throwable {
      ((EventManager)obj).postArray(obj2);
   }

   private static void finish() throws Throwable {
      EventManager instance = EventManager.instance;
      HudManager hudManager = new HudManager();
      register(instance, hudManager);
      EventManager instance2 = EventManager.instance;
      KeybindManager instance3 = KeybindManager.instance;
      register(instance2, instance3);
      ConfigReloadScheduler.reorderConfigs();
      initialized = true;
   }
}
