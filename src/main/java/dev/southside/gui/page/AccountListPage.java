package dev.southside.gui.page;

import dev.southside.data.ApiResult;
import dev.southside.data.ColorPalette;
import dev.southside.data.RemoteAccount;
import dev.southside.gui.ComponentScreen;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.gui.widget.MenuButton;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.netease.NelScreen;
import dev.southside.netease.NelServerLauncher;
import dev.southside.proxy.RelayServer;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
import org.jetbrains.annotations.NotNull;

public class AccountListPage extends AbstractMenuPage {
   public final List<RemoteAccount> accounts = new ArrayList<>();
   public boolean rowsDirty;
   public final MenuButton refreshButton = new MenuButton(100, 35, "Refresh", ColorPalette.primary, 88569440906121L);
   public final MenuButton addButton = new MenuButton(100, 35, "Add", ColorPalette.primary, 88569440906121L);
   public CompletableFuture<Void> pendingRequest;
   public final List<AccountListPage.AccountRow> rows;
   public static String obfuscationKey;
   public static Map INTERCEPT_HOOKS;
   public static long LONG_VALUE;

   @Override
   public void onOpen() {
      NelServerLauncher.bfv2().bfv5().submit(this::refreshAccounts);
   }

   static {
      clinit$body();
   }

   public void fetchAccountsFromConnection(RelayServer.RelayConnection relayConnection) {
      relayConnection.protocol.listAccountsAsync(TimeUnit.SECONDS).thenAccept(this::onAccountsFetched);
   }

   @Override
   public boolean requiresConnection() {
      return true;
   }

   public static String getObfuscationKey() {
      return obfuscationKey;
   }

   public void openAddAccountPage() {
      NelScreen.instance.switchPage(new AddAccountPage(this), 111269124032852L);
   }

