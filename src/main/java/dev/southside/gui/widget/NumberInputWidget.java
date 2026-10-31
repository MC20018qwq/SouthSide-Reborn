package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.SvgIcons;

public class NumberInputWidget extends TextInputWidget {
   public final GuiWidget plusButton = new GuiWidget(12, 11270873087232L, 14, false);
   public final GuiWidget minusButton = new GuiWidget(12, 11270873087232L, 14, false);
   public final AnimatedPalette plusButtonPalette = new AnimatedPalette(61111935540575L, ColorPalette.secondary);
   public final AnimatedPalette minusButtonPalette = new AnimatedPalette(61111935540575L, ColorPalette.secondary);
   public float min;
   public float max;
   public float step;
   public float value;

   public NumberInputWidget(int n, int n2, float f, float f2, float f3, float f4) {
      super(n - 16, n2, true, "");
      super.numericOnly = true;
      this.min = f2;
      this.max = f3;
      this.step = f4;
      this.setValueText(f);
   }

   public boolean isStepperPressed() {
      boolean flag;
      if (!this.plusButton.wasClicked() && !this.minusButton.wasClicked()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   @Override
   public void draw(long l, long l2, float f, float f2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      super.focused = false;
      if (this.centered) {
         instance.setAlpha(l, 0.5F);
      }

      instance.drawRoundedRect(l, f + (float)this.cursorIndex + 4.0F, f2, 12.0F, 51467338689617L, 28.0F, -13552840, 6.0F);
      this.plusButton.setDisabled2(this.centered);
      this.minusButton.setDisabled2(this.centered);
      this.plusButton.updateMouseState(f + (float)this.cursorIndex + 4.0F, 35760205524711L, f2, renderContext);
      this.minusButton.updateMouseState(f + (float)this.cursorIndex + 4.0F, 35760205524711L, f2 + 14.0F, renderContext);

      try {
         this.value = Float.parseFloat(this.text);
      } catch (NumberFormatException numberFormatException) {
         super.focused = true;
      }

      if (!(this.value < this.min) && !(this.value > this.max)) {
         this.plusButton.setDisabled2(false);
         this.minusButton.setDisabled2(false);
      } else {
         super.focused = true;
      }

      if (this.plusButton.wasClicked()) {
         this.value = this.value + this.step;
         if (this.value > this.max) {
            this.value = this.max;
         }

         this.setValueText(this.value);
      }

      if (this.minusButton.wasClicked()) {
         this.value = this.value - this.step;
         if (this.value < this.min) {
            this.value = this.min;
         }

         this.setValueText(this.value);
      }

      if (this.value >= this.max && !this.centered) {
         instance.setAlpha(l, 0.3F);
         this.plusButton.setDisabled2(true);
      }

      float f3 = f + (float)this.cursorIndex + 4.0F;
      AnimatedPalette plusButtonPalette = this.plusButtonPalette;
      boolean hovered = this.plusButton.isHovered();
      long l3 = 56298773546844L;
      boolean pressed = this.plusButton.isPressed();
      boolean flag = hovered;
      instance.drawRoundedRectVarying(l, f3, f2, 12.0F, 14.0F, plusButtonPalette.getStateColor(flag, pressed), 6.0F, 6.0F, 0.0F, 0.0F);
      instance.drawSvgIcon(l, SvgIcons.downArrowIcon, f + (float)this.cursorIndex + 5.0F, f2 + 2.0F, 10.0F, 10.0F);
      if (this.value >= this.max && !this.centered) {
         instance.setAlpha(l, 1.0F);
      }

      if (this.value <= this.min && !this.centered) {
         instance.setAlpha(l, 0.3F);
         this.minusButton.setDisabled2(true);
      }

      f3 = f + (float)this.cursorIndex + 4.0F;
      float f4 = f2 + 14.0F;
      plusButtonPalette = this.minusButtonPalette;
      hovered = this.minusButton.isHovered();
      l3 = 56298773546844L;
      boolean pressed2 = this.minusButton.isPressed();
      boolean flag2 = hovered;
      instance.drawRoundedRectVarying(l, f3, f4, 12.0F, 14.0F, plusButtonPalette.getStateColor(flag2, pressed2), 0.0F, 0.0F, 6.0F, 6.0F);
      instance.drawSvgIcon(l, SvgIcons.upArrowIcon, f + (float)this.cursorIndex + 5.0F, f2 + 15.0F, 10.0F, 10.0F);
      if (!this.centered) {
         instance.setAlpha(l, 1.0F);
      }

      try {
         super.draw(l, 4616839855180L, f, f2 - 2.0F, renderContext);
      } catch (Exception exception) {
         this.setValueText(this.value);
         super.cursorIndex = 0;
         super.selectionAnchor = 0;
      }

      if (this.centered) {
         instance.setAlpha(l, 1.0F);
      }
   }

   public float getValue() {
      return this.value;
   }

   @Override
   public void onSubmit() {
      TextInputWidget.getConfigurables();

      try {
         if (this.value < this.min) {
            this.value = this.min;
         }

         float f;
         int n = (f = this.value - this.max) == 0.0F ? 0 : (f < 0.0F ? -1 : 1);
         if (n > 0) {
            this.value = this.max;
         }

         this.setValueText(this.value);
      } catch (Exception exception) {
      }
   }

   public void setMinimum(float f) {
      this.min = f;
   }

   public void setValueText(float f) {
      if (f == (float)((int)f)) {
         this.text = String.format("%d", (int)f);
      } else if (f * 10.0F == (float)((int)(f * 10.0F))) {
         this.text = String.format("%.1f", f);
      } else {
         this.text = String.format("%.2f", f);
      }
   }

   public void setMaximum(float f) {
      this.max = f;
   }

   public void setStep(float f) {
      this.step = f;
   }
}
