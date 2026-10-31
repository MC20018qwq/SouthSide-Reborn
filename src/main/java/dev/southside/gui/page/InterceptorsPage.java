package dev.southside.gui.page;

import dev.southside.data.ApiResult;
import dev.southside.data.ColorPalette;
import dev.southside.data.InterceptedGame;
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
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ServerInfo.ServerType;
import org.jetbrains.annotations.NotNull;

public class InterceptorsPage extends AbstractMenuPage {
   public final List<InterceptorsPage.InterceptorRow> rows = new ArrayList<>();

   @Override
   public void onOpen() {
      this.refreshInterceptors();
   }

   public InterceptorsPage() {
      super("Interceptors");
   }

   public void populateRows(RelayServer.RelayConnection relayConnection) {
      this.rows.clear();

      for (InterceptedGame interceptedGame : relayConnection.games) {
         this.rows.add(new InterceptorsPage.InterceptorRow(936, 60, ColorPalette.colorPalette, interceptedGame));
      }
   }

   @Override
   public boolean requiresConnection() {
      return true;
   }

   @Override
   public void renderPage2(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      int n3 = n + 15;
      int n4 = n2 + 10;
      instance.drawTextLeftTop(l, "Interceptors", (float)n3 + 30.0F, (float)n4 + 30.0F, -1, 28.0F, FontRegistry.interBold);
      n4 += 60;
      instance.drawLine(l, (float)n3 + 40.0F, (float)n4, (float)n3 + 1056.0F - 50.0F, (float)n4, 78467745110131L, 1.0F, -14539994);
      float f = (float)n3 + 40.0F;
      float f2 = (float)n4 + 15.0F;
      if (this.rows.isEmpty()) {
         instance.drawTextCenterTop(l, "No interceptors", f + 500.5F - 40.0F, (float)n4 + 321.5F - 60.0F, -1, 28.0F, FontRegistry.interBold);
      } else {
         f2 += 10.0F;
         instance.drawTextLeftTop(l, "SERVER", f + 15.0F, f2 - 8.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold);
         float textWidth = instance.getTextWidth(l, "AAAAAAAAAA", 24.0F, FontRegistry.interRegular);
         instance.drawTextLeftTop(l, "ROLE", f + textWidth + 15.0F, f2 - 8.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold);
         instance.drawTextLeftTop(l, "ADDRESS", f + 936.0F - 195.0F, f2 - 8.0F, Integer.MAX_VALUE, 12.0F, FontRegistry.interSemiBold);
         f2 += 5.0F;

         for (InterceptorsPage.InterceptorRow interceptorRow : this.rows) {
            interceptorRow.draw(l, 4616839855180L, f, f2, renderContext);
            f2 += (float)interceptorRow.getHeight() + 10.0F;
         }
      }
   }

   public void refreshInterceptors() {
      NelServerLauncher.bfv2().bfv4().thenAccept(this::populateRows);
   }

   public class InterceptorRow extends GuiWidget {
      public final InterceptedGame game;
      public float buttonRowAlpha = 0.0F;
      public final MenuButton joinButton = new MenuButton(45, 45, "▶", ColorPalette.colorPalette, 88569440906121L);
      public final MenuButton stopButton = new MenuButton(45, 45, "×", ColorPalette.colorPalette, 88569440906121L);

      public void stopGame() {
         CompletableFuture<RelayServer.RelayConnection> relayConnectionFuture = new CompletableFuture<>();
         NelServerLauncher.bfv2().bfv4().thenAccept(var2 -> this.stopGameOnConnection(relayConnectionFuture, var2));
         NelScreen.instance.notifications.setPendingTask(relayConnectionFuture, "Loading");
      }

      public void stopGameOnConnection(CompletableFuture completableFuture, RelayServer.RelayConnection relayConnection) {
         relayConnection.shutdownGamesAsync(List.of(this.game.getGuid()), TimeUnit.SECONDS).thenAccept(var2x -> this.onGameStopped(completableFuture, var2x));
      }

