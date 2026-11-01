package dev.southside.module.impl.client;

import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.setting.TextSetting;
import wtf.southside.WebsocketClient;

public class ClientSettings extends Module {
   public final Dropdown mainMenuStyle = new Dropdown("MainMenu Style", "Minecraft", "Southside", "Minecraft");
   public static final Dropdown modeSetting;
   public static final Slider numberSetting;
   public static final Dropdown gptPromptMode;
   public static final TextSetting textSetting;
   public static final Dropdown progressBarStyle;
   public static final Slider progressBarOffset;
   public static final Switch booleanSetting;
   public static final Switch ircFastChatEnabled;
   public static final TextSetting ircChatPrefix;
   public static final Switch ircAllowPvp;
   public static String lastGptPromptMode = "";
   public static String lastGptPromptText = "";

   public static Boolean isIrcChatEnabled() {
      boolean flag = !booleanSetting.getValue();

      return flag;
   }

   public static Boolean isCustomPrompt() {
      Dropdown modeSetting = gptPromptMode;
      String str = "Custom";
      boolean flag = !modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);

      return flag;
   }

   public ClientSettings() {
      super(Category.Client, "ClientSettings", "Setting for Client");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      this.hideIf(textSetting.getLabel(), ClientSettings::isCustomPrompt);
      this.hideIf(ircChatPrefix.getLabel(), ClientSettings::isIrcChatEnabled);
      this.hideIf(ircFastChatEnabled.getLabel(), ClientSettings::isIrcFastChatEnabled);
      this.hideIf(numberSetting.getLabel(), ClientSettings::isSoundStyleNone);
      this.addOptionChangeListener(ircAllowPvp.getLabel(), ClientSettings::onIrcPvpToggled);
   }

   public static Boolean isIrcFastChatEnabled() {
      boolean flag = !booleanSetting.getValue();

      return flag;
   }

   public static void onIrcPvpToggled() {
      WebsocketClient.INSTANCE.updateLocalPresence(Module.minecraftClient.player.getUuid().toString(), ircAllowPvp.getValue());
   }

   static {
      modeSetting = new Dropdown("Sound Style", "Default", "None", "Default", "Piano", "Sigma");
      numberSetting = new Slider("Volume", 1, 0.1, 1, 0.01);
      gptPromptMode = new Dropdown("GPT Prompt", "Polar Fox", "Polar Fox", "Sister", "Custom");
      textSetting = new TextSetting("Custom Prompt", "改完重新切换该模式", false, false, "prompt", 100, "You are a(n) 16-years-old polar fox girl owned by Master.");
      progressBarStyle = new Dropdown("ProgressBar Style", "Simple", "Simple", "Classic");
      progressBarOffset = new Slider("ProgressBar Y Offset", 20, 0, 200, 1);
      booleanSetting = new Switch("Enable IRC Chat", "启用IRC聊天", true);
      ircFastChatEnabled = new Switch("IRC FastChat", "irc快捷聊天", true);
      ircChatPrefix = new TextSetting("IRCChat Prefix", "irc快捷聊天前缀", false, false, "prefix", 10, "!");
      ircAllowPvp = new Switch("IRC Allow PVP", "开启irc pvp", false);
   }

   @Override
   public void onEnable() {
      this.setEnabled(false);
   }

   public static Boolean isSoundStyleNone() {
      Dropdown modeSetting = gptPromptMode;
      String str = "None";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }
}
