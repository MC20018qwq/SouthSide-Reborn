package dev.southside.module.impl.client;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.config.options.impl.Text;
import dev.southside.module.Category;
import dev.southside.module.Module;
import wtf.southside.WebsocketClient;

public class ClientSettings extends Module {
   public final Dropdown mainMenuStyle = new Dropdown("MainMenu Style", "Minecraft", "Southside", "Minecraft");
   public static final Dropdown soundStyle = new Dropdown("Sound Style", "Default", "None", "Default", "Piano", "Sigma");
   public static final Slider soundVolume = new Slider("Volume", 1, 0.1, 1, 0.01);
   public static final Dropdown gptPromptMode = new Dropdown("GPT Prompt", "Polar Fox", "Polar Fox", "Sister", "Custom");
   public static final Text customGptPrompt =
      new Text("Custom Prompt", "改完重新切换该模式", false, false, "prompt", 100, "You are a(n) 16-years-old polar fox girl owned by Master.");
   public static final Dropdown progressBarStyle = new Dropdown("ProgressBar Style", "Simple", "Simple", "Classic");
   public static final Slider progressBarOffset = new Slider("ProgressBar Y Offset", 20, 0, 200, 1);
   public static final Switch ircEnabled = new Switch("Enable IRC Chat", "启用IRC聊天", true);
   public static final Switch ircFastChatEnabled = new Switch("IRC FastChat", "irc快捷聊天", true);
   public static final Text ircChatPrefix = new Text("IRCChat Prefix", "irc快捷聊天前缀", false, false, "prefix", 10, "!");
   public static final Switch ircAllowPvp = new Switch("IRC Allow PVP", "开启irc pvp", false);

   public ClientSettings() {
      super(Category.Client, "ClientSettings", "Setting for Client");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(customGptPrompt.getLabel(), () -> !gptPromptMode.isMode("Custom"));
      hideIf(ircChatPrefix.getLabel(), () -> !ircEnabled.getValue());
      hideIf(ircFastChatEnabled.getLabel(), () -> !ircEnabled.getValue());
      hideIf(soundVolume.getLabel(), () -> soundStyle.isMode("None"));
      addOptionChangeListener(ircAllowPvp.getLabel(), ClientSettings::onIrcPvpToggled);
   }

   private static void onIrcPvpToggled() {
      if (mc.player != null && WebsocketClient.INSTANCE != null) {
         WebsocketClient.INSTANCE.updateLocalPresence(mc.player.getUuid().toString(), ircAllowPvp.getValue());
      }
   }

   @Override
   public void onEnable() {
      setEnabled(false);
   }
}
