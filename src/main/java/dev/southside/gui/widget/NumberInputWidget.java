package dev.southside.gui.widget;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.SvgIcons;

public class NumberInputWidget extends TextInputWidget {
   public final GuiWidget plusButton = new GuiWidget(12, 14, false);
   public final GuiWidget minusButton = new GuiWidget(12, 14, false);
   public final AnimatedPalette plusButtonPalette = new AnimatedPalette(ColorPalette.secondary);
   public final AnimatedPalette minusButtonPalette = new AnimatedPalette(ColorPalette.secondary);
   public float min;
   public float max;
   public float step;
   public float value;

   public NumberInputWidget(int width, int height, float value, float min, float max, float step) {
      super(width - 16, height, true, "");
      super.numericOnly = true;
      this.min = min;
      this.max = max;
      this.step = step;
      this.setValueText(value);
   }

   public boolean isStepperPressed() {
      return (this.plusButton.wasClicked() || this.minusButton.wasClicked());
   }

   @Override
   public void draw(long nvgContext, float x, float y, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      super.validationError = false;
      if (this.disabled) {
         instance.setAlpha(nvgContext, 0.5F);
      }

      instance.drawRoundedRect(nvgContext, x + (float)this.width + 4.0F, y, 12.0F, 28.0F, -13552840, 6.0F);
      this.plusButton.setWidgetDisabled(this.disabled);
      this.minusButton.setWidgetDisabled(this.disabled);
      this.plusButton.updateMouseState(x + (float)this.width + 4.0F, y, renderContext);
      this.minusButton.updateMouseState(x + (float)this.width + 4.0F, y + 14.0F, renderContext);

      try {
         this.value = Float.parseFloat(this.text);
      } catch (NumberFormatException numberFormatException) {
         super.validationError = true;
      }

      if (!(this.value < this.min) && !(this.value > this.max)) {
         this.plusButton.setWidgetDisabled(false);
         this.minusButton.setWidgetDisabled(false);
      } else {
         super.validationError = true;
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

      if (this.value >= this.max && !this.disabled) {
         instance.setAlpha(nvgContext, 0.3F);
         this.plusButton.setWidgetDisabled(true);
      }

      float stepperX = x + (float)this.width + 4.0F;
      AnimatedPalette buttonPalette = this.plusButtonPalette;
      boolean buttonHovered = this.plusButton.isHovered();
      boolean plusButtonPressed = this.plusButton.isPressed();
      boolean plusButtonHovered = buttonHovered;
      instance.drawRoundedRectVarying(nvgContext, stepperX, y, 12.0F, 14.0F, buttonPalette.getStateColor(plusButtonHovered, plusButtonPressed), 6.0F, 6.0F, 0.0F, 0.0F);
      instance.drawSvgIcon(nvgContext, SvgIcons.downArrowIcon, x + (float)this.width + 5.0F, y + 2.0F, 10.0F, 10.0F);
      if (this.value >= this.max && !this.disabled) {
         instance.setAlpha(nvgContext, 1.0F);
      }

      if (this.value <= this.min && !this.disabled) {
         instance.setAlpha(nvgContext, 0.3F);
         this.minusButton.setWidgetDisabled(true);
      }

      stepperX = x + (float)this.width + 4.0F;
      float minusButtonY = y + 14.0F;
      buttonPalette = this.minusButtonPalette;
      buttonHovered = this.minusButton.isHovered();
      boolean minusButtonPressed = this.minusButton.isPressed();
      boolean minusButtonHovered = buttonHovered;
      instance.drawRoundedRectVarying(nvgContext, stepperX, minusButtonY, 12.0F, 14.0F, buttonPalette.getStateColor(minusButtonHovered, minusButtonPressed), 0.0F, 0.0F, 6.0F, 6.0F);
      instance.drawSvgIcon(nvgContext, SvgIcons.upArrowIcon, x + (float)this.width + 5.0F, y + 15.0F, 10.0F, 10.0F);
      if (!this.disabled) {
         instance.setAlpha(nvgContext, 1.0F);
      }

      try {
         super.draw(nvgContext, x, y - 2.0F, renderContext);
      } catch (Exception exception) {
         this.setValueText(this.value);
         super.cursorIndex = 0;
         super.selectionAnchor = 0;
      }

      if (this.disabled) {
         instance.setAlpha(nvgContext, 1.0F);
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
