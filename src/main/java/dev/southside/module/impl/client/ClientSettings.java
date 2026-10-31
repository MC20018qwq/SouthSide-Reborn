package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.setting.TextSetting;
import wtf.southside.WebsocketClient;

public class ClientSettings extends Module {
   public final ModeSetting mainMenuStyle = new ModeSetting("MainMenu Style", "Minecraft", "Southside", "Minecraft");
   public static final ModeSetting modeSetting;
   public static final NumberSetting numberSetting;
   public static final ModeSetting gptPromptMode;
   public static final TextSetting textSetting;
   public static final ModeSetting progressBarStyle;
   public static final NumberSetting progressBarOffset;
   public static final BooleanSetting booleanSetting;
   public static final BooleanSetting ircFastChatEnabled;
   public static final TextSetting ircChatPrefix;
   public static final BooleanSetting ircAllowPvp;
   public static String lastGptPromptMode = "";
   public static String lastGptPromptText = "";
   public static final String[] STRING_ARRAY = new String[]{
      "Polar Fox",
      "Simple",
      "irc快捷聊天",
      "ProgressBar Y Offset",
      "Custom Prompt",
      "ProgressBar Style",
      "IRCChat Prefix",
      "ClientSettings",
      "You are a(n) 16-years-old polar fox girl owned by Master.",
      "None",
      "Piano",
      "Default",
      "None",
      "Setting for Client",
      "IRC Allow PVP",
      "GPT Prompt",
      "Enable IRC Chat",
      "prompt",
      "irc快捷聊天前缀",
      "Polar Fox",
      "改完重新切换该模式",
      "Volume",
      "Sound Style",
      "IRC FastChat",
      "Southside",
      "Custom",
      "Minecraft",
      "Custom",
      "Simple",
      "启用IRC聊天",
      "Minecraft",
      "Default",
      "Sigma",
      "Classic",
      "MainMenu Style",
      "prefix",
      "开启irc pvp",
      "Sister"
   };

   public static Boolean isIrcChatEnabled() {
      boolean flag;
      if (!booleanSetting.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Boolean isCustomPrompt() {
      ModeSetting modeSetting = gptPromptMode;
      (new Object[1])[0] = "Custom";
      ModeSetting modeSetting2 = modeSetting;
      String str = "Custom";
      boolean flag;
      if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public ClientSettings() {
      super(Category.Client, "ClientSettings", "Setting for Client");
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, textSetting.getName(), ClientSettings::isCustomPrompt);
      this.addOptionVisibilitySupplier(24850799458744L, ircChatPrefix.getName(), ClientSettings::isIrcChatEnabled);
      this.addOptionVisibilitySupplier(24850799458744L, ircFastChatEnabled.getName(), ClientSettings::isIrcFastChatEnabled);
      this.addOptionVisibilitySupplier(24850799458744L, numberSetting.getName(), ClientSettings::isSoundStyleNone);
      this.addOptionChangeListener(ircAllowPvp.getName(), ClientSettings::onIrcPvpToggled);
   }

   public static Boolean isIrcFastChatEnabled() {
      boolean flag;
      if (!booleanSetting.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static void onIrcPvpToggled() {
      WebsocketClient.INSTANCE.updateLocalPresence(Module.minecraftClient.player.getUuid().toString(), ircAllowPvp.getValue());
   }

   static {
      String[] strs = STRING_ARRAY;
      modeSetting = new ModeSetting(strs[22], strs[31], strs[12], strs[11], strs[10], strs[32]);
      numberSetting = new NumberSetting(strs[21], 1, 0.1, 20288, 6821, 10986, 1, 0.01);
      gptPromptMode = new ModeSetting(strs[15], strs[0], strs[19], strs[37], strs[25]);
      textSetting = new TextSetting(strs[4], strs[20], false, false, strs[17], 100, strs[8]);
      progressBarStyle = new ModeSetting(strs[5], strs[28], strs[1], strs[33]);
      progressBarOffset = new NumberSetting(strs[3], 20, 0, 200, 1);
      booleanSetting = new BooleanSetting(strs[16], strs[29], true);
      ircFastChatEnabled = new BooleanSetting(strs[23], strs[2], true);
      ircChatPrefix = new TextSetting(strs[6], strs[18], false, false, strs[35], 10, "!");
      ircAllowPvp = new BooleanSetting(strs[14], strs[36], false);
   }

   @Override
   public void onEnable$k() {
      this.setEnabledSilently(false);
   }

   public static Boolean isSoundStyleNone() {
      ModeSetting modeSetting = gptPromptMode;
      (new Object[1])[0] = "None";
      ModeSetting modeSetting2 = modeSetting;
      String str = "None";
      return modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str);
   }
}
