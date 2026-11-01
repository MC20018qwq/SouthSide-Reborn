package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.clickgui.CategoryPage;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.clickgui.GuiPage;
import dev.southside.gui.clickgui.ObjectSettingEntry;
import dev.southside.gui.clickgui.OptionGroup;
import dev.southside.hud.BackgroundHudElement;
import dev.southside.hud.HudManager;
import dev.southside.hud.HudPosition;
import dev.southside.module.Category;
import dev.southside.module.Keybind;
import dev.southside.module.Module;
import dev.southside.module.ModuleDescriptor;
import dev.southside.setting.HudSetting;
import dev.southside.setting.ObjectSetting;
import dev.southside.setting.OptionPlacement;
import cc.polyfrost.oneconfig.config.options.Option;
import dev.southside.util.KeybindManager;
import dev.southside.util.WindowUtil;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.SneakyThrows;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class Configurable {
   public final transient HashMap<String, BasicOption> optionsByName = new HashMap<>();
   public final transient Gson sharedGson = this.configureGson(new GsonBuilder()).create();
   public final transient List<Consumer<Boolean>> enabledListeners = new ArrayList<>();
   public transient ModuleDescriptor descriptor;
   public ConfigValue<Boolean> enabledToggle = new Configurable.EnabledToggle(this, "Enabled", false);
   public final boolean canToggle;
   public final transient Logger logger;
   public static boolean flag2 = true;

   public static Boolean boxBoolean(boolean value) {
      return value;
   }

   public void openSettingsScreen() {
      if (this.descriptor != null) {
         ScreenManager.openScreen(new ClickGuiScreen(new CategoryPage(this.descriptor.settings)));
      }
   }

   public boolean supportsConfigPersistence() {
      return true;
   }

   public void load(JsonObject root) {
      this.logger.trace("Loading config for {}...", this.descriptor.name);

      try {
         JsonObject moduleObject = root.getAsJsonObject(this.descriptor.name);
         readFromJson(moduleObject, this);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public Configurable(ModuleDescriptor descriptor, boolean initiallyEnabled, boolean canToggle) {
      this.descriptor = descriptor;
      ConfigValue enabledToggle = this.enabledToggle;
      Boolean initialValue = initiallyEnabled;
      enabledToggle.setValue(initialValue);
      this.canToggle = canToggle;
      this.logger = LogManager.getLogger(this.getClass());
   }

   public final ArrayList buildOptionList(
      ArrayList options, Object instance, Class type, ModuleSettings moduleSettings, ModuleDescriptor descriptor, Object... groupingOverride
   ) {
      this.optionsByName.clear();
      Category.getConfigurables();
      this.logger.trace("Generating option list for {}... (targetting={})", descriptor.name, type.getName());
      Class superclass = type.getSuperclass();
      if (superclass != Object.class) {
         options.addAll(this.buildOptionList(new ArrayList(), instance, superclass, moduleSettings, descriptor, groupingOverride));
      }

      for (Field field : type.getDeclaredFields()) {
         boolean staticField = Modifier.isStatic(field.getModifiers());
         Object receiver = staticField ? null : instance;

         if (!field.canAccess(receiver)) {
            field.setAccessible(true);
         }

         Object fieldValue;
         try {

            fieldValue = field.get(receiver);
         } catch (IllegalAccessException illegalAccessException) {
            illegalAccessException.printStackTrace();
            continue;
         }

         if (fieldValue instanceof Option setting) {
            if (fieldValue instanceof HudSetting hudSetting) {
               ((HudPosition)hudSetting.getValue().positionSetting.getValue()).setOwner(hudSetting.getValue());
               hudSetting.getValue().setConfigurable(this);
               HudManager.elements.put(hudSetting, hudSetting.getValue());
               ArrayList hudOptions = this.buildOptionList(
                  new Configurable.HudOptionList(hudSetting), hudSetting.getValue(), hudSetting.getValue().getClass(), moduleSettings, descriptor, hudSetting.category(), hudSetting.group()
               );
               HudManager.options.addAll(hudOptions);
               if (hudSetting.getValue() instanceof BackgroundHudElement backgroundHudElement) {
                  BackgroundHudElement background = backgroundHudElement;

                  try {
                     if (background.xPadding.getValue().floatValue() > 10.0F) {
                        background.xPadding.setValue(Float.valueOf(5.0F));
                     }

                     if (background.yPadding.getValue().floatValue() > 10.0F) {
                        background.yPadding.setValue(Float.valueOf(5.0F));
                     }
                  } catch (Exception exception) {
                     exception.printStackTrace();
                  }
               }

               OptionFactory.getOrCreateOptionGroup(moduleSettings, setting.category(), setting.group()).options.addAll(hudOptions);
            } else if (fieldValue instanceof ObjectSetting objectSetting) {
               OptionGroup group = OptionFactory.getOrCreateOptionGroup(moduleSettings, objectSetting.category(), objectSetting.group());
               Object nestedValue = objectSetting.getValue();
               if (nestedValue != null) {
                  ObjectSettingEntry nestedEntry;
                  if (nestedValue instanceof GuiPage) {
                     nestedEntry = new ObjectSettingEntry(field, instance, objectSetting.getLabel(), objectSetting.getDescription(), objectSetting.category(), objectSetting.group(), (GuiPage)nestedValue);
                  } else {
                     ModuleSettings nestedSettings = new ModuleSettings(objectSetting.getLabel(), descriptor);
                     this.buildOptionsFor(nestedValue, nestedSettings, descriptor);
                     nestedEntry = new ObjectSettingEntry(field, instance, objectSetting.getLabel(), objectSetting.getDescription(), objectSetting.category(), objectSetting.group(), nestedSettings);
                  }

                  if (objectSetting.getPlacement() == OptionPlacement.TOP) {
                     group.topEntries.add(nestedEntry);
                  } else {
                     group.bottomEntries.add(nestedEntry);
                  }
               }
            } else {
               BasicOption option;
               if (groupingOverride.length == 2) {
                  option = OptionFactory.createOptionForSetting(setting, (String)groupingOverride[0], (String)groupingOverride[1]);
                  this.optionsByName.put(setting.getLabel(), option);
               } else {
                  option = OptionFactory.registerOption(moduleSettings, setting);
                  this.optionsByName.put(setting.getLabel(), option);
               }

               options.add(option);
            }
         }
      }

      this.logger.trace("Finished generating option list for {} (targetting={})", descriptor.name, type.getName());
      return options;
   }

   public boolean isEnabled() {
      return (Boolean)this.enabledToggle.getValue();
   }

   @Deprecated
   public final void addFixedVisibilityCondition(String optionName, boolean conditionValue) {
      if (this.optionsByName.containsKey(optionName)) {
         this.optionsByName.get(optionName).addAnonymousCondition(() -> boxBooleanValue(conditionValue));
      }
   }

   public void setEnabled(boolean enabled) {
      ConfigValue enabledToggle = this.enabledToggle;
      Boolean enabledValue = enabled;
      enabledToggle.setValue(enabledValue);
   }

   public final ArrayList buildOptionsFor(Object instance, ModuleSettings moduleSettings, ModuleDescriptor descriptor) {
      return this.buildOptionList(new ArrayList(), instance, instance.getClass(), moduleSettings, descriptor);
   }

   public JsonObject save() {
      this.logger.trace("Saving config for {}...", this.descriptor.name);
      JsonObject output = new JsonObject();

      try {
         writeToJson(output, this);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      return output;
   }

   public void queueConfigReload() {
      ConfigReloadScheduler.trackedModules.add(this.descriptor);
   }

   public final void bindKeybindCallback(Keybind keybind, Runnable action) {
      Field boundField = null;
      Object receiver = null;
      Category.getConfigurables();

      for (BasicOption option : this.optionsByName.values()) {
         if (option instanceof KeybindOption) {
            try {
               Field candidateField = option.getField();
               Keybind candidateKeybind = (Keybind)option.readFieldValue();
               if (candidateKeybind == keybind) {
                  boundField = candidateField;
                  receiver = option.getBoundObject();
                  break;
               }
            } catch (IllegalAccessException illegalAccessException) {
            }
         }
      }

      keybind.setAction(action);
      KeybindManager.instance.register(boundField, receiver, keybind);
   }

   private static List<Field> collectConfigFields(Class<?> type) {
      // Public fields also appear in getDeclaredFields; preserve their first position.
      LinkedHashSet<Field> fields = new LinkedHashSet<>(Arrays.asList(type.getFields()));
      fields.addAll(Arrays.asList(type.getDeclaredFields()));
      return new ArrayList<>(fields);
   }

   @SneakyThrows
   public static JsonObject writeToJson(JsonObject output, Object instance) throws Exception {
      List<Field> fields = collectConfigFields(instance.getClass());

      for (Field field : fields) {
         boolean wrappedInput = false;
         Object entryValue;
         if (!(instance instanceof ConfigValue) && !(instance instanceof Option)) {
            boolean staticField = Modifier.isStatic(field.getModifiers());
            if (Modifier.isTransient(field.getModifiers())) {
               continue;
            }

            Object receiver = staticField ? null : instance;

            if (!field.canAccess(receiver)) {
               field.setAccessible(true);
            }


            entryValue = field.get(receiver);
         } else {
            entryValue = instance;
            wrappedInput = true;
         }

         if (entryValue instanceof ConfigValue configValue) {
            String configName = configValue.getName();
            Class valueType = configValue.getType();
            Object storedValue = configValue.getValue();
            if (storedValue != null) {
               if (valueType.isAssignableFrom(Boolean.class)) {
                  output.addProperty(configName, (Boolean)storedValue);
               } else if (valueType.isAssignableFrom(Character.class)) {
                  output.addProperty(configName, (Character)storedValue);
               } else if (valueType.isAssignableFrom(Short.class)) {
                  output.addProperty(configName, (Short)storedValue);
               } else if (valueType.isAssignableFrom(Byte.class)) {
                  output.addProperty(configName, (Byte)storedValue);
               } else if (valueType.isAssignableFrom(Integer.class)) {
                  output.addProperty(configName, (Integer)storedValue);
               } else if (valueType.isAssignableFrom(Float.class)) {
                  output.addProperty(configName, (Float)storedValue);
               } else if (valueType.isAssignableFrom(Long.class)) {
                  output.addProperty(configName, (Long)storedValue);
               } else if (valueType.isAssignableFrom(Double.class)) {
                  output.addProperty(configName, (Double)storedValue);
               } else if (valueType.isAssignableFrom(String.class)) {
                  output.addProperty(configName, (String)storedValue);
               } else if (valueType.isAssignableFrom(HudPosition.class)) {
                  HudPosition position = (HudPosition)storedValue;
                  JsonObject positionObject = new JsonObject();
                  positionObject.addProperty("anchor", String.valueOf(position.anchor.ordinal()));
                  positionObject.addProperty("x", position.anchorOffsetX);
                  positionObject.addProperty("y", position.anchorOffsetY);
                  output.add(configName, positionObject);
               }
            }
         } else if (entryValue instanceof Option setting) {
            String settingName = setting.getLabel();
            Object settingValue = setting.getValue();
            if (settingValue != null) {
               if (entryValue instanceof HudSetting) {
                  output.add(settingName, writeToJson(new JsonObject(), settingValue));
               } else if (entryValue instanceof ObjectSetting) {
                  Object nestedValue = setting.getValue();
                  if (!(nestedValue instanceof GuiPage)) {
                     output.add(settingName, writeToJson(new JsonObject(), settingValue));
                  }
               } else {
                  switch (setting.widgetType()) {
                     case SWITCH:
                     case CHECKBOX:
                     case DUAL_OPTION:
                        output.addProperty(settingName, (Boolean)settingValue);
                        break;
                     case TEXT:
                        output.addProperty(settingName, (String)settingValue);
                        break;
                     case SLIDER:
                     case NUMBER:
                        output.addProperty(settingName, (Number)settingValue);
                        break;
                     case COLOR:
                        OneColor color = (OneColor)settingValue;
                        JsonObject colorObject = new JsonObject();
                        JsonArray hsba = new JsonArray();

                        for (short channel : color.shortValueArray) {
                           hsba.add(channel);
                        }

                        colorObject.add("hsba", hsba);
                        colorObject.addProperty("dataBit", color.chromaPeriodMillis);
                        output.add(settingName, colorObject);
                        break;
                     case DROPDOWN:
                        output.addProperty(settingName, (Integer)settingValue);
                        break;
                     case KEYBIND:
                        Keybind keybind = (Keybind)settingValue;
                        JsonObject keybindObject = new JsonObject();
                        JsonArray keyCodes = new JsonArray();

                        for (Integer keyCode : keybind.keys) {
                           keyCodes.add(keyCode);
                        }

                        keybindObject.add("keyBinds", keyCodes);
                        output.add(settingName, keybindObject);
                  }
               }
            }
         }

         if (wrappedInput) {
            break;
         }
      }

      return output;
   }

   public static void setGlobalFlag(boolean value) {
      flag2 = value;
   }

   public final void addDeprecatedVisibilityCondition(String optionName, Supplier<Boolean> condition) {
      if (this.optionsByName.containsKey(optionName)) {
         this.optionsByName.get(optionName).addAnonymousCondition(condition);
      }
   }

   public void addEnabledListener(Consumer listener) {
      this.enabledListeners.add(listener);
   }

   public static Boolean readOptionBoolean(BasicOption option) {
      try {
         return (Boolean)option.readFieldValue();
      } catch (IllegalAccessException illegalAccessException) {
         return true;
      }
   }

   public void saveSingleConfig() {

      try {
         readFromJson(null, this);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public final void addOptionEnabledCondition(String optionName, String dependencyName) {
      if (this.optionsByName.containsKey(optionName) && this.optionsByName.containsKey(dependencyName)) {
         this.optionsByName.get(optionName).addHideCondition(() -> this.getBooleanOption(dependencyName));
      }
   }

   public Configurable(ModuleDescriptor descriptor, boolean initiallyEnabled) {
      this(descriptor, initiallyEnabled, true);
   }

   @SneakyThrows
   public static void readFromJson(JsonObject input, Object instance) throws Exception {
      long colorKey = 111526118803162L;
      List<Field> fields = collectConfigFields(instance.getClass());

      for (Field field : fields) {
         boolean wrappedInput = false;
         Object entryValue;
         if (!(instance instanceof ConfigValue) && !(instance instanceof Option)) {
            boolean staticField = Modifier.isStatic(field.getModifiers());
            Object receiver = staticField ? null : instance;

            if (!field.canAccess(receiver) || Modifier.isTransient(field.getModifiers())) {
               field.setAccessible(true);
            }


            entryValue = field.get(receiver);
         } else {
            entryValue = instance;
            wrappedInput = true;
         }

         if (entryValue instanceof ConfigValue configValue) {
            String configName = configValue.getName();
            Class valueType = configValue.getType();
            if (input == null) {
               if (configName.equals("Enabled") && instance instanceof Module module) {
                  module.setEnabled((Boolean)configValue.getDefaultValue());
                  continue;
               }

               configValue.registerWithParent();
               if (wrappedInput) {
                  break;
               }
               continue;
            }

            JsonElement configElement = input.get(configName);
            if (configElement != null) {
               if (valueType.isAssignableFrom(Boolean.class)) {
                  if (configName.equals("Enabled") && instance instanceof Module module2) {
                     module2.setEnabled(configElement.getAsBoolean());
                  } else {
                     Boolean booleanValue = configElement.getAsBoolean();
                     configValue.setValue(booleanValue);
                  }
               } else if (valueType.isAssignableFrom(Character.class)) {
                  Character characterValue = configElement.getAsCharacter();
                  configValue.setValue(characterValue);
               } else if (valueType.isAssignableFrom(Short.class)) {
                  Short shortValue = configElement.getAsShort();
                  configValue.setValue(shortValue);
               } else if (valueType.isAssignableFrom(Byte.class)) {
                  Byte byteValue = configElement.getAsByte();
                  configValue.setValue(byteValue);
               } else if (valueType.isAssignableFrom(Integer.class)) {
                  Integer integerValue = configElement.getAsInt();
                  configValue.setValue(integerValue);
               } else if (valueType.isAssignableFrom(Float.class)) {
                  Float floatValue = configElement.getAsFloat();
                  configValue.setValue(floatValue);
               } else if (valueType.isAssignableFrom(Long.class)) {
                  Long longValue = configElement.getAsLong();
                  configValue.setValue(longValue);
               } else if (valueType.isAssignableFrom(Double.class)) {
                  Double doubleValue = configElement.getAsDouble();
                  configValue.setValue(doubleValue);
               } else if (valueType.isAssignableFrom(String.class)) {
                  configValue.setValue(configElement.getAsString());
               } else if (valueType.isAssignableFrom(HudPosition.class)) {
                  JsonObject positionObject = configElement.getAsJsonObject();
                  HudPosition position = (HudPosition)configValue.getValue();
                  float offsetX = positionObject.get("x").getAsFloat();
                  float offsetY = positionObject.get("y").getAsFloat();
                  position = new HudPosition(position.getOwner(), offsetX, offsetY, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight());
                  int anchorIndex = Integer.parseInt(positionObject.get("anchor").getAsString());
                  position.anchor = HudPosition.ScreenAnchor.values()[anchorIndex];
                  configValue.setValue(position);
               }
            }
         } else if (entryValue instanceof Option setting) {
            String settingName = setting.getLabel();
            if (input == null) {
               if (entryValue instanceof HudSetting) {
                  readFromJson(null, setting.getValue());
               } else if (entryValue instanceof ObjectSetting) {
                  Object defaultNestedValue = setting.getValue();
                  if (!(defaultNestedValue instanceof GuiPage)) {
                     readFromJson(null, setting.getValue());
                  }
               } else {
                  setting.resetToDefault();
               }
               if (wrappedInput) {
                  break;
               }
               continue;
            }

            JsonElement settingElement = input.get(settingName);
            if (settingElement != null) {
               if (entryValue instanceof HudSetting) {
                  readFromJson(settingElement.getAsJsonObject(), setting.getValue());
               } else if (entryValue instanceof ObjectSetting) {
                  Object nestedValue = setting.getValue();
                  if (!(nestedValue instanceof GuiPage)) {
                     readFromJson(settingElement.getAsJsonObject(), setting.getValue());
                  }
               } else {
                  switch (setting.widgetType()) {
                     case SWITCH:
                     case CHECKBOX:
                     case DUAL_OPTION:
                        setting.setValue(settingElement.getAsBoolean());
                        break;
                     case TEXT:
                        setting.setValue(settingElement.getAsString());
                        break;
                     case SLIDER:
                     case NUMBER:
                        setting.setValue(settingElement.getAsNumber());
                        break;
                     case COLOR:
                        JsonObject colorObject = settingElement.getAsJsonObject();
                        JsonArray hsba = colorObject.get("hsba").getAsJsonArray();
                        JsonPrimitive chromaPeriod = colorObject.get("dataBit").getAsJsonPrimitive();
                        OneColor color = new OneColor(
                           hsba.get(0).getAsNumber().intValue(),
                           hsba.get(1).getAsNumber().intValue(),
                           hsba.get(2).getAsNumber().intValue(),
                           hsba.get(3).getAsNumber().intValue(),
                           colorKey,
                           chromaPeriod.getAsInt()
                        );
                        setting.setValue(color);
                        break;
                     case DROPDOWN:
                        setting.setValue(settingElement.getAsNumber().intValue());
                        break;
                     case KEYBIND:
                        Option keybindSetting = setting;
                        ((Keybind)setting.value).keys.clear();
                        JsonObject keybindObject = settingElement.getAsJsonObject();
                        JsonArray keyCodes = keybindObject.get("keyBinds").getAsJsonArray();
                        int[] keys = new int[keyCodes.size()];

                        for (int keyIndex = 0; keyIndex < keyCodes.size(); keyIndex++) {
                           keys[keyIndex] = keyCodes.get(keyIndex).getAsNumber().intValue();
                        }

                        for (int keyCode : keys) {
                           ((Keybind)keybindSetting.value).keys.add(keyCode);
                        }

                        if (keybindSetting.option != null) {
                           keybindSetting.option.fireChangeListeners();
                        }
                  }
               }
            }
         }

         if (wrappedInput) {
            break;
         }
      }
   }

   public Configurable(ModuleDescriptor descriptor) {
      this(descriptor, false);
   }

   public void reloadSelf() {
      this.logger.trace("Reinitializing config for {}...", this.descriptor.name);
      if (this instanceof Module module) {
         try {
            Southside.INSTANCE.getModuleManager().loadModulesFromFile(List.of(module));
         } catch (IOException ioException) {
            ioException.printStackTrace();
         }
      } else {
         this.queueConfigReload();
      }
   }

   public static Boolean boxBooleanValue(boolean value) {
      return value;
   }

   public final void addOptionChangeListener(String optionName, Runnable listener) {
      if (this.optionsByName.containsKey(optionName)) {
         this.optionsByName.get(optionName).addChangeListener(listener);
      }
   }

   public final void sx() {
   }

   public final void hideIf(String optionName, Supplier<Boolean> condition) {
      if (this.optionsByName.containsKey(optionName)) {
         this.optionsByName.get(optionName).addHideCondition(condition);
      }
   }

   public Boolean getBooleanOption(String optionName) {
      try {
         return (Boolean)this.optionsByName.get(optionName).readFieldValue();
      } catch (IllegalAccessException illegalAccessException) {
         return true;
      }
   }

   @Experimental
   @Contract("null -> null")
   public static ModuleDescriptor markConfigForReload(ModuleDescriptor descriptor) {
      if (descriptor == null) {
         return null;
      } else if (ConfigReloadScheduler.trackedModules.contains(descriptor)) {
         return descriptor;
      } else {
         ConfigReloadScheduler.trackedModules.add(descriptor);
         ConfigReloadScheduler.reorderConfigs();
         return null;
      }
   }

   public GsonBuilder configureGson(GsonBuilder gsonBuilder) {
      return gsonBuilder.excludeFieldsWithModifiers(128).setPrettyPrinting();
   }

   @Deprecated
   public final void addDeprecatedEnabledCondition(String optionName, boolean conditionValue) {
      if (this.optionsByName.containsKey(optionName)) {
         this.optionsByName.get(optionName).addHideCondition(() -> boxBoolean(conditionValue));
      }
   }

   public final void addSmartOpeningCondition(String optionName, Supplier<Boolean> condition) {
      if (this.optionsByName.containsKey(optionName)) {
         BasicOption option = this.optionsByName.get(optionName);
         option.putCondition("Smart Opening Behavior", condition);
      }
   }

   public final void addOptionDependsOnOption(String optionName, String dependencyName) {
      if (this.optionsByName.containsKey(optionName) && this.optionsByName.containsKey(dependencyName)) {
         BasicOption dependency = this.optionsByName.get(dependencyName);
         this.optionsByName.get(optionName).putCondition(dependency.displayName, () -> readOptionBoolean(dependency));
      }
   }

   public void attachToDescriptor() {
      this.descriptor.configurable = this;
   }

   public static class EnabledToggle extends ConfigValue<Boolean> {
      public final Configurable configurable;

      public static void notifyListener(Boolean enabled, Consumer listener) {
         listener.accept(enabled);
      }

      EnabledToggle(Configurable configurable, String name, Boolean initialValue) {
         super(name, initialValue);
         this.configurable = configurable;
      }

      public void setValue(Boolean enabled) {
         super.setValue(enabled);
         this.configurable.enabledListeners.forEach(listener -> notifyListener(enabled, listener));
      }
   }

   public class HudOptionList extends ArrayList<BasicOption> {
      public final HudSetting hudSetting;

      HudOptionList(HudSetting hudSetting) {
         this.hudSetting = hudSetting;
         this.add(new StringOption(null, null, this.hudSetting.getLabel(), this.hudSetting.category(), this.hudSetting.group(), 2));
      }
   }
}
