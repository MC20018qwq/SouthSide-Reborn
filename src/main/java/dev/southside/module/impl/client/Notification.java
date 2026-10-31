package dev.southside.module.impl.client;

import dev.southside.gui.ScreenManager;
import dev.southside.gui.animation.Animation;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.DrawableTexture;
import dev.southside.util.render.SvgIcons;

public class Notification extends Module {
   public static Notification notification;
   public final NumberSetting keepTime = new NumberSetting("Keep Time", 1, 0, 20288, 6821, 10986, 5, 0.1);
   public static final DrawableTexture iconEnabled = new DrawableTexture(SvgIcons.enabledIcon);
   public static final DrawableTexture iconDisabled = new DrawableTexture(SvgIcons.disabledIcon);
   public static final DrawableTexture iconInfo = new DrawableTexture(SvgIcons.errorIcon);
   public static final DrawableTexture iconWarn = new DrawableTexture(SvgIcons.alv);
   public static final DrawableTexture iconError = new DrawableTexture(SvgIcons.successIcon);
   public static boolean enabled = true;

   public static void setEnabledFlag(boolean flag) {
      enabled = flag;
   }

   @Override
   public void onEnable$k() {
      this.setEnabledSilently(false);
   }

   public Notification() {
      super(Category.Client, "Notification");
      notification = this;
   }

   public static Float getAnimationProgress(Animation animation) throws Exception {
      return animation.advance(ScreenManager.getFrameDelta());
   }

   public static enum NotificationType {
      INFO,
      WARN,
      ERROR,
      ENABLED,
      DISABLED;

      public static final Notification.NotificationType[] VALUES = valuesArray();
      public static int[] intValueArray = new int[2];

      public static Notification.NotificationType fromName(String str) {
         return Enum.valueOf(Notification.NotificationType.class, str);
      }

      public static Notification.NotificationType[] valuesArray() {
         return new Notification.NotificationType[]{INFO, WARN, ERROR, ENABLED, DISABLED};
      }

      public static int[] getSwitchMap() {
         return intValueArray;
      }
   }
}
