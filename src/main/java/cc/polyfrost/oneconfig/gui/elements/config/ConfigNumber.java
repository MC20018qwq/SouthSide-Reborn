package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import com.google.gson.internal.LazilyParsedNumber;
import cc.polyfrost.oneconfig.gui.elements.IFocusable;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.NumberInputWidget;
import java.lang.reflect.Field;

public class ConfigNumber extends BasicOption implements IFocusable {
   private final NumberInputWidget inputField;
   private final int size;

   public ConfigNumber(
      Field field, Object parent, String name, String description, String category, String subcategory,
      float min, float max, int step, int size
   ) {
      super(field, parent, name, description, category, subcategory, size);
      this.inputField = new NumberInputWidget(84, 32, 0.0F, min, max, (float)step);
      this.size = size;
   }

   @Override
   public void onCharTyped(int character) {
      this.inputField.charTyped(character);
   }

   @Override
   public void onKeyPressed(int keyCode) {
      this.inputField.keyPressed(keyCode);
   }

   @Override
   public boolean hasFocus() {
      return this.inputField.isSelected();
   }

   @Override
   public boolean isTooltipHoveredLong() {
      return super.isTooltipHoveredLong() && !this.inputField.isSelected();
   }

   @Override
   public int getHeight() {
      return 32;
   }

   private void setValue(float value) {
      try {
         this.writeFieldValue(value);
      } catch (IllegalAccessException ignored) {
      }
   }

   @Override
   public void renderWidget(long context, int x, int y, RenderContext input) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      float value = 0.0F;
      this.inputField.setWidgetDisabled(!this.isConditionMet());
      if (!this.isConditionMet()) {
         renderer.setAlpha(context, 0.5F);
      }
      if (this.inputField.isSelected() || this.inputField.isStepperPressed()) {
         value = this.inputField.getValue();
      }
      if (this.inputField.isSelected() || this.inputField.isStepperPressed()) {
         this.setValue(value);
      }

      if (!this.inputField.isSelected()) {
         try {
            Object fieldValue = this.readFieldValue();
            try {
               if (fieldValue instanceof LazilyParsedNumber parsed) {
                  value = parsed.floatValue();
               } else if (fieldValue instanceof Double doubleValue) {
                  value = doubleValue.floatValue();
               } else if (fieldValue instanceof Integer integerValue) {
                  value = integerValue.floatValue();
               } else {
                  value = (Float)fieldValue;
               }
            } catch (ClassCastException ignored) {
               System.err.println("?");
            }
         } catch (IllegalAccessException ignored) {
         }
      }
      if (!this.inputField.isSelected()) {
         this.inputField.setValueText(value);
      }

      renderer.drawTextLeftTop(context, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, Fonts.defaultFont);
      this.inputField.draw(context, (float)(x + (this.size != 1 ? 892 : 396)), (float)y, input);
      renderer.setAlpha(context, 1.0F);
   }
}
