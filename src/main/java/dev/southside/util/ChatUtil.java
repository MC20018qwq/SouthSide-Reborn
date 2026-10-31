package dev.southside.util;

import dev.southside.util.misc.TimerSpeed;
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
      TimerSpeed.getMarker();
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
      String str20 = str3;
      str8 = str14;
      str9 = str13;
      str10 = str12;
      String str21 = str;
      String str22 = str11;
      String str23 = str19;
      String str24;
      String str25 = str24 = String.valueOf(Formatting.RESET);
      String str26 = String.valueOf(Formatting.RESET);
      String str27 = str23;
      String str28 = str22;
      String str29 = str21;
      String str30 = str10;
      String str31 = str9;
      String str32 = str8;
      String str33 = str20;
      String str34 = str7;
      String str35 = str6;
      String str36 = str5
         + "[IRC] "
         + str35
         + str34
         + "("
         + str33
         + ") "
         + str32
         + str31
         + str30
         + str29
         + " "
         + str28
         + str27
         + str26
         + "["
         + str4
         + str25
         + "] "
         + str24
         + ": "
         + str2;
      str18 = str36;
      TimerSpeed.getMarker();
      if (MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(chatPrefix).append(Text.literal(String.format(str18, Formatting.WHITE)).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
      }
   }

   static void sendReconnectNotice(Object... objs) {
      String str = "Disconnected, reconnecting...";
      Object[] objs2 = (Object[])objs[2];
      Object[] objs3 = new Object[]{12982386259513L, str, objs2};
      String str2 = "Disconnected, reconnecting...";
      Object[] objs4 = (Object[])objs3[2];
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(chatPrefix);
         Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
         MutableText mutableText2 = mutableText;
         ChatHud chatHud2 = chatHud;
         String str3 = "Disconnected, reconnecting...";
         Object[] objs6 = (Object[])objs5[2];
         String str4 = str3;

         for (Object obj : objs6) {
            String str5;
            String str6;
            String str7;
            if (obj != null) {
               String str8 = "\\{}";
               str7 = obj.toString();
               str6 = str8;
               str5 = str4;
            } else {
               str7 = "null";
               str6 = "\\{}";
               str5 = str4;
            }

            str4 = str5.replaceFirst(str6, str7);
         }

         chatHud2.addMessage(mutableText2.append(Text.literal(str4)));
      }
   }
}
