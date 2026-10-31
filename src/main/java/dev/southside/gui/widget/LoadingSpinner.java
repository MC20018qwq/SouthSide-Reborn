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
      return f < 0.5F ? 2.0F * f * f : -1.0F + (4.0F - 2.0F * f) * f;
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      this.x = x;
      AbstractMenuPage.getFooterText();
      this.y = y;
      this.updateMouseState(x, y, renderContext);
      if (this.future == null || this.future.isDone()) {
         this.loading = false;
      }

      if (this.loading || !(this.animationProgress <= 0.01F)) {
         float f3 = this.loading ? 1.0F : 0.0F;

         this.animationProgress = this.animationProgress + (f3 - this.animationProgress) * 0.15F;
         float f4 = this.easeInOutQuad(this.animationProgress);
         float f5 = x + (float)this.width / 2.0F;
         float f6 = y + (float)this.height / 2.0F;
         float globalAlpha = instance.getGlobalAlpha();
         instance.setAlpha(nvgContext, f4);
         instance.saveState(nvgContext);
         instance.translate(nvgContext, f5, f6);
         instance.scale(nvgContext, f4, f4);
         instance.translate(nvgContext, -f5, -f6);
         instance.drawRoundedRect(nvgContext, x, y, (float)this.width, (float)this.height, this.fillColor, (float)this.height / 2.0F);
         float f7 = (float)Math.min(this.width, this.height) / 4.0F;
         if (this.loading && f4 > 0.01F) {
            this.rotation += 4.0F;
            float f8 = x + f7 + 15.0F;
            instance.saveState(nvgContext);
            instance.translate(nvgContext, f8, f6);
            instance.rotate(nvgContext, (double)this.rotation);
            float f9 = (float)Math.toRadians(270.0);
            float f10 = 3.0F;
            float f11 = f9;
            float f12 = 0.0F;
            float f13 = 0.0F;
            float f14 = 0.0F;
            instance.drawArcStroke(nvgContext, f14, f13, f7, f12, f11, f10);
            instance.restoreState(nvgContext);
         }

         if (this.text != null) {
            instance.drawTextCenterTop(nvgContext, this.text, f5, f6, -1, 18.0F, FontRegistry.interRegular);
         }

         instance.restoreState(nvgContext);
         instance.setAlpha(nvgContext, globalAlpha);
      }
   }

   public void setPendingTask(Future future, String str) {
      this.text = str;
      this.future = future;
      boolean flag = !(future.isDone());

      this.loading = flag;
   }
}
