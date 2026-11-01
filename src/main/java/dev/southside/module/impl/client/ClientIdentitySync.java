package dev.southside.module.impl.client;

import dev.southside.ai.DeepSeekChatClient;
import dev.southside.event.EventTarget;
import dev.southside.event.events.TickEvent;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import dev.southside.util.MinecraftInstance;

public class ClientIdentitySync implements MinecraftInstance {
   public static ClientIdentitySync INSTANCE = new ClientIdentitySync();

   @EventTarget
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      Dropdown gptPromptMode = ClientSettings.gptPromptMode;
      String str = "Custom";
      String str2 = gptPromptMode.options[gptPromptMode.getValue()].equalsIgnoreCase(str) ? ClientSettings.textSetting.getValue() : "";

      if (!ClientSettings.gptPromptMode.getCurrentValue().equals(ClientSettings.lastGptPromptMode) || !str2.equals(ClientSettings.lastGptPromptText)) {
         ClientSettings.lastGptPromptMode = ClientSettings.gptPromptMode.getCurrentValue();
         ClientSettings.lastGptPromptText = str2;
         DeepSeekChatClient.initialize();
      }
   }
}
