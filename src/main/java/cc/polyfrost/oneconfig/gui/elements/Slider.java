package cc.polyfrost.oneconfig.gui.elements;

import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.GuiWidget;
import dev.southside.utils.ClientPlatform;

public class Slider extends GuiWidget {
   public static final int VERTICAL = 1;
   public static final int HORIZONTAL = 2;
   private final float minValue;
   private final float maxValue;
   protected float progress;
   protected float handlePos;
   protected float handleSize = 8.0F;
   private boolean dragging;
   private final int orientation;
   private boolean mouseWasDown;

   public Slider(int length, float minValue, float maxValue, float value, int orientation) {
      super(orientation == HORIZONTAL ? length : 8, orientation == HORIZONTAL ? 8 : length, false);
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.orientation = orientation;
      this.setValue(value);
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGHelper instance = NanoVGHelper.INSTANCE;
      if (!this.disabled) {
         this.updateMouseState(x, y, renderContext);
      } else {
         instance.setAlpha(nvgContext, 0.5F);
      }

      if (this.dragging) {
         renderContext.clearRegions();
      }

      if (this.orientation == HORIZONTAL) {
         instance.drawRoundedRect(nvgContext, x, y + 2.0F, (float)this.width, (float)(this.height - 4), Colors.GRAY_300, 3.0F);
         instance.drawRoundedRect(nvgContext, x, y + 2.0F, (float)this.width * this.progress, (float)(this.height - 4), Colors.PRIMARY_500, 3.0F);
         instance.drawRoundedRect(nvgContext, this.handlePos - this.handleSize / 2.0F, y - 8.0F + 6.0F, 12.0F, 12.0F, Colors.WHITE, 12.0F);
      } else {
         instance.drawRoundedRect(nvgContext, x + 2.0F, y, (float)(this.width - 4), (float)this.height, Colors.GRAY_300, 3.0F);
         instance.drawRoundedRect(
            nvgContext,
            x + 2.0F,
            y + (float)this.height - (float)this.height * this.progress,
            (float)(this.width - 4),
            (float)this.height * this.progress,
            Colors.PRIMARY_500,
            3.0F
         );
         instance.drawRoundedRect(nvgContext, x - 8.0F + 6.0F, this.handlePos - this.handleSize / 2.0F, 12.0F, 12.0F, Colors.WHITE, 12.0F);
      }

      instance.setAlpha(nvgContext, 1.0F);
      if (this.dragging) {
         renderContext.pushFullScreenRegion();
      }
   }

   public float getValueInverted() {
      return invert(1.0F, this.progress) * (this.maxValue - this.minValue) + this.minValue;
   }

   public void setValue(float value) {
      this.progress = (value - this.minValue) / (this.maxValue - this.minValue);
   }

   public float getValue() {
      return this.progress * (this.maxValue - this.minValue) + this.minValue;
   }

   public static float invert(float max, float value) {
      return max - value;
   }

   public void setValueInverted(float value) {
      this.setValue(invert(this.maxValue, value));
   }

   @Override
   public void updateMouseState(float x, float y, RenderContext renderContext) {
      super.updateMouseState(x, y, renderContext);
      boolean leftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      boolean mouseOverTrack = this.orientation == HORIZONTAL
         ? renderContext.isMouseOverDirect(x - 6.0F, y - 3.0F, (float)(this.width + 12), (float)(this.height + 6))
         : renderContext.isMouseOverDirect(x - 3.0F, y - 6.0F, (float)(this.width + 6), (float)(this.height + 12));

      if (mouseOverTrack && leftButtonDown && !this.mouseWasDown) {
         this.dragging = true;
      }

      this.mouseWasDown = leftButtonDown;
      if (this.dragging) {
         if (this.orientation == HORIZONTAL) {
            this.progress = (renderContext.getMouseX() - x) / (float)this.width;
         } else {
            this.progress = (renderContext.getMouseY() - y) / (float)this.height;
         }
      }

      if (this.dragging && renderContext.canClick(true)) {
         this.dragging = false;
         renderContext.clearRegions();
         if (this.orientation == HORIZONTAL) {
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

      if (this.orientation == HORIZONTAL) {
         this.handlePos = x + ((float)this.width - this.handleSize) * this.progress;
      } else {
         this.handlePos = y + ((float)this.height - this.handleSize) * this.progress;
      }
   }

   public boolean isDragging() {
      return this.dragging;
   }

}
