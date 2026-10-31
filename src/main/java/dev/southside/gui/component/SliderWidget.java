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

   public SliderWidget(int length, float minValue, float maxValue, float value, int orientation) {
      super(orientation == 2 ? length : 8, orientation == 2 ? 8 : length, false);
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.orientation = orientation;
      this.setProgress(value);
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.disabled) {
         this.updateMouseState(x, y, renderContext);
      } else {
         instance.setAlpha(nvgContext, 0.5F);
      }

      if (this.dragging) {
         renderContext.clearRegions();
      }

      if (this.orientation == 2) {
         instance.drawRoundedRect(nvgContext, x, y + 2.0F, (float)this.width, (float)(this.height - 4), -11972772, 3.0F);
         instance.drawRoundedRect(nvgContext, x, y + 2.0F, (float)this.width * this.progress, (float)(this.height - 4), -15112193, 3.0F);
         instance.drawRoundedRect(nvgContext, this.handlePos - this.handleSize / 2.0F, y - 8.0F + 6.0F, 12.0F, 12.0F, -1, 12.0F);
      } else {
         instance.drawRoundedRect(nvgContext, x + 2.0F, y, (float)(this.width - 4), (float)this.height, -11972772, 3.0F);
         instance.drawRoundedRect(
            nvgContext,
            x + 2.0F,
            y + (float)this.height - (float)this.height * this.progress,
            (float)(this.width - 4),
            (float)this.height * this.progress,
            -15112193,
            3.0F
         );
         instance.drawRoundedRect(nvgContext, x - 8.0F + 6.0F, this.handlePos - this.handleSize / 2.0F, 12.0F, 12.0F, -1, 12.0F);
      }

      instance.setAlpha(nvgContext, 1.0F);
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
   public void updateMouseState(float x, float y, RenderContext renderContext) {
      super.updateMouseState(x, y, renderContext);
      boolean leftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      boolean mouseOverTrack = this.orientation == 2 ? renderContext.isMouseOverDirect(x - 6.0F, y - 3.0F, (float)(this.width + 12), (float)(this.height + 6)) : renderContext.isMouseOverDirect(x - 3.0F, y - 6.0F, (float)(this.width + 6), (float)(this.height + 12));

      if (mouseOverTrack && leftButtonDown && !this.mouseWasDown) {
         this.dragging = true;
      }

      this.mouseWasDown = leftButtonDown;
      if (this.dragging) {
         if (this.orientation == 2) {
            this.progress = (renderContext.getMouseX() - x) / (float)this.width;
         } else {
            this.progress = (renderContext.getMouseY() - y) / (float)this.height;
         }
      }

      if (this.dragging && renderContext.canClick(true)) {
         this.dragging = false;
         renderContext.clearRegions();
         if (this.orientation == 2) {
            this.progress = (renderContext.getMouseX() - x) / (float)this.width;
         } else {
            this.progress = (renderContext.getMouseY() - y) / (float)this.height;
         }
      }

      if (this.progress < 0.0F) {
         this.progress = 0.0F;
      }

      if (this.progress > 1.0F) {
         this.progress = 1.0F;
      }

      if (this.orientation == 2) {
         this.handlePos = x + ((float)this.width - this.handleSize) * this.progress;
      } else {
         this.handlePos = y + ((float)this.height - this.handleSize) * this.progress;
      }
   }

   public boolean isDragging() {
      return this.dragging;
   }

   private static void clinit$body() {
      CRYPTO_CONSTANTS = new HashMap(13);
   }
}
