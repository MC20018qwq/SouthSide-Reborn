package dev.southside.config;

import dev.southside.data.OneColor;
import java.util.ArrayList;
import java.util.List;

public class ConfigProfile extends JsonConfig {
   public static ConfigValue<String> currentProfile;
   public static boolean dirtyFlushPending = false;
   public static int pendingSaveCount = 0;
   public static List<String> favoriteModuleNames = new ArrayList<>();
   public static List<OneColor> profileColorPalette = new ArrayList<>(6);
   public static List<OneColor> profileColorPalette2 = new ArrayList<>(6);
   public static boolean colorsNeedFlush = false;
   public static ConfigProfile instance;

   public ConfigProfile() {
      super("", "Southside_OneConfig.json");
      this.queueConfigReload();
      instance = this;
   }

   static {
      currentProfile = new ConfigValue<>("Current Profile", "default");
   }

   public static ConfigProfile getInstance() {
      return instance == null ? (instance = new ConfigProfile()) : instance;
   }
}
