package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.lang.reflect.Field;

public class StringOption extends BasicOption {
   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      ScissorStack scissorStack = ScissorStack.instance;
      float scissorX = (float)x;
      float scissorY = (float)y;
      boolean wideLayout = this.layoutColumn != 1;
      float scissorWidth = wideLayout ? 992.0F : 480.0F;
      Rect clipRect = scissorStack.pushScissor(nvgContext, scissorX, scissorY, scissorWidth, 32.0F);
      NanoVGRenderer.instance.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 17), this.textColor, 24.0F, FontRegistry.defaultFont);
      scissorStack.removeScissor(nvgContext, clipRect);
   }

   public StringOption(Field field, Object boundObject, String displayName, String groupName, String categoryName, int layoutColumn) {
      super(field, boundObject, displayName, "", groupName, categoryName, layoutColumn);
   }
}
