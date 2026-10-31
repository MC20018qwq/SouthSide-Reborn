package dev.southside.gui.page;

import dev.southside.data.ApiResult;
import dev.southside.data.ColorPalette;
import dev.southside.data.RemoteAccount;
import dev.southside.data.ServerEndpoint;
import dev.southside.data.ServerRole;
import dev.southside.gui.ComponentScreen;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.gui.widget.LoadingSpinner;
import dev.southside.gui.widget.MenuButton;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.netease.NelScreen;
import dev.southside.netease.NelServerLauncher;
import dev.southside.proxy.RelayServer;
import dev.southside.util.ColorUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.Generated;
import lombok.SneakyThrows;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ServerInfo.ServerType;
import org.jetbrains.annotations.NotNull;

public class AccountDetailsPage extends AbstractMenuPage {
   public final AccountListPage accountListPage;
   public final RemoteAccount account;
   public final String serverId;
   public final MenuButton joinButton = new MenuButton(100, 35, "Join", ColorPalette.primary, 88569440906121L);
   public final TextInputWidget nameField = new TextInputWidget(300, 50, "name", false, false);
   public final MenuButton addButton = new MenuButton(100, 50, "Add", ColorPalette.primary, 88569440906121L);
   public final MenuButton refreshButton = new MenuButton(100, 35, "Refresh", ColorPalette.primary, 88569440906121L);
   public final MenuButton cancelButton = new MenuButton(100, 35, "Cancel", ColorPalette.primary, 88569440906121L);
   public final List<ServerRole> roles = new ArrayList<>();
   public Future<RelayServer.RelayConnection> completableFuture;
   public AccountDetailsPage.RoleTabBar roleTabBar;
   public static Map INTERCEPT_HOOKS;
   public static Map VERIFY_HOOKS;

   @Override
   public void onKeyPressed(int n) {
      super.onKeyPressed(n);
      this.nameField.keyPressed(n);
   }

