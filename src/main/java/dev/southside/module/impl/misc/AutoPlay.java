package dev.southside.module.impl.misc;

import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.TimerUtil;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.awt.EventQueue;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
import lombok.SneakyThrows;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.util.ScreenshotRecorder;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.TitleS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;

public class AutoPlay extends Module {
   public final BooleanSetting autoScreenShot = new BooleanSetting("AutoScreenShot", true);
   public final BooleanSetting screenCopy = new BooleanSetting("ScreenCopy", false);
   public final BooleanSetting autoJoin = new BooleanSetting("AutoJoin", true);
   public final BooleanSetting auto3rdPerson = new BooleanSetting("Auto3rdPerson", true);
   public NumberSetting nextGameDelay = new NumberSetting("NextGameDelay", 5, 0, 20, 1);
   public boolean autoJoinPending = false;
   public final TimerUtil joinTimer = new TimerUtil();
   public final TimerUtil screenshotTimer = new TimerUtil();
   public boolean pendingScreenshot = false;

   public void onScreenshotSaved(String str, Text text) {
      Module.minecraftClient.inGameHud.getChatHud().addMessage(text);
      if (this.screenCopy.getValue()) {
         this.aal$p(new File(Module.minecraftClient.runDirectory, "screenshots/" + str));
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.world != null) {
         if (packetEvent.getDirection() == PacketDirection.RECEIVE && packetEvent.packet instanceof TitleS2CPacket titleS2CPacket) {
            Text text = titleS2CPacket.text();
            if (text.getString().contains("胜利")) {
               if (this.autoScreenShot.getValue()) {
                  if (this.auto3rdPerson.getValue()) {
                     Module.minecraftClient.execute(AutoPlay::switchToThirdPersonFront);
                  }

                  this.pendingScreenshot = true;
                  this.screenshotTimer.reset();
               }

               if (this.autoJoin.getValue()) {
                  String str = "Will join next game after " + this.nextGameDelay.getValue() + "s";
                  long l = 111612717158454L;
                  Notification.NotificationType notificationType = Notification.NotificationType.WARN;
                  double d = this.nextGameDelay.getValue().doubleValue();
                  Notification.NotificationType notificationType2 = notificationType;
                  String str2 = str;
                  String str3 = str2;
                  Notification.NotificationType notificationType3 = notificationType2;
                  if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                     System.currentTimeMillis();
                     EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
                     NotificationManager instance = NotificationManager.instance;
                     Notification.NotificationType notificationType4 = notificationType3;

                     instance.show("AutoPlay", str3, switch (notificationType4) {
                        case INFO -> Notification.iconInfo;
                        case WARN -> Notification.iconWarn;
                        case ERROR -> Notification.iconError;
                        case ENABLED -> Notification.iconEnabled;
                        case DISABLED -> Notification.iconDisabled;
                     }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
                  }

                  this.autoJoinPending = true;
                  this.joinTimer.reset();
               }
            } else if (text.getString().contains("观察者") && this.autoJoin.getValue()) {
               String str4 = "Will join next game after " + this.nextGameDelay.getValue() + "s";
               long l2 = 111612717158454L;
               Notification.NotificationType notificationType5 = Notification.NotificationType.WARN;
               double d2 = this.nextGameDelay.getValue().doubleValue();
               Notification.NotificationType notificationType6 = notificationType5;
               String str5 = str4;
               String str6 = str5;
               Notification.NotificationType notificationType7 = notificationType6;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance2 = NotificationManager.instance;
                  Notification.NotificationType notificationType8 = notificationType7;

                  instance2.show("AutoPlay", str6, switch (notificationType8) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
               }

               this.autoJoinPending = true;
               this.joinTimer.reset();
            }
         }
      }
   }

   public AutoPlay() {
      super(Category.Misc, "AutoPlay", true);
   }

   public static void switchToThirdPersonFront() {
      Module.minecraftClient.options.setPerspective(Perspective.THIRD_PERSON_FRONT);
   }

   public void aal$p(File file) {
      EventQueue.invokeLater(() -> copyScreenshotToClipboard(file));
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.pendingScreenshot && this.screenshotTimer.hasPassed(500L)) {
            Module.minecraftClient.execute(this::takeScreenshot);
            this.pendingScreenshot = false;
         }

