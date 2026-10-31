package dev.southside.module;

import com.google.gson.JsonObject;
import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.config.JsonSerializable;
import dev.southside.config.ModuleSettings;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.client.Notification;
import dev.southside.setting.BindSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.setting.SettingCollector;
import dev.southside.util.ClientSounds;
import dev.southside.util.KeyedLogger;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.List;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.NotNull;

public abstract class Module extends Configurable implements KeyedLogger, JsonSerializable<Module>, Comparable<Module> {
   public BindSetting bind;
   public static MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static boolean enabled = true;
   public Runnable toggleCallback;
   public boolean initialized = true;
   public Random random = Random.create();
   public Category category;
   public boolean enabledByDefault;
   public String name;
   public String description;
   public String infoText = "";
   public String nameKey;
   public boolean visible = true;

   @Generated
   public boolean cja$p3() {
      return this.initialized;
   }

   public static void clampMinToMax(NumberSetting numberSetting, NumberSetting numberSetting2) {
      if (numberSetting.getValue().floatValue() < numberSetting2.getValue().floatValue()) {
         Object obj = numberSetting2.getValue();
         long l = 36882173571760L;
         Number number = (Number)obj;
         numberSetting.setValue(number);
      }
   }

   @Override
   public void queueConfigReload() {
      super.queueConfigReload();
      this.bindKeybindCallback(this.bind.getValue(), this::toggle);
      ((Keybind)this.bind.azj$p()).setAction(this.bind.getValue().getAction());
   }

   public Module(Category category, String str, int n, boolean flag) {
      this(category, str, "NONE", n, flag, true);
   }

   public void linkMinMax(NumberSetting numberSetting, NumberSetting numberSetting2) {
      this.addOptionChangeListener(numberSetting.getName(), () -> clampMaxToMin(numberSetting, numberSetting2));
      this.addOptionChangeListener(numberSetting2.getName(), () -> clampMinToMax(numberSetting2, numberSetting));
   }

   public void toggle() {
      if (minecraftClient.currentScreen == null) {
         Module module;
         boolean flag;
         if ((Boolean)this.enabledToggle.getValue()) {
            flag = false;
            module = this;
         } else {
            flag = true;
            module = this;
         }

         module.setEnabledSilently(flag);
      }
   }

   public void cja$p2() {
      boolean flag;
      if ((Boolean)this.enabledToggle.getValue()) {
         flag = false;
      } else {
         flag = true;
      }

      this.setEnabledSilently(flag);
   }

   @Generated
   public void setVisible(boolean flag) {
      this.visible = flag;
   }

   public void onEnable$k() {
   }

   public Module(Category category, String str) {
      this(category, str, "NONE", -1, false, true);
   }

   public List getSettings() {
      return SettingCollector.getSettings(81522871052511L, this.getClass(), this);
   }

   @Override
   public JsonObject deserialize() {
      return this.save();
   }

   public int getKey() {
      return 0;
   }

   @Generated
   public boolean isEnabledByDefault() {
      return this.enabledByDefault;
   }

   @Generated
   public Runnable getOnToggleCallback() {
      return this.toggleCallback;
   }

   public String getNameId() {
      return this.nameKey.toLowerCase().replaceAll(" ", "-");
   }

   public static void setGlobalFlag2(boolean flag) {
      enabled = flag;
   }

   @Generated
   public String cja$p() {
      return this.infoText;
   }

   public Module deserialize(JsonObject jsonObject) {
      boolean flag = jsonObject.has(this.descriptor.name);
      if (flag) {
         this.load(jsonObject);
      }

      ModuleSettings moduleSettings;
      ModuleDescriptor moduleDescriptor;
      boolean flag2;
      if (flag) {
         ModuleDescriptor descriptor = this.descriptor;
         ModuleSettings settings = this.descriptor.settings;
         flag2 = false;
         moduleDescriptor = descriptor;
         moduleSettings = settings;
      } else {
         flag2 = true;
         moduleDescriptor = this.descriptor;
         moduleSettings = this.descriptor.settings;
      }

      this.buildOptionsFor(this, moduleSettings, moduleDescriptor, flag2);
      return this;
   }

   public Module(Category category, String str, String str2, int n, boolean flag, boolean flag2) {
      super(null);
      boolean flag3 = true;
      this.category = category;
      this.name = str;
      this.description = str2;
      this.nameKey = str;
      int[] ns = new int[]{n};
      Keybind keybind = new Keybind(ns);
      this.bind = new BindSetting("Bind", "", 1, keybind);
      this.enabledByDefault = flag;
      this.visible = flag2;
      this.descriptor = new ModuleDescriptor(this.nameKey, category);
   }

   static {
      String[] strs = new String[]{
         "Default", "Piano", "Bind", "Toggled ", "NONE", "Sigma", "Sigma", "Piano", "Toggled ", "Module", "Default", "NONE", "Module", " off.", " on."
      };
   }

   public Module(Category category, String str, String str2, int n, boolean flag) {
      this(category, str, str2, n, flag, true);
   }

   @Generated
   public BindSetting getBind() {
      return this.bind;
   }

   public Module(Category category, String str, int n) {
      this(category, str, "NONE", n, false, true);
   }

   public void runCallbackAndRebuildOptions() {
      if (this.toggleCallback != null) {
         this.toggleCallback.run();
      }
   }

