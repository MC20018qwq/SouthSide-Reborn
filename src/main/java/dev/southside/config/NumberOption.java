package dev.southside.config;

import com.google.gson.internal.LazilyParsedNumber;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.NumberInputWidget;
import java.lang.reflect.Field;

public class NumberOption extends Option implements FocusableOption {
   public final NumberInputWidget slider;
   public boolean isFloat = true;
   public final int layoutMode;

   @Override
   public void onCharTyped(int n) {
      this.slider.charTyped(n);
   }

   public void submitValue(float f) {
      try {
         if (this.isFloat) {
            Float floatValue = f;
            this.writeFieldValue(floatValue);
         } else {
            Integer integer = Math.round(f);
            this.writeFieldValue(integer);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }
   }

   @Override
   public void onKeyPressed(int n) {
      this.slider.keyPressed(n);
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      float f = 0.0F;
      NumberInputWidget slider = this.slider;
      NumberInputWidget numberInputWidget;
      boolean flag;
      if (this.isConditionMet()) {
         NumberInputWidget numberInputWidget2 = slider;
         flag = false;
         numberInputWidget = numberInputWidget2;
      } else {
         flag = true;
         numberInputWidget = slider;
      }

      numberInputWidget.setDisabled2(flag);
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      if (this.slider.isSelected() || this.slider.isStepperPressed()) {
         f = this.slider.getValue();
      }

      if (this.slider.isSelected() || this.slider.isStepperPressed()) {
         this.submitValue(f);
      }

      if (!this.slider.isSelected()) {
         try {
            Object fieldValue = this.readFieldValue();
            this.isFloat = true;

            try {
               if (fieldValue instanceof LazilyParsedNumber lazilyParsedNumber) {
                  f = lazilyParsedNumber.floatValue();
               } else {
                  boolean flag2 = fieldValue instanceof Double;
                  if (flag2) {
                     Double doubleValue = (Double)fieldValue;
                     f = doubleValue.floatValue();
                  } else {
                     boolean flag3 = fieldValue instanceof Integer;
                     if (flag3) {
                        Integer integer = (Integer)fieldValue;
                        f = integer.floatValue();
                     } else {
                        boolean isFloat = this.isFloat;
                        if (isFloat) {
                           f = (Float)fieldValue;
                        } else {
                           int n3 = (Integer)fieldValue;
                           f = (float)n3;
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
         this.slider.setValueText(f);
      }

      instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      NumberInputWidget numberInputWidget3;
      long l2;
      int n4;
      short s;
      if (this.layoutMode != 1) {
         NumberInputWidget slider2 = this.slider;
         s = 892;
         n4 = n;
         l2 = l;
         numberInputWidget3 = slider2;
      } else {
         s = 396;
         n4 = n;
         l2 = l;
         numberInputWidget3 = this.slider;
      }

      numberInputWidget3.draw(l2, 4616839855180L, (float)(n4 + s), (float)n2, renderContext);
      instance.setAlpha(l, 1.0F);
   }

   @Override
   public boolean isTooltipHoveredLong() {
      boolean flag;
      if (super.isTooltipHoveredLong() && !this.slider.isSelected()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public NumberOption(Field field, Object obj, String str, String str2, String str3, String str4, float f, float f2, int n, int n2) {
      super(field, obj, str, str2, str3, str4, n2);
      this.slider = new NumberInputWidget(84, 32, 0.0F, f, f2, (float)n);
      this.layoutMode = n2;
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
