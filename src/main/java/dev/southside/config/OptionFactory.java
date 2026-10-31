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
      OneColor.getConfigurableArray();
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

   public static ArrayList<Field> getAllFieldsIncludingSuper(Class<?> type) {
      ArrayList<Field> fields = new ArrayList<>(Arrays.asList(type.getDeclaredFields()));
      for (Class<?> parent = type.getSuperclass(); parent != null; parent = parent.getSuperclass()) {
         fields.addAll(Arrays.asList(parent.getDeclaredFields()));
      }
      return fields;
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
      OneColor.getConfigurableArray();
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
      OneColor.getConfigurableArray();

      for (Class clazz : clazzs) {
         if (clazz.isAssignableFrom(field.getType())) {
            return;
         }
      }

      String str2 = field.getName();
      String name = field.getDeclaringClass().getName();
      String str3 = Arrays.toString((Object[])clazzs);
      String str4 = String.valueOf(field.getType());
      throw new ZkmException(
         "Field " + str2 + " in config " + name + " is annotated as a " + str + ", but is not of valid type, expected " + str3 + " (found " + str4 + ")"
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

   public static ArrayList<Option> collectOptions(Object instance) {
      ArrayList<Option> options = new ArrayList<>();
      for (Field field : getAllFieldsIncludingSuper(instance.getClass())) {
         Object receiver = Modifier.isStatic(field.getModifiers()) ? null : instance;
         if (field.canAccess(receiver)) {
            try {
               if (field.get(receiver) instanceof Setting setting) {
                  options.add(createOption(setting));
               }
            } catch (IllegalAccessException ignored) {
            }
         }
      }
      return options;
   }

   public static Option createOptionForSetting(Setting setting, String categoryName, String groupName) {
      Field valueField;
      try {
         valueField = Arrays.stream(Setting.class.getDeclaredFields()).filter(OptionFactory::hasSettingValueAnnotation).findFirst().orElse(null);
      } catch (Throwable throwable) {
         throw new RuntimeException(throwable);
      }

      valueField.setAccessible(true);
      switch (setting.widgetType()) {
         case SWITCH:
            BooleanSetting booleanSetting = (BooleanSetting)setting;
            return new SwitchOption(valueField, setting, booleanSetting.getName(), booleanSetting.getDescription(), categoryName, groupName, booleanSetting.getWidth());
         case CHECKBOX:
            BooleanSetting2 booleanSetting2 = (BooleanSetting2)setting;
            return new CheckboxOption(valueField, setting, booleanSetting2.getName(), booleanSetting2.getDescription(), categoryName, groupName, booleanSetting2.getWidth());
         case INFO:
            EnumSetting enumSetting = (EnumSetting)setting;
            return new InfoOption(valueField, setting, (String)enumSetting.getDefaultValue(), categoryName, groupName, enumSetting.getColumnSpan(), enumSetting.getStatusIcon());
         case HEADER:
            StringSetting stringSetting = (StringSetting)setting;
            return new StringOption(valueField, setting, stringSetting.getValue(), categoryName, groupName, stringSetting.getColumnSpan());
         case COLOR:
            ColorSetting colorSetting = (ColorSetting)setting;
            return new ColorOption(
               valueField, setting, colorSetting.getName(), colorSetting.getDescription(), categoryName, groupName, colorSetting.getColumnSpan(), colorSetting.isAlphaEnabled()
            );
         case DROPDOWN:
            ModeSetting modeSetting = (ModeSetting)setting;
            return new DropdownOption(valueField, setting, modeSetting.getName(), modeSetting.getDescription(), categoryName, groupName, modeSetting.getColumnSpan(), modeSetting.getAllOptions());
         case TEXT:
            TextSetting textSetting = (TextSetting)setting;
            String name = textSetting.getName();
            String description = textSetting.getDescription();
            int layoutColumn = textSetting.isPassword() || textSetting.isMultiline() ? 2 : textSetting.getMaxLength();
            String placeholder = textSetting.getPlaceholder();
            boolean multiline = textSetting.isMultiline();
            boolean password = textSetting.isPassword();
            return new TextOption(valueField, setting, name, description, categoryName, groupName, layoutColumn, placeholder, password, multiline);
         case BUTTON:
            ButtonSetting buttonSetting = (ButtonSetting)setting;
            return new ButtonOption(
               buttonSetting.getValue(), setting, buttonSetting.getName(), buttonSetting.getButtonLabel(), categoryName, groupName, buttonSetting.getWidth(), buttonSetting.getDescription()
            );
         case SLIDER:
            NumberSetting numberSetting = (NumberSetting)setting;
            return new SliderOption(
               valueField,
               setting,
               numberSetting.getName(),
               numberSetting.getSuffix(),
               categoryName,
               groupName,
               numberSetting.getMin(),
               numberSetting.getMax(),
               numberSetting.getDecimalPlaces(),
               numberSetting.isDecimalValue(),
               numberSetting.getStepSize()
            );
         case NUMBER:
            SliderSetting sliderSetting = (SliderSetting)setting;
            return new NumberOption(
               valueField, setting, sliderSetting.getName(), sliderSetting.getSuffix(), categoryName, groupName, sliderSetting.getMin(), sliderSetting.getMax(), sliderSetting.getColumnSpan(), sliderSetting.getStepSize()
            );
         case KEYBIND:
            BindSetting bindSetting = (BindSetting)setting;
            return new KeybindOption(valueField, setting, bindSetting.getName(), bindSetting.getDescription(), categoryName, groupName, bindSetting.getWidth());
         case DUAL_OPTION:
            DescribedBooleanSetting describedBooleanSetting = (DescribedBooleanSetting)setting;
            return new DualOption(
               valueField,
               setting,
               describedBooleanSetting.getOffLabel(),
               describedBooleanSetting.getOffLabel(),
               categoryName,
               groupName,
               describedBooleanSetting.getColumnSpan(),
               describedBooleanSetting.getDescription(),
               describedBooleanSetting.getOnLabel()
            );
         default:
            return null;
      }
   }

   public static Annotation findAnnotation(Class clazz, Class clazz2) {
      OneColor.getConfigurableArray();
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
      OneColor.getConfigurableArray();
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
