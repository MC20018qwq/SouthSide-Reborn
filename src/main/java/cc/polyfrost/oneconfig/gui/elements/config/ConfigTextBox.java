package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.elements.IFocusable;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.utils.ClientPlatform;
import java.lang.reflect.Field;

public class ConfigTextBox extends BasicOption implements IFocusable {
   private final boolean secure;
   private final boolean multiline;
   public final TextInputWidget textField;

   public ConfigTextBox(Field field, Object boundObject, String displayName, String description,
                        String category, String subcategory, int size, String placeholder,
                        boolean secure, boolean multiline) {
      super(field, boundObject, displayName, description, category, subcategory, size);
      this.secure = secure;
      this.multiline = multiline;
      this.textField = new TextInputWidget(size != 1 ? 640 : 256, multiline ? 64 : 32,
         placeholder, multiline, secure, SVGs.TEXT_INPUT, 12.0F);
   }

   @Override
   public void onMouseClicked(double mouseX, double mouseY, int button) {
      if (this.isConditionMet()) {
         this.textField.onClick(button);
         this.commitText();
      }
   }

   @Override
   public void onMouseReleased(double mouseX, double mouseY, int button) {
      if (this.isConditionMet()) {
         this.textField.onMouseReleased(button);
         this.commitText();
      }
   }

   @Override
   public void onCharTyped(int character) {
      if (this.isConditionMet()) {
         this.textField.charTyped(character);
         this.commitText();
      }
   }

   @Override
   public void onKeyPressed(int keyCode) {
      if (this.isConditionMet()) {
         this.textField.keyPressed(keyCode);
         this.commitText();
      }
   }

   private void commitText() {
      try {
         this.writeFieldValue(this.textField.getText());
      } catch (IllegalAccessException ignored) {
      }
   }

   @Override
   public boolean hasFocus() {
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
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }
      this.textField.setWidgetDisabled(!this.isConditionMet());
      renderer.drawTextLeftTop(nvgContext, this.displayName, x, y + 16, this.textColor, 14.0F, Fonts.defaultFont);

      try {
         String value = (String)this.readFieldValue();
         this.textField.setText(value != null ? value : "");
      } catch (IllegalAccessException ignored) {
      }

      if (this.multiline && this.textField.getLineCount() > 2) {
         this.textField.setHeight(64 + 24 * (this.textField.getLineCount() - 2));
      } else if (this.multiline) {
         this.textField.setHeight(64);
      }

      this.textField.draw(nvgContext, x + (this.layoutColumn != 1 ? 352 : 224), y, renderContext);
      if (this.secure) {
         SVG visibilityIcon = this.textField.isPassword() ? SVGs.EYE_OFF : SVGs.EYE;
         boolean hovered = renderContext.isMouseOverDirect(x + 967, y + 7, 18.0F, 18.0F) && this.isConditionMet();
         int iconColor = hovered ? Colors.WHITE : Colors.WHITE_80;
         if (hovered && renderContext.isClickReady()) {
            this.textField.setPassword(!this.textField.isPassword());
         }
         if (hovered && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            renderer.setAlpha(nvgContext, 0.5F);
         }
         renderer.drawSvgIconTinted(nvgContext, visibilityIcon, x + 967, y + 7, 18.0F, 18.0F, iconColor);
      }
      renderer.setAlpha(nvgContext, 1.0F);
   }
}
