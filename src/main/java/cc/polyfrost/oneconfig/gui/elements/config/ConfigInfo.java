package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import cc.polyfrost.oneconfig.config.data.InfoType;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.renderer.scissor.Scissor;
import cc.polyfrost.oneconfig.renderer.scissor.ScissorHelper;
import java.lang.reflect.Field;

public class ConfigInfo extends BasicOption {
   private final InfoType type;

   public ConfigInfo(Field field, Object boundObject, String displayName, String groupName, String categoryName, int layoutColumn, InfoType type) {
      super(field, boundObject, displayName, "", groupName, categoryName, layoutColumn);
      this.type = type;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      ScissorHelper scissorHelper = ScissorHelper.INSTANCE;
      float scissorWidth = this.layoutColumn != 1 ? 960.0F : 448.0F;
      Scissor clipRect = scissorHelper.scissor(nvgContext, x, y, scissorWidth, 32.0F);
      renderer.drawNoticeBadge(nvgContext, this.type, (float)x, (float)(y + 4), 24.0F);
      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)(x + 32), (float)(y + 18), this.textColor, 14.0F, Fonts.defaultFont);
      scissorHelper.resetScissor(nvgContext, clipRect);
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
