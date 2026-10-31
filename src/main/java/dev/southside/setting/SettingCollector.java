package dev.southside.setting;

import dev.southside.config.ConfigField;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class SettingCollector {
   public static List getSettings(long l, Class clazz, Object obj) {
      ArrayList arrayList = new ArrayList();
      Field[] declaredFields = clazz.getDeclaredFields();

      for (Field field : declaredFields) {
         field.setAccessible(true);

         try {
            Object obj2 = field.get(obj);
            if (obj2 instanceof ConfigField) {
               boolean flag = arrayList.add((ConfigField)obj2);
            }
         } catch (IllegalAccessException illegalAccessException) {
            illegalAccessException.printStackTrace();
         }
      }

      return arrayList;
   }
}
