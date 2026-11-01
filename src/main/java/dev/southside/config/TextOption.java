package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.gui.render.ThemeColors;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.SvgIcons;
import java.lang.reflect.Field;

public class TextOption extends BasicOption implements FocusableOption {
   public final boolean isPassword;
   public final boolean multiline;
   public final TextInputWidget textField;

   public TextOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn, String placeholder, boolean password, boolean multiline) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.isPassword = password;
      this.multiline = multiline;
      int inputWidth = layoutColumn != 1 ? 640 : 256;
      int inputHeight = multiline ? 64 : 32;
      SvgIcon inputIcon = SvgIcons.akq;
      this.textField = new TextInputWidget(inputWidth, inputHeight, placeholder, multiline, password, inputIcon, 12.0F);
   }

   @Override
   public void onMouseClicked(double mouseX, double mouseY, int button) {
      if (this.isConditionMet()) {
         this.textField.onClick(button);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }

   @Override
   public void onMouseReleased(double mouseX, double mouseY, int button) {
      if (this.isConditionMet()) {
         this.textField.onMouseReleased(button);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }

   @Override
   public boolean hasActiveInput() {
      return this.textField.isSelected();
   }

   @Override
   public int getHeight() {
      return this.multiline ? this.textField.getHeight() : 32;
   }

   @Override
   public boolean isTooltipHoveredLong() {
      return super.isTooltipHoveredLong() && !this.textField.isSelected();
   }

   @Override
   public void onCharTyped(int character) {
      if (this.isConditionMet()) {
         this.textField.charTyped(character);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      TextInputWidget fieldWidget = this.textField;
      fieldWidget.setWidgetDisabled(!this.isConditionMet());
      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 16), this.textColor, 14.0F, FontRegistry.defaultFont);

      try {
         String fieldValue = (String)this.readFieldValue();
         TextInputWidget valueWidget;
         String displayedText;
         if (fieldValue != null) {
            TextInputWidget nonNullValueWidget = this.textField;
            displayedText = fieldValue;
            valueWidget = nonNullValueWidget;
         } else {
            TextInputWidget emptyValueWidget = this.textField;
            displayedText = "";
            valueWidget = emptyValueWidget;
         }

         valueWidget.setText(displayedText);
      } catch (IllegalAccessException illegalAccessException) {
      }

      if (this.multiline && this.textField.getLineCount() > 2) {
         this.textField.setHeight(64 + 24 * (this.textField.getLineCount() - 2));
      } else if (this.multiline) {
         this.textField.setHeight(64);
      }

      boolean wideLayout = this.layoutColumn != 1;
      TextInputWidget inputWidget = this.textField;
      int horizontalOffset = wideLayout ? 352 : 224;
      inputWidget.draw(nvgContext, (float)(x + horizontalOffset), (float)y, renderContext);
      if (this.isPassword) {
         SvgIcon visibilityIcon = this.textField.isPassword() ? SvgIcons.hiddenIcon : SvgIcons.all;

         boolean visibilityHovered = renderContext.isMouseOverDirect((float)(x + 967), (float)(y + 7), 18.0F, 18.0F) && this.isConditionMet();

         int iconColor = visibilityHovered ? -1 : ThemeColors.INT_VALUE26;

         if (visibilityHovered && renderContext.isClickReady()) {
            fieldWidget = this.textField;
            TextInputWidget passwordWidget;
            boolean passwordEnabled;
            if (this.textField.isPassword()) {
               TextInputWidget passwordWidgetAlias = fieldWidget;
               passwordEnabled = false;
               passwordWidget = passwordWidgetAlias;
            } else {
               passwordEnabled = true;
               passwordWidget = fieldWidget;
            }

            passwordWidget.setPassword(passwordEnabled);
         }

         if (visibilityHovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            renderer.setAlpha(nvgContext, 0.5F);
         }

         renderer.drawSvgIconTinted(nvgContext, visibilityIcon, (float)(x + 967), (float)(y + 7), 18.0F, 18.0F, iconColor);
      }

      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public void onKeyPressed(int keyCode) {
      if (this.isConditionMet()) {
         this.textField.keyPressed(keyCode);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }
}
