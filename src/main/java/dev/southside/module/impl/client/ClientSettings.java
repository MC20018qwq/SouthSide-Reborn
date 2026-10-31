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

   public static Boolean isIrcChatEnabled() {
      boolean flag = !booleanSetting.getValue();

      return flag;
   }

   public static Boolean isCustomPrompt() {
      ModeSetting modeSetting = gptPromptMode;
      (new Object[1])[0] = "Custom";
      String str = "Custom";
      boolean flag = !modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);

      return flag;
   }

   public ClientSettings() {
      super(Category.Client, "ClientSettings", "Setting for Client");
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(textSetting.getName(), ClientSettings::isCustomPrompt);
      this.addOptionVisibilitySupplier(ircChatPrefix.getName(), ClientSettings::isIrcChatEnabled);
      this.addOptionVisibilitySupplier(ircFastChatEnabled.getName(), ClientSettings::isIrcFastChatEnabled);
      this.addOptionVisibilitySupplier(numberSetting.getName(), ClientSettings::isSoundStyleNone);
      this.addOptionChangeListener(ircAllowPvp.getName(), ClientSettings::onIrcPvpToggled);
   }

   public static Boolean isIrcFastChatEnabled() {
      boolean flag = !booleanSetting.getValue();

      return flag;
   }

   public static void onIrcPvpToggled() {
      WebsocketClient.INSTANCE.updateLocalPresence(Module.minecraftClient.player.getUuid().toString(), ircAllowPvp.getValue());
   }

   static {
      modeSetting = new ModeSetting("Sound Style", "Default", "None", "Default", "Piano", "Sigma");
      numberSetting = new NumberSetting("Volume", 1, 0.1, 20288, 6821, 10986, 1, 0.01);
      gptPromptMode = new ModeSetting("GPT Prompt", "Polar Fox", "Polar Fox", "Sister", "Custom");
      textSetting = new TextSetting("Custom Prompt", "改完重新切换该模式", false, false, "prompt", 100, "You are a(n) 16-years-old polar fox girl owned by Master.");
      progressBarStyle = new ModeSetting("ProgressBar Style", "Simple", "Simple", "Classic");
      progressBarOffset = new NumberSetting("ProgressBar Y Offset", 20, 0, 200, 1);
      booleanSetting = new BooleanSetting("Enable IRC Chat", "启用IRC聊天", true);
      ircFastChatEnabled = new BooleanSetting("IRC FastChat", "irc快捷聊天", true);
      ircChatPrefix = new TextSetting("IRCChat Prefix", "irc快捷聊天前缀", false, false, "prefix", 10, "!");
      ircAllowPvp = new BooleanSetting("IRC Allow PVP", "开启irc pvp", false);
   }

   @Override
   public void onEnable() {
      this.setEnabled(false);
   }

   public static Boolean isSoundStyleNone() {
      ModeSetting modeSetting = gptPromptMode;
      (new Object[1])[0] = "None";
      String str = "None";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }
}
