package dev.southside.module;

import cc.polyfrost.oneconfig.config.options.impl.KeyBind;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import com.google.gson.JsonObject;
import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.config.JsonSerializable;
import dev.southside.module.impl.client.ClientSettings;
import dev.southside.module.impl.client.Notification;
import dev.southside.utils.ClientSounds;
import dev.southside.utils.ChatLogger;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.random.Random;
import org.jetbrains.annotations.NotNull;

public abstract class Module extends Configurable implements ChatLogger, JsonSerializable<Module>, Comparable<Module> {
   public KeyBind bind;
   public static MinecraftClient minecraftClient = MinecraftClient.getInstance();
   protected static final MinecraftClient mc = minecraftClient;
   public Runnable initPostRunnable;
   public boolean initialized = true;
   public Random random = Random.create();
   public Category category;
   public boolean enabledByDefault;
   public String name;
   public String description;
   public String infoText = "";
   public String nameKey;
   public boolean visible = true;

   public Module(Category category, String name, String description, int key, boolean enabledByDefault, boolean visible) {
      super(null);
      this.category = category;
      this.name = name;
      this.description = description;
      this.nameKey = name;
      Keybind keybind = new Keybind(new int[]{key});
      this.bind = new KeyBind("Bind", "", 1, keybind);
      this.enabledByDefault = enabledByDefault;
      this.visible = visible;
      this.descriptor = new ModuleDescriptor(this.nameKey, category);
   }

   public Module(Category category, String name, String description, int key, boolean enabledByDefault) {
      this(category, name, description, key, enabledByDefault, true);
   }

   public Module(Category category, String name, String description, int key) {
      this(category, name, description, key, false, true);
   }

   public Module(Category category, String name, String description, boolean enabledByDefault) {
      this(category, name, description, -1, enabledByDefault, true);
   }

   public Module(Category category, String name, String description) {
      this(category, name, description, -1, false, true);
   }

   public Module(Category category, String name, int key, boolean enabledByDefault) {
      this(category, name, "NONE", key, enabledByDefault, true);
   }

   public Module(Category category, String name, int key) {
      this(category, name, "NONE", key, false, true);
   }

   public Module(Category category, String name, boolean enabledByDefault) {
      this(category, name, "NONE", -1, enabledByDefault, true);
   }

   public Module(Category category, String name) {
      this(category, name, "NONE", -1, false, true);
   }

   @Override
   public void queueConfigReload() {
      super.queueConfigReload();
      this.bindKeybindCallback(this.bind.getValue(), this::toggleFromKeybind);
      this.bind.getDefaultValue().setAction(this.bind.getValue().getAction());
   }

   public void initPostRunnable() {
      if (this.initPostRunnable != null) {
         this.initPostRunnable.run();
      }
   }

   public void toggleFromKeybind() {
      if (minecraftClient.currentScreen == null) {
         this.setEnabled(!this.enabledToggle.getValue());
      }
   }

   public void toggle() {
      this.setEnabled(!this.enabledToggle.getValue());
   }

   @Override
   public void setEnabled(boolean enabled) {
      if (enabled == this.enabledToggle.getValue()) {
         return;
      }
      float volume = ClientSettings.soundVolume.getValue().floatValue();
      this.showToggleNotification(enabled);
      this.playToggleSound(enabled, volume);
      this.enabledToggle.setValue(enabled);
      if (enabled) {
         this.onEnable();
         if (this.enabledToggle.getValue()) {
            Southside.INSTANCE.getEventBus().subscribe(this);
         }
      } else {
         Southside.INSTANCE.getEventBus().unsubscribe(this);
         this.onDisable();
      }
   }

   public void setEnable(boolean enabled) {
      this.setEnabled(enabled);
   }

   private void showToggleNotification(boolean enabled) {
      String message = "Toggled " + this.nameKey + (enabled ? " on." : " off.");
      Notification.show("Module", message,
         enabled ? Notification.NotificationType.ENABLED : Notification.NotificationType.DISABLED);
   }

   private void playToggleSound(boolean enabled, float volume) {
      if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null) {
         return;
      }
      SoundEvent sound = switch (ClientSettings.soundStyle.getCurrentValue()) {
         case "Sigma" -> enabled ? ClientSounds.SIGMA_ENABLE : ClientSounds.SIGMA_DISABLE;
         case "Piano" -> enabled ? ClientSounds.PIANO_ENABLE : ClientSounds.PIANO_DISABLE;
         case "Default" -> enabled ? ClientSounds.DEFAULT_ENABLE : ClientSounds.DEFAULT_DISABLE;
         default -> null;
      };
      if (sound != null) {
         minecraftClient.world.playSound(minecraftClient.player, minecraftClient.player.getBlockPos(), sound, SoundCategory.BLOCKS, volume, 1.0F);
      }
   }

   public void onEnable() {
   }

   public void onDisable() {
   }

   public void linkMinMax(Slider minimum, Slider maximum) {
      this.addOptionChangeListener(minimum.getLabel(), () -> clampToMaximum(minimum, maximum));
      this.addOptionChangeListener(maximum.getLabel(), () -> clampToMinimum(maximum, minimum));
   }

   private static void clampToMaximum(Slider value, Slider maximum) {
      if (value.getValue().floatValue() > maximum.getValue().floatValue()) {
         value.setValue(maximum.getValue());
      }
   }

   private static void clampToMinimum(Slider value, Slider minimum) {
      if (value.getValue().floatValue() < minimum.getValue().floatValue()) {
         value.setValue(minimum.getValue());
      }
   }

   @Override
   public JsonObject serialize() {
      return this.save();
   }

   @Override
   public Module deserialize(JsonObject jsonObject) {
      if (jsonObject.has(this.descriptor.name)) {
         this.load(jsonObject);
      }
      ModuleDescriptor descriptor = this.descriptor;
      this.buildOptionsFor(this, this.descriptor.settings, descriptor);
      return this;
   }

   @Override
   public int compareTo(@NotNull Module module) {
      return this.nameKey.compareTo(module.nameKey);
   }

   public String getNameId() {
      return this.nameKey.toLowerCase().replace(' ', '-');
   }

   public int getRotationPriorityOffset() {
      return 0;
   }

   public int rotationPriority() {
      return this.getRotationPriorityOffset();
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public boolean isEnabledByDefault() {
      return this.enabledByDefault;
   }

   public Runnable getInitPostRunnable() {
      return this.initPostRunnable;
   }

   public KeyBind getBind() {
      return this.bind;
   }

   public String getDescription() {
      return this.description;
   }

   public Random getRandom() {
      return this.random;
   }

   public boolean isVisible() {
      return this.visible;
   }

   public void setVisible(boolean visible) {
      this.visible = visible;
   }

   public Category getCategory() {
      return this.category;
   }

   public String getName() {
      return this.nameKey;
   }

   public String getDisplayName() {
      return this.name;
   }

   public String getInfoText() {
      return this.infoText;
   }

   public void setSuffix(String infoText) {
      this.infoText = infoText;
   }
}
