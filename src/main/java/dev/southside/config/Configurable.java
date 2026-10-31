package dev.southside.config;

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
import dev.southside.setting.Setting;
import dev.southside.util.KeybindManager;
import dev.southside.util.WindowUtil;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import lombok.SneakyThrows;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.ApiStatus.Experimental;

public class Configurable {
   public final transient HashMap<String, Option> optionsByName = new HashMap<>();
   public final transient Gson sharedGson = this.configureGson(new GsonBuilder()).create();
   public final transient List<Consumer<Boolean>> enabledListeners = new ArrayList<>();
   public transient ModuleDescriptor descriptor;
   public ConfigValue<Boolean> enabledToggle = new Configurable.EnabledToggle(this, "Enabled", false);
   public final boolean flag;
   public final transient Logger logger;
   public static boolean flag2 = true;

   public static Boolean boxBoolean(boolean flag) {
      return flag;
   }

   public void openSettingsScreen() {
      if (this.descriptor != null) {
         ScreenManager.openScreen(new ClickGuiScreen(new CategoryPage(this.descriptor.settings)));
      }
   }

   public boolean sf$p() {
      return true;
   }

   public void load(JsonObject jsonObject) {
      this.logger.trace("Loading config for {}...", this.descriptor.name);

      try {
         JsonObject asJsonObject = jsonObject.getAsJsonObject(this.descriptor.name);
         readFromJson(15670701003235L, asJsonObject, this);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public Configurable(ModuleDescriptor moduleDescriptor, boolean flag, boolean flag2) {
      this.descriptor = moduleDescriptor;
      ConfigValue enabledToggle = this.enabledToggle;
      Boolean booleanValue = flag;
      enabledToggle.setValue(booleanValue);
      this.flag = flag2;
      this.logger = LogManager.getLogger(this.getClass());
   }

   public final ArrayList buildOptionList(
      ArrayList arrayList, Object obj, long l, Class clazz, ModuleSettings moduleSettings, ModuleDescriptor moduleDescriptor, boolean flag, Object... objs
   ) {
      this.optionsByName.clear();
      Category.getConfigurables();
      this.logger.trace("Generating option list for {}... (targetting={})", moduleDescriptor.name, clazz.getName());
      Class superclass = clazz.getSuperclass();
      if (superclass != Object.class) {
         arrayList.addAll(this.buildOptionList(new ArrayList(), obj, 0L, superclass, moduleSettings, moduleDescriptor, flag, objs));
      }

      for (Field field : clazz.getDeclaredFields()) {
         boolean flag2 = Modifier.isStatic(field.getModifiers());
         Field field2;
         Object obj2;
         if (!flag2) {
            obj2 = obj;
            field2 = field;
         } else {
            obj2 = null;
            field2 = field;
         }

         if (!field2.canAccess(obj2)) {
            field.setAccessible(true);
         }

         Object obj3;
         try {
            Field field3;
            Object obj4;
            if (!flag2) {
               obj4 = obj;
               field3 = field;
            } else {
               obj4 = null;
               field3 = field;
            }

            obj3 = field3.get(obj4);
         } catch (IllegalAccessException illegalAccessException) {
            illegalAccessException.printStackTrace();
            continue;
         }

         if (obj3 instanceof Setting setting) {
            if (obj3 instanceof HudSetting hudSetting) {
               ((HudPosition)hudSetting.getValue().positionSetting.getValue()).setOwner(hudSetting.getValue());
               hudSetting.getValue().setConfigurable(this);
               HudManager.elements.put(hudSetting, hudSetting.getValue());
               ArrayList arrayList2 = this.buildOptionList(
                  new Configurable.HudOptionList(hudSetting), hudSetting.getValue(), 0L, hudSetting.getValue().getClass(), moduleSettings, moduleDescriptor, flag, hudSetting.category(), hudSetting.group()
               );
               HudManager.options.addAll(arrayList2);
               if (hudSetting.getValue() instanceof BackgroundHudElement backgroundHudElement) {
                  BackgroundHudElement backgroundHudElement2 = backgroundHudElement;

                  try {
                     if (backgroundHudElement2.xPadding.getValue().floatValue() > 10.0F) {
                        backgroundHudElement2.xPadding.setValue(Float.valueOf(5.0F));
                     }

                     if (backgroundHudElement2.yPadding.getValue().floatValue() > 10.0F) {
                        backgroundHudElement2.yPadding.setValue(Float.valueOf(5.0F));
                     }
                  } catch (Exception exception) {
                     exception.printStackTrace();
                  }
               }

               OptionFactory.getOrCreateOptionGroup(moduleSettings, setting.category(), setting.group()).options.addAll(arrayList2);
            } else if (obj3 instanceof ObjectSetting objectSetting) {
               OptionGroup optionGroup = OptionFactory.getOrCreateOptionGroup(moduleSettings, objectSetting.category(), objectSetting.group());
               Object obj5 = objectSetting.getValue();
               if (obj5 != null) {
                  ObjectSettingEntry objectSettingEntry;
                  if (obj5 instanceof GuiPage) {
                     objectSettingEntry = new ObjectSettingEntry(field, obj, objectSetting.getName(), objectSetting.getDescription(), objectSetting.category(), objectSetting.group(), (GuiPage)obj5);
                  } else {
                     ModuleSettings moduleSettings2 = new ModuleSettings(objectSetting.getName(), moduleDescriptor);
                     this.buildOptionsFor(obj5, moduleSettings2, moduleDescriptor, flag);
                     objectSettingEntry = new ObjectSettingEntry(field, obj, objectSetting.getName(), objectSetting.getDescription(), objectSetting.category(), objectSetting.group(), moduleSettings2);
                  }

                  if (objectSetting.getPlacement() == OptionPlacement.TOP) {
                     optionGroup.topEntries.add(objectSettingEntry);
                  } else {
                     optionGroup.bottomEntries.add(objectSettingEntry);
                  }
               }
            } else {
               Option option2;
               if (objs.length == 2) {
                  option2 = OptionFactory.createOptionForSetting(setting, (String)objs[0], (String)objs[1]);
                  this.optionsByName.put(setting.getName(), option2);
               } else {
                  option2 = OptionFactory.registerOption(moduleSettings, setting);
                  this.optionsByName.put(setting.getName(), option2);
               }

               arrayList.add(option2);
            }
         }
      }

      this.logger.trace("Finished generating option list for {} (targetting={})", moduleDescriptor.name, clazz.getName());
      return arrayList;
   }

   public boolean isEnabled() {
      return (Boolean)this.enabledToggle.getValue();
   }

   @Deprecated
   public final void addFixedVisibilityCondition(String str, boolean flag) {
      if (this.optionsByName.containsKey(str)) {
         this.optionsByName.get(str).addAnonymousCondition(() -> boxBooleanValue(flag));
      }
   }

   public void setEnabledSilently(boolean flag) {
      ConfigValue enabledToggle = this.enabledToggle;
      Boolean booleanValue = flag;
      enabledToggle.setValue(booleanValue);
   }

   public final ArrayList buildOptionsFor(Object obj, ModuleSettings moduleSettings, ModuleDescriptor moduleDescriptor, boolean flag) {
      return this.buildOptionList(new ArrayList(), obj, 18743275535048L, obj.getClass(), moduleSettings, moduleDescriptor, flag);
   }

   public JsonObject save() {
      this.logger.trace("Saving config for {}...", this.descriptor.name);
      JsonObject jsonObject = new JsonObject();

      try {
         writeToJson(jsonObject, this);
      } catch (Exception exception) {
         exception.printStackTrace();
      }

      return jsonObject;
   }

   public void queueConfigReload() {
      ConfigReloadScheduler.trackedModules.add(this.descriptor);
   }

   public final void bindKeybindCallback(Keybind keybind, Runnable runnable) {
      Field field = null;
      Object obj = null;
      Category.getConfigurables();

      for (Option option : this.optionsByName.values()) {
         if (option instanceof KeybindOption) {
            try {
               Field field2 = option.getField();
               Keybind fieldValue = (Keybind)option.readFieldValue();
               if (fieldValue == keybind) {
                  field = field2;
                  obj = option.getBoundObject();
                  break;
               }
            } catch (IllegalAccessException illegalAccessException) {
            }
         }
      }

      keybind.setAction(runnable);
      KeybindManager.instance.register(field, obj, keybind);
   }

   @SneakyThrows
   public static JsonObject writeToJson(JsonObject jsonObject, Object obj) throws Exception {
      ArrayList<Field> fields = new ArrayList<>(Arrays.stream(obj.getClass().getFields()).toList());
      fields.addAll(Arrays.stream(obj.getClass().getDeclaredFields()).toList());

      for (Field field : fields) {
         boolean flag = false;
         Object obj2;
         if (!(obj instanceof ConfigValue) && !(obj instanceof Setting)) {
            boolean flag2 = Modifier.isStatic(field.getModifiers());
            if (Modifier.isTransient(field.getModifiers())) {
               continue;
            }

            Field field2;
            Object obj3;
            if (!flag2) {
               obj3 = obj;
               field2 = field;
            } else {
               obj3 = null;
               field2 = field;
            }

            if (!field2.canAccess(obj3)) {
               field.setAccessible(true);
            }

            Field field3;
            Object obj4;
            if (!flag2) {
               obj4 = obj;
               field3 = field;
            } else {
               obj4 = null;
               field3 = field;
            }

            obj2 = field3.get(obj4);
         } else {
            obj2 = obj;
            flag = true;
         }

         if (obj2 instanceof ConfigValue configValue) {
            String str = configValue.getName();
            Class type = configValue.getType();
            Object obj5 = configValue.getValue();
            if (obj5 != null) {
               if (type.isAssignableFrom(Boolean.class)) {
                  jsonObject.addProperty(str, (Boolean)obj5);
               } else if (type.isAssignableFrom(Character.class)) {
                  jsonObject.addProperty(str, (Character)obj5);
               } else if (type.isAssignableFrom(Short.class)) {
                  jsonObject.addProperty(str, (Short)obj5);
               } else if (type.isAssignableFrom(Byte.class)) {
                  jsonObject.addProperty(str, (Byte)obj5);
               } else if (type.isAssignableFrom(Integer.class)) {
                  jsonObject.addProperty(str, (Integer)obj5);
               } else if (type.isAssignableFrom(Float.class)) {
                  jsonObject.addProperty(str, (Float)obj5);
               } else if (type.isAssignableFrom(Long.class)) {
                  jsonObject.addProperty(str, (Long)obj5);
               } else if (type.isAssignableFrom(Double.class)) {
                  jsonObject.addProperty(str, (Double)obj5);
               } else if (type.isAssignableFrom(String.class)) {
                  jsonObject.addProperty(str, (String)obj5);
               } else if (type.isAssignableFrom(HudPosition.class)) {
                  HudPosition hudPosition = (HudPosition)obj5;
                  JsonObject jsonObject2 = new JsonObject();
                  jsonObject2.addProperty("anchor", String.valueOf(hudPosition.anchor.ordinal()));
                  jsonObject2.addProperty("x", hudPosition.anchorOffsetX);
                  jsonObject2.addProperty("y", hudPosition.anchorOffsetY);
                  jsonObject.add(str, jsonObject2);
               }
            }
         } else if (obj2 instanceof Setting setting) {
            String str2 = setting.getName();
            Object obj6 = setting.getValue();
            if (obj6 != null) {
               if (obj2 instanceof HudSetting) {
                  jsonObject.add(str2, writeToJson(new JsonObject(), obj6));
               } else if (obj2 instanceof ObjectSetting) {
                  Object obj7 = setting.getValue();
                  if (!(obj7 instanceof GuiPage)) {
                     jsonObject.add(str2, writeToJson(new JsonObject(), obj6));
                  }
               } else {
                  switch (setting.widgetType()) {
                     case SWITCH:
                     case CHECKBOX:
                     case DUAL_OPTION:
                        jsonObject.addProperty(str2, (Boolean)obj6);
                        break;
                     case TEXT:
                        jsonObject.addProperty(str2, (String)obj6);
                        break;
                     case SLIDER:
                     case NUMBER:
                        jsonObject.addProperty(str2, (Number)obj6);
                        break;
                     case COLOR:
                        OneColor oneColor = (OneColor)obj6;
                        JsonObject jsonObject3 = new JsonObject();
                        JsonArray jsonArray = new JsonArray();

                        for (short s : oneColor.shortValueArray) {
                           jsonArray.add(s);
                        }

                        jsonObject3.add("hsba", jsonArray);
                        jsonObject3.addProperty("dataBit", oneColor.chromaPeriodMillis);
                        jsonObject.add(str2, jsonObject3);
                        break;
                     case DROPDOWN:
                        jsonObject.addProperty(str2, (Integer)obj6);
                        break;
                     case KEYBIND:
                        Keybind keybind = (Keybind)obj6;
                        JsonObject jsonObject4 = new JsonObject();
                        JsonArray jsonArray2 = new JsonArray();

                        for (Integer integer : keybind.keys) {
                           jsonArray2.add(integer);
                        }

                        jsonObject4.add("keyBinds", jsonArray2);
                        jsonObject.add(str2, jsonObject4);
                  }
               }
            }
         }

         if (flag) {
            break;
         }
      }

      return jsonObject;
   }

   public static void setGlobalFlag(boolean flag) {
      flag2 = flag;
   }

   public final void addDeprecatedVisibilityCondition(String str, Supplier<Boolean> supplier) {
      if (this.optionsByName.containsKey(str)) {
         this.optionsByName.get(str).addAnonymousCondition(supplier);
      }
   }

   public void addEnabledListener(Consumer consumer) {
      this.enabledListeners.add(consumer);
   }

   public static Boolean readOptionBoolean(Option option) {
      try {
         return (Boolean)option.readFieldValue();
      } catch (IllegalAccessException illegalAccessException) {
         return true;
      }
   }

   public void saveSingleConfig() {
      long l = 0L ^ 21025781248691L;

      try {
         readFromJson(l, null, this);
      } catch (Exception exception) {
         exception.printStackTrace();
      }
   }

   public final void addOptionEnabledCondition(String str, String str2) {
      if (this.optionsByName.containsKey(str) && this.optionsByName.containsKey(str2)) {
         this.optionsByName.get(str).addShowCondition(() -> this.getBooleanOption(str2));
      }
   }

   public Configurable(ModuleDescriptor moduleDescriptor, boolean flag) {
      this(moduleDescriptor, flag, true);
   }

   @SneakyThrows
   public static void readFromJson(long l, JsonObject jsonObject, Object obj) throws Exception {
      long l2 = 0L;
      l2 = 10885160504977L ^ l2;
      long l3 = l2 ^ 52619072593634L;
      long l4 = l2 ^ 10885160504977L;
      long l5 = l2 ^ 119334937675851L;
      ArrayList<Field> fields = new ArrayList<>(Arrays.stream(obj.getClass().getFields()).toList());
      fields.addAll(Arrays.stream(obj.getClass().getDeclaredFields()).toList());

      for (Field field : fields) {
         boolean flag = false;
         Object obj2;
         if (!(obj instanceof ConfigValue) && !(obj instanceof Setting)) {
            boolean flag2 = Modifier.isStatic(field.getModifiers());
            Field field2;
            Object obj3;
            if (!flag2) {
               obj3 = obj;
               field2 = field;
            } else {
               obj3 = null;
               field2 = field;
            }

            if (!field2.canAccess(obj3) || Modifier.isTransient(field.getModifiers())) {
               field.setAccessible(true);
            }

            Field field3;
            Object obj4;
            if (!flag2) {
               obj4 = obj;
               field3 = field;
            } else {
               obj4 = null;
               field3 = field;
            }

            obj2 = field3.get(obj4);
         } else {
            obj2 = obj;
            flag = true;
         }

         if (obj2 instanceof ConfigValue configValue) {
            String str = configValue.getName();
            Class type = configValue.getType();
            if (jsonObject == null) {
               if (str.equals("Enabled") && obj instanceof Module module) {
                  module.setEnabledSilently((Boolean)configValue.getDefaultValue());
                  continue;
               }

               configValue.registerWithParent();
               continue;
            }

            JsonElement jsonElement = jsonObject.get(str);
            if (jsonElement != null) {
               if (type.isAssignableFrom(Boolean.class)) {
                  if (str.equals("Enabled") && obj instanceof Module module2) {
                     module2.setEnabledSilently(jsonElement.getAsBoolean());
                  } else {
                     Boolean asBoolean = jsonElement.getAsBoolean();
                     configValue.setValue(asBoolean);
                  }
               } else if (type.isAssignableFrom(Character.class)) {
                  Character asCharacter = jsonElement.getAsCharacter();
                  configValue.setValue(asCharacter);
               } else if (type.isAssignableFrom(Short.class)) {
                  Short asShort = jsonElement.getAsShort();
                  configValue.setValue(asShort);
               } else if (type.isAssignableFrom(Byte.class)) {
                  Byte asByte = jsonElement.getAsByte();
                  configValue.setValue(asByte);
               } else if (type.isAssignableFrom(Integer.class)) {
                  Integer asInt = jsonElement.getAsInt();
                  configValue.setValue(asInt);
               } else if (type.isAssignableFrom(Float.class)) {
                  Float asFloat = jsonElement.getAsFloat();
                  configValue.setValue(asFloat);
               } else if (type.isAssignableFrom(Long.class)) {
                  Long asLong = jsonElement.getAsLong();
                  configValue.setValue(asLong);
               } else if (type.isAssignableFrom(Double.class)) {
                  Double asDouble = jsonElement.getAsDouble();
                  configValue.setValue(asDouble);
               } else if (type.isAssignableFrom(String.class)) {
                  configValue.setValue(jsonElement.getAsString());
               } else if (type.isAssignableFrom(HudPosition.class)) {
                  JsonObject asJsonObject = jsonElement.getAsJsonObject();
                  HudPosition hudPosition = (HudPosition)configValue.getValue();
                  float asFloat2 = asJsonObject.get("x").getAsFloat();
                  float asFloat3 = asJsonObject.get("y").getAsFloat();
                  hudPosition = new HudPosition(l3, hudPosition.getOwner(), asFloat2, asFloat3, (float)WindowUtil.getScaledWidth(), (float)WindowUtil.getScaledHeight());
                  int n = Integer.parseInt(asJsonObject.get("anchor").getAsString());
                  hudPosition.anchor = HudPosition.ScreenAnchor.values()[n];
                  configValue.setValue(hudPosition);
               }
            }
         } else if (obj2 instanceof Setting setting) {
            String str2 = setting.getName();
            if (jsonObject == null) {
               if (obj2 instanceof HudSetting) {
                  readFromJson(l4, null, setting.getValue());
               } else if (obj2 instanceof ObjectSetting) {
                  Object obj5 = setting.getValue();
                  if (!(obj5 instanceof GuiPage)) {
                     readFromJson(l4, null, setting.getValue());
                  }
               } else {
                  setting.resetToDefault();
               }
               continue;
            }

            JsonElement jsonElement2 = jsonObject.get(str2);
            if (jsonElement2 != null) {
               if (obj2 instanceof HudSetting) {
                  readFromJson(l4, jsonElement2.getAsJsonObject(), setting.getValue());
               } else if (obj2 instanceof ObjectSetting) {
                  Object obj6 = setting.getValue();
                  if (!(obj6 instanceof GuiPage)) {
                     readFromJson(l4, jsonElement2.getAsJsonObject(), setting.getValue());
                  }
               } else {
                  switch (setting.widgetType()) {
                     case SWITCH:
                     case CHECKBOX:
                     case DUAL_OPTION:
                        setting.setValue(jsonElement2.getAsBoolean());
                        break;
                     case TEXT:
                        setting.setValue(jsonElement2.getAsString());
                        break;
                     case SLIDER:
                     case NUMBER:
                        setting.setValue(jsonElement2.getAsNumber());
                        break;
                     case COLOR:
                        JsonObject asJsonObject2 = jsonElement2.getAsJsonObject();
                        JsonArray asJsonArray = asJsonObject2.get("hsba").getAsJsonArray();
                        JsonPrimitive asJsonPrimitive = asJsonObject2.get("dataBit").getAsJsonPrimitive();
                        OneColor oneColor = new OneColor(
                           asJsonArray.get(0).getAsNumber().intValue(),
                           asJsonArray.get(1).getAsNumber().intValue(),
                           asJsonArray.get(2).getAsNumber().intValue(),
                           asJsonArray.get(3).getAsNumber().intValue(),
                           l5,
                           asJsonPrimitive.getAsInt()
                        );
                        setting.setValue(oneColor);
                        break;
                     case DROPDOWN:
                        setting.setValue(jsonElement2.getAsNumber().intValue());
                        break;
                     case KEYBIND:
                        Setting setting2 = setting;
                        ((Keybind)setting.value).keys.clear();
                        JsonObject asJsonObject3 = jsonElement2.getAsJsonObject();
                        JsonArray asJsonArray2 = asJsonObject3.get("keyBinds").getAsJsonArray();
                        int[] ns = new int[asJsonArray2.size()];

                        for (int i = 0; i < asJsonArray2.size(); i++) {
                           ns[i] = asJsonArray2.get(i).getAsNumber().intValue();
                        }

                        for (int n2 : ns) {
                           ((Keybind)setting2.value).keys.add(n2);
                        }

                        if (setting2.option != null) {
                           setting2.option.fireChangeListeners();
                        }
                  }
               }
            }
         }

         if (flag) {
            break;
         }
      }
   }

   public Configurable(ModuleDescriptor moduleDescriptor) {
      this(moduleDescriptor, false);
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

   public static Boolean boxBooleanValue(boolean flag) {
      return flag;
   }

   public final void addOptionChangeListener(String str, Runnable runnable) {
      if (this.optionsByName.containsKey(str)) {
         this.optionsByName.get(str).addChangeListener(runnable);
      }
   }

   public final void sx() {
   }

   public final void addOptionVisibilitySupplier(long l, String str, Supplier<Boolean> supplier) {
      if (this.optionsByName.containsKey(str)) {
         this.optionsByName.get(str).addShowCondition(supplier);
      }
   }

   public Boolean getBooleanOption(String str) {
      try {
         return (Boolean)this.optionsByName.get(str).readFieldValue();
      } catch (IllegalAccessException illegalAccessException) {
         return true;
      }
   }

   @Experimental
   @Contract("null -> null")
   public static ModuleDescriptor markConfigForReload(ModuleDescriptor moduleDescriptor) {
      if (moduleDescriptor == null) {
         return null;
      } else if (ConfigReloadScheduler.trackedModules.contains(moduleDescriptor)) {
         return moduleDescriptor;
      } else {
         ConfigReloadScheduler.trackedModules.add(moduleDescriptor);
         ConfigReloadScheduler.reorderConfigs();
         return null;
      }
   }

   public GsonBuilder configureGson(GsonBuilder gsonBuilder) {
      return gsonBuilder.excludeFieldsWithModifiers(128).setPrettyPrinting();
   }

   @Deprecated
   public final void addDeprecatedEnabledCondition(String str, boolean flag) {
      if (this.optionsByName.containsKey(str)) {
         this.optionsByName.get(str).addShowCondition(() -> boxBoolean(flag));
      }
   }

   public final void addTooltipConditionFromArgs(Object[] objs) {
      String str = (String)objs[0];
      String str2 = "Smart Opening Behavior";
      Supplier<Boolean> booleans = (Supplier<Boolean>)objs[3];
      if (this.optionsByName.containsKey(str)) {
         Option option = this.optionsByName.get(str);
         option.putCondition(str2, booleans);
      }
   }

   public final void addOptionDependsOnOption(long l, String str, String str2) {
      if (this.optionsByName.containsKey(str) && this.optionsByName.containsKey(str2)) {
         Option option = this.optionsByName.get(str2);
         this.optionsByName.get(str).putCondition(option.displayName, () -> readOptionBoolean(option));
      }
   }

   public void attachToDescriptor() {
      this.descriptor.configurable = this;
   }

   public static class EnabledToggle extends ConfigValue<Boolean> {
      public final Configurable configurable;

      public static void notifyListener(Boolean booleanValue, Consumer consumer) {
         consumer.accept(booleanValue);
      }

      EnabledToggle(Configurable configurable, String str, Boolean booleanValue) {
         super(str, (0L << 16 | (long)0 << 48 >>> 48) ^ 137010170315223L ^ 55066026404743L, booleanValue);
         this.configurable = configurable;
      }

      public void setValue(Boolean booleanValue) {
         super.setValue(booleanValue);
         this.configurable.enabledListeners.forEach(var1x -> notifyListener(booleanValue, var1x));
      }
   }

   public class HudOptionList extends ArrayList<Option> {
      public final HudSetting hudSetting;

      HudOptionList(HudSetting hudSetting) {
         this.hudSetting = hudSetting;
         this.add(new StringOption(null, null, this.hudSetting.getName(), this.hudSetting.category(), this.hudSetting.group(), 2));
      }
   }
}
