package dev.southside.config;

import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.module.Keybind;
import cc.polyfrost.oneconfig.config.options.impl.KeyBind;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Button;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.utils.ClientPlatform;
import cc.polyfrost.oneconfig.utils.TickDelay;
import dev.southside.utils.render.BlurRenderer;

public class ClientPreferences extends JsonConfig {
   public static ClientPreferences instance;
   public KeyBind clickGUIKeybind;
   public Switch enableBlur;
   public Slider blurMaxRadius;
   public Slider blurFadeStep;
   public Slider blurSampleRate;
   public Switch useCustomGUIScale;
   public Switch useCustomNotificationScale;
   public Slider customGUIScale;
   public Slider customNotificationScale;
   public Dropdown openingBehavior;
   public Switch showOpeningPageAnimation;
   public Slider timeBeforeReset;
   public cc.polyfrost.oneconfig.config.options.impl.Number searchDistance;
   public Switch openingAnimation;
   public Switch closingAnimation;
   public Slider openingTime;
   public Dropdown openingType;
   public Switch showPageAnimations;
   public Slider pageAnimationDuration;
   public Switch toggleSwitchBounce;
   public Slider trackerResponseTime;
   public Button showFirstLaunchMessage;
   public static ConfigValue<Boolean> configLoaded = new ConfigValue<>("First Launch", true);
   public static transient boolean preferencesLoaded = false;

   public static void onBlurFadeStepChanged() {
      BlurRenderer.blurManager.setBlurScreen(ClientPlatform.getScreenManager().getScreen());
   }

   public Boolean isSmartResetEnabled() {
      boolean flag = this.openingBehavior.getValue() == 3;

      return flag;
   }

   public static void openClickGuiScreen() {
      ClientPlatform.getScreenManager().setScreen(ClickGuiScreen.getInstance());
   }

   public static void triggerOpeningAnimation() {
      if (instance.openingAnimation.getValue()) {
         ClickGuiScreen.instance.pendingOpening = true;
      }
   }

   public static void onEnableBlurChanged() {
      BlurRenderer.blurManager.setBlurScreen(ClientPlatform.getScreenManager().getScreen());
   }

   public void onResetPreferences() {
      configLoaded.setValue(true);
      preferencesLoaded = false;
      this.save();
   }

   public static void onBlurSampleRateChanged() {
      BlurRenderer.blurManager.setBlurScreen(ClientPlatform.getScreenManager().getScreen());
   }

