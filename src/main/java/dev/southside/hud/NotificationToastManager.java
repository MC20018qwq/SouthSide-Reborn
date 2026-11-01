package dev.southside.hud;

import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import java.util.ArrayList;
import java.util.concurrent.CopyOnWriteArrayList;

public class NotificationToastManager {
   public static final NotificationToastManager instance = new NotificationToastManager();
   public final CopyOnWriteArrayList<NotificationToast> toasts = new CopyOnWriteArrayList<>();
   public final ArrayList<NotificationToast> expired = new ArrayList<>();
   public final float defaultDuration = 4000.0F;

   public void render(long l, int n, int n2, RenderContext renderContext) {
      int n3 = n2;

      for (NotificationToast notificationToast : this.expired) {
         this.toasts.remove(notificationToast);
      }

      for (NotificationToast notificationToast2 : this.toasts) {
         int n4 = notificationToast2.render(l, n, n3, renderContext);
         if (n4 == -1) {
            this.expired.add(notificationToast2);
         }

         n3 -= n4 + 10;
      }
   }

   public void push(String str, float f, SVG svgIcon) {
      this.toasts.add(new NotificationToast(str, f, svgIcon));
   }

   public void pushWithDuration(String str, float f) {
      this.push(str, f, null);
   }

   public void pushWithIcon(String str, SVG svgIcon) {
      this.push(str, 4000.0F, svgIcon);
   }

   private NotificationToastManager() {
   }

   public void pushDefault(String str) {
      this.pushWithDuration(str, 4000.0F);
   }
}
