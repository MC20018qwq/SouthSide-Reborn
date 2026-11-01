package dev.southside.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

public class ChatMessageDispatcher {
   public static void printMessage(String str) {
      MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.literal(str));
   }

   public static void sendChat(String str) {
      MinecraftUtil.getClient().player.networkHandler.sendChatMessage(str);
   }
}