   public ClientPreferences() {
      super("Preferences", "Preferences.json");
      int[] ns = new int[]{344};
      this.clickGUIKeybind = new ClientPreferences.ClickGuiKeybindSetting(
         this, "Click GUI Keybind", "Choose what key opens the OneConfig UI", new Keybind(ns)
      );
      this.enableBlur = new ClientPreferences.EnableBlurSetting(this, "Enable Blur", true);
      this.blurMaxRadius = new ClientPreferences.BlurMaxRadiusSetting(
         this, "Blur Max Radius", 1.0F, 50.0F, "Maximum blur radius. Higher values look stronger but cost more FPS.", false, 0.1F, 5.0F
      );
      this.blurFadeStep = new ClientPreferences.BlurFadeStepSetting(
         this, "Blur Fade Step", 0.01F, 2.0F, "Blur animation speed per frame. Higher values fade faster and are lighter on FPS.", false, 0.01F, 0.25F
      );
      this.blurSampleRate = new ClientPreferences.BlurSampleRateSetting(
         this,
         "Blur Sample Rate",
         1.0F,
         4.0F,
         "Reduces blur sampling density while keeping blur range. 1.0 is full quality; higher values improve FPS.",
         false,
         0.1F,
         1.0F
      );
      this.useCustomGUIScale = new ClientPreferences.CustomGuiScaleToggleSetting(this, "Use custom GUI scale", false);
      this.useCustomNotificationScale = new ClientPreferences.CustomNotificationScaleToggleSetting(this, "Use custom Notification scale", false);
      this.customGUIScale = new ClientPreferences.CustomGuiScaleSetting(this, "Custom GUI scale", 0.5F, 2.0F, "", false, 1.0F);
      this.customNotificationScale = new ClientPreferences.CustomNotificationScaleSetting(this, "Custom Notification scale", 0.5F, 2.0F, "", false, 1.0F);
      this.openingBehavior = new ClientPreferences.OpeningBehaviorSetting(
         this,
         "Opening Behavior",
         new String[]{"Mods", "Preferences", "Previous page", "Smart reset"},
         "Choose which page will show when you open OneConfig",
         3
      );
      this.showOpeningPageAnimation = new ClientPreferences.ShowOpeningPageAnimationSetting(
         this, "Show opening page animation", "Whether or not to show the page switch animation when opening OneConfig", false
      );
      this.timeBeforeReset = new ClientPreferences.TimeBeforeResetSetting(
         this, "Time before reset", 5.0F, 60.0F, "How much time (in seconds) before opening back to the \"Mods\" page", false, 15
      );
      this.searchDistance = new ClientPreferences.SearchDistanceSetting(
         this, "Search Distance", 0.0F, 10.0F, "The maximum Levenshtein distance to search for similar config names", 2
      );
      this.openingAnimation = new ClientPreferences.OpeningAnimationSetting(this, "Opening Animation", "Plays an animation when opening the GUI", true);
      this.closingAnimation = new ClientPreferences.ClosingAnimationSetting(this, "Closing Animation", "Plays an animation when closing the GUI", true);
      this.openingTime = new ClientPreferences.OpeningTimeSetting(
         this, "Opening Time", 0.05F, 2.0F, "The duration of the opening and closing animations, in seconds", false, 0.6F
      );
      this.openingType = new ClientPreferences.OpeningTypeSetting(
         this, "Opening Type", new String[]{"Subtle", "Full"}, "The type of opening/closing animation to use", 0
      );
      this.showPageAnimations = new ClientPreferences.ShowPageAnimationsSetting(
         this, "Show Page Animations", "Enables or disables the page switch animation", true
      );
      this.pageAnimationDuration = new ClientPreferences.PageAnimationDurationSetting(
         this, "Page Animation Duration", 0.1F, 0.6F, "The duration of the page switch animation, in seconds", false, 0.3F
      );
      this.toggleSwitchBounce = new ClientPreferences.ToggleSwitchBounceSetting(
         this, "Toggle Switch Bounce", "Enables or disables the bounce animation on toggle switches", true
      );
      this.trackerResponseTime = new ClientPreferences.TrackerResponseTimeSetting(
         this, "Tracker Response Time", 0.0F, 100.0F, "The time it takes for the slider tracker to move, in milliseconds", false, 60
      );
      this.showFirstLaunchMessage = new Button(
         "Show First Launch Message", "Show", "Shows the first launch message again", 1, this::onResetPreferences
      );
      instance = this;
      JsonConfig.getElementCodec();
      this.queueConfigReload();
      this.addOptionChangeListener(this.enableBlur.getLabel(), ClientPreferences::onEnableBlurChanged);
      this.addOptionChangeListener(this.blurMaxRadius.getLabel(), ClientPreferences::onBlurMaxRadiusChanged);
      this.addOptionChangeListener(this.blurFadeStep.getLabel(), ClientPreferences::onBlurFadeStepChanged);
      this.addOptionChangeListener(this.blurSampleRate.getLabel(), ClientPreferences::onBlurSampleRateChanged);
      this.bindKeybindCallback(this.clickGUIKeybind.getValue(), ClientPreferences::onClickGuiKeybindChanged);
      this.addOptionChangeListener(this.openingTime.getLabel(), ClientPreferences::triggerOpeningAnimation);
      this.addOptionDependsOnOption(this.blurMaxRadius.getLabel(), this.enableBlur.getLabel());
      this.addOptionDependsOnOption(this.blurFadeStep.getLabel(), this.enableBlur.getLabel());
      this.addOptionDependsOnOption(this.blurSampleRate.getLabel(), this.enableBlur.getLabel());
      this.addOptionDependsOnOption(this.closingAnimation.getLabel(), this.openingAnimation.getLabel());
      this.addSmartOpeningCondition(this.timeBeforeReset.getLabel(), this::isSmartResetEnabled);
      this.addOptionDependsOnOption(this.pageAnimationDuration.getLabel(), this.showPageAnimations.getLabel());
      instance = this;
   }

   public static void onClickGuiKeybindChanged() {
      new TickDelay(ClientPreferences::openClickGuiScreen, 1);
   }

   public static void onBlurMaxRadiusChanged() {
      BlurRenderer.blurManager.setBlurScreen(ClientPlatform.getScreenManager().getScreen());
   }

   public static ClientPreferences getInstance() {
      return instance == null ? (instance = new ClientPreferences()) : instance;
   }

   public static class BlurFadeStepSetting extends Slider {
      BlurFadeStepSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
         super(str, f, f2, str2, flag, f3, number);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class BlurMaxRadiusSetting extends Slider {
      BlurMaxRadiusSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
         super(str, f, f2, str2, flag, f3, number);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class BlurSampleRateSetting extends Slider {
      @Override
      public String group() {
         return "GUI Settings";
      }

      BlurSampleRateSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
         super(str, f, f2, str2, flag, f3, number);
      }
   }

