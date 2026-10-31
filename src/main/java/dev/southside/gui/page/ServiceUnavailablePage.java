package dev.southside.gui.page;

import dev.southside.data.ColorPalette;
import dev.southside.gui.ComponentScreen;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.MenuButton;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.netease.NelScreen;
import dev.southside.netease.NelServerLauncher;
import dev.southside.proxy.RelayServer;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import wtf.southside.WebsocketClient;

public class ServiceUnavailablePage extends AbstractMenuPage {
   public final MenuButton retryButton;
   public static CompletableFuture<Void> completableFuture;
   public final AbstractMenuPage targetPage;
   public static Map INTERCEPT_HOOKS;
   public static Map VERIFY_HOOKS;

   public static void connectTransport() {
      if (completableFuture == null || completableFuture.isDone()) {
         completableFuture = new CompletableFuture<>();
         if (!NelServerLauncher.bfv2().bfv8()) {
            CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = NelServerLauncher.bfv2().bfw();
            NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Restarting..");
            relayConnectionFuture.thenRunAsync(ServiceUnavailablePage::beginHandshake, NelServerLauncher.bfv2().bfv5());
         } else {
            CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture2 = NelServerLauncher.bfv2().bfv4();
            NelScreen.instance.notifications.setPendingTask(relayConnectionFuture2, "Connecting..");
            relayConnectionFuture2.whenComplete(ServiceUnavailablePage::onConnectionResult);
         }
      }
   }

   @Override
   public void onOpen() {
      if (!NelServerLauncher.bfv2().bfw3()) {
         this.retryButton.getAction().run();
      }
   }

   @Override
   public void renderPage2(long l, int n, int n2, RenderContext renderContext) {
      if (!NelServerLauncher.bfv2().bfw3()) {
         this.renderPage(l, n, n2, renderContext);
      } else {
         NelScreen.instance.switchPage(this.targetPage, 111269124032852L);
      }
   }

   public ServiceUnavailablePage(long l, AbstractMenuPage abstractMenuPage) {
      super("Transport");
      long l2 = 102359740427561L ^ l ^ 4993173040426L;
      this.retryButton = new MenuButton(200, 50, "Retry", ColorPalette.primary, l2);
      this.retryButton.setAction(ServiceUnavailablePage::connectTransport);
      this.targetPage = abstractMenuPage;
   }

   public static void onConnectResult(CompletableFuture completableFuture2, RelayServer.RelayConnection relayConnection, Throwable throwable) {
      if (throwable != null) {
         completableFuture2.complete(null);
         String message = throwable.getMessage();
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
         String str = message;
         String str2 = str;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation((int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Handshake failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         if (!relayConnection.isSocketConnected()) {
            completableFuture2.complete(null);
            Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
            Notification.NotificationType notificationType6 = notificationType5;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               double d2 = Notification.notification.keepTime.getValue().doubleValue();
               Notification.NotificationType notificationType7 = notificationType6;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation((int)(d2 * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance2 = NotificationManager.instance;
                  Notification.NotificationType notificationType8 = notificationType7;

                  instance2.show("Connect failed", "再开一次", switch (notificationType8) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
               }
            }

            completableFuture.complete(null);
            return;
         }

         if (!relayConnection.isHandshakeFailed()) {
            relayConnection.skipHandshake(WebsocketClient.INSTANCE.getField340(), WebsocketClient.INSTANCE.getField360(), TimeUnit.SECONDS)
               .thenAccept(var1x -> onHandshakeResult2(completableFuture2, var1x));
         } else {
            completableFuture2.complete(null);
         }
      }

      completableFuture.complete(null);
   }

   public void renderPage(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float f = (float)n + 528.0F;
      float f2 = (float)n2 + 364.0F;
      instance.drawTextCenterTop(l, "Service Unavailable", f - 100.0F, f2 - 130.0F, -1, 25.0F, FontRegistry.interBold);
      this.retryButton
         .draw(
            l, 4616839855180L, f - (float)this.retryButton.getWidth() / 2.0F - 100.0F, f2 - (float)this.retryButton.getHeight() / 2.0F - 80.0F, renderContext
         );
   }

   public static void onConnectionResult(RelayServer.RelayConnection relayConnection, Throwable throwable) {
      CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
      NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Handshaking..");
      if (throwable != null) {
         relayConnectionFuture.complete(null);
         String message = throwable.getMessage();
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
         String str = message;
         String str2 = str;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation((int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Handshake failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         if (!relayConnection.isSocketConnected()) {
            relayConnectionFuture.complete(null);
            Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
            Notification.NotificationType notificationType6 = notificationType5;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               double d2 = Notification.notification.keepTime.getValue().doubleValue();
               Notification.NotificationType notificationType7 = notificationType6;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation((int)(d2 * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance2 = NotificationManager.instance;
                  Notification.NotificationType notificationType8 = notificationType7;

                  instance2.show("Connect failed", "再开一次", switch (notificationType8) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
               }
            }

            completableFuture.complete(null);
            return;
         }

         if (!relayConnection.isHandshakeFailed()) {
            relayConnection.skipHandshake(WebsocketClient.INSTANCE.getField340(), WebsocketClient.INSTANCE.getField360(), TimeUnit.SECONDS)
               .thenAccept(var1x -> onHandshakeResult(relayConnectionFuture, var1x));
         } else {
            relayConnectionFuture.complete(null);
         }
      }

      completableFuture.complete(null);
   }

   public static void onHandshakeResult2(CompletableFuture completableFuture, String str) {
      completableFuture.complete(null);
      if (str != null) {
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
         String str2 = str;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation((int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Handshake failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         Notification.NotificationType notificationType5 = Notification.NotificationType.ENABLED;
         String str4 = "Handshake successful";
         String str5 = str4;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str6 = str5;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation((int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Handshake", str6, switch (notificationType8) {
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

   public static void beginHandshake() {
      CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
      NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Handshaking..");

      try {
         Thread.sleep(2000L);
      } catch (InterruptedException interruptedException) {
         throw new RuntimeException(interruptedException);
      }

      CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture2 = NelServerLauncher.bfv2().bfv4();
      relayConnectionFuture2.whenComplete((var1, var2) -> onConnectResult(relayConnectionFuture, var1, var2));
   }

   public static void onHandshakeResult(CompletableFuture completableFuture, String str) {
      completableFuture.complete(null);
      if (str != null) {
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
         String str2 = str;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation((int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Handshake failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         Notification.NotificationType notificationType5 = Notification.NotificationType.ENABLED;
         String str4 = "Handshake successful";
         String str5 = str4;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str6 = str5;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation((int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Handshake", str6, switch (notificationType8) {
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

   static {
      clinit$body();
   }

   private static void clinit$body() {
      INTERCEPT_HOOKS = new HashMap(13);
      VERIFY_HOOKS = new HashMap(13);

   }
}