   public void onRolesFetched(CompletableFuture completableFuture, ApiResult apiResult) {
      completableFuture.complete(null);
      this.refreshButton.setDisabled2(false);
      if (apiResult.getError() == null) {
         this.roles.clear();
         this.roles.addAll((Collection<? extends ServerRole>)apiResult.getValue());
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

               instance.show("Fetching success", "", switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }

         this.roleTabBar = new AccountDetailsPage.RoleTabBar(300, 120, ColorPalette.secondary, false);
      } else {
         String error = apiResult.getError();
         Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
         String str = error;
         String str2 = str;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Fetching failed", str3, switch (notificationType8) {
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

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      super.onMouseReleased(d, d2, n);
      this.nameField.onMouseReleased(n);
   }

   static {
      clinit$body();
   }

   @Override
   public boolean requiresConnection() {
      return true;
   }

   public void createRole(String str) {
      if (!this.nameField.getText().isEmpty()) {
         this.addButton.setDisabled2(true);
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(var3 -> this.createRoleOnConnection(str, relayConnectionFuture, var3));
         this.completableFuture = relayConnectionFuture;
         LoadingSpinner notifications = NelScreen.instance.notifications;
         notifications.setPendingTask(relayConnectionFuture, "Creating role..");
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

               instance.show("Add", "名字为空", switch (notificationType4) {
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

   public void refreshRoles(String str) {
      if (this.completableFuture == null || this.completableFuture.isDone()) {
         this.refreshButton.setDisabled2(true);
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(var3 -> this.refreshRolesFromConnection(str, relayConnectionFuture, var3));
         this.completableFuture = relayConnectionFuture;
         LoadingSpinner notifications = NelScreen.instance.notifications;
         notifications.setPendingTask(relayConnectionFuture, "Fetching roles..");
      }
   }

   public void onRoleCreated(RelayServer.RelayConnection relayConnection, String str, CompletableFuture completableFuture, ApiResult apiResult) {
      if (apiResult.getError() == null) {
         String str2 = "Role '" + this.nameField.getText() + "' created";
         Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
         String str3 = str2;
         String str4 = str3;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str5 = str4;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Role", str5, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }

         relayConnection.protocol.openServerAsync2(str, TimeUnit.SECONDS).thenAccept(var2x -> this.onRolesRefreshed(completableFuture, var2x));
      } else {
         String error = apiResult.getError();
         Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
         String str6 = error;
         String str7 = str6;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str8 = str7;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Create failed", str8, switch (notificationType8) {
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

   public static void joinServer(String str) {
      String str2 = "Joining: '" + str + "'";
      Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
      String str3 = str2;
      String str4 = str3;
      Notification.NotificationType notificationType2 = notificationType;
      if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
         double d = Notification.notification.keepTime.getValue().doubleValue();
         String str5 = str4;
         Notification.NotificationType notificationType3 = notificationType2;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance = NotificationManager.instance;
            Notification.NotificationType notificationType4 = notificationType3;

            instance.show("Join", str5, switch (notificationType4) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }

      ConnectScreen.connect(
         MinecraftInstance.client.currentScreen,
         MinecraftInstance.client,
         ServerAddress.parse(str),
         new ServerInfo("jiji岛", str, ServerType.OTHER),
         false,
         null
      );
   }

   public AccountDetailsPage(AccountListPage accountListPage, RemoteAccount remoteAccount, String str) {
      super("AccountDetails");
      this.accountListPage = accountListPage;
      this.account = remoteAccount;
      this.serverId = str;
      this.cancelButton.setAction(() -> showAccountListPage(accountListPage));
      this.joinButton.setAction(() -> this.joinSelectedRole(str));
      this.refreshButton.setAction(() -> this.refreshRoles(str));
      this.addButton.setAction(() -> this.createRole(str));
   }

   public void onRolesRefreshed(CompletableFuture completableFuture, ApiResult apiResult) {
      completableFuture.complete(null);
      this.addButton.setDisabled2(false);
      if (apiResult.getError() == null) {
         this.roles.clear();
         this.roles.addAll((Collection<? extends ServerRole>)apiResult.getValue());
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

               instance.show("Fetching success", "", switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }

         this.roleTabBar = new AccountDetailsPage.RoleTabBar(300, 120, ColorPalette.secondary, false);
      } else {
         String error = apiResult.getError();
         Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
         String str = error;
         String str2 = str;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Fetching failed", str3, switch (notificationType8) {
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

   @Override
   public void onCharTyped(int n) {
      super.onCharTyped(n);
      this.nameField.charTyped(n);
   }

   public void refreshRolesFromConnection(String str, CompletableFuture completableFuture, RelayServer.RelayConnection relayConnection) {
      relayConnection.protocol.openServerAsync2(str, TimeUnit.SECONDS).thenAccept(var2x -> this.onRolesFetched(completableFuture, var2x));
   }

   @Override
   public void onMouseClicked(double d, double d2, int n) {
      super.onMouseClicked(d, d2, n);
      this.nameField.onClick(n);
   }

   public static void showAccountListPage(AccountListPage accountListPage) {
      NelScreen.instance.switchPage(accountListPage, 111269124032852L);
   }

   public void fetchRolesWithConnection(CompletableFuture completableFuture, RelayServer.RelayConnection relayConnection) {
      relayConnection.protocol.openServerAsync2(this.serverId, TimeUnit.SECONDS).thenAccept(var2x -> this.onRolesFetchedOrCreated(completableFuture, var2x));
   }

   public void createRoleOnConnection(String str, CompletableFuture completableFuture, RelayServer.RelayConnection relayConnection) {
      relayConnection.protocol.createRoleAsync(str, this.nameField.getText(), TimeUnit.SECONDS).thenAccept(var4 -> this.onRoleCreated(relayConnection, str, completableFuture, var4));
   }

   public void onRolesFetchedOrCreated(CompletableFuture completableFuture, ApiResult apiResult) {
      AccountListPage.getObfuscationKey();
      completableFuture.complete(null);
      this.addButton.setDisabled2(false);
      this.refreshButton.setDisabled2(false);
      if (apiResult.getError() == null) {
         this.roles.clear();
         this.roles.addAll((Collection<? extends ServerRole>)apiResult.getValue());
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

               instance.show("Fetching success", "", switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }

         this.roleTabBar = new AccountDetailsPage.RoleTabBar(300, 120, ColorPalette.secondary, false);
      } else {
         String error = apiResult.getError();
         Notification.NotificationType notificationType5 = Notification.NotificationType.DISABLED;
         String str = error;
         String str2 = str;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str3 = str2;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Fetching failed", str3, switch (notificationType8) {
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

   public void loginAndJoinRole(String str, ServerRole serverRole, CompletableFuture completableFuture, RelayServer.RelayConnection relayConnection) {
      TimeUnit timeUnit = TimeUnit.SECONDS;
      relayConnection.loginAndJoin(new Object[]{str, serverRole.id, "布吉岛", 100L, timeUnit}).thenAccept(var2x -> this.onJoinResult(completableFuture, var2x));
   }

   public void onJoinResult(CompletableFuture completableFuture, ApiResult apiResult) {
      AccountListPage.getObfuscationKey();
      this.joinButton.setDisabled2(false);
      this.cancelButton.setDisabled2(false);
      if (apiResult.getValue() != null) {
         String address = ((ServerEndpoint)apiResult.getValue()).getAddress();
         MinecraftInstance.client.execute(() -> joinServer(address));
      } else {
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

               instance.show("Join failed", str3, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      }

      completableFuture.complete(null);
   }

   public void joinSelectedRole(String str) {
      if (this.roleTabBar != null) {
         int selectedIndex = this.roleTabBar.selectedIndex;
         ServerRole serverRole = this.roleTabBar.tabs.get(selectedIndex).role;
         this.cancelButton.setDisabled2(true);
         this.joinButton.setDisabled2(true);
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(var4 -> this.loginAndJoinRole(str, serverRole, relayConnectionFuture, var4));
         LoadingSpinner notifications = NelScreen.instance.notifications;
         notifications.setPendingTask(relayConnectionFuture, "Starting...");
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

               instance.show("Join failed", "未获取到角色信息", switch (notificationType4) {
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
   public void renderPage2(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      int n3 = n + 15;
      int n4 = n2 + 10;
      instance.drawTextLeftTop(l, "Account - " + this.account.entityId, (float)n3 + 30.0F, (float)n4 + 30.0F, -1, 28.0F, FontRegistry.interBold);
      n4 += 60;
      instance.drawLine(l, (float)n3 + 40.0F, (float)n4, (float)n3 + 1056.0F - 50.0F, (float)n4, 78467745110131L, 1.0F, -14539994);
      float f = (float)n3 + 80.0F;
      float f2 = (float)n4 + 45.0F;
      instance.drawTextLeftTop(l, "SERVER ID: ", f, f2, Integer.MAX_VALUE, 20.0F, FontRegistry.interSemiBold);
      float textWidth = instance.getTextWidth(l, "CHARACTERS: ", 20.0F, FontRegistry.interSemiBold);
      instance.drawTextLeftTop(l, this.serverId, f + textWidth + 15.0F, f2, -855638017, 20.0F, FontRegistry.interSemiBold);
      f2 += 60.0F;
      instance.drawTextLeftTop(l, "CHANNEL: ", f, f2, Integer.MAX_VALUE, 20.0F, FontRegistry.interSemiBold);
      instance.drawTextLeftTop(l, this.account.channel.toUpperCase(Locale.ROOT), f + textWidth + 15.0F, f2, -855638017, 20.0F, FontRegistry.interSemiBold);
      f2 += 60.0F;
      instance.drawTextLeftTop(l, "CHARACTERS: ", f, f2, Integer.MAX_VALUE, 20.0F, FontRegistry.interSemiBold);
      this.refreshButton.draw(l, 4616839855180L, f + textWidth + 15.0F, f2 + 140.0F, renderContext);
      this.joinButton.draw(l, 4616839855180L, f + textWidth + 15.0F + (float)this.refreshButton.getWidth() + 10.0F, f2 + 140.0F, renderContext);
      this.nameField.draw(l, 4616839855180L, f + textWidth + 15.0F, f2 + 140.0F + (float)this.joinButton.getHeight() + 20.0F, renderContext);
      this.addButton
         .draw(
            l,
            4616839855180L,
            f + textWidth + 15.0F + (float)this.nameField.getWidth() + 10.0F,
            f2 + 140.0F + (float)this.joinButton.getHeight() + 20.0F,
            renderContext
         );
      this.cancelButton
         .draw(
            l,
            4616839855180L,
            f + textWidth + 15.0F,
            f2 + 140.0F + (float)this.joinButton.getHeight() + 20.0F + (float)this.nameField.getHeight() + 20.0F,
            renderContext
         );
      if (this.completableFuture != null && this.completableFuture.isDone() && this.roleTabBar != null) {
         this.roleTabBar.draw(l, 4616839855180L, f + textWidth + 15.0F, f2 - 10.0F, renderContext);
      } else {
         instance.drawTextLeftTop(l, "Unfetched", f + textWidth + 15.0F, f2, -855638017, 20.0F, FontRegistry.interSemiBold);
      }
   }

   @Override
   public void onOpen() {
      super.onOpen();
      this.addButton.setDisabled2(true);
      this.refreshButton.setDisabled2(true);
      CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
      NelServerLauncher.bfv2().bfv4().thenAccept(var2 -> this.fetchRolesWithConnection(relayConnectionFuture, var2));
      this.completableFuture = relayConnectionFuture;
      NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Fetching roles..");
   }

   @SneakyThrows
   private static void clinit$body() {
      INTERCEPT_HOOKS = new HashMap(13);
      VERIFY_HOOKS = new HashMap(13);
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{0, 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(90866471864885L << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b = b;
      }

      cipher.init(b, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      long[] ls = new long[4];
      int n2 = 0;
      String str = "ûPø5ån\u009akÁr]\u001b¸¶\u0000\u0000";
      int n3 = str.length();
      byte b2 = 0;

      label29:
      while (true) {
         int n4 = b2;
         b2 += 8;
         byte[] bytes = str.substring(n4, b2).getBytes("ISO-8859-1");
         n4 = n2++;
         long l = ((long)bytes[0] & 255L) << 56
            | ((long)bytes[1] & 255L) << 48
            | ((long)bytes[2] & 255L) << 40
            | ((long)bytes[3] & 255L) << 32
            | ((long)bytes[4] & 255L) << 24
            | ((long)bytes[5] & 255L) << 16
            | ((long)bytes[6] & 255L) << 8
            | (long)bytes[7] & 255L;
         byte b3 = -1;
         long l2 = l;
         int n5 = n4;
         long[] ls2 = ls;

         while (true) {
            byte[] bs3 = instance.doFinal(
               new byte[]{
                  (byte)((int)(l2 >>> 56)),
                  (byte)((int)(l2 >>> 48)),
                  (byte)((int)(l2 >>> 40)),
                  (byte)((int)(l2 >>> 32)),
                  (byte)((int)(l2 >>> 24)),
                  (byte)((int)(l2 >>> 16)),
                  (byte)((int)(l2 >>> 8)),
                  (byte)((int)l2)
               }
            );
            long l3 = ((long)bs3[0] & 255L) << 56
               | ((long)bs3[1] & 255L) << 48
               | ((long)bs3[2] & 255L) << 40
               | ((long)bs3[3] & 255L) << 32
               | ((long)bs3[4] & 255L) << 24
               | ((long)bs3[5] & 255L) << 16
               | ((long)bs3[6] & 255L) << 8
               | (long)bs3[7] & 255L;
            switch (b3) {
               case 0:
                  long l4 = l3;
                  ls2[n5] = l4;
                  if (b2 >= n3) {
                     return;
                  }
                  break;
               default:
                  long l5 = l3;
                  ls2[n5] = l5;
                  if (b2 < n3) {
                     continue label29;
                  }

                  str = "\u0005\u0098¦?9M9\u008b\u0011ö»\"q£3$";
                  n3 = str.length();
                  b2 = 0;
            }

            int n6 = b2;
            b2 += 8;
            bytes = str.substring(n6, b2).getBytes("ISO-8859-1");
            n6 = n2++;
            long l6 = ((long)bytes[0] & 255L) << 56
               | ((long)bytes[1] & 255L) << 48
               | ((long)bytes[2] & 255L) << 40
               | ((long)bytes[3] & 255L) << 32
               | ((long)bytes[4] & 255L) << 24
               | ((long)bytes[5] & 255L) << 16
               | ((long)bytes[6] & 255L) << 8
               | (long)bytes[7] & 255L;
            b3 = 0;
            l2 = l6;
            n5 = n6;
            ls2 = ls;
         }
      }
   }

   public static class RoleTab extends GuiWidget {
      public final ServerRole role;
      public String text;
      public final int textAlign;
      public float fontSize;
      public float cornerRadius;
      public final float floatValue3;
      public final float textOffsetX;
      public float lastDrawX;
      public float lastDrawY;
      public static final int INT_VALUE = 0;
      public static final int INT_VALUE2 = 2;
      public static final int INT_VALUE3 = 3;
      public boolean interactive = false;
      public Runnable runnable;

      public RoleTab(long l, int n, @NotNull int n2, @NotNull ColorPalette colorPalette, int n3, ServerRole serverRole) {
         super(n, n2, colorPalette, true);
         this.role = serverRole;
         this.textAlign = 2;
         this.floatValue3 = 0.0F;
         this.textOffsetX = 0.0F;
         this.cornerRadius = 3.0F;
         this.fontSize = 20.0F;
      }

      @Override
      public void setSelected(boolean flag) {
         this.selected = flag;
         if (flag && this.interactive) {
            this.setPalette(ColorPalette.primary);
         } else if (this.interactive) {
            this.setPalette(ColorPalette.secondary);
         }
      }

      @Override
      public void onClick(long l) {
         if (!this.disabled) {
            if (this.runnable != null) {
               this.runnable.run();
            }

            if (this.interactive && this.selected) {
               this.setPalette(ColorPalette.primary);
            } else if (this.interactive) {
               this.setPalette(ColorPalette.secondary);
            }
         }
      }

      @Generated
      public void setFontSize(float f) {
         this.fontSize = f;
      }

      public boolean hasAction() {
         boolean flag;
         if (this.runnable != null) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }

      public String getText() {
         return this.text;
      }

      @Generated
      public void setCornerRadius(float f) {
         this.cornerRadius = f;
      }

      public void setText(String str) {
         this.text = str;
      }

      public void setInteractive(boolean flag) {
         this.interactive = flag;
      }

      @Override
      public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         this.lastDrawX = f;
         this.lastDrawY = f2;
         this.updateMouseState(f, 35760205524711L, f2, renderContext);
         float globalAlpha = instance.getGlobalAlpha();
         if (this.disabled) {
            instance.setAlpha(l, 0.5F);
         }

         float f3 = 0.0F;
         int n;
         if (this.colorPalette != ColorPalette.outline && this.colorPalette != ColorPalette.dangerTertiary) {
            instance.drawRoundedRect(l, f, f2, (float)this.textAlign, 51467338689617L, (float)this.height, this.fillColor, this.cornerRadius);
            n = ColorUtil.packAlphaRgb(-1, (int)(this.palette.getAlpha() * 255.0F));
         } else {
            n = this.fillColor;
         }

         float f4 = f + (float)this.textAlign / 2.0F;
         float f5 = f2 + (float)this.height / 2.0F + this.fontSize / 8.0F;
         if (this.role != null) {
            f3 += instance.getTextWidth(l, this.role.name, this.fontSize, FontRegistry.defaultFont);
         }

         if (this.textAlign == 2) {
            if (this.role != null) {
               instance.drawTextLeftTop(l, this.role.name, f4 - f3 / 2.0F, f5, n, this.fontSize, FontRegistry.defaultFont);
            }
         } else if (this.textAlign == 3) {
            if (this.role != null) {
               instance.drawTextLeftTop(l, this.role.name, f4 - f3 / 2.0F, f5, n, this.fontSize, FontRegistry.defaultFont);
            }
         } else if (this.textAlign == 0) {
            f3 = this.textOffsetX;
            if (this.role != null) {
               instance.drawTextLeftTop(l, this.role.name, f + f3, f5, n, this.fontSize, FontRegistry.defaultFont);
            }
         }

         if (this.disabled) {
            instance.setAlpha(l, globalAlpha);
         }
      }

      public void setAction(Runnable runnable) {
         this.runnable = runnable;
      }
   }

   public class RoleTabBar extends GuiWidget {
      public boolean hasSelection;
      public final List<AccountDetailsPage.RoleTab> tabs = new ArrayList<>();
      public int selectedIndex;
      public Animation indicatorAnim;
      public Animation indicatorSizeAnim;
      public int lastMouseY;
      public int unusedHeightAccumulator;

      public void selectTab(AccountDetailsPage.RoleTab roleTab) {
         this.selectTab(roleTab, false);
      }

      @Override
      public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         AccountListPage.getObfuscationKey();
         this.updateMouseState(f, 35760205524711L, f2, renderContext);
         instance.drawRoundedRect(l, f, f2, (float)this.selectedIndex, 51467338689617L, (float)this.lastMouseY, this.fillColor, 3.0F);
         this.lastMouseY = (int)f2;

         for (AccountDetailsPage.RoleTab roleTabIterator2 : this.tabs) {
            if (roleTabIterator2.wasClicked()) {
               this.selectTab(roleTabIterator2, false);
               break;
            }
         }

         if (this.indicatorAnim != null) {
            float f3 = f2 + this.indicatorAnim.getCurrentValue() - (this.indicatorSizeAnim.getCurrentValue() - 36.0F) / 2.0F;
            float width = (float)this.getWidth();
            float f4 = 0.0F;
            instance.drawRoundedRect(l, f, f3, width, 51467338689617L, this.indicatorSizeAnim.advance(f4), -15445300, 3.0F);
            if (this.indicatorAnim.isFinished() && this.indicatorSizeAnim.isFinished()) {
               this.indicatorAnim = null;
               this.indicatorSizeAnim = null;
               this.tabs.get(this.selectedIndex).setPalette(ColorPalette.primary);
            }
         }

         float f5 = f2;

         for (AccountDetailsPage.RoleTab roleTab : this.tabs) {
            roleTab.draw(l, 4616839855180L, f, f5, renderContext);
            f5 += (float)roleTab.getHeight();
         }

         this.unusedHeightAccumulator = 0;
      }

      public void selectTab(AccountDetailsPage.RoleTab roleTab, boolean flag) {
         if (!roleTab.equals(this.tabs.get(this.selectedIndex)) || !this.hasSelection) {
            this.hasSelection = true;
            this.tabs.get(this.selectedIndex).setPalette(ColorPalette.outline);
            if (flag) {
               this.indicatorAnim = new InstantAnimation(121613485929193L, roleTab.lastDrawY - (float)this.lastMouseY);
            } else {
               this.indicatorAnim = new EaseOutExpoAnimation(
                  300, this.tabs.get(this.selectedIndex).lastDrawY - (float)this.lastMouseY, roleTab.lastDrawY - (float)this.lastMouseY, false
               );
            }

            this.indicatorSizeAnim = new InstantAnimation(121613485929193L, (float)this.getHeight() / 3.0F);
            this.selectedIndex = this.tabs.indexOf(roleTab);
         }
      }

      public RoleTabBar(int n, int n2, @NotNull ColorPalette colorPalette, boolean flag) {
         super(n, n2, colorPalette, flag);

         for (ServerRole serverRole : AccountDetailsPage.this.roles) {
            this.tabs.add(new AccountDetailsPage.RoleTab(6402L, this.getWidth(), this.getHeight() / 3, ColorPalette.outline, -1145631181, serverRole));
         }

         if (!this.tabs.isEmpty()) {
            this.tabs.get(0).setPalette(ColorPalette.primary);
         }

         this.selectedIndex = 0;
         this.indicatorAnim = null;
         this.indicatorSizeAnim = null;
      }
   }
}
