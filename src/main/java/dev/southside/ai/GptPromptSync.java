package dev.southside.ai;

import dev.southside.orbit.EventHandler;
import dev.southside.event.events.TickEvent;
import dev.southside.module.impl.client.ClientSettings;

public final class GptPromptSync {
   public static final GptPromptSync INSTANCE = new GptPromptSync();
   private String lastMode = "";
   private String lastPrompt = "";

   private GptPromptSync() {
   }

   @EventHandler
   public void onTick(TickEvent event) {
      String mode = ClientSettings.gptPromptMode.getCurrentValue();
      String prompt = mode.equalsIgnoreCase("Custom") ? ClientSettings.customGptPrompt.getValue() : "";
      if (!mode.equals(this.lastMode) || !prompt.equals(this.lastPrompt)) {
         this.lastMode = mode;
         this.lastPrompt = prompt;
         DeepSeekChatClient.initialize();
      }
   }
}
