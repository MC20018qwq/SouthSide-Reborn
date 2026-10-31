package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ClientPlatform;
import org.jetbrains.annotations.NotNull;

public class GuiWidget {
   public int width;
   public int height;
   public ColorPalette colorPalette;
   public int hoverOffsetX;
   public int hoverOffsetY;
   public boolean hoverEffectsEnabled;
   public boolean hovered = false;
   public boolean pressed = false;
   public boolean clicked = false;
   public boolean selected = false;
   public boolean disabled = false;
   public int fillColor;
   public final float cornerRadius;
   public boolean clickThrough = false;
   public AnimatedPalette palette;
   public static boolean flag8;

   public int getHeight() {
      return this.height;
   }

   public GuiWidget(int width, int height, @NotNull ColorPalette colorPalette, boolean hoverEffectsEnabled) {
      this(width, height, colorPalette, hoverEffectsEnabled, 12.0F);
   }

   public void setHeight(int height) {
      this.height = height;
   }

   public boolean isSelected() {
      return this.selected;
   }

   public boolean isPressed() {
      return this.pressed;
   }

   public void setWidth(int width) {
      this.width = width;
   }

   public boolean isHovered() {
      return this.hovered;
   }

   public static void setFlag8(boolean flag) {
      flag8 = flag;
   }

   public ColorPalette getColorPalette() {
      return this.colorPalette;
   }

   public boolean wasClicked() {
      return this.clicked;
   }

   public void setClickThrough(boolean clickThrough) {
      this.clickThrough = clickThrough;
   }

   public GuiWidget(int width, int height, boolean hoverEffectsEnabled) {
      this(width, height, ColorPalette.colorPalette, hoverEffectsEnabled, 12.0F);
   }

   public void setHoverOffset(int offsetX, int offsetY) {
      this.hoverOffsetX = offsetX;
      this.hoverOffsetY = offsetY;
   }

   public void setPalette(ColorPalette colorPalette) {
      if (this.colorPalette.equals(ColorPalette.outline) || this.colorPalette.equals(ColorPalette.dangerTertiary)) {
         this.palette.setColors(colorPalette.getNormalColorComponents());
      }

      this.colorPalette = colorPalette;
      this.palette.setPalette(colorPalette);
   }

   public void onClick(long l) {
   }

   public int getWidth() {
      return this.width;
   }

   public void setWidgetDisabled(boolean disabled) {
      this.disabled = disabled;
   }

   public boolean isDisabled() {
      return this.disabled;
   }

   public GuiWidget(int width, int height, @NotNull ColorPalette colorPalette, boolean hoverEffectsEnabled, float cornerRadius) {
      this.height = height;
      this.width = width;
      this.colorPalette = colorPalette;
      this.hoverEffectsEnabled = hoverEffectsEnabled;
      this.cornerRadius = cornerRadius;
      this.palette = new AnimatedPalette(colorPalette);
   }

   public void setSelected(boolean selected) {
      this.selected = selected;
   }

   public void updateMouseState(float x, float y, RenderContext renderContext) {
      if (this.disabled) {
         this.hovered = false;
         this.pressed = false;
         this.clicked = false;
      } else {
         this.hovered = renderContext.isMouseOverDirect(
            x - (float)this.hoverOffsetX,
            y - (float)this.hoverOffsetY,
            (float)(this.width + this.hoverOffsetX),
            (float)(this.height + this.hoverOffsetY)
         );
         boolean pressedNow = this.hovered && ClientPlatform.getMouseInput().isLeftButtonDown();

         this.pressed = pressedNow;
         boolean clickedNow = renderContext.canClick(this.clickThrough) && this.hovered;

         this.clicked = clickedNow;
         if (this.clicked) {
            boolean selectedNow = !(this.selected);

            this.selected = selectedNow;
            this.onClick(42436412329213L);
         }
      }

      if (this.hoverEffectsEnabled) {
         boolean pressed = this.pressed;
         boolean hovered = this.hovered;
         this.fillColor = this.palette.getStateColor(hovered, pressed);
      } else {
         this.fillColor = this.palette.getStateColor(false, false);
      }
   }

   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      this.updateMouseState(x, y, renderContext);
      NanoVGRenderer.instance.drawRoundedRect(nvgContext, x, y, (float)this.width, (float)this.height, this.fillColor, this.cornerRadius);
   }
}
