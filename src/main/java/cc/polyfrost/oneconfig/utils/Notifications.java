package cc.polyfrost.oneconfig.utils;

import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuad;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.internal.utils.Notification;
import cc.polyfrost.oneconfig.renderer.asset.Icon;
import dev.southside.config.ClientPreferences;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.ClientRenderEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.gui.ScreenManager;
import dev.southside.gui.clickgui.ClickGuiScreen;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.utils.ClientPlatform;
import dev.southside.utils.MinecraftUtil;
import dev.southside.utils.WindowUtil;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import org.jetbrains.annotations.Nullable;

public final class Notifications {
   public static final Notifications INSTANCE = new Notifications();
   private static final float DEFAULT_DURATION = 4000.0F;
   private final LinkedHashMap<Notification, Animation> notifications = new LinkedHashMap<>();
   private float frameDelta;
   private Animation welcomeAnimation;

   private Notifications() {
   }

   public void show(String title, String message, @Nullable Icon icon, float duration,
                    @Nullable Callable<Float> progress, @Nullable Runnable action) {
      Notification notification = new Notification(title, message, icon, duration, progress, action);
      this.notifications.put(notification, new DummyAnimation(-1.0F));
   }

   public void show(String title, String message, float duration, @Nullable Callable<Float> progress, @Nullable Runnable action) {
      this.show(title, message, null, duration, progress, action);
   }

   public void show(String title, String message, @Nullable Icon icon, float duration, @Nullable Callable<Float> progress) {
      this.show(title, message, icon, duration, progress, null);
   }

   public void show(String title, String message, @Nullable Icon icon, float duration, @Nullable Runnable action) {
      this.show(title, message, icon, duration, null, action);
   }

   public void show(String title, String message, float duration, @Nullable Callable<Float> progress) {
      this.show(title, message, null, duration, progress, null);
   }

   public void show(String title, String message, float duration, @Nullable Runnable action) {
      this.show(title, message, null, duration, null, action);
   }

   public void show(String title, String message, @Nullable Icon icon, @Nullable Callable<Float> progress) {
      this.show(title, message, icon, DEFAULT_DURATION, progress, null);
   }

   public void show(String title, String message, @Nullable Icon icon, @Nullable Runnable action) {
      this.show(title, message, icon, DEFAULT_DURATION, null, action);
   }

   public void show(String title, String message, @Nullable Callable<Float> progress) {
      this.show(title, message, null, DEFAULT_DURATION, progress, null);
   }

   public void show(String title, String message, @Nullable Icon icon, float duration) {
      this.show(title, message, icon, duration, null, null);
   }

   public void show(String title, String message, @Nullable Runnable action) {
      this.show(title, message, null, DEFAULT_DURATION, null, action);
   }

   public void show(String title, String message, float duration) {
      this.show(title, message, null, duration, null, null);
   }

   public void show(String title, String message, @Nullable Icon icon) {
      this.show(title, message, icon, DEFAULT_DURATION, null, null);
   }

   public void show(String title, String message) {
      this.show(title, message, null, DEFAULT_DURATION, null, null);
   }

   @EventHandler
   public void onClientRender(ClientRenderEvent event) {
      if (event.phase == Stage.PRE) {
         this.frameDelta += ScreenManager.getFrameDelta();
      } else if (this.notifications.isEmpty()) {
         this.frameDelta = 0.0F;
      } else {
         NanoVGHelper.INSTANCE.renderFrame(this::renderNotifications);
         this.frameDelta = 0.0F;
      }
   }

   private void renderNotifications(long nvgContext) {
      float desiredPosition = -16.0F;
      float scale = ClickGuiScreen.getNotificationScale();
      for (Map.Entry<Notification, Animation> entry : this.notifications.entrySet()) {
         Animation animation = entry.getValue();
         if (animation.getEndValue() == -1.0F) {
            entry.setValue(new DummyAnimation(desiredPosition));
         } else if (desiredPosition != animation.getEndValue()) {
            entry.setValue(new EaseInOutQuad(250, animation.advance(0.0F), desiredPosition, false));
         }
         float height = entry.getKey().draw(nvgContext,
            (float)WindowUtil.getFramebufferHeight() / scale + entry.getValue().advance(this.frameDelta), scale, this.frameDelta);
         desiredPosition -= height + 16.0F;
      }
      this.notifications.entrySet().removeIf(entry -> entry.getKey().isFinished());
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if ((Boolean)ClientPreferences.configLoaded.getValue()
         && event.getState() == Stage.PRE
         && !(ClientPlatform.getScreenManager().getScreen() instanceof ClickGuiScreen)
         && ClientPlatform.getConnectionInfo().hasPlayer()
         && MinecraftUtil.getClient().player.age > 20) {
         ClientPreferences.configLoaded.setValue(false);
         ClientPreferences.getInstance().save();
         this.welcomeAnimation = new EaseInOutQuad(4000, 0.0F, 1.0F, false);
         String message = "Press '" + ClientPreferences.instance.clickGUIKeybind.getValue().getDisplayName() + "' to open the Click GUI.";
         this.show("Welcome to Southside!", message, new Icon(SVGs.SOUTHSIDE), -1.0F,
            this::getWelcomeProgress, () -> ScreenManager.openScreen(ClickGuiScreen.getInstance()));
      }
   }

   private Float getWelcomeProgress() {
      if (!(ClientPlatform.getScreenManager().getScreen() instanceof ClickGuiScreen) && !ClientPreferences.preferencesLoaded) {
         return 0.0F;
      }
      ClientPreferences.preferencesLoaded = true;
      ClientPreferences.getInstance().save();
      return this.welcomeAnimation.advance(ScreenManager.getFrameDelta());
   }
}
