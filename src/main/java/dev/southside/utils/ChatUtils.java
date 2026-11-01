package dev.southside.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public interface ChatUtils {
   Text chatPrefix = Text.empty()
      .append(Text.literal("[").setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
      .append(Text.literal("S").setStyle(Style.EMPTY.withColor(Formatting.DARK_AQUA)))
      .append(Text.literal("] ").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));

   static void sendInfo(Text text) {
      sendStyledMessage(text, Formatting.GRAY);
   }

   static void info(String message, Object... arguments) {
      if (message == null || MinecraftClient.getInstance().inGameHud == null) {
         return;
      }
      for (Object argument : arguments) {
         message = message.replaceFirst("\\{}", argument != null ? argument.toString() : "null");
      }
      MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(Text.empty().append(chatPrefix).append(Text.literal(message)));
   }

   static void sendError(Text text) {
      sendStyledMessage(text, Formatting.RED);
   }

   private static void sendStyledMessage(Text text, Formatting color) {
      if (text != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
            Text.empty().append(chatPrefix).append(text).setStyle(Style.EMPTY.withColor(color)));
      }
   }

   static void sendIrcMessage(String sender, String message, String sourceTag, String role) {
      Formatting roleColor = switch (role) {
         case "Admin" -> Formatting.RED;
         case "Reseller" -> Formatting.DARK_BLUE;
         default -> Formatting.WHITE;
      };
      String formattedMessage = Formatting.AQUA + "[IRC] " + Formatting.RESET
         + Formatting.GREEN + "(" + sourceTag + ") "
         + Formatting.RESET + Formatting.BOLD + Formatting.GOLD + sender + " "
         + Formatting.RESET + roleColor + Formatting.RESET + "[" + role + Formatting.RESET + "] "
         + Formatting.RESET + ": " + message;
      if (MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
            Text.empty().append(chatPrefix).append(
               Text.literal(String.format(formattedMessage, Formatting.WHITE)).setStyle(Style.EMPTY.withColor(Formatting.RED))));
      }
   }

   static void sendReconnectNotice() {
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText text = Text.empty().append(chatPrefix);
         chatHud.addMessage(text.append(Text.literal("Disconnected, reconnecting...")));
      }
   }
}
