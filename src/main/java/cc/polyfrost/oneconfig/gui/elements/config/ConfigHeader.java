package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import java.lang.reflect.Field;

public class ConfigHeader extends BasicOption {
   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      ScissorHelper scissorStack = ScissorHelper.INSTANCE;
      Scissor clipRect = scissorStack.scissor(nvgContext, (float)x, (float)y, this.layoutColumn != 1 ? 992.0F : 480.0F, 32.0F);
      NanoVGHelper.INSTANCE.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 17), this.textColor, 24.0F, Fonts.defaultFont);
      scissorStack.resetScissor(nvgContext, clipRect);
   }

   public ConfigHeader(Field field, Object boundObject, String displayName, String groupName, String categoryName, int layoutColumn) {
      super(field, boundObject, displayName, "", groupName, categoryName, layoutColumn);
   }
}
