package dev.southside.gui.page;

import dev.southside.data.ColorPalette;
import dev.southside.gui.ComponentScreen;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.LoadingSpinner;
import dev.southside.gui.widget.MenuButton;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Account;
import dev.southside.module.impl.client.Notification;
import dev.southside.netease.NelScreen;
import dev.southside.netease.NelServerLauncher;
import dev.southside.proxy.RelayProtocolClient;
import dev.southside.proxy.RelayServer;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import dev.southside.util.http.HttpRequestFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class AddAccountPage extends AbstractMenuPage {
   public final AbstractMenuPage parentPage;
   public String captchaId;
   public boolean captchaRequired;
   public CompletableFuture<byte[]> captchaImage;
   public final MenuButton addButton = new MenuButton(100, 35, "Add", ColorPalette.primary, 88569440906121L);
   public final MenuButton cancelButton = new MenuButton(100, 35, "Cancel", ColorPalette.primary, 88569440906121L);
   public final TextInputWidget accountField = new TextInputWidget(300, 50, "Account / Cookie", false, false);
   public final TextInputWidget passwordField = new TextInputWidget(300, 50, "Password", false, false);
   public final TextInputWidget captchaField = new TextInputWidget(300, 50, "Captcha code", false, false);
   public String captchaFilePath;

   @Override
   public void onCharTyped(int n) {
      super.onCharTyped(n);
      this.accountField.charTyped(n);
      AccountListPage.getObfuscationKey();
      this.passwordField.charTyped(n);
      if (this.captchaRequired && this.captchaId != null) {
         this.captchaField.charTyped(n);
      }
   }

   public void downloadCaptcha() {
      this.captchaImage = new CompletableFuture<>();
      String captchaId2 = "https://ptlogin.4399.com/ptlogin/captcha.do?captchaId=" + this.captchaId;

      try {
         byte[] bytes = HttpRequestFactory.createGet(captchaId2).getBytes();
         this.captchaImage.complete(bytes);
      } catch (Throwable throwable) {
         String message = "captcha图片下载失败: " + throwable.getMessage();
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
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("ca failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }

         this.captchaImage = null;
      }
   }

   public AddAccountPage(AbstractMenuPage abstractMenuPage) {
      super("AddAccount");
      this.parentPage = abstractMenuPage;
      this.addButton.setAction(() -> this.submitAccount(abstractMenuPage));
      this.cancelButton.setAction(() -> returnToPage(abstractMenuPage));
   }

   @Override
   public void onMouseClicked(double d, double d2, int n) {
      AccountListPage.getObfuscationKey();
      super.onMouseClicked(d, d2, n);
      this.accountField.onClick(n);
      this.passwordField.onClick(n);
      if (this.captchaRequired && this.captchaId != null) {
         this.captchaField.onClick(n);
      }
   }

   @Override
   public void renderPage2(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      AccountListPage.getObfuscationKey();
      float f = (float)n + 528.0F - 70.0F;
      float f2 = (float)n2 + 130.0F;
      instance.drawTextCenterTop(l, "Add Account", f, f2, -1, 32.0F, FontRegistry.interBold);
      float f3 = f - (float)this.accountField.getWidth() / 2.0F;
      float f4 = f2 + 60.0F;
      this.accountField.draw(l, 4616839855180L, f3, f4, renderContext);
      this.passwordField.draw(l, 4616839855180L, f3, f4 + (float)this.accountField.getHeight() + 20.0F, renderContext);
      float f5 = f4 + (float)this.accountField.getHeight() + (float)this.passwordField.getHeight() + 40.0F;
      if (this.captchaRequired && this.captchaId != null) {
         this.captchaField
            .draw(l, 4616839855180L, f3, f4 + (float)this.accountField.getHeight() + 20.0F + (float)this.passwordField.getHeight() + 20.0F, renderContext);
         f5 += (float)this.captchaField.getHeight() + 20.0F;
      }

      float f6 = f + (float)this.accountField.getWidth() / 2.0F;
      this.cancelButton.draw(l, 4616839855180L, f6 - (float)this.cancelButton.getWidth(), f5, renderContext);
      this.addButton.draw(l, 4616839855180L, f6 - (float)this.cancelButton.getWidth() - (float)this.addButton.getWidth() - 10.0F, f5, renderContext);
      if (this.captchaRequired && this.captchaId != null && this.captchaImage != null && this.captchaImage.isDone()) {
         byte[] bs = this.captchaImage.resultNow();

         try {
            Path path = Files.createTempFile("capt" + this.captchaId, ".png");
            path.toFile().deleteOnExit();
            Files.write(path, bs);
            this.captchaFilePath = path.toAbsolutePath().toString();
         } catch (IOException ioException) {
            Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
            Notification.NotificationType notificationType2 = notificationType;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               double d = Notification.notification.keepTime.getValue().doubleValue();
               Notification.NotificationType notificationType3 = notificationType2;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance2 = NotificationManager.instance;
                  Notification.NotificationType notificationType4 = notificationType3;

                  instance2.show("Temp", "文件加载失败", switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }
         }

         String captchaFilePath = this.captchaFilePath;
         long l2 = 125219168861713L;
         float f7 = f6 - (float)this.cancelButton.getWidth() - (float)this.addButton.getWidth() - 10.0F;
         float f8 = f5 + 50.0F;
         float f9 = 100.0F;
         float f10 = 100.0F;
         float f11 = f8;
         float f12 = f7;
         String str = captchaFilePath;
         instance.drawImage2(l, str, f12, f11, f10, f9);
      }
   }

   public void submitAccount(AbstractMenuPage abstractMenuPage) {
      if (!this.accountField.getText().isEmpty()) {
         this.addButton.setDisabled2(true);
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         if (this.passwordField.getText().isEmpty()) {
            NelServerLauncher.bfv2().bfv4().thenAccept(var3 -> this.loginByCookieOnConnection(relayConnectionFuture, abstractMenuPage, var3));
         } else {
            NelServerLauncher.bfv2().bfv4().thenAccept(var3 -> this.login4399OnConnection(relayConnectionFuture, abstractMenuPage, var3));
         }

         LoadingSpinner notifications = NelScreen.instance.notifications;
         notifications.setPendingTask(relayConnectionFuture, "Requesting..");
      } else {
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Error", "请输入Cookie或有效账号", switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      }
   }

   @Override
   public boolean requiresConnection() {
      return true;
   }

   public static void returnToPage(AbstractMenuPage abstractMenuPage) {
      NelScreen.instance.switchPage(abstractMenuPage, 111269124032852L);
   }

   public AddAccountPage(AbstractMenuPage abstractMenuPage, Account.AccountCredentials accountCredentials) {
      this(abstractMenuPage);
      this.accountField.setText(accountCredentials.account());
      this.passwordField.setText(accountCredentials.password());
      this.captchaField.setText("");
      this.addButton.getAction().run();
   }

   public static void returnToPageAfterCookieLogin(AbstractMenuPage abstractMenuPage) {
      NelScreen.instance.switchPage(abstractMenuPage, 111269124032852L);
   }

   @Override
   public void onKeyPressed(int n) {
      AccountListPage.getObfuscationKey();
      super.onKeyPressed(n);
      this.accountField.keyPressed(n);
      this.passwordField.keyPressed(n);
      if (this.captchaRequired && this.captchaId != null) {
         this.captchaField.keyPressed(n);
      }
   }

   public void loginByCookieOnConnection(CompletableFuture completableFuture, AbstractMenuPage abstractMenuPage, RelayServer.RelayConnection relayConnection) {
      relayConnection.protocol.openServerAsync(this.accountField.getText(), TimeUnit.SECONDS).thenAccept(var3x -> this.onCookieLoginResult(completableFuture, abstractMenuPage, var3x));
   }

   public void on4399LoginResult(CompletableFuture completableFuture, AbstractMenuPage abstractMenuPage, String str) {
      completableFuture.complete(null);
      this.addButton.setDisabled2(false);
      if (str != null) {
         if (str.startsWith("@")) {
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

                  instance.show("Captcha", "需要Captcha", switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }

            String str2 = str.substring(1);
            this.captchaRequired = true;
            this.captchaId = str2;
            NelServerLauncher.bfv2().bfv5().submit(this::downloadCaptcha);
            NelScreen.instance.notifications.setPendingTask(this.captchaImage, "Downloading captcha..");
         } else {
            long l = 62770141819536L;
            Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
            String str3 = "Login failed";
            String str4 = str;
            String str5 = str3;
            Notification.NotificationType notificationType6 = notificationType5;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               double d2 = Notification.notification.keepTime.getValue().doubleValue();
               String str6 = str4;
               String str7 = str5;
               Notification.NotificationType notificationType7 = notificationType6;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance2 = NotificationManager.instance;
                  Notification.NotificationType notificationType8 = notificationType7;

                  instance2.show(str7, str6, switch (notificationType8) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
               }
            }
         }
      } else {
         Notification.NotificationType notificationType9 = Notification.NotificationType.ENABLED;
         String str8 = "Login successful";
         String str9 = str8;
         Notification.NotificationType notificationType10 = notificationType9;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d3 = Notification.notification.keepTime.getValue().doubleValue();
            String str10 = str9;
            Notification.NotificationType notificationType11 = notificationType10;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation3 = new EaseInOutQuadAnimation(133128760139964L, (int)(d3 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance3 = NotificationManager.instance;
               Notification.NotificationType notificationType12 = notificationType11;

               instance3.show("Added", str10, switch (notificationType12) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d3 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation3));
            }
         }

         if (abstractMenuPage instanceof AccountListPage accountListPage) {
            accountListPage.refreshAccounts().thenRun(() -> returnToPageAfterCaptchaLogin(abstractMenuPage));
         } else {
            NelScreen.instance.switchPage(abstractMenuPage, 111269124032852L);
         }
      }
   }

   public static void returnToPageAfterCaptchaLogin(AbstractMenuPage abstractMenuPage) {
      NelScreen.instance.switchPage(abstractMenuPage, 111269124032852L);
   }

   public void onCookieLoginResult(CompletableFuture completableFuture, AbstractMenuPage abstractMenuPage, String str) {
      AccountListPage.getObfuscationKey();
      completableFuture.complete(null);
      this.addButton.setDisabled2(false);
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
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Login failed", str3, switch (notificationType4) {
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
         String str4 = "Login successful";
         String str5 = str4;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str6 = str5;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Added", str6, switch (notificationType8) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
            }
         }

         if (abstractMenuPage instanceof AccountListPage accountListPage) {
            accountListPage.refreshAccounts().thenRun(() -> returnToPageAfterCookieLogin(abstractMenuPage));
         } else {
            NelScreen.instance.switchPage(abstractMenuPage, 111269124032852L);
         }
      }
   }

   public void login4399OnConnection(CompletableFuture completableFuture, AbstractMenuPage abstractMenuPage, RelayServer.RelayConnection relayConnection) {
      RelayProtocolClient protocol = relayConnection.protocol;
      String text = this.accountField.getText();
      String text2 = this.passwordField.getText();
      String captchaId = this.captchaId;
      RelayProtocolClient relayProtocolClient;
      String str;
      String str2;
      String str3;
      String str4;
      if (this.captchaId == null) {
         String captchaId2 = this.captchaId;
         String str5 = text2;
         String str6 = text;
         RelayProtocolClient relayProtocolClient2 = protocol;
         str4 = null;
         str3 = captchaId2;
         str2 = str5;
         str = str6;
         relayProtocolClient = relayProtocolClient2;
      } else {
         str4 = this.captchaField.getText();
         str3 = captchaId;
         str2 = text2;
         str = text;
         relayProtocolClient = protocol;
      }

      relayProtocolClient.login4399Async(str, str2, str3, str4, TimeUnit.SECONDS).thenAccept(var3x -> this.on4399LoginResult(completableFuture, abstractMenuPage, var3x));
   }

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      AccountListPage.getObfuscationKey();
      super.onMouseReleased(d, d2, n);
      this.accountField.onMouseReleased(n);
      this.passwordField.onMouseReleased(n);
      if (this.captchaRequired && this.captchaId != null) {
         this.captchaField.onMouseReleased(n);
      }
   }
}
