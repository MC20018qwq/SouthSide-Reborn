package dev.southside.utils;

import dev.southside.Southside;
import dev.southside.event.events.SetScreenEvent;
import dev.southside.orbit.EventHandler;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.item.Items;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class AutoReport {
   private static final MinecraftClient mc = MinecraftClient.getInstance();
   private static boolean pendingReport;

   public static void startReport(String playerName) {
      if (mc.player == null || mc.player.networkHandler == null) {
         sendMessage("Player is not in game.", Formatting.RED);
         return;
      }
      pendingReport = true;
      Southside.INSTANCE.getEventBus().subscribeClass(AutoReport.class);
      mc.player.networkHandler.sendCommand("report " + playerName);
      sendMessage("Sending report for " + playerName + "...", null);
   }

   @EventHandler
   public static void onSetScreen(SetScreenEvent event) {
      if (pendingReport && event.screen instanceof GenericContainerScreen screen) {
         pendingReport = false;
         new Thread(() -> awaitReportMenu(screen)).start();
      }
   }

   private static void awaitReportMenu(GenericContainerScreen screen) {
      long startedAt = System.currentTimeMillis();
      while (System.currentTimeMillis() - startedAt < 2000L) {
         for (Slot slot : screen.getScreenHandler().slots) {
            if (slot.getStack().getItem() == Items.DIAMOND_SWORD) {
               mc.execute(() -> submitReport(screen, slot));
               return;
            }
         }
         try {
            Thread.sleep(50L);
         } catch (InterruptedException ignored) {
         }
      }
      mc.execute(AutoReport::onTimeout);
   }

   private static void submitReport(GenericContainerScreen screen, Slot slot) {
      mc.interactionManager.clickSlot(screen.getScreenHandler().syncId, slot.id, 0, SlotActionType.PICKUP, mc.player);
      sendMessage("Report submitted.", null);
      Southside.INSTANCE.getEventBus().unsubscribeClass(AutoReport.class);
   }

   private static void onTimeout() {
      sendMessage("Diamond sword not found in report menu (timeout 2s).", Formatting.RED);
      Southside.INSTANCE.getEventBus().unsubscribeClass(AutoReport.class);
   }

   private static void sendMessage(String message, Formatting color) {
      if (mc.inGameHud == null) {
         return;
      }
      MutableText content = Text.literal(message);
      if (color != null) {
         content.setStyle(Style.EMPTY.withColor(color));
      }
      mc.inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(content));
   }
}
