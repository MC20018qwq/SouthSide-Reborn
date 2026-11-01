package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import com.google.gson.FieldAttributes;
import dev.southside.data.OneColor;
import dev.southside.gui.clickgui.OptionGroup;
import cc.polyfrost.oneconfig.config.core.exceptions.InvalidTypeException;
import dev.southside.setting.BindSetting;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.setting.BooleanSetting2;
import dev.southside.setting.ButtonSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.DescribedBooleanSetting;
import dev.southside.setting.EnumSetting;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.Option;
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
   public static File getProfileFile(String profileName) {
      return ProfileManager.getProfileFile(profileName);
   }

   public static BasicOption registerOption(ModuleSettings moduleSettings, Option setting) {
      OneColor.getConfigurableArray();
      BasicOption option = createOption(setting);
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

   public static Annotation findAnnotationOnFieldAttributes(FieldAttributes fieldAttributes, Class annotationType) {
      Annotation directAnnotation = fieldAttributes.getAnnotation(annotationType);
      if (directAnnotation != null) {
         return directAnnotation;
      } else {
         for (Annotation fieldAnnotation : fieldAttributes.getAnnotations()) {
            if (fieldAnnotation.annotationType().isAnnotationPresent(annotationType)) {
               return fieldAnnotation.annotationType().getAnnotation(annotationType);
            }
         }

         return null;
      }
   }

   public static Annotation findAnnotationOnMethod(Method method, Class annotationType) {
      OneColor.getConfigurableArray();
      if (method.isAnnotationPresent(annotationType)) {
         return method.getAnnotation(annotationType);
      } else {
         for (Annotation declaredAnnotation : method.getDeclaredAnnotations()) {
            if (declaredAnnotation.annotationType().isAnnotationPresent(annotationType)) {
               return declaredAnnotation.annotationType().getAnnotation(annotationType);
            }
         }

         return null;
      }
   }

   public static BasicOption createOption(Option setting) {
      return createOptionForSetting(setting, setting.category(), setting.group());
   }

   public static void setFieldValue(Field field, Object value, Object receiver) {
      try {
         field.setAccessible(true);
         field.set(receiver, value);
      } catch (Exception exception) {
      }
   }

   public static void validateFieldType(String annotationName, Field field, Class... allowedTypes) {
      OneColor.getConfigurableArray();

      for (Class allowedType : allowedTypes) {
         if (allowedType.isAssignableFrom(field.getType())) {
            return;
         }
      }

      String fieldName = field.getName();
      String declaringClassName = field.getDeclaringClass().getName();
      String expectedTypes = Arrays.toString((Object[])allowedTypes);
      String actualType = String.valueOf(field.getType());
      throw new InvalidTypeException(
         "Field " + fieldName + " in config " + declaringClassName + " is annotated as a " + annotationName + ", but is not of valid type, expected " + expectedTypes + " (found " + actualType + ")"
      );
   }

   public static Object getFieldValue(Field field, Object receiver) {
      try {
         field.setAccessible(true);
         return field.get(receiver);
      } catch (Exception exception) {
         return null;
      }
   }

   public static ArrayList<BasicOption> collectOptions(Object instance) {
      ArrayList<BasicOption> options = new ArrayList<>();
      for (Field field : getAllFieldsIncludingSuper(instance.getClass())) {
         Object receiver = Modifier.isStatic(field.getModifiers()) ? null : instance;
         if (field.canAccess(receiver)) {
            try {
               if (field.get(receiver) instanceof Option setting) {
                  options.add(createOption(setting));
               }
            } catch (IllegalAccessException ignored) {
            }
         }
      }
      return options;
   }

   public static BasicOption createOptionForSetting(Option setting, String categoryName, String groupName) {
      Field valueField;
      try {
         valueField = Arrays.stream(Option.class.getDeclaredFields()).filter(OptionFactory::hasSettingValueAnnotation).findFirst().orElse(null);
      } catch (Throwable throwable) {
         throw new RuntimeException(throwable);
      }

      valueField.setAccessible(true);
      switch (setting.widgetType()) {
         case SWITCH:
            Switch booleanSetting = (Switch)setting;
            return new SwitchOption(valueField, setting, booleanSetting.getLabel(), booleanSetting.getDescription(), categoryName, groupName, booleanSetting.getWidth());
         case CHECKBOX:
            BooleanSetting2 booleanSetting2 = (BooleanSetting2)setting;
            return new CheckboxOption(valueField, setting, booleanSetting2.getLabel(), booleanSetting2.getDescription(), categoryName, groupName, booleanSetting2.getWidth());
         case INFO:
            EnumSetting enumSetting = (EnumSetting)setting;
            return new InfoOption(valueField, setting, (String)enumSetting.getDefaultValue(), categoryName, groupName, enumSetting.getColumnSpan(), enumSetting.getStatusIcon());
         case HEADER:
            StringSetting stringSetting = (StringSetting)setting;
            return new StringOption(valueField, setting, stringSetting.getValue(), categoryName, groupName, stringSetting.getColumnSpan());
         case COLOR:
            ColorSetting colorSetting = (ColorSetting)setting;
            return new ColorOption(
               valueField, setting, colorSetting.getLabel(), colorSetting.getDescription(), categoryName, groupName, colorSetting.getColumnSpan(), colorSetting.isAlphaEnabled()
            );
         case DROPDOWN:
            Dropdown modeSetting = (Dropdown)setting;
            return new DropdownOption(valueField, setting, modeSetting.getLabel(), modeSetting.getDescription(), categoryName, groupName, modeSetting.getColumnSpan(), modeSetting.getAllOptions());
         case TEXT:
            TextSetting textSetting = (TextSetting)setting;
            String name = textSetting.getLabel();
            String description = textSetting.getDescription();
            int layoutColumn = textSetting.isPassword() || textSetting.isMultiline() ? 2 : textSetting.getMaxLength();
            String placeholder = textSetting.getPlaceholder();
            boolean multiline = textSetting.isMultiline();
            boolean password = textSetting.isPassword();
            return new TextOption(valueField, setting, name, description, categoryName, groupName, layoutColumn, placeholder, password, multiline);
         case BUTTON:
            ButtonSetting buttonSetting = (ButtonSetting)setting;
            return new ButtonOption(
               buttonSetting.getValue(), setting, buttonSetting.getLabel(), buttonSetting.getButtonLabel(), categoryName, groupName, buttonSetting.getWidth(), buttonSetting.getDescription()
            );
         case SLIDER:
            Slider numberSetting = (Slider)setting;
            return new SliderOption(
               valueField,
               setting,
               numberSetting.getLabel(),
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
               valueField, setting, sliderSetting.getLabel(), sliderSetting.getSuffix(), categoryName, groupName, sliderSetting.getMin(), sliderSetting.getMax(), sliderSetting.getColumnSpan(), sliderSetting.getStepSize()
            );
         case KEYBIND:
            BindSetting bindSetting = (BindSetting)setting;
            return new KeybindOption(valueField, setting, bindSetting.getLabel(), bindSetting.getDescription(), categoryName, groupName, bindSetting.getWidth());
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

   public static Annotation findAnnotation(Class type, Class annotationType) {
      OneColor.getConfigurableArray();
      if (type.isAnnotationPresent(annotationType)) {
         return type.getAnnotation(annotationType);
      } else {
         for (Annotation declaredAnnotation : type.getDeclaredAnnotations()) {
            if (declaredAnnotation.annotationType().isAnnotationPresent(annotationType)) {
               return declaredAnnotation.annotationType().getAnnotation(annotationType);
            }
         }

         return null;
      }
   }

   public static File getCurrentProfileDirectory() {
      return ProfileManager.getCurrentProfileDirectory();
   }

   public static OptionGroup getOrCreateOptionGroup(ModuleSettings moduleSettings, String listKey, String groupTitle) {
      if (!moduleSettings.groups.containsKey(listKey)) {
         moduleSettings.groups.put(listKey, new OptionGroupList());
      }

      OptionGroupList groupList = moduleSettings.groups.get(listKey);
      OptionGroup matchingGroup = groupList.groups.stream().filter(candidate -> isOptionGroupNamed(groupTitle, candidate)).findFirst().orElse(null);
      if (groupList.groups.size() == 0 || matchingGroup == null) {
         ArrayList groups = groupList.groups;
         matchingGroup = new OptionGroup(groupTitle, listKey);
         groups.add(matchingGroup);
      }

      return matchingGroup;
   }

   public static Annotation findAnnotationOnField(Field field, Class annotationType) {
      OneColor.getConfigurableArray();
      if (field.isAnnotationPresent(annotationType)) {
         return field.getAnnotation(annotationType);
      } else {
         for (Annotation declaredAnnotation : field.getDeclaredAnnotations()) {
            if (declaredAnnotation.annotationType().isAnnotationPresent(annotationType)) {
               return declaredAnnotation.annotationType().getAnnotation(annotationType);
            }
         }

         return null;
      }
   }

   public static String getCurrentProfileName() {
      return ProfileManager.getCurrentProfile();
   }

   public static boolean isOptionGroupNamed(String title, OptionGroup optionGroup) {
      return optionGroup.getTitle().equals(title);
   }
}