   @Override
   public void setEnabledSilently(boolean flag) {
      long l = 0L ^ 11169211665612L;
      long l2 = 0L ^ 72616676147178L;
      if (flag != (Boolean)this.enabledToggle.getValue()) {
         float f = ClientSettings.numberSetting.getValue().floatValue();
         if (flag) {
            String str = "Toggled " + this.nameKey + " on.";
            Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
            String str2 = "Module";
            String str3 = str;
            String str4 = str3;
            String str5 = str2;
            Notification.NotificationType notificationType2 = notificationType;
            long l3 = 43501816573690L ^ l;
            long l4 = l3 ^ 135259291667548L;
            if (minecraftClient.world != null || minecraftClient.currentScreen instanceof ComponentScreen) {
               double d = Notification.notification.keepTime.getValue().doubleValue();
               String str6 = str4;
               String str7 = str5;
               Notification.NotificationType notificationType3 = notificationType2;
               long l5 = 43501816573690L ^ l4;
               long l6 = l5 ^ 7130828396354L;
               long l7 = l5 ^ 64897601511024L;
               if (minecraftClient.world != null || minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(l7, (int)(d * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance = NotificationManager.instance;
                  Notification.NotificationType notificationType4 = notificationType3;

                  instance.show(str7, str6, switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), l6, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }

            boolean flag2;
            if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            if (!flag2) {
               String currentValue = ClientSettings.modeSetting.getCurrentValue();
               switch (currentValue) {
                  case "Sigma":
                     minecraftClient.world
                        .playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), ClientSounds.soundEvent, SoundCategory.BLOCKS, f, 1.0F);
                     break;
                  case "Piano":
                     minecraftClient.world
                        .playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), ClientSounds.soundEvent5, SoundCategory.BLOCKS, f, 1.0F);
                     break;
                  case "Default":
                     minecraftClient.world
                        .playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), ClientSounds.soundEvent3, SoundCategory.BLOCKS, f, 1.0F);
               }
            }

            this.enabledToggle.setValue(true);
            this.onEnable$k();
            Southside.INSTANCE.getEventBus().postArray(l2, this);
         } else {
            String str8 = "Toggled " + this.nameKey + " off.";
            Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
            String str9 = "Module";
            String str10 = str8;
            String str11 = str10;
            String str12 = str9;
            Notification.NotificationType notificationType6 = notificationType5;
            long l8 = 43501816573690L ^ l;
            long l9 = l8 ^ 135259291667548L;
            if (minecraftClient.world != null || minecraftClient.currentScreen instanceof ComponentScreen) {
               double d2 = Notification.notification.keepTime.getValue().doubleValue();
               String str13 = str11;
               String str14 = str12;
               Notification.NotificationType notificationType7 = notificationType6;
               long l10 = 43501816573690L ^ l9;
               long l11 = l10 ^ 7130828396354L;
               long l12 = l10 ^ 64897601511024L;
               if (minecraftClient.world != null || minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(l12, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance2 = NotificationManager.instance;
                  Notification.NotificationType notificationType8 = notificationType7;

                  instance2.show(str14, str13, switch (notificationType8) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d2 * 1000.0), l11, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
               }
            }

            boolean flag3;
            if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
               flag3 = false;
            } else {
               flag3 = true;
            }

            if (!flag3) {
               String currentValue2 = ClientSettings.modeSetting.getCurrentValue();
               switch (currentValue2) {
                  case "Sigma":
                     minecraftClient.world
                        .playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), ClientSounds.soundEvent2, SoundCategory.BLOCKS, f, 1.0F);
                     break;
                  case "Piano":
                     minecraftClient.world
                        .playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), ClientSounds.soundEvent6, SoundCategory.BLOCKS, f, 1.0F);
                     break;
                  case "Default":
                     minecraftClient.world
                        .playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), ClientSounds.soundEvent4, SoundCategory.BLOCKS, f, 1.0F);
               }
            }

            this.enabledToggle.setValue(false);
            Southside.INSTANCE.getEventBus().postEvent(this);
            this.onDisable();
         }
      }
   }

   public int getKeyIndex() {
      return this.getKey();
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   public Module(Category category, String str, String str2, boolean flag) {
      this(category, str, str2, -1, flag, true);
   }

   public Module(Category category, String str, String str2) {
      this(category, str, str2, -1, false, true);
   }

   @Generated
   public Random getRandom() {
      return this.random;
   }

   @Generated
   public boolean cjb$p() {
      return this.visible;
   }

   @Generated
   public Category getCategory() {
      return this.category;
   }

   public int compareTo(@NotNull Module module) {
      return this.nameKey.compareTo(module.nameKey);
   }

   @Generated
   public String getName() {
      return this.nameKey;
   }

   @Generated
   public String getDisplayName() {
      return this.name;
   }

   public Module(Category category, String str, boolean flag) {
      this(category, str, "NONE", -1, flag, true);
   }

   public static void clampMaxToMin(NumberSetting numberSetting, NumberSetting numberSetting2) {
      if (numberSetting.getValue().floatValue() > numberSetting2.getValue().floatValue()) {
         Object obj = numberSetting2.getValue();
         long l = 36882173571760L;
         Number number = (Number)obj;
         numberSetting.setValue(number);
      }
   }

   public Module(Category category, String str, String str2, int n) {
      this(category, str, str2, n, false, true);
   }

   public void onDisable() {
   }

   @Generated
   public void setInfoText(String str) {
      this.infoText = str;
   }
}
