package dev.southside.util;

import dev.southside.utils.MinecraftTickTimerUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public interface ChatUtil {
   Text chatPrefix = Text.empty()
      .append(Text.literal("[").setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
      .append(Text.literal("S").setStyle(Style.EMPTY.withColor(Formatting.DARK_AQUA)))
      .append(Text.literal("] ").setStyle(Style.EMPTY.withColor(Formatting.GRAY)));

   static void sendInfo(Text text) {
      if (text != null) {
         if (MinecraftClient.getInstance().inGameHud != null) {
            MinecraftClient.getInstance()
               .inGameHud
               .getChatHud()
               .addMessage(Text.empty().append(chatPrefix).append(text).setStyle(Style.EMPTY.withColor(Formatting.GRAY)));
         }
      }
   }

   static void sendError(Text text) {
      if (text != null) {
         if (MinecraftClient.getInstance().inGameHud != null) {
            MinecraftClient.getInstance()
               .inGameHud
               .getChatHud()
               .addMessage(Text.empty().append(chatPrefix).append(text).setStyle(Style.EMPTY.withColor(Formatting.RED)));
         }
      }
   }

   static void sendError2(Text text) {
      if (text != null) {
         if (MinecraftClient.getInstance().inGameHud != null) {
            MinecraftClient.getInstance()
               .inGameHud
               .getChatHud()
               .addMessage(Text.empty().append(chatPrefix).append(text).setStyle(Style.EMPTY.withColor(Formatting.RED)));
         }
      }
   }

   static void sendIrcMessage(String str, String str2, String str3, String str4) {
      String str5 = String.valueOf(Formatting.AQUA);
      String str6 = String.valueOf(Formatting.RESET);
      String str7 = String.valueOf(Formatting.GREEN);
      String str8 = String.valueOf(Formatting.RESET);
      String str9 = String.valueOf(Formatting.BOLD);
      String str10 = String.valueOf(Formatting.GOLD);
      String str11 = String.valueOf(Formatting.RESET);
      String str12 = str10;
      String str13 = str9;
      String str14 = str8;
      String str15 = str7;
      String str16 = str6;
      String str17 = str5;
      String str18 = str4;
      MinecraftTickTimerUtils.getMarker();
      String str19 = String.valueOf(Formatting.WHITE);
      switch (str18) {
         case "Admin":
            str19 = String.valueOf(Formatting.RED);
            break;
         case "Reseller":
            str19 = String.valueOf(Formatting.DARK_BLUE);
      }

      str5 = str17;
      str6 = str16;
      str7 = str15;
      str8 = str14;
      str9 = str13;
      str10 = str12;
      String str23 = str19;
      String str24;
      String str25 = str24 = String.valueOf(Formatting.RESET);
      String str26 = String.valueOf(Formatting.RESET);
      String str30 = str10;
      String str31 = str9;
      String str32 = str8;
      String str34 = str7;
      String str35 = str6;
      String str36 = str5
         + "[IRC] "
         + str35
         + str34
         + "("
         + str3
         + ") "
         + str32
         + str31
         + str30
         + str
         + " "
         + str11
         + str23
         + str26
         + "["
         + str4
         + str25
         + "] "
         + str24
         + ": "
         + str2;
      str18 = str36;
      MinecraftTickTimerUtils.getMarker();
      if (MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(chatPrefix).append(Text.literal(String.format(str18, Formatting.WHITE)).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
      }
   }

   static void sendReconnectNotice(Object... arguments) {
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText text = Text.empty().append(chatPrefix);
         String message = "Disconnected, reconnecting...";

         for (Object argument : arguments) {
            String replacement = argument != null ? argument.toString() : "null";
            message = message.replaceFirst("\\{}", replacement);
         }

         chatHud.addMessage(text.append(Text.literal(message)));
      }
   }
}
