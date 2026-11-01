package dev.southside.config;

import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.internal.config.OneConfigConfig;
import cc.polyfrost.oneconfig.internal.config.Preferences;
import cc.polyfrost.oneconfig.internal.config.core.ConfigCore;
import cc.polyfrost.oneconfig.internal.config.core.KeyBindHandler;
import cc.polyfrost.oneconfig.internal.hud.HudCore;
import cc.polyfrost.oneconfig.utils.Notifications;
import cc.polyfrost.oneconfig.utils.gui.GuiUtils;
import dev.southside.event.EventManager;
import dev.southside.event.events.ShutdownEvent;
import dev.southside.manager.ModuleGeneratorRegistry;
import dev.southside.orbit.EventHandler;
import cc.polyfrost.oneconfig.internal.gui.BlurHandler;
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

      OneConfigConfig.getInstance();
      Preferences.getInstance();
      for (Mod descriptor : ModuleGeneratorRegistry.factories.keySet()) {
         ConfigCore.mods.add(descriptor);
      }

      Notifications notificationListener = Objects.requireNonNull(Notifications.INSTANCE);
      EventManager.instance.register(notificationListener);
      GuiUtils.getDeltaTime();

      try {
         EventManager.instance.register(BlurHandler.INSTANCE);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      finish();
   }

   @EventHandler
   public void onShutdown(ShutdownEvent event) {
      ConfigCore.saveAll();
   }

   private static void finish() {
      EventManager.instance.register(new HudCore());
      EventManager.instance.register(KeyBindHandler.INSTANCE);
      ConfigCore.sortMods();
      initialized = true;
   }
}
