package dev.southside.config;

import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.module.Keybind;
import dev.southside.setting.BindSetting;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ButtonSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.setting.SliderSetting;
import dev.southside.util.ClientPlatform;
import dev.southside.util.DelayedTickTask;
import dev.southside.util.render.BlurRenderer;

public class ClientPreferences extends JsonConfig {
   public static ClientPreferences instance;
   public BindSetting clickGUIKeybind;
   public BooleanSetting enableBlur;
   public NumberSetting blurMaxRadius;
   public NumberSetting blurFadeStep;
   public NumberSetting blurSampleRate;
   public BooleanSetting useCustomGUIScale;
   public BooleanSetting useCustomNotificationScale;
   public NumberSetting customGUIScale;
   public NumberSetting customNotificationScale;
   public ModeSetting openingBehavior;
   public BooleanSetting showOpeningPageAnimation;
   public NumberSetting timeBeforeReset;
   public SliderSetting searchDistance;
   public BooleanSetting openingAnimation;
   public BooleanSetting closingAnimation;
   public NumberSetting openingTime;
   public ModeSetting openingType;
   public BooleanSetting showPageAnimations;
   public NumberSetting pageAnimationDuration;
   public BooleanSetting toggleSwitchBounce;
   public NumberSetting trackerResponseTime;
   public ButtonSetting showFirstLaunchMessage;
   public static ConfigValue<Boolean> configLoaded = new ConfigValue<>("First Launch", 76915967324155L, true);
   public static transient boolean preferencesLoaded = false;

   public static void onBlurFadeStepChanged() {
      BlurRenderer.blurManager.setBlurScreen(ClientPlatform.getScreenManager().getScreen());
   }

