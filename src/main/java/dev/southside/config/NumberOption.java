package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import com.google.gson.internal.LazilyParsedNumber;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.NumberInputWidget;
import java.lang.reflect.Field;

public class NumberOption extends BasicOption implements FocusableOption {
   public final NumberInputWidget slider;
   public boolean isFloat = true;
   public final int layoutMode;

   @Override
   public void onCharTyped(int character) {
      this.slider.charTyped(character);
   }

   public void submitValue(float value) {
      try {
         if (this.isFloat) {
            Float boxedFloat = value;
            this.writeFieldValue(boxedFloat);
         } else {
            Integer roundedInteger = Math.round(value);
            this.writeFieldValue(roundedInteger);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }
   }

   @Override
   public void onKeyPressed(int keyCode) {
      this.slider.keyPressed(keyCode);
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      float value = 0.0F;
      NumberInputWidget numberWidget = this.slider;
      numberWidget.setWidgetDisabled(!this.isConditionMet());
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      if (this.slider.isSelected() || this.slider.isStepperPressed()) {
         value = this.slider.getValue();
      }

      if (this.slider.isSelected() || this.slider.isStepperPressed()) {
         this.submitValue(value);
      }

      if (!this.slider.isSelected()) {
         try {
            Object fieldValue = this.readFieldValue();
            this.isFloat = true;

            try {
               if (fieldValue instanceof LazilyParsedNumber lazilyParsedNumber) {
                  value = lazilyParsedNumber.floatValue();
               } else {
                  boolean doubleValuePresent = fieldValue instanceof Double;
                  if (doubleValuePresent) {
                     Double doubleValue = (Double)fieldValue;
                     value = doubleValue.floatValue();
                  } else {
                     boolean integerValuePresent = fieldValue instanceof Integer;
                     if (integerValuePresent) {
                        Integer integerValue = (Integer)fieldValue;
                        value = integerValue.floatValue();
                     } else {
                        boolean floatMode = this.isFloat;
                        if (floatMode) {
                           value = (Float)fieldValue;
                        } else {
                           int integralValue = (Integer)fieldValue;
                           value = (float)integralValue;
                        }
                     }
                  }
               }
            } catch (ClassCastException classCastException) {
               System.err.println("?");
            }
         } catch (IllegalAccessException illegalAccessException) {
         }
      }

      if (!this.slider.isSelected()) {
         this.slider.setValueText(value);
      }

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      boolean wideLayout = this.layoutMode != 1;
      NumberInputWidget inputWidget = this.slider;
      int horizontalOffset = wideLayout ? 892 : 396;
      inputWidget.draw(nvgContext, (float)(x + horizontalOffset), (float)y, renderContext);
      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public boolean isTooltipHoveredLong() {
      return super.isTooltipHoveredLong() && !this.slider.isSelected();
   }

   public NumberOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, float minimum, float maximum, int step, int layoutColumn) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.slider = new NumberInputWidget(84, 32, 0.0F, minimum, maximum, (float)step);
      this.layoutMode = layoutColumn;
   }

   @Override
   public boolean hasActiveInput() {
      return this.slider.isSelected();
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