         if (this.autoJoin.value && this.autoJoinPending && this.joinTimer.hasPassed(this.nextGameDelay.getValue().longValue() * 1000L)) {
            int n;
            if (Module.minecraftClient.player == null) {
               n = -1;
            } else {
               int n2 = 0;

               while (true) {
                  if (n2 >= 9) {
                     n = -1;
                     break;
                  }

                  ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n2);
                  if (!stack.isEmpty() && stack.getName().getString().contains("再来一局")) {
                     n = n2;
                     break;
                  }

                  n2++;
               }
            }

            if (n != -1) {
               int n3 = Module.minecraftClient.player.getInventory().selectedSlot;
               Module.minecraftClient.player.getInventory().selectedSlot = n;
               Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
               Module.minecraftClient.player.getInventory().selectedSlot = n3;
               Notification.NotificationType notificationType = Notification.NotificationType.WARN;
               Notification.NotificationType notificationType2 = notificationType;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  double d = Notification.notification.keepTime.getValue().doubleValue();
                  Notification.NotificationType notificationType3 = notificationType2;
                  if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                     System.currentTimeMillis();
                     EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
                     NotificationManager instance = NotificationManager.instance;
                     Notification.NotificationType notificationType4 = notificationType3;

                     instance.show("AutoPlay", "Used item to join next game", switch (notificationType4) {
                        case INFO -> Notification.iconInfo;
                        case WARN -> Notification.iconWarn;
                        case ERROR -> Notification.iconError;
                        case ENABLED -> Notification.iconEnabled;
                        case DISABLED -> Notification.iconDisabled;
                     }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
                  }
               }
            }

            this.autoJoinPending = false;
            this.joinTimer.reset();
         }
      }
   }

   public static void copyScreenshotToClipboard(File file) {
      try {
         BufferedImage bufferedImage = ImageIO.read(file);
         if (bufferedImage != null) {
            AutoPlay.ImageTransferable imageTransferable = new AutoPlay.ImageTransferable(bufferedImage);
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(imageTransferable, null);
            Notification.NotificationType notificationType = Notification.NotificationType.INFO;
            Notification.NotificationType notificationType2 = notificationType;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               double d = Notification.notification.keepTime.getValue().doubleValue();
               Notification.NotificationType notificationType3 = notificationType2;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance = NotificationManager.instance;
                  Notification.NotificationType notificationType4 = notificationType3;

                  instance.show("AutoPlay", "Screenshot copied to clipboard", switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }
         }
      } catch (Exception exception) {
         Notification.NotificationType notificationType5 = Notification.NotificationType.WARN;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("AutoPlay", "Failed to copy screenshot", switch (notificationType8) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
            }
         }
      }
   }

   public void takeScreenshot() {
      Framebuffer framebuffer = Module.minecraftClient.getFramebuffer();
      String str = "[AutoScreenshot]" + new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss").format(new Date()) + ".jpg";
      ScreenshotRecorder.saveScreenshot(Module.minecraftClient.runDirectory, str, framebuffer, var2 -> this.onScreenshotSaved(str, var2));
      if (this.auto3rdPerson.getValue()) {
         Module.minecraftClient.options.setPerspective(Perspective.FIRST_PERSON);
      }
   }

   public static record ImageTransferable(BufferedImage bufferedImage) implements Transferable {

      @Override
      public boolean isDataFlavorSupported(DataFlavor dataFlavor) {
         return DataFlavor.imageFlavor.equals(dataFlavor);
      }

      public BufferedImage getImage() {
         return this.bufferedImage;
      }

      @Override
      public DataFlavor[] getTransferDataFlavors() {
         return new DataFlavor[]{DataFlavor.imageFlavor};
      }

      @SneakyThrows
      @Override
      public Object getTransferData(DataFlavor dataFlavor) throws UnsupportedFlavorException {
         if (!this.isDataFlavorSupported(dataFlavor)) {
            throw new UnsupportedFlavorException(dataFlavor);
         } else {
            return this.bufferedImage;
         }
      }
   }
}
