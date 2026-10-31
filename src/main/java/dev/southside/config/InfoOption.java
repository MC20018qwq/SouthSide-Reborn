package dev.southside.config;

import dev.southside.data.NoticeType;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.Rect;
import dev.southside.util.render.ScissorStack;
import java.lang.reflect.Field;

public class InfoOption extends Option {
   public final NoticeType statusIcon;

   public InfoOption(Field field, Object obj, long l, String str, String str2, String str3, int n, NoticeType noticeType) {
      super(field, obj, str, "", str2, str3, n);
      this.statusIcon = noticeType;
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      ScissorStack instance2 = ScissorStack.instance;
      float f = (float)n;
      float f2 = (float)n2;
      ScissorStack scissorStack;
      long l2;
      float f3;
      float f4;
      float f5;
      if (this.layoutColumn != 1) {
         float f6 = f2;
         float f7 = f;
         f5 = 960.0F;
         f4 = f6;
         f3 = f7;
         l2 = l;
         scissorStack = instance2;
      } else {
         f5 = 448.0F;
         f4 = f2;
         f3 = f;
         l2 = l;
         scissorStack = instance2;
      }

      float f8 = 32.0F;
      Rect rect = scissorStack.pushScissor(l2, f3, 123779087867067L, f4, f5, f8);
      instance.drawNoticeBadge(l, this.statusIcon, (float)n, (float)(n2 + 4), 24.0F);
      instance.drawTextLeftTop(l, this.displayName, (float)(n + 32), (float)(n2 + 18), this.textColor, 14.0F, FontRegistry.defaultFont);
      instance2.removeScissor(l, rect);
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
