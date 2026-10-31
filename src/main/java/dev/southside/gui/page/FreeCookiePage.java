package dev.southside.gui.page;

import dev.southside.Southside;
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
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Account;
import dev.southside.module.impl.client.Notification;
import dev.southside.netease.NelScreen;
import dev.southside.proxy.RelayServer;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.Nullable;

public class FreeCookiePage extends AbstractMenuPage {
   public static Account.AccountCredentials currentAccount;
   public final MenuButton getButton = new MenuButton(100, 35, "Get", ColorPalette.primary, 88569440906121L);
   public final MenuButton accountCopyButton = new MenuButton(35, 35, "C", ColorPalette.primary, 88569440906121L);
   public final MenuButton passwordCopyButton = new MenuButton(35, 35, "C", ColorPalette.primary, 88569440906121L);
   public final MenuButton toNelButton = new MenuButton(100, 35, "ToNEL", ColorPalette.primary, 88569440906121L);
   public final TextInputWidget accountField = new TextInputWidget(300, 50, "Account", false, false);
   public final TextInputWidget passwordField = new TextInputWidget(300, 50, "Password", false, false);
   public static Map INTERCEPT_HOOKS;

   public void onCredentialsFetched(CompletableFuture completableFuture, Account.AccountCredentials accountCredentials) {
      currentAccount = accountCredentials;
      this.accountField.setText(accountCredentials.account());
      this.passwordField.setText(accountCredentials.password());
      this.accountCopyButton.setDisabled2(false);
      this.passwordCopyButton.setDisabled2(false);
      this.getButton.setDisabled2(false);
      this.toNelButton.setDisabled2(false);
      Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
      Notification.NotificationType notificationType2 = notificationType;
      if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
         double d = Notification.notification.keepTime.getValue().doubleValue();
         Notification.NotificationType notificationType3 = notificationType2;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance = NotificationManager.instance;
            Notification.NotificationType notificationType4 = notificationType3;

            instance.show("FreeCookie", "获取成功", switch (notificationType4) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }

      completableFuture.complete(null);
   }

   public void notifyError(String str) {
      String str2 = "";
      if (str != null && !str.isEmpty()) {
         Notification.NotificationType notificationType = Notification.NotificationType.ERROR;
         String str3 = str2;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str4 = str3;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("FreeCookie", str4, switch (notificationType4) {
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

   static {
      clinit$body();
   }

   @Override
   public boolean requiresConnection() {
      return true;
   }

   @Nullable
   public Account getAccountModule() {
      Southside southside = Southside.INSTANCE;
      if (southside == null) {
         return null;
      } else {
         ModuleManager moduleManager = southside.getModuleManager();
         if (moduleManager == null) {
            return null;
         } else {
            Class<Account> clazz = Account.class;
            Class clazz2 = clazz;
            return (Account)moduleManager.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
         }
      }
   }

   @Override
   public void onOpen() {
      if (currentAccount != null) {
         this.accountField.setText(currentAccount.account());
         this.passwordField.setText(currentAccount.password());
      }
   }

   @Override
   public void onKeyPressed(int n) {
      super.onKeyPressed(n);
      this.accountField.keyPressed(n);
      this.passwordField.keyPressed(n);
   }

   public void startCookieFetch() {
      CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
      Account accountModule = this.getAccountModule();
      if (accountModule != null) {
         this.accountCopyButton.setDisabled2(true);
         this.passwordCopyButton.setDisabled2(true);
         this.getButton.setDisabled2(true);
         this.toNelButton.setDisabled2(true);
         accountModule.startFetchThread(var2 -> this.onCredentialsFetched(relayConnectionFuture, var2), FreeCookiePage::onFetchFailed);
         LoadingSpinner notifications = NelScreen.instance.notifications;
         notifications.setPendingTask(relayConnectionFuture, "正在获取..");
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

               instance.show("FreeCookie", "Account 模块不可用", switch (notificationType4) {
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

   public FreeCookiePage() {
      super("FreeCookie");
      this.accountField.setDisabled2(true);
      this.passwordField.setDisabled2(true);
      this.getButton.setAction(this::startCookieFetch);
      this.accountCopyButton.setAction(this::copyAccount);
      this.passwordCopyButton.setAction(this::copyPassword);
      this.toNelButton.setAction(this::openAddAccountPage);
   }

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      super.onMouseReleased(d, d2, n);
      this.accountField.onMouseReleased(n);
      this.passwordField.onMouseReleased(n);
   }

   @Override
   public void onMouseClicked(double d, double d2, int n) {
      super.onMouseClicked(d, d2, n);
      this.accountField.onClick(n);
      this.passwordField.onClick(n);
   }

   @Override
   public void onCharTyped(int n) {
      super.onCharTyped(n);
      this.accountField.charTyped(n);
      this.passwordField.charTyped(n);
   }

   public void openAddAccountPage() {
      if (currentAccount != null) {
         Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("FreeCookie", "正在转到Add界面", switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }

         NelScreen.instance.switchPage(new AddAccountPage(this, currentAccount), 111269124032852L);
      }
   }

   public static void onFetchFailed(String str) {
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

            instance.show("FreeCookie", str3, switch (notificationType4) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }
   }

   public void copyAccount() {
      this.notifyError(this.accountField.getText());
   }

   @Override
   public void renderPage2(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float f = (float)n + 528.0F - 70.0F;
      float f2 = (float)n2 + 130.0F;
      instance.drawTextCenterTop(l, "Free Cookie", f, f2, -1, 32.0F, FontRegistry.interBold);
      AccountListPage.getObfuscationKey();
      float f3 = f - (float)this.accountField.getWidth() / 2.0F;
      float f4 = f2 + 60.0F;
      this.accountField.draw(l, 4616839855180L, f3, f4, renderContext);
      this.passwordField.draw(l, 4616839855180L, f3, f4 + (float)this.accountField.getHeight() + 20.0F, renderContext);
      float f5 = f4 + (float)this.accountField.getHeight() + (float)this.passwordField.getHeight() + 40.0F;
      float f6 = f + (float)this.accountField.getWidth() / 2.0F;
      this.getButton.setDisabled2(true);
      this.toNelButton.draw(l, 4616839855180L, f6 - (float)this.getButton.getWidth(), f5, renderContext);
      this.getButton.draw(l, 4616839855180L, f6 - (float)this.getButton.getWidth() - (float)this.toNelButton.getWidth() - 10.0F, f5, renderContext);
      this.accountCopyButton.draw(l, 4616839855180L, f3 + (float)this.accountField.getWidth() + 10.0F, f4 + 7.0F, renderContext);
      this.passwordCopyButton
         .draw(l, 4616839855180L, f3 + (float)this.passwordField.getWidth() + 10.0F, f4 + (float)this.accountField.getHeight() + 27.0F, renderContext);
   }

   public void copyPassword() {
      this.notifyError(this.passwordField.getText());
   }

   private static void clinit$body() {
      INTERCEPT_HOOKS = new HashMap(13);
   }
}