   public Boolean isSmartResetEnabled() {
      boolean flag;
      if (this.openingBehavior.getValue() == 3) {
         flag = true;
      } else {
         flag = false;
      }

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

   public ClientPreferences(short s, int n, char c) {
      super("Preferences", "Preferences.json");
      int n2 = (int)((((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 33236876152903L) >>> 48);
      int n3 = (int)((((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 33236876152903L) << 16 >>> 32);
      int n4 = (int)((((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 33236876152903L) << 48 >>> 48);
      long l = ((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 82303911858039L;
      long l2 = ((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 28260219444993L;
      long l3 = ((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 113888598401896L;
      long l4 = ((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 121411442335939L;
      long l5 = ((long)s << 48 | (long)n << 32 >>> 16 | (long)c << 48 >>> 48) ^ 126669841352329L ^ 4110331755742L;
      int[] ns = new int[]{344};
      this.clickGUIKeybind = new ClientPreferences.ClickGuiKeybindSetting(
         this, "Click GUI Keybind", "Choose what key opens the OneConfig UI", l, new Keybind(ns)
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
      this.customNotificationScale = new ClientPreferences.CustomNotificationScaleSetting(this, "Custom Notification scale", 0.5F, 2.0F, "", false, l2, 1.0F);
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
         this, "Opening Type", new String[]{"Subtle", "Full"}, "The type of opening/closing animation to use", l5, 0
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
      this.showFirstLaunchMessage = new ButtonSetting(
         "Show First Launch Message", "Show", (short)n2, "Shows the first launch message again", 1, n3, (char)n4, this::onResetPreferences
      );
      instance = this;
      JsonConfig.getElementCodec();
      this.queueConfigReload();
      this.addOptionChangeListener(this.enableBlur.getName(), ClientPreferences::onEnableBlurChanged);
      this.addOptionChangeListener(this.blurMaxRadius.getName(), ClientPreferences::onBlurMaxRadiusChanged);
      this.addOptionChangeListener(this.blurFadeStep.getName(), ClientPreferences::onBlurFadeStepChanged);
      this.addOptionChangeListener(this.blurSampleRate.getName(), ClientPreferences::onBlurSampleRateChanged);
      this.bindKeybindCallback(this.clickGUIKeybind.getValue(), ClientPreferences::onClickGuiKeybindChanged);
      this.addOptionChangeListener(this.openingTime.getName(), ClientPreferences::triggerOpeningAnimation);
      this.addOptionDependsOnOption(l3, this.blurMaxRadius.getName(), this.enableBlur.getName());
      this.addOptionDependsOnOption(l3, this.blurFadeStep.getName(), this.enableBlur.getName());
      this.addOptionDependsOnOption(l3, this.blurSampleRate.getName(), this.enableBlur.getName());
      this.addOptionDependsOnOption(l3, this.closingAnimation.getName(), this.openingAnimation.getName());
      this.addTooltipConditionFromArgs(new Object[]{this.timeBeforeReset.getName(), "Smart Opening Behavior", l4, (java.util.function.Supplier<Boolean>)this::isSmartResetEnabled});
      this.addOptionDependsOnOption(l3, this.pageAnimationDuration.getName(), this.showPageAnimations.getName());
      instance = this;
   }

   public static void onClickGuiKeybindChanged() {
      new DelayedTickTask(ClientPreferences::openClickGuiScreen, 1);
   }

   public static void onBlurMaxRadiusChanged() {
      BlurRenderer.blurManager.setBlurScreen(ClientPlatform.getScreenManager().getScreen());
   }

   public static ClientPreferences isSmartResetEnabled(long l) {
      long l2 = 126669841352329L ^ l;
      long l3 = l2 ^ 50339215495273L;
      int n = (int)((l2 ^ 50339215495273L) >>> 48);
      int n2 = (int)((l2 ^ 50339215495273L) << 16 >>> 32);
      int n3 = (int)(l3 << 48 >>> 48);
      return instance == null ? (instance = new ClientPreferences((short)n, n2, (char)n3)) : instance;
   }

   public static class BlurFadeStepSetting extends NumberSetting {
      BlurFadeStepSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
         super(str, f, f2, str2, flag, f3, number);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class BlurMaxRadiusSetting extends NumberSetting {
      BlurMaxRadiusSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
         super(str, f, f2, str2, flag, f3, number);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class BlurSampleRateSetting extends NumberSetting {
      @Override
      public String group() {
         return "GUI Settings";
      }

      BlurSampleRateSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, float f3, Number number) {
         super(str, f, f2, str2, flag, f3, number);
      }
   }

   public static class ClickGuiKeybindSetting extends BindSetting {
      ClickGuiKeybindSetting(ClientPreferences clientPreferences, String str, String str2, long l, Keybind keybind) {
         super(str, str2, 2, keybind);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class ClosingAnimationSetting extends BooleanSetting {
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

   public static class CustomGuiScaleSetting extends NumberSetting {
      @Override
      public String group() {
         return "GUI Settings";
      }

      CustomGuiScaleSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            (char)((int)((0L ^ 8443042489450L) >>> 48)),
            str,
            (char)((int)((0L ^ 8443042489450L) << 16 >>> 48)),
            f,
            f2,
            str2,
            flag,
            (int)((0L ^ 8443042489450L) << 32 >>> 32),
            number
         );
      }
   }

   public static class CustomGuiScaleToggleSetting extends BooleanSetting {
      CustomGuiScaleToggleSetting(ClientPreferences clientPreferences, String str, boolean flag) {
         super(str, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class CustomNotificationScaleSetting extends NumberSetting {
      CustomNotificationScaleSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, long l, Number number) {
         super(
            (char)((int)((0L ^ 110392811952086L) >>> 48)),
            str,
            (char)((int)((0L ^ 110392811952086L) << 16 >>> 48)),
            f,
            f2,
            str2,
            flag,
            (int)((0L ^ 110392811952086L) << 32 >>> 32),
            number
         );
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class CustomNotificationScaleToggleSetting extends BooleanSetting {
      CustomNotificationScaleToggleSetting(ClientPreferences clientPreferences, String str, boolean flag) {
         super(str, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class EnableBlurSetting extends BooleanSetting {
      EnableBlurSetting(ClientPreferences clientPreferences, String str, boolean flag) {
         super(str, flag);
      }

      @Override
      public String group() {
         return "GUI Settings";
      }
   }

   public static class OpeningAnimationSetting extends BooleanSetting {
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

   public static class OpeningBehaviorSetting extends ModeSetting {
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

   public static class OpeningTimeSetting extends NumberSetting {
      @Override
      public String category() {
         return "Animations";
      }

      OpeningTimeSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            (char)((int)((((long)0 << 48 | (long)0 << 32 >>> 16 | (long)0 << 48 >>> 48) ^ 98603508629871L ^ 57995809260962L) >>> 48)),
            str,
            (char)((int)((((long)0 << 48 | (long)0 << 32 >>> 16 | (long)0 << 48 >>> 48) ^ 98603508629871L ^ 57995809260962L) << 16 >>> 48)),
            f,
            f2,
            str2,
            flag,
            (int)((((long)0 << 48 | (long)0 << 32 >>> 16 | (long)0 << 48 >>> 48) ^ 98603508629871L ^ 57995809260962L) << 32 >>> 32),
            number
         );
      }

      @Override
      public String group() {
         return "Global";
      }
   }

   public static class OpeningTypeSetting extends ModeSetting {
      @Override
      public String group() {
         return "Global";
      }

      OpeningTypeSetting(ClientPreferences clientPreferences, String str, String[] strs, String str2, long l, Integer integer) {
         super(str, strs, str2, 1, integer);
      }

      @Override
      public String category() {
         return "Animations";
      }
   }

   public static class PageAnimationDurationSetting extends NumberSetting {
      PageAnimationDurationSetting(ClientPreferences clientPreferences, String str, float f, float f2, String str2, boolean flag, Number number) {
         super(
            (char)((int)((0L ^ 99293046099387L) >>> 48)),
            str,
            (char)((int)((0L ^ 99293046099387L) << 16 >>> 48)),
            f,
            f2,
            str2,
            flag,
            (int)((0L ^ 99293046099387L) << 32 >>> 32),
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

   public static class SearchDistanceSetting extends SliderSetting {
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

   public static class ShowOpeningPageAnimationSetting extends BooleanSetting {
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

   public static class ShowPageAnimationsSetting extends BooleanSetting {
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

   public static class TimeBeforeResetSetting extends NumberSetting {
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
            (char)((int)((((long)0 << 32 | (long)0 << 48 >>> 32 | (long)0 << 48 >>> 48) ^ 3907602263517L ^ 39126115004241L) >>> 48)),
            str,
            (char)((int)((((long)0 << 32 | (long)0 << 48 >>> 32 | (long)0 << 48 >>> 48) ^ 3907602263517L ^ 39126115004241L) << 16 >>> 48)),
            f,
            f2,
            str2,
            flag,
            (int)((((long)0 << 32 | (long)0 << 48 >>> 32 | (long)0 << 48 >>> 48) ^ 3907602263517L ^ 39126115004241L) << 32 >>> 32),
            number
         );
      }
   }

   public static class ToggleSwitchBounceSetting extends BooleanSetting {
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

   public static class TrackerResponseTimeSetting extends NumberSetting {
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
            (char)((int)((0L ^ 75056556595713L) >>> 48)),
            str,
            (char)((int)((0L ^ 75056556595713L) << 16 >>> 48)),
            f,
            f2,
            str2,
            flag,
            (int)((0L ^ 75056556595713L) << 32 >>> 32),
            number
         );
      }
   }
}
