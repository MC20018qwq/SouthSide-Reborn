package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.page.AbstractMenuPage;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import java.util.concurrent.Future;
import org.jetbrains.annotations.NotNull;

public class LoadingSpinner extends GuiWidget {
   public float x;
   public float y;
   public String text;
   public boolean loading;
   public Future<?> future;
   public float animationProgress = 0.0F;
   public final float animationSpeed = 0.15F;
   public float rotation = 0.0F;

   public LoadingSpinner(int n, int n2, @NotNull ColorPalette colorPalette) {
      super(n, n2, colorPalette, true);
   }

   public float easeInOutQuad(float f) {
      float f2;
      if (f < 0.5F) {
         f2 = 2.0F * f * f;
      } else {
         f2 = -1.0F + (4.0F - 2.0F * f) * f;
      }

      return f2;
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.x = f;
      AbstractMenuPage.getFooterText();
      this.y = f2;
      this.updateMouseState(f, 35760205524711L, f2, renderContext);
      if (this.future == null || this.future.isDone()) {
         this.loading = false;
      }

      if (this.loading || !(this.animationProgress <= 0.01F)) {
         float f3;
         if (this.loading) {
            f3 = 1.0F;
         } else {
            f3 = 0.0F;
         }

         this.animationProgress = this.animationProgress + (f3 - this.animationProgress) * 0.15F;
         float f4 = this.easeInOutQuad(this.animationProgress);
         float f5 = f + (float)this.width / 2.0F;
         float f6 = f2 + (float)this.height / 2.0F;
         float globalAlpha = instance.getGlobalAlpha();
         instance.setAlpha(l, f4);
         instance.saveState(l);
         instance.translate(l, f5, f6);
         instance.scale(l, f4, f4);
         instance.translate(l, -f5, -f6);
         instance.drawRoundedRect(l, f, f2, (float)this.width, 51467338689617L, (float)this.height, this.fillColor, (float)this.height / 2.0F);
         float f7 = (float)Math.min(this.width, this.height) / 4.0F;
         if (this.loading && f4 > 0.01F) {
            this.rotation += 4.0F;
            float f8 = f + f7 + 15.0F;
            instance.saveState(l);
            instance.translate(l, f8, f6);
            instance.rotate(l, (double)this.rotation);
            float f9 = (float)Math.toRadians(270.0);
            long l3 = 134919230350313L;
            float f10 = 3.0F;
            float f11 = f9;
            float f12 = 0.0F;
            float f13 = 0.0F;
            float f14 = 0.0F;
            instance.drawArcStroke(l, f14, f13, f7, f12, f11, f10);
            instance.restoreState(l);
         }

         if (this.text != null) {
            instance.drawTextCenterTop(l, this.text, f5, f6, -1, 18.0F, FontRegistry.interRegular);
         }

         instance.restoreState(l);
         instance.setAlpha(l, globalAlpha);
      }
   }

   public void setPendingTask(Future future, String str) {
      this.text = str;
      this.future = future;
      boolean flag;
      if (future.isDone()) {
         flag = false;
      } else {
         flag = true;
      }

      this.loading = flag;
   }
}
