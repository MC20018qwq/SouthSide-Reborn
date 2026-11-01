package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.NoticeType;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.lang.reflect.Field;

public class InfoOption extends BasicOption {
   public final NoticeType statusIcon;

   public InfoOption(Field field, Object boundObject, String displayName, String groupName, String categoryName, int layoutColumn, NoticeType statusIcon) {
      super(field, boundObject, displayName, "", groupName, categoryName, layoutColumn);
      this.statusIcon = statusIcon;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      ScissorStack scissorStack = ScissorStack.instance;
      float scissorX = (float)x;
      float scissorY = (float)y;
      boolean wideLayout = this.layoutColumn != 1;
      float scissorWidth = wideLayout ? 960.0F : 448.0F;
      Rect clipRect = scissorStack.pushScissor(nvgContext, scissorX, scissorY, scissorWidth, 32.0F);
      renderer.drawNoticeBadge(nvgContext, this.statusIcon, (float)x, (float)(y + 4), 24.0F);
      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)(x + 32), (float)(y + 18), this.textColor, 14.0F, FontRegistry.defaultFont);
      scissorStack.removeScissor(nvgContext, clipRect);
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
