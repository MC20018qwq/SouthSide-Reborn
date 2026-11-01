package dev.southside.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public interface ChatLogger {
   default void sendChat(String message, Object... arguments) {
      this.sendFormattedMessage(message, null, arguments);
   }

   default void sendChatError(String message, Object... arguments) {
      this.sendFormattedMessage(message, Formatting.RED, arguments);
   }

   default void sendChatGray(String message, Object... arguments) {
      this.sendFormattedMessage(message, Formatting.GRAY, arguments);
   }

   default void sendChatPrefix(String message, Object... arguments) {
      this.sendPlaceholderMessage(message, null, arguments);
   }

   default void sendChatInfo(String message, Object... arguments) {
      this.sendPlaceholderMessage(message, null, arguments);
   }

   default void sendChatErrorPlaceholder(String message, Object... arguments) {
      this.sendPlaceholderMessage(message, Formatting.RED, arguments);
   }

   default void sendChatCaution(String message, Object... arguments) {
      this.sendPlaceholderMessage(message, Formatting.RED, arguments);
   }

   default void sendChatGrayPlaceholder(String message, Object... arguments) {
      this.sendPlaceholderMessage(message, Formatting.GRAY, arguments);
   }

   private void sendFormattedMessage(String message, Formatting color, Object[] arguments) {
      if (message == null || MinecraftClient.getInstance().inGameHud == null) {
         return;
      }

      ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
      MutableText prefix = Text.empty().append(ChatUtils.chatPrefix);
      MutableText content = Text.literal(String.format(message, arguments));
      if (color != null) {
         content.setStyle(Style.EMPTY.withColor(color));
      }
      chatHud.addMessage(prefix.append(content));
   }

   private void sendPlaceholderMessage(String message, Formatting color, Object[] arguments) {
      if (message == null || MinecraftClient.getInstance().inGameHud == null) {
         return;
      }

      ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
      MutableText prefix = Text.empty().append(ChatUtils.chatPrefix);
      for (Object argument : arguments) {
         message = message.replaceFirst("\\{}", argument != null ? argument.toString() : "null");
      }

      MutableText content = Text.literal(message);
      if (color != null) {
         content.setStyle(Style.EMPTY.withColor(color));
      }
      chatHud.addMessage(prefix.append(content));
   }
}
