package dev.southside.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public interface KeyedLogger {
   default void sendChat(String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str, objs))));
      }
   }

   default void sendChatError(String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str, objs)).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
      }
   }

   default void sendChatWarning(String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str, objs)).setStyle(Style.EMPTY.withColor(Formatting.RED)))
            );
      }
   }

   default void sendChatErrorPlaceholder(long l, String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         String str4 = str;

         for (Object obj : objs) {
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

         chatHud.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.RED))));
      }
   }

   default void sendChatPrefix(long l, String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         String str5 = str;

         for (Object obj : objs) {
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

         chatHud.addMessage(mutableText.append(Text.literal(str5)));
      }
   }

   default void sendChatGray(String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(
               Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str, objs)).setStyle(Style.EMPTY.withColor(Formatting.GRAY)))
            );
      }
   }

   default void sendChatPlain(String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(Text.empty().append(ChatUtil.chatPrefix).append(Text.literal(String.format(str, objs))));
      }
   }

   default void sendChatInfo(long l, String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         String str4 = str;

         for (Object obj : objs) {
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

         chatHud.addMessage(mutableText.append(Text.literal(str4)));
      }
   }

   default void sendChatCaution(long l, String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         String str4 = str;

         for (Object obj : objs) {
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

         chatHud.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.RED))));
      }
   }

   default void sendChatGrayPlaceholder(String str, Object... objs) {
      if (str != null && MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         String str4 = str;

         for (Object obj : objs) {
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

         chatHud.addMessage(mutableText.append(Text.literal(str4).setStyle(Style.EMPTY.withColor(Formatting.GRAY))));
      }
   }
}
