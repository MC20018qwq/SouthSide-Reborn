package dev.southside.setting;

import dev.southside.config.ConfigField;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class SettingCollector {
   public static List<ConfigField<?>> getSettings(Class<?> type, Object instance) {
      ArrayList<ConfigField<?>> settings = new ArrayList<>();
      for (Field field : type.getDeclaredFields()) {
         field.setAccessible(true);
         try {
            if (field.get(instance) instanceof ConfigField<?> setting) {
               settings.add(setting);
            }
         } catch (IllegalAccessException exception) {
            exception.printStackTrace();
         }
      }
      return settings;
   }
}
