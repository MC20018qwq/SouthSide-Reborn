package dev.southside.module.impl.client;

import dev.southside.ai.DeepSeekChatClient;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.setting.ModeSetting;
import dev.southside.util.MinecraftInstance;

public class ClientIdentitySync implements MinecraftInstance {
   public static ClientIdentitySync INSTANCE = new ClientIdentitySync();

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      ModeSetting gptPromptMode = ClientSettings.gptPromptMode;
      (new Object[1])[0] = "Custom";
      String str = "Custom";
      String str2 = gptPromptMode.options[gptPromptMode.getValue()].equalsIgnoreCase(str) ? ClientSettings.textSetting.getValue() : "";

      if (!ClientSettings.gptPromptMode.getCurrentValue().equals(ClientSettings.lastGptPromptMode) || !str2.equals(ClientSettings.lastGptPromptText)) {
         ClientSettings.lastGptPromptMode = ClientSettings.gptPromptMode.getCurrentValue();
         ClientSettings.lastGptPromptText = str2;
         DeepSeekChatClient.initialize(new Object[]{12084954029496L});
      }
   }
}
