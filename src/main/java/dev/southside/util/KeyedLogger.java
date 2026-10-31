package dev.southside.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public interface KeyedLogger {
   default void sendChat(String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str2, objs2))));
      }
   }

   default void sendChatError(String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str2, objs2)).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
      }
   }

   default void sendChatWarning(String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str2, objs2)).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
      }
   }

   default void sendChatErrorPlaceholder(long l, String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         ChatHud chatHud2 = chatHud;
         String str3 = str2;
         Object[] objs3 = objs2;
         String str4 = str3;

         for (Object obj : objs3) {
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

         chatHud2.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.RED))));
      }
   }

   default void sendChatPrefix(long l, String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      String str3 = str2;
      Object[] objs3 = objs2;
      if (str3 != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         ChatHud chatHud2 = chatHud;
         String str4 = str3;
         Object[] objs4 = objs3;
         String str5 = str4;

         for (Object obj : objs4) {
            String str6;
            String str7;
            String str8;
            if (obj != null) {
               String str9 = "\\{}";
               str8 = obj.toString();
               str7 = str9;
               str6 = str5;
            } else {
               str8 = "null";
               str7 = "\\{}";
               str6 = str5;
            }

            str5 = str6.replaceFirst(str7, str8);
         }

         chatHud2.addMessage(mutableText.append(Text.literal(str5)));
      }
   }

   default void sendChatGray(String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str2, objs2)).setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
            );
      }
   }

   default void sendChatPlain(String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      String str3 = str2;
      Object[] objs3 = objs2;
      if (str3 != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str3, objs3))));
      }
   }

   default void sendChatInfo(long l, String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         ChatHud chatHud2 = chatHud;
         String str3 = str2;
         Object[] objs3 = objs2;
         String str4 = str3;

         for (Object obj : objs3) {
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

         chatHud2.addMessage(mutableText.append(Text.literal(str4)));
      }
   }

   default void sendChatCaution(long l, String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         ChatHud chatHud2 = chatHud;
         String str3 = str2;
         Object[] objs3 = objs2;
         String str4 = str3;

         for (Object obj : objs3) {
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

         chatHud2.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.RED))));
      }
   }

   default void sendChatGrayPlaceholder(String str, Object... objs) {
      String str2 = str;
      Object[] objs2 = objs;
      if (str2 != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         ChatHud chatHud2 = chatHud;
         String str3 = str2;
         Object[] objs3 = objs2;
         String str4 = str3;

         for (Object obj : objs3) {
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

         chatHud2.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.GRAY))));
      }
   }
}
