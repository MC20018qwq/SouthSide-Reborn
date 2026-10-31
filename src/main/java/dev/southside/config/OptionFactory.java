package dev.southside.config;

import com.google.gson.FieldAttributes;
import dev.southside.data.OneColor;
import dev.southside.gui.clickgui.OptionGroup;
import dev.southside.obf.ZkmException;
import dev.southside.setting.BindSetting;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.BooleanSetting2;
import dev.southside.setting.ButtonSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.DescribedBooleanSetting;
import dev.southside.setting.EnumSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.setting.Setting;
import dev.southside.setting.SettingValue;
import dev.southside.setting.SliderSetting;
import dev.southside.setting.StringSetting;
import dev.southside.setting.TextSetting;
import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;

public class OptionFactory {
   public static File getProfileFile(String str) {
      return ProfileManager.getProfileFile(str);
   }

   public static Option registerOption(ModuleSettings moduleSettings, Setting setting) {
      OneColor.gt2();
      Option option = createOption(setting);
      if (option == null) {
         return null;
      } else {
         getOrCreateOptionGroup(moduleSettings, option.groupName, option.categoryName).options.add(option);
         return option;
      }
   }

   public static boolean hasSettingValueAnnotation(Field field) {
      return field.isAnnotationPresent(SettingValue.class);
   }

   public static ArrayList<Field> getAllFieldsIncludingSuper(Class clazz) {
      ArrayList<Field> fields = new ArrayList<>(Arrays.asList(clazz.getDeclaredFields()));
      Class clazz2 = clazz;
      Class clazz3 = clazz;

      while (true) {
         clazz3 = clazz3.getSuperclass();
         if (clazz3 == null || clazz3 == clazz2) {
            return fields;
         }

         fields.addAll(Arrays.asList(clazz3.getDeclaredFields()));
         clazz2 = clazz3;
      }
   }

   public static Annotation findAnnotationOnFieldAttributes(FieldAttributes fieldAttributes, Class clazz) {
      Annotation annotation = fieldAttributes.getAnnotation(clazz);
      if (annotation != null) {
         return annotation;
      } else {
         for (Annotation annotation2 : fieldAttributes.getAnnotations()) {
            if (annotation2.annotationType().isAnnotationPresent(clazz)) {
               return annotation2.annotationType().getAnnotation(clazz);
            }
         }

         return null;
      }
   }