   public static class ClickGuiKeybindSetting extends KeyBind {
      ClickGuiKeybindSetting(ClientPreferences clientPreferences, String str, String str2, Keybind keybind) {
         super(str, str2, 2, keybind);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class ClosingAnimationSetting extends Switch {
      @Override
      public String category() {
         return "Animations";
      }

      @Override
      public String group() {
         return "Global";
      }

      ClosingAnimationSetting(ClientPreferences clientPreferences, String str, String str2, boolean flag) {
         super(str, str2, flag);
      }
   }

   public static class CustomGuiScaleSetting extends Slider {
      @Override
      public String group() {
         return "GUI Settings";
      }

      CustomGuiScaleSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            str,
            f,
            f2,
            str2,
            flag,
            number
         );
      }
   }

   public static class CustomGuiScaleToggleSetting extends Switch {
      CustomGuiScaleToggleSetting(ClientPreferences clientPreferences, String str, boolean flag) {
         super(str, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class CustomNotificationScaleSetting extends Slider {
      CustomNotificationScaleSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            str,
            f,
            f2,
            str2,
            flag,
            number
         );
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class CustomNotificationScaleToggleSetting extends Switch {
      CustomNotificationScaleToggleSetting(ClientPreferences clientPreferences, String str, boolean flag) {
         super(str, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class EnableBlurSetting extends Switch {
      EnableBlurSetting(ClientPreferences clientPreferences, String str, boolean flag) {
         super(str, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class OpeningAnimationSetting extends Switch {
      @Override
      public String category() {
         return "Animations";
      }

      @Override
      public String group() {
         return "Global";
      }

      OpeningAnimationSetting(ClientPreferences clientPreferences, String str, String str2, boolean flag) {
         super(str, str2, flag);
      }
   }

   public static class OpeningBehaviorSetting extends Dropdown {
      @Override
      public String category() {
         return "Behavior";
      }

      @Override
      public String group() {
         return "GUI Settings";
      }

      OpeningBehaviorSetting(ClientPreferences clientPreferences, String str, String[] strs, String str2, Integer integer) {
         super(str, strs, str2, 2, integer);
      }
   }

   public static class OpeningTimeSetting extends Slider {
      @Override
      public String category() {
         return "Animations";
      }

      OpeningTimeSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            str,
            f,
            f2,
            str2,
            flag,
            number
         );
      }

      @Override
      public String group() {
         return "Global";
      }
   }

   public static class OpeningTypeSetting extends Dropdown {
      @Override
      public String group() {
         return "Global";
      }

      OpeningTypeSetting(ClientPreferences clientPreferences, String str, String[] strs, String str2, Integer integer) {
         super(str, strs, str2, 1, integer);
      }

      @Override
      public String category() {
         return "Animations";
      }
   }

   public static class PageAnimationDurationSetting extends Slider {
      PageAnimationDurationSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            str,
            f,
            f2,
            str2,
            flag,
            number
         );
      }

      @Override
      public String group() {
         return "Pages";
      }

      @Override
      public String category() {
         return "Animations";
      }
   }

   public static class SearchDistanceSetting extends cc.polyfrost.oneconfig.config.options.impl.Number {
      @Override
      public String group() {
         return "Search";
      }

      SearchDistanceSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, Number number) {
         super(str, f, f2, str2, number);
      }

      @Override
      public String category() {
         return "Behavior";
      }
   }

   public static class ShowOpeningPageAnimationSetting extends Switch {
      @Override
      public String category() {
         return "Behavior";
      }

      ShowOpeningPageAnimationSetting(ClientPreferences clientPreferences, String str, String str2, boolean flag) {
         super(str, str2, 2, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class ShowPageAnimationsSetting extends Switch {
      @Override
      public String category() {
         return "Animations";
      }

      ShowPageAnimationsSetting(ClientPreferences clientPreferences, String str, String str2, boolean flag) {
         super(str, str2, flag);
      }

      @Override
      public String group() {
         return "Pages";
      }
   }

   public static class TimeBeforeResetSetting extends Slider {
      @Override
      public String category() {
         return "Behavior";
      }

      @Override
      public String group() {
         return "GUI Settings";
      }

      TimeBeforeResetSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            str,
            f,
            f2,
            str2,
            flag,
            number
         );
      }
   }

   public static class ToggleSwitchBounceSetting extends Switch {
      ToggleSwitchBounceSetting(ClientPreferences clientPreferences, String str, String str2, boolean flag) {
         super(str, str2, flag);
      }

      @Override
      public String category() {
         return "Animations";
      }

      @Override
      public String group() {
         return "Toggles";
      }
   }

   public static class TrackerResponseTimeSetting extends Slider {
      @Override
      public String group() {
         return "Sliders";
      }

      @Override
      public String category() {
         return "Animations";
      }

      TrackerResponseTimeSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            str,
            f,
            f2,
            str2,
            flag,
            number
         );
      }
   }
}
