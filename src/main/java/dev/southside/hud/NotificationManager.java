package dev.southside.hud;

import dev.southside.config.ClientPreferences;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientRenderEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.util.ClientPlatform;
import dev.southside.util.MinecraftUtil;
import dev.southside.util.WindowUtil;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import dev.southside.util.render.DrawableTexture;
import dev.southside.util.render.SvgIcons;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import org.jetbrains.annotations.Nullable;

public final class NotificationManager {
   public static final NotificationManager instance = new NotificationManager();
   public final LinkedHashMap<NotificationPopup, Animation> notifications = new LinkedHashMap<>();
   public final float defaultDurationMs = 4000.0F;
   public float frameDelta = 0.0F;
   public Animation welcomeAnimation;
   public static final DrawableTexture defaultIcon = new DrawableTexture(SvgIcons.defaultNotificationIcon);
   public static final File crashPatchDir;
   public static final File crashPatchDirLegacy;
   public static final String[] STRING_ARRAY = new String[]{
      "./OneConfig/CrashPatch/SKYCLIENT", "Welcome to Southside!", "./W-OVERFLOW/CrashPatch/SKYCLIENT", "Press '", "' to open the Click GUI."
   };

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture, float f, @Nullable Runnable runnable) {
      this.show(str, str2, drawableTexture, f, null, runnable);
   }

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture, float f) {
      this.show(str, str2, drawableTexture, f, 4322006384202L, (Callable)null);
   }

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture, @Nullable Runnable runnable) {
      this.show(str, str2, drawableTexture, 4000.0F, runnable);
   }

   public void show(String str, String str2, float f, @Nullable Callable callable) {
      this.show(str, str2, f, callable, null);
   }

   private NotificationManager() {
   }

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture, float f, @Nullable long l, @Nullable Callable callable) {
      this.show(str, str2, drawableTexture, f, callable, null);
   }

   public static void openClickGui() {
      ScreenManager.openScreen(ClickGuiScreen.getInstance());
   }

   public void show(String str, String str2, float f, @Nullable Runnable runnable) {
      this.show(str, str2, f, null, runnable);
   }

   public void show(String str, String str2, @Nullable Runnable runnable) {
      this.show(str, str2, 4000.0F, runnable);
   }

   public void renderNotifications(long l) {
      float f = -16.0F;
      float notificationScale = ClickGuiScreen.getNotificationScale();

      for (Entry entry : this.notifications.entrySet()) {
         if (((Animation)entry.getValue()).getEndValue() == -1.0F) {
            entry.setValue(new InstantAnimation(121613485929193L, f));
         } else if (f != ((Animation)entry.getValue()).getEndValue()) {
            Animation animation = (Animation)entry.getValue();
            float f2 = 0.0F;
            entry.setValue(new EaseInOutQuadAnimation(133128760139964L, 250, animation.advance(f2), f, false));
         }

         float f3 = ((NotificationPopup)entry.getKey())
            .drawNotification(
               l, (float)WindowUtil.getFramebufferHeight() / notificationScale + ((Animation)entry.getValue()).advance(this.frameDelta), notificationScale, this.frameDelta
            );
         f -= f3 + 16.0F;
      }

      this.notifications.entrySet().removeIf(NotificationManager::renderNotifications);
   }

   public void show(String str, String str2) {
      this.show(str, str2, (Callable)null);
   }

   public void show(String str, String str2, @Nullable Callable callable) {
      this.show(str, str2, 4000.0F, callable);
   }

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture) {
      this.show(str, str2, drawableTexture, (Callable)null);
   }

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture, float f, @Nullable Callable callable, @Nullable Runnable runnable) {
      NotificationPopup notificationPopup = new NotificationPopup(str, str2, drawableTexture, f, callable, runnable);
      this.notifications.put(notificationPopup, new InstantAnimation(133241366674721L, -1.0F));
   }

   @EventTarget
   public void onClientRender(ClientRenderEvent clientRenderEvent) {
      if (clientRenderEvent.fqf$0 == EventPhase.PRE) {
         this.frameDelta = this.frameDelta + ScreenManager.getFrameDelta();
      } else if (this.notifications.isEmpty()) {
         this.frameDelta = 0.0F;
      } else {
         NanoVGRenderer.instance.renderFrame(this::renderNotifications);
         this.frameDelta = 0.0F;
      }
   }

   public static boolean renderNotifications(Entry<NotificationPopup, Animation> entry) {
      return entry.getKey().isFinished();
   }

   public void show(String str, String str2, float f, @Nullable Callable callable, @Nullable Runnable runnable) {
      this.show(str, str2, null, f, callable, runnable);
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if ((Boolean)ClientPreferences.configLoaded.getValue()
         && clientTickPostEvent.getPhase() == EventPhase.PRE
         && !(ClientPlatform.getScreenManager().getScreen() instanceof ClickGuiScreen)
         && ClientPlatform.getConnectionInfo().hasPlayer()
         && MinecraftUtil.getClient().player.age > 20) {
         ClientPreferences.configLoaded.setValue(false);
         ClientPreferences.isSmartResetEnabled(57435922473901L).save();
         this.welcomeAnimation = new EaseInOutQuadAnimation(133128760139964L, 4000, 0.0F, 1.0F, false);
         String str = "Press '" + ClientPreferences.instance.clickGUIKeybind.getValue().getDisplayName() + "' to open the Click GUI.";
         DrawableTexture drawableTexture = new DrawableTexture(SvgIcons.brandLogoIcon);
         Callable callable = this::getWelcomeProgress;
         Runnable runnable = NotificationManager::openClickGui;
         Callable callable2 = callable;
         float f = -1.0F;
         DrawableTexture drawableTexture2 = drawableTexture;
         this.show("Welcome to Southside!", str, drawableTexture2, f, callable2, runnable);
      }
   }

   public Float getWelcomeProgress() throws Exception {
      if (!(ClientPlatform.getScreenManager().getScreen() instanceof ClickGuiScreen) && !ClientPreferences.preferencesLoaded) {
         return 0.0F;
      } else {
         ClientPreferences.preferencesLoaded = true;
         ClientPreferences.isSmartResetEnabled(57435922473901L).save();
         return this.welcomeAnimation.advance(ScreenManager.getFrameDelta());
      }
   }

   public void show(String str, String str2, @Nullable DrawableTexture drawableTexture, @Nullable Callable callable) {
      this.show(str, str2, drawableTexture, 4000.0F, 72075896436373L, callable);
   }

   static {
      String[] strs = STRING_ARRAY;
      crashPatchDir = new File(strs[0]);
      crashPatchDirLegacy = new File(strs[2]);
   }

   public void show(String str, String str2, float f) {
      this.show(str, str2, f, (Callable)null);
   }
}
