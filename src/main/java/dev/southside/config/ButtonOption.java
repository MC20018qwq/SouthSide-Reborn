package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.ColorPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;
import java.lang.reflect.Method;
import java.util.Arrays;

public class ButtonOption extends BasicOption {
   public final IconButton button;

   public static void noop() {
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      IconButton buttonWidget = this.button;
      buttonWidget.setWidgetDisabled(!this.isConditionMet());
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      boolean wideLayout = this.layoutColumn != 1;
      IconButton drawButton = this.button;
      int horizontalOffset = wideLayout ? 736 : 352;
      drawButton.draw(nvgContext, (float)(x + horizontalOffset), (float)y, renderContext);
      renderer.setAlpha(nvgContext, 1.0F);
   }

   public ButtonOption(Runnable onClick, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn, String buttonText) {
      super(null, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      int buttonWidth = layoutColumn != 1 ? 256 : 128;
      ColorPalette palette = ColorPalette.primary;
      this.button = new IconButton(buttonWidth, 32, buttonText, palette);
      this.button.setClickAction(onClick);
   }


   public static void invokeMethod(Method method, Object receiver) {
      try {
         method.invoke(receiver);
      } catch (Exception exception) {
         if (exception.getMessage() != null && exception.getMessage().contains("wrong number of arguments")) {
            String declaringClassName = method.getDeclaringClass().getName();
            String parameterTypes = Arrays.toString((Object[])method.getGenericParameterTypes());
            String methodName = method.getName();
            throw new IllegalArgumentException("Button method " + declaringClassName + "." + methodName + "(" + parameterTypes + ") must take no arguments!");
         }

         exception.printStackTrace();
      }
   }

   @Override
   public int getHeight() {
      return 32;
   }

}
