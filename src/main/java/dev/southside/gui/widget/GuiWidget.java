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
   public boolean interactive;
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

   public GuiWidget(int n, int n2, @NotNull ColorPalette colorPalette, boolean flag) {
      this(n, n2, colorPalette, flag, 12.0F);
   }

   public void setHeight(int n) {
      this.height = n;
   }

   public boolean isSelected() {
      return this.selected;
   }

   public boolean isPressed() {
      return this.pressed;
   }

   public void setWidth(int n) {
      this.width = n;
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

   public void setClickThrough(boolean flag) {
      this.clickThrough = flag;
   }

   public GuiWidget(int n, long l, int n2, boolean flag) {
      this(n, n2, ColorPalette.colorPalette, flag, 12.0F);
   }

   public void setHoverOffset(int n, int n2) {
      this.hoverOffsetX = n;
      this.hoverOffsetY = n2;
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

   public void setDisabled2(boolean flag) {
      this.disabled = flag;
   }

   public boolean isDisabled() {
      return this.disabled;
   }

   public GuiWidget(int n, int n2, @NotNull ColorPalette colorPalette, boolean flag, float f) {
      this.height = n2;
      this.width = n;
      this.colorPalette = colorPalette;
      this.interactive = flag;
      this.cornerRadius = f;
      this.palette = new AnimatedPalette(118188943898738L, colorPalette);
   }

   public void setSelected(boolean flag) {
      this.selected = flag;
   }

   public void updateMouseState(float f, long l, float f2, RenderContext renderContext) {
      if (this.disabled) {
         this.hovered = false;
         this.pressed = false;
         this.clicked = false;
      } else {
         this.hovered = renderContext.isMouseOverDirect(
            f - (float)this.hoverOffsetX,
            f2 - (float)this.hoverOffsetY,
            19324751501460L,
            (float)(this.width + this.hoverOffsetX),
            (float)(this.height + this.hoverOffsetY)
         );
         boolean flag;
         if (this.hovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            flag = true;
         } else {
            flag = false;
         }

         this.pressed = flag;
         boolean flag2;
         if (renderContext.canClick(this.clickThrough) && this.hovered) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         this.clicked = flag2;
         if (this.clicked) {
            boolean flag3;
            if (this.selected) {
               flag3 = false;
            } else {
               flag3 = true;
            }

            this.selected = flag3;
            this.onClick(42436412329213L);
         }
      }

      if (this.interactive) {
         long l2 = 56298773546844L;
         boolean pressed = this.pressed;
         boolean hovered = this.hovered;
         this.fillColor = this.palette.getStateColor(hovered, pressed);
      } else {
         this.fillColor = this.palette.getStateColor(false, false);
      }
   }

   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      this.updateMouseState(f, 35760205524711L, f2, renderContext);
      NanoVGRenderer.instance.drawRoundedRect(l, f, f2, (float)this.width, 51467338689617L, (float)this.height, this.fillColor, this.cornerRadius);
   }
}
