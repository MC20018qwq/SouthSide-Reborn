package dev.southside.util;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.SetScreenEvent;
import dev.southside.util.misc.TimerSpeed;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class AutoReport {
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static boolean pendingReport = false;

   public static void onTimeout() {
      Object[] objs = new Object[]{110596345490130L, "Diamond sword not found in report menu (timeout 2s).", new Object[0]};
      String str = "Diamond sword not found in report menu (timeout 2s).";
      Object[] objs2 = (Object[])objs[2];
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
         MutableText mutableText2 = mutableText;
         ChatHud chatHud2 = chatHud;
         String str2 = "Diamond sword not found in report menu (timeout 2s).";
         Object[] objs4 = (Object[])objs3[2];
         String str3 = str2;

         for (Object obj : objs4) {
            String str4;
            String str5;
            String str6;
            if (obj != null) {
               String str7 = "\\{}";
               str6 = obj.toString();
               str5 = str7;
               str4 = str3;
            } else {
               str6 = "null";
               str5 = "\\{}";
               str4 = str3;
            }

            str3 = str4.replaceFirst(str5, str6);
         }

         chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
      }

      Southside.INSTANCE.getEventBus().registerClass(AutoReport.class);
   }

   public static void submitReport(GenericContainerScreen genericContainerScreen, Slot slot) {
      minecraftClient.interactionManager.clickSlot(genericContainerScreen.getScreenHandler().syncId, slot.id, 0, SlotActionType.PICKUP, minecraftClient.player);
      Object[] objs = new Object[]{68720743407206L, "Report submitted.", new Object[0]};
      String str = "Report submitted.";
      Object[] objs2 = (Object[])objs[2];
      Object[] objs3 = new Object[]{12982386259513L, str, objs2};
      String str2 = "Report submitted.";
      Object[] objs4 = (Object[])objs3[2];
      if (MinecraftClient.getInstance().inGameHud != null) {
         ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
         MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
         Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
         MutableText mutableText2 = mutableText;
         ChatHud chatHud2 = chatHud;
         String str3 = "Report submitted.";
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

      Southside.INSTANCE.getEventBus().registerClass(AutoReport.class);
   }

   public static void awaitReportMenu(GenericContainerScreen genericContainerScreen) {
      long l = System.currentTimeMillis();

      while (System.currentTimeMillis() - l < 2000L) {
         for (Slot slot : genericContainerScreen.getScreenHandler().slots) {
            if (slot.getStack().getItem() == Items.DIAMOND_SWORD) {
               minecraftClient.execute(() -> submitReport(genericContainerScreen, slot));
               return;
            }
         }

         try {
            Thread.sleep(50L);
         } catch (InterruptedException interruptedException) {
         }
      }

      minecraftClient.execute(AutoReport::onTimeout);
   }

   public static void startReport(String str) {
      if (minecraftClient.player != null && minecraftClient.player.networkHandler != null) {
         pendingReport = true;
         Southside.INSTANCE.getEventBus().unregisterClass(AutoReport.class);
         minecraftClient.player.networkHandler.sendCommand("report " + str);
         String str2 = "Sending report for " + str + "...";
         long l = 68720743407206L;
         Object[] objs = new Object[0];
         String str3 = str2;
         String str4 = str3;
         Object[] objs2 = objs;
         String str5 = str4;
         Object[] objs3 = objs2;
         TimerSpeed.getMarker();
         if (str5 != null && MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            ChatHud chatHud2 = chatHud;
            String str6 = str5;
            Object[] objs4 = objs3;
            String str7 = str6;

            for (Object obj : objs4) {
               String str8;
               String str9;
               String str10;
               if (obj != null) {
                  String str11 = "\\{}";
                  str10 = obj.toString();
                  str9 = str11;
                  str8 = str7;
               } else {
                  str10 = "null";
                  str9 = "\\{}";
                  str8 = str7;
               }

               str7 = str8.replaceFirst(str9, str10);
            }

            chatHud2.addMessage(mutableText.append(Text.literal(str7)));
         }
      } else {
         Object[] objs5 = new Object[]{110596345490130L, "Player is not in game.", new Object[0]};
         String str12 = "Player is not in game.";
         Object[] objs6 = (Object[])objs5[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs7 = new Object[]{str12, 6303195427365L, objs6};
            MutableText mutableText3 = mutableText2;
            ChatHud chatHud4 = chatHud3;
            String str13 = "Player is not in game.";
            Object[] objs8 = (Object[])objs7[2];
            String str14 = str13;

            for (Object obj2 : objs8) {
               String str15;
               String str16;
               String str17;
               if (obj2 != null) {
                  String str18 = "\\{}";
                  str17 = obj2.toString();
                  str16 = str18;
                  str15 = str14;
               } else {
                  str17 = "null";
                  str16 = "\\{}";
                  str15 = str14;
               }

               str14 = str15.replaceFirst(str16, str17);
            }

            chatHud4.addMessage(mutableText3.append(Text.literal(str14).setStyle(Style.EMPTY.withColor(Formatting.RED))));
         }
      }
   }

   @EventTarget
   public static void onSetScreen(SetScreenEvent setScreenEvent) {
      if (pendingReport) {
         if (setScreenEvent.screen instanceof GenericContainerScreen genericContainerScreen) {
            pendingReport = false;
            new Thread(() -> awaitReportMenu(genericContainerScreen)).start();
         }
      }
   }
}
