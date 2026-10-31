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
   public static final String[] STRING_ARRAY = new String[]{"Current Profile", "default", "Southside_OneConfig.json"};

   public ConfigProfile() {
      super("", "Southside_OneConfig.json");
      this.queueConfigReload();
      instance = this;
   }

   static {
      String[] strs = STRING_ARRAY;
      currentProfile = new ConfigValue<>(strs[0], 76915967324155L, strs[1]);
   }

   public static ConfigProfile getInstance() {
      return instance == null ? (instance = new ConfigProfile()) : instance;
   }
}
