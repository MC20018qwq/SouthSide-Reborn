package dev.southside.config;

import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.gui.render.ThemeColors;
import dev.southside.gui.widget.TextInputWidget;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.SvgIcons;
import java.lang.reflect.Field;

public class TextOption extends Option implements FocusableOption {
   public final boolean isPassword;
   public final boolean multiline;
   public final TextInputWidget textField;

   public TextOption(Field field, Object obj, String str, String str2, String str3, String str4, int n, String str5, boolean flag, boolean flag2) {
      super(field, obj, str, str2, str3, str4, n);
      this.isPassword = flag;
      this.multiline = flag2;
      short s;
      if (n != 1) {
         s = 640;
      } else {
         s = 256;
      }

      short s2;
      byte b;
      if (!flag2) {
         b = 32;
         s2 = s;
      } else {
         b = 64;
         s2 = s;
      }

      float f = 12.0F;
      SvgIcon akq = SvgIcons.akq;
      this.textField = new TextInputWidget(s2, b, str5, flag2, flag, akq, f);
   }

   @Override
   public void onMouseReleased(double d, double d2, int n) {
      if (this.isConditionMet()) {
         this.textField.onClick(n);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }

   @Override
   public void onMouseDragged(double d, double d2, int n) {
      if (this.isConditionMet()) {
         this.textField.onMouseReleased(n);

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
      int n;
      if (this.multiline) {
         n = this.textField.getHeight();
      } else {
         n = 32;
      }

      return n;
   }

   @Override
   public boolean isTooltipHoveredLong() {
      boolean flag;
      if (super.isTooltipHoveredLong() && !this.textField.isSelected()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onCharTyped(int n) {
      if (this.isConditionMet()) {
         this.textField.charTyped(n);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      TextInputWidget textField = this.textField;
      TextInputWidget textInputWidget;
      boolean flag;
      if (this.isConditionMet()) {
         TextInputWidget textInputWidget2 = textField;
         flag = false;
         textInputWidget = textInputWidget2;
      } else {
         flag = true;
         textInputWidget = textField;
      }

      textInputWidget.setDisabled2(flag);
      instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 16), this.textColor, 14.0F, FontRegistry.defaultFont);

      try {
         String fieldValue = (String)this.readFieldValue();
         TextInputWidget textInputWidget3;
         String str;
         if (fieldValue != null) {
            TextInputWidget textField2 = this.textField;
            str = fieldValue;
            textInputWidget3 = textField2;
         } else {
            TextInputWidget textField3 = this.textField;
            str = "";
            textInputWidget3 = textField3;
         }

         textInputWidget3.setText(str);
      } catch (IllegalAccessException illegalAccessException) {
      }

      if (this.multiline && this.textField.getLineCount() > 2) {
         this.textField.setHeight(64 + 24 * (this.textField.getLineCount() - 2));
      } else if (this.multiline) {
         this.textField.setHeight(64);
      }

      TextInputWidget textInputWidget4;
      long l2;
      int n3;
      short s;
      if (this.layoutColumn != 1) {
         TextInputWidget textField4 = this.textField;
         s = 352;
         n3 = n;
         l2 = l;
         textInputWidget4 = textField4;
      } else {
         s = 224;
         n3 = n;
         l2 = l;
         textInputWidget4 = this.textField;
      }

      textInputWidget4.draw(l2, 4616839855180L, (float)(n3 + s), (float)n2, renderContext);
      if (this.isPassword) {
         SvgIcon svgIcon;
         if (this.textField.isPassword()) {
            svgIcon = SvgIcons.hiddenIcon;
         } else {
            svgIcon = SvgIcons.all;
         }

         boolean flag2;
         if (renderContext.isMouseOverDirect((float)(n + 967), (float)(n2 + 7), 19324751501460L, 18.0F, 18.0F) && this.isConditionMet()) {
            flag2 = true;
         } else {
            flag2 = false;
         }

         int n4;
         if (flag2) {
            n4 = -1;
         } else {
            n4 = ThemeColors.INT_VALUE26;
         }

         if (flag2 && renderContext.isClickReady()) {
            textField = this.textField;
            TextInputWidget textInputWidget5;
            boolean flag3;
            if (this.textField.isPassword()) {
               TextInputWidget textInputWidget6 = textField;
               flag3 = false;
               textInputWidget5 = textInputWidget6;
            } else {
               flag3 = true;
               textInputWidget5 = textField;
            }

            textInputWidget5.setPassword(flag3);
         }

         if (flag2 && ClientPlatform.getMouseInput().isLeftButtonDown()) {
            instance.setAlpha(l, 0.5F);
         }

         instance.drawSvgIconTinted(l, svgIcon, (float)(n + 967), (float)(n2 + 7), 18.0F, 18.0F, n4);
      }

      instance.setAlpha(l, 1.0F);
   }

   @Override
   public void onKeyPressed(int n) {
      if (this.isConditionMet()) {
         this.textField.keyPressed(n);

         try {
            this.writeFieldValue(this.textField.getText());
         } catch (IllegalAccessException illegalAccessException) {
         }
      }
   }
}