   public static Annotation findAnnotationOnMethod(Method method, Class clazz) {
      OneColor.gt2();
      if (method.isAnnotationPresent(clazz)) {
         return method.getAnnotation(clazz);
      } else {
         for (Annotation annotation : method.getDeclaredAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(clazz)) {
               return annotation.annotationType().getAnnotation(clazz);
            }
         }

         return null;
      }
   }

   public static Option createOption(Setting setting) {
      return createOptionForSetting(setting, setting.category(), setting.group());
   }

   public static void setFieldValue(Field field, Object obj, Object obj2) {
      try {
         field.setAccessible(true);
         field.set(obj2, obj);
      } catch (Exception exception) {
      }
   }

   public static void validateFieldType(String str, Field field, Class... clazzs) {
      OneColor.gt2();

      for (Class clazz : clazzs) {
         if (clazz.isAssignableFrom(field.getType())) {
            return;
         }
      }

      String str2 = field.getName();
      String name = field.getDeclaringClass().getName();
      String str3 = Arrays.toString((Object[])clazzs);
      String str4 = String.valueOf(field.getType());
      String str5 = str3;
      String str6 = name;
      String str7 = str2;
      throw new ZkmException(
         "Field " + str7 + " in config " + str6 + " is annotated as a " + str + ", but is not of valid type, expected " + str5 + " (found " + str4 + ")"
      );
   }

   public static Object getFieldValue(Field field, Object obj) {
      try {
         field.setAccessible(true);
         return field.get(obj);
      } catch (Exception exception) {
         return null;
      }
   }

   public static ArrayList collectOptions(Object obj) {
      ArrayList arrayList = new ArrayList();

      for (Field field : getAllFieldsIncludingSuper(obj.getClass())) {
         boolean flag = Modifier.isStatic(field.getModifiers());
         Field field2;
         Object obj2;
         if (!flag) {
            obj2 = obj;
            field2 = field;
         } else {
            obj2 = null;
            field2 = field;
         }

         if (field2.canAccess(obj2)) {
            try {
               Field field3;
               Object obj3;
               if (!flag) {
                  obj3 = obj;
                  field3 = field;
               } else {
                  obj3 = null;
                  field3 = field;
               }

               if (field3.get(obj3) instanceof Setting setting) {
                  arrayList.add(createOption(setting));
               }
            } catch (IllegalAccessException illegalAccessException) {
            }
         }
      }

      return arrayList;
   }

   public static Option createOptionForSetting(Setting setting, String str, String str2) {
      Field field;
      try {
         field = Arrays.stream(Setting.class.getDeclaredFields()).filter(OptionFactory::hasSettingValueAnnotation).findFirst().orElse(null);
      } catch (Throwable throwable) {
         throw new RuntimeException(throwable);
      }

      field.setAccessible(true);
      switch (setting.widgetType()) {
         case SWITCH:
            BooleanSetting booleanSetting = (BooleanSetting)setting;
            return new SwitchOption(field, setting, booleanSetting.getName(), 73379548380024L, booleanSetting.getDescription(), str, str2, booleanSetting.getWidth());
         case CHECKBOX:
            BooleanSetting2 booleanSetting2 = (BooleanSetting2)setting;
            return new CheckboxOption(field, setting, booleanSetting2.getName(), booleanSetting2.getDescription(), str, str2, booleanSetting2.getWidth());
         case INFO:
            EnumSetting enumSetting = (EnumSetting)setting;
            return new InfoOption(field, setting, 71461709439473L, (String)enumSetting.azj$p(), str, str2, enumSetting.getColumnSpan(), enumSetting.getStatusIcon());
         case HEADER:
            StringSetting stringSetting = (StringSetting)setting;
            return new StringOption(field, setting, stringSetting.getValue(), str, str2, stringSetting.getColumnSpan());
         case COLOR:
            ColorSetting colorSetting = (ColorSetting)setting;
            return new ColorOption(
               field, setting, colorSetting.getName(), colorSetting.getDescription(), 694144654L, str, str2, (short)-6431, colorSetting.getColumnSpan(), colorSetting.isAlphaEnabled()
            );
         case DROPDOWN:
            ModeSetting modeSetting = (ModeSetting)setting;
            return new DropdownOption(field, setting, modeSetting.getName(), modeSetting.getDescription(), str, str2, modeSetting.getColumnSpan(), modeSetting.getAllOptions());
         case TEXT:
            Field field2;
            Setting setting2;
            String str3;
            String str4;
            String str5;
            String str6;
            int n;
            TextSetting textSetting;
            label38: {
               textSetting = (TextSetting)setting;
               String str7 = textSetting.getName();
               String description = textSetting.getDescription();
               Field field3;
               Setting setting3;
               String str8;
               String str9;
               String str10;
               String str11;
               if (textSetting.isPassword()) {
                  str11 = str2;
                  str10 = str;
                  str9 = description;
                  str8 = str7;
                  setting3 = setting;
                  field3 = field;
               } else {
                  if (!textSetting.isMultiline()) {
                     String str12 = description;
                     String str13 = str7;
                     n = textSetting.avn$p();
                     str6 = str2;
                     str5 = str;
                     str4 = str12;
                     str3 = str13;
                     setting2 = setting;
                     field2 = field;
                     break label38;
                  }

                  str11 = str2;
                  str10 = str;
                  str9 = description;
                  str8 = str7;
                  setting3 = setting;
                  field3 = field;
               }

               n = 2;
               str6 = str11;
               str5 = str10;
               str4 = str9;
               str3 = str8;
               setting2 = setting3;
               field2 = field3;
            }

            String placeholder = textSetting.getPlaceholder();
            boolean multiline = textSetting.isMultiline();
            boolean password = textSetting.isPassword();
            String str14 = placeholder;
            return new TextOption(field2, setting2, str3, str4, str5, str6, n, str14, password, multiline);
         case BUTTON:
            ButtonSetting buttonSetting = (ButtonSetting)setting;
            return new ButtonOption(
               buttonSetting.getValue(), setting, 1234245249L, buttonSetting.getName(), buttonSetting.getButtonLabel(), str, str2, buttonSetting.getWidth(), 'ຏ', buttonSetting.getDescription()
            );
         case SLIDER:
            NumberSetting numberSetting = (NumberSetting)setting;
            return new SliderOption(
               field,
               setting,
               numberSetting.getName(),
               numberSetting.getSuffix(),
               str,
               str2,
               numberSetting.getMin(),
               numberSetting.getMax(),
               numberSetting.getDecimalPlaces(),
               numberSetting.isDecimalValue(),
               numberSetting.getStepSize()
            );
         case NUMBER:
            SliderSetting sliderSetting = (SliderSetting)setting;
            return new NumberOption(
               field, setting, sliderSetting.getName(), sliderSetting.getSuffix(), str, str2, sliderSetting.getMin(), sliderSetting.getMax(), sliderSetting.getColumnSpan(), sliderSetting.getStepSize()
            );
         case KEYBIND:
            BindSetting bindSetting = (BindSetting)setting;
            return new KeybindOption(field, setting, bindSetting.getName(), bindSetting.getDescription(), str, str2, bindSetting.getWidth());
         case DUAL_OPTION:
            DescribedBooleanSetting describedBooleanSetting = (DescribedBooleanSetting)setting;
            return new DualOption(
               field,
               setting,
               (byte)0,
               describedBooleanSetting.getOffLabel(),
               describedBooleanSetting.getOffLabel(),
               str,
               4427322,
               str2,
               describedBooleanSetting.getColumnSpan(),
               14354531,
               describedBooleanSetting.getDescription(),
               describedBooleanSetting.getOnLabel()
            );
         default:
            return null;
      }
   }

   public static Annotation findAnnotation(Class clazz, Class clazz2) {
      OneColor.gt2();
      if (clazz.isAnnotationPresent(clazz2)) {
         return clazz.getAnnotation(clazz2);
      } else {
         for (Annotation annotation : clazz.getDeclaredAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(clazz2)) {
               return annotation.annotationType().getAnnotation(clazz2);
            }
         }

         return null;
      }
   }

   public static File getCurrentProfileDirectory() {
      return ProfileManager.getCurrentProfileDirectory();
   }

   public static OptionGroup getOrCreateOptionGroup(ModuleSettings moduleSettings, String str, String str2) {
      if (!moduleSettings.groups.containsKey(str)) {
         moduleSettings.groups.put(str, new OptionGroupList());
      }

      OptionGroupList optionGroupList = moduleSettings.groups.get(str);
      OptionGroup optionGroup = optionGroupList.groups.stream().filter(var1x -> isOptionGroupNamed(str2, var1x)).findFirst().orElse(null);
      if (optionGroupList.groups.size() == 0 || optionGroup == null) {
         ArrayList groups = optionGroupList.groups;
         optionGroup = new OptionGroup(str2, str);
         groups.add(optionGroup);
      }

      return optionGroup;
   }

   public static Annotation findAnnotationOnField(Field field, Class clazz) {
      OneColor.gt2();
      if (field.isAnnotationPresent(clazz)) {
         return field.getAnnotation(clazz);
      } else {
         for (Annotation annotation : field.getDeclaredAnnotations()) {
            if (annotation.annotationType().isAnnotationPresent(clazz)) {
               return annotation.annotationType().getAnnotation(clazz);
            }
         }

         return null;
      }
   }

   public static String getCurrentProfileName() {
      return ProfileManager.getCurrentProfile();
   }

   public static boolean isOptionGroupNamed(String str, OptionGroup optionGroup) {
      return optionGroup.getTitle().equals(str);
   }
}
