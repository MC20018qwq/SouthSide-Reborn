package dev.southside.gui.component;

import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.util.ClientPlatform;
import java.util.HashMap;
import java.util.Map;

public class SliderWidget extends GuiWidget {
   public static final int INT_VALUE = 1;
   public static final int INT_VALUE2 = 2;
   public final float minValue;
   public final float maxValue;
   public float progress;
   public float handlePos;
   public float handleSize = 8.0F;
   public boolean dragging = false;
   public final int orientation;
   public boolean mouseWasDown = false;
   public static Map CRYPTO_CONSTANTS;

   public SliderWidget(int n, float f, float f2, float f3, int n2) {
      super(n2 == 2 ? n : 8, 11270873087232L, n2 == 2 ? 8 : n, false);
      this.minValue = f;
      this.maxValue = f2;
      this.orientation = n2;
      this.setProgress(f3);
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.disabled) {
         this.updateMouseState(f, 35760205524711L, f2, renderContext);
      } else {
         instance.setAlpha(l, 0.5F);
      }

      if (this.dragging) {
         renderContext.clearRegions();
      }

      if (this.orientation == 2) {
         instance.drawRoundedRect(l, f, f2 + 2.0F, (float)this.orientation, 51467338689617L, (float)(this.height - 4), -11972772, 3.0F);
         instance.drawRoundedRect(l, f, f2 + 2.0F, (float)this.orientation * this.progress, 51467338689617L, (float)(this.height - 4), -15112193, 3.0F);
         instance.drawRoundedRect(l, this.handlePos - this.handleSize / 2.0F, f2 - 8.0F + 6.0F, 12.0F, 51467338689617L, 12.0F, -1, 12.0F);
      } else {
         instance.drawRoundedRect(l, f + 2.0F, f2, (float)(this.orientation - 4), 51467338689617L, (float)this.height, -11972772, 3.0F);
         instance.drawRoundedRect(
            l,
            f + 2.0F,
            f2 + (float)this.height - (float)this.height * this.progress,
            (float)(this.orientation - 4),
            51467338689617L,
            (float)this.height * this.progress,
            -15112193,
            3.0F
         );
         instance.drawRoundedRect(l, f - 8.0F + 6.0F, this.handlePos - this.handleSize / 2.0F, 12.0F, 51467338689617L, 12.0F, -1, 12.0F);
      }

      instance.setAlpha(l, 1.0F);
      if (this.dragging) {
         renderContext.pushFullScreenRegion();
      }
   }

   public float getValue() {
      return subtract(1.0F, this.progress) * (this.maxValue - this.minValue) + this.minValue;
   }

   public void setProgress(float f) {
      this.progress = (f - this.minValue) / (this.maxValue - this.minValue);
   }

   public float getProgressValue() {
      return this.progress * (this.maxValue - this.minValue) + this.minValue;
   }

   static {
      clinit$body();
   }

   public static float subtract(float f, float f2) {
      return f - f2;
   }

   public void setValue(float f) {
      this.setProgress(subtract(this.maxValue, f));
   }

   @Override
   public void updateMouseState(float f, long l, float f2, RenderContext renderContext) {
      super.updateMouseState(f, 35760205524711L, f2, renderContext);
      boolean flag = ClientPlatform.getMouseInput().isLeftButtonDown();
      boolean flag2;
      if (this.orientation == 2) {
         flag2 = renderContext.isMouseOverDirect(f - 6.0F, f2 - 3.0F, 19324751501460L, (float)(this.orientation + 12), (float)(this.height + 6));
      } else {
         flag2 = renderContext.isMouseOverDirect(f - 3.0F, f2 - 6.0F, 19324751501460L, (float)(this.orientation + 6), (float)(this.height + 12));
      }

      if (flag2 && flag && !this.mouseWasDown) {
         this.dragging = true;
      }

      this.mouseWasDown = flag;
      if (this.dragging) {
         if (this.orientation == 2) {
            this.progress = (renderContext.getMouseX() - f) / (float)this.orientation;
         } else {
            this.progress = (renderContext.getMouseY() - f2) / (float)this.height;
         }
      }

      if (this.dragging && renderContext.canClick(true)) {
         this.dragging = false;
         renderContext.clearRegions();
         if (this.orientation == 2) {
            this.progress = (renderContext.getMouseX() - f) / (float)this.orientation;
         } else {
            this.progress = (renderContext.getMouseY() - f2) / (float)this.height;
         }
      }

      if (this.progress < 0.0F) {
         this.progress = 0.0F;
      }

      if (this.progress > 1.0F) {
         this.progress = 1.0F;
      }

      if (this.orientation == 2) {
         this.handlePos = f + ((float)this.orientation - this.handleSize) * this.progress;
      } else {
         this.handlePos = f2 + ((float)this.height - this.handleSize) * this.progress;
      }
   }

   public boolean isDragging() {
      return this.dragging;
   }

   private static void clinit$body() {
      CRYPTO_CONSTANTS = new HashMap(13);
   }
}
