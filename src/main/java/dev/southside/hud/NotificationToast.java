package dev.southside.hud;

import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import dev.southside.gui.clickgui.TooltipRenderer;
import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class NotificationToast {
   public final String title;
   public final SVG toastIcon;
   public Animation lifeTimer;
   public Animation animation = new DummyAnimation(0.0F);
   public static boolean visible;

   public static void setVisible(boolean flag) {
      visible = flag;
   }

   public Animation getAnimation() {
      return this.animation;
   }

   public NotificationToast(String str, float f, SVG svgIcon) {
      this.title = str;
      this.toastIcon = svgIcon;
      this.lifeTimer = new DummyAnimation(150.0F, f);
   }

   public void setAnimation(Animation animation) {
      this.animation = animation;
   }

   public int render(long l, int n, int n2, RenderContext renderContext) {
      if (this.animation.isFinished() && !this.lifeTimer.isFinished()) {
         this.lifeTimer.getCurrentValue();
      }

      String title = this.title;
      Supplier<Animation> supplier = this::getAnimation;
      Consumer<Animation> consumer = this::setAnimation;
      SVG toastIcon = this.toastIcon;
      long l2;
      int n3;
      int n4;
      String str;
      Object obj;
      Supplier supplier2;
      Consumer consumer2;
      SVG svgIcon;
      boolean flag;
      if (this.lifeTimer.isFinished()) {
         Consumer consumer3 = consumer;
         Supplier supplier3 = supplier;
         Object obj2 = null;
         flag = false;
         svgIcon = toastIcon;
         consumer2 = consumer3;
         supplier2 = supplier3;
         obj = obj2;
         str = title;
         n4 = n2;
         n3 = n;
         l2 = l;
      } else {
         flag = true;
         svgIcon = toastIcon;
         consumer2 = consumer;
         supplier2 = supplier;
         obj = null;
         str = title;
         n4 = n2;
         n3 = n;
         l2 = l;
      }

      TooltipRenderer.HorizontalAlignment horizontalAlignment = TooltipRenderer.HorizontalAlignment.MIDDLE;
      return TooltipRenderer.renderTooltip(l2, n3, n4, str, (String)obj, supplier2, consumer2, svgIcon, flag, horizontalAlignment, renderContext);
   }
}