   public void onAccountsFetched(ApiResult apiResult) {
      this.pendingRequest.complete(null);
      if (apiResult.getError() != null) {
         String error = apiResult.getError();
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
         String str = error;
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

               instance.show("Fetch failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         this.accounts.clear();
         this.accounts.addAll((Collection<? extends RemoteAccount>)apiResult.getValue());
         this.rowsDirty = true;
      }

      this.refreshButton.setDisabled2(false);
      this.pendingRequest = null;
   }

   @Override
   public void renderPage2(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      int n3 = n + 15;
      int n4 = n2 + 10;
      getObfuscationKey();
      instance.drawTextLeftTop(l, "Accounts", (float)n3 + 30.0F, (float)n4 + 30.0F, -1, 28.0F, FontRegistry.interBold);
      this.refreshButton.draw(l, 4616839855180L, (float)n3 + 1056.0F - (float)(this.refreshButton.getWidth() * 2) - 40.0F - 10.0F, (float)n4, renderContext);
      this.addButton.draw(l, 4616839855180L, (float)n3 + 1056.0F - (float)this.refreshButton.getWidth() - 40.0F, (float)n4, renderContext);
      n4 += 60;
      instance.drawLine(l, (float)n3 + 40.0F, (float)n4, (float)n3 + 1056.0F - 50.0F, (float)n4, 78467745110131L, 1.0F, -14539994);
      float f = (float)n3 + 40.0F;
      float f2 = (float)n4 + 15.0F;
      if (this.rowsDirty) {
         this.rows.clear();

         for (RemoteAccount accountRowIterator : this.accounts) {
            this.rows.add(new AccountListPage.AccountRow(936, 60, ColorPalette.colorPalette, accountRowIterator));
         }

         this.rowsDirty = false;
      }

      if (this.accounts.isEmpty()) {
         instance.drawTextCenterTop(l, "No accounts", f + 500.5F - 40.0F, (float)n4 + 321.5F - 60.0F, -1, 28.0F, FontRegistry.interBold);
      } else {
         f2 += 10.0F;
         instance.drawTextLeftTop(l, "ID", f + 15.0F, f2 - 8.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold);
         float textWidth = instance.getTextWidth(l, "AAAAAAAAAA", 24.0F, FontRegistry.interRegular);
         instance.drawTextLeftTop(l, "CHANNEL", f + textWidth + 15.0F, f2 - 8.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold);
         instance.drawTextLeftTop(l, "STATUS", f + 936.0F - 85.0F, f2 - 8.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold);
         f2 += 5.0F;

         for (AccountListPage.AccountRow accountRow : this.rows) {
            accountRow.draw(l, 4616839855180L, f, f2, renderContext);
            f2 += (float)accountRow.getHeight() + 10.0F;
         }
      }
   }

   public CompletableFuture<Void> refreshAccounts() {
      getObfuscationKey();
      this.refreshButton.setDisabled2(true);
      if (this.pendingRequest == null) {
         this.pendingRequest = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(this::fetchAccountsFromConnection);
      }

      NelScreen.instance.notifications.setPendingTask(this.pendingRequest, "Fetching..");
      return this.pendingRequest;
   }

   public static void setObfuscationKey(String str) {
      obfuscationKey = str;
   }

   public AccountListPage() {
      super("Accounts");
      this.refreshButton.setAction(this::refreshAccounts);
      this.addButton.setAction(this::openAddAccountPage);
      this.rows = new ArrayList<>();
   }

   @SneakyThrows
   private static void clinit$body() {
      obfuscationKey = "QcHPTb";
      INTERCEPT_HOOKS = new HashMap(13);
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(132589211311044L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      byte b2 = -1;
      long l = 1126164694610279310L;
      byte[] bs3 = instance.doFinal(new byte[]{15, -96, -16, -46, -76, -44, -5, -114});
      long l2 = ((long)bs3[0] & 255L) << 56
         | ((long)bs3[1] & 255L) << 48
         | ((long)bs3[2] & 255L) << 40
         | ((long)bs3[3] & 255L) << 32
         | ((long)bs3[4] & 255L) << 24
         | ((long)bs3[5] & 255L) << 16
         | ((long)bs3[6] & 255L) << 8
         | (long)bs3[7] & 255L;
      LONG_VALUE = l2;
   }

   public class AccountRow extends GuiWidget {
      public final RemoteAccount account;
      public float hoverProgress = 0.0F;
      public final MenuButton loadButton = new MenuButton(45, 45, "▶", ColorPalette.colorPalette, 88569440906121L);
      public final MenuButton deleteButton = new MenuButton(45, 45, "×", ColorPalette.colorPalette, 88569440906121L);

      public void onProfileLoaded(CompletableFuture completableFuture, RemoteAccount remoteAccount, String str) {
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
                  EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance = NotificationManager.instance;
                  Notification.NotificationType notificationType4 = notificationType3;

                  instance.show("Loading profile failed", str3, switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }
         } else {
            NelScreen.instance.switchPage(new AccountDetailsPage(AccountListPage.this, remoteAccount, "4661334467366178884"), 111269124032852L);
         }
      }

      public AccountRow(int n, int n2, @NotNull ColorPalette colorPalette, RemoteAccount remoteAccount) {
         super(n, n2, colorPalette, true);
         this.loadButton.setCornerRadius(22.5F);
         this.deleteButton.setCornerRadius(22.5F);
         this.loadButton.setFontSize(18.0F);
         this.deleteButton.setFontSize(18.0F);
         ColorPalette colorPalette2 = new ColorPalette(-14539994, -13552840, 30997326182528L, -13157563);
         this.loadButton.setPalette(colorPalette2);
         this.deleteButton.setPalette(colorPalette2);
         this.account = remoteAccount;
         this.setPalette(new ColorPalette(-14539994, -14013392, 30997326182528L, -13552840));
         this.loadButton.setAction(() -> this.loadAccount(remoteAccount));
         this.deleteButton.setAction(this::deleteAccount);
      }

      public void onAccountDeleted(CompletableFuture completableFuture, ApiResult apiResult) {
         completableFuture.complete(null);
         if (apiResult.getError() == null) {
            String str = "'" + this.account.entityId + "' deleted";
            Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
            String str2 = str;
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

                  instance.show("Delete", str4, switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }

            MinecraftInstance.client.execute(AccountListPage.this::refreshAccounts);
         }
      }

      public void selectAccountOnConnection(CompletableFuture completableFuture, RemoteAccount remoteAccount, RelayServer.RelayConnection relayConnection) {
         relayConnection.protocol.selectAccountAsync(this.account.entityId, TimeUnit.SECONDS).thenAccept(var3x -> this.onProfileLoaded(completableFuture, remoteAccount, var3x));
      }

      public void deleteAccountOnConnection(CompletableFuture completableFuture, RelayServer.RelayConnection relayConnection) {
         relayConnection.protocol.deleteAccountAsync(this.account.entityId, TimeUnit.SECONDS).thenAccept(var2x -> this.onAccountDeleted(completableFuture, var2x));
      }

      @Override
      public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
         AccountListPage.getObfuscationKey();
         NanoVGRenderer instance = NanoVGRenderer.instance;
         this.updateMouseState(f, 35760205524711L, f2, renderContext);
         if (this.loadButton.isHovered() || this.deleteButton.isHovered()) {
            this.fillColor = this.palette.getStateColor(false, false);
         }

         instance.drawRoundedRect(l, f, f2, (float)this.width, 51467338689617L, (float)this.height, this.fillColor, 17.0F);
         float f3 = f2 + (float)this.getHeight() / 2.0F;
         instance.drawTextLeftTop(l, this.account.entityId, f + 15.0F, f3, -855638017, 24.0F, FontRegistry.interRegular);
         float textWidth = instance.getTextWidth(l, "AAAAAAAAAA", 24.0F, FontRegistry.interRegular);
         instance.drawTextLeftTop(l, this.account.channel, f + 15.0F + textWidth, f3, -855638017, 24.0F, FontRegistry.interRegular);
         instance.drawTextLeftTop(l, this.account.status, f + (float)this.getWidth() - 85.0F, f3, -855638017, 24.0F, FontRegistry.interRegular);
         float f4;
         if (this.hovered) {
            f4 = 1.0F;
         } else {
            f4 = 0.0F;
         }

         float f5 = 0.3F;
         this.hoverProgress = this.hoverProgress + (f4 - this.hoverProgress) * f5;
         if (this.hoverProgress > 0.01F) {
            float globalAlpha = instance.getGlobalAlpha();
            long l3 = 100978207465174L;
            float hoverProgress = this.hoverProgress;
            instance.setAlpha(l, hoverProgress);
            this.loadButton.draw(l, 4616839855180L, f + (float)this.getWidth() - 300.0F, f3 - (float)this.loadButton.getHeight() / 2.0F, renderContext);
            this.deleteButton
               .draw(
                  l,
                  4616839855180L,
                  f + (float)this.getWidth() - 300.0F + (float)this.loadButton.getWidth() + 10.0F,
                  f3 - (float)this.deleteButton.getHeight() / 2.0F,
                  renderContext
               );
            instance.setAlpha(l, globalAlpha);
         }
      }

      public void loadAccount(RemoteAccount remoteAccount) {
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(var3 -> this.selectAccountOnConnection(relayConnectionFuture, remoteAccount, var3));
         NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Loading");
      }

      public void deleteAccount() {
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(var2 -> this.deleteAccountOnConnection(relayConnectionFuture, var2));
         NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Loading");
      }
   }
}