      public void connectToServer() {
         String str = "Joining: '" + this.game.getAddress() + "'";
         Notification.NotificationType notificationType = Notification.NotificationType.DISABLED;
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

               instance.show("Join", str4, switch (notificationType4) {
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
            ServerAddress.parse(this.game.getAddress()),
            new ServerInfo("jiji岛", this.game.getAddress(), ServerType.OTHER),
            false,
            null
         );
      }

      public void onGameStopped(CompletableFuture completableFuture, ApiResult apiResult) {
         completableFuture.complete(null);
         if (apiResult.getError() == null) {
            String str = "'" + this.game.getAddress() + "' stopped";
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

                  instance.show("Stop", str4, switch (notificationType4) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }

            InterceptorsPage.this.refreshInterceptors();
         }
      }

      public void scheduleConnect() {
         MinecraftInstance.client.execute(this::connectToServer);
      }

      public InterceptorRow(int n, int n2, @NotNull ColorPalette colorPalette, InterceptedGame interceptedGame) {
         super(n, n2, colorPalette, true);
         this.joinButton.setCornerRadius(22.5F);
         this.stopButton.setCornerRadius(22.5F);
         this.joinButton.setFontSize(18.0F);
         this.stopButton.setFontSize(18.0F);
         ColorPalette colorPalette2 = new ColorPalette(-14539994, -13552840, 30997326182528L, -13157563);
         this.joinButton.setPalette(colorPalette2);
         this.stopButton.setPalette(colorPalette2);
         this.game = interceptedGame;
         this.setPalette(new ColorPalette(-14539994, -14013392, 30997326182528L, -13552840));
         this.joinButton.setAction(this::scheduleConnect);
         this.stopButton.setAction(this::stopGame);
      }

      @Override
      public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         AccountListPage.getObfuscationKey();
         this.updateMouseState(f, 35760205524711L, f2, renderContext);
         if (this.joinButton.isHovered() || this.stopButton.isHovered()) {
            this.fillColor = this.palette.getStateColor(false, false);
         }

         instance.drawRoundedRect(l, f, f2, (float)this.width, 51467338689617L, (float)this.height, this.fillColor, 17.0F);
         float f3 = f2 + (float)this.getHeight() / 2.0F;
         instance.drawTextLeftTop(l, "布吉岛", f + 15.0F, f3, -855638017, 24.0F, FontRegistry.interRegular);
         float textWidth = instance.getTextWidth(l, "AAAAAAAAAA", 24.0F, FontRegistry.interRegular);
         instance.drawTextLeftTop(l, this.game.getRole(), f + 15.0F + textWidth, f3, -855638017, 24.0F, FontRegistry.interRegular);
         instance.drawTextLeftTop(l, this.game.getAddress(), f + (float)this.getWidth() - 195.0F, f3, -855638017, 24.0F, FontRegistry.interRegular);
         float f4;
         if (this.hovered) {
            f4 = 1.0F;
         } else {
            f4 = 0.0F;
         }

         float f5 = 0.3F;
         this.buttonRowAlpha = this.buttonRowAlpha + (f4 - this.buttonRowAlpha) * f5;
         if (this.buttonRowAlpha > 0.01F) {
            float globalAlpha = instance.getGlobalAlpha();
            long l3 = 100978207465174L;
            float buttonRowAlpha = this.buttonRowAlpha;
            instance.setAlpha(l, buttonRowAlpha);
            this.joinButton.draw(l, 4616839855180L, f + (float)this.getWidth() - 360.0F, f3 - (float)this.joinButton.getHeight() / 2.0F, renderContext);
            this.stopButton
               .draw(
                  l,
                  4616839855180L,
                  f + (float)this.getWidth() - 360.0F + (float)this.joinButton.getWidth() + 10.0F,
                  f3 - (float)this.stopButton.getHeight() / 2.0F,
                  renderContext
               );
            instance.setAlpha(l, globalAlpha);
         }
      }
   }
}
