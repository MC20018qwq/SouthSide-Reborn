package dev.southside.gui.page;

import dev.southside.gui.clickgui.GuiPage;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.SvgIcons;

public class HomeDashboardPage extends GuiPage {
   @Override
   public void renderPage(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.drawRoundedRect(l, (float)n, (float)n2, 184.0F, 51467338689617L, 36.0F, -1, 12.0F);
      instance.drawTextLeftTop(l, "This is a cool string to test pages", (float)(n + 32), (float)(n2 + 72), -1, 36.0F, FontRegistry.interBold);
      instance.drawRoundedRect(l, (float)(n + 350), (float)(n2 + 310), 300.0F, 51467338689617L, 200.0F, -15445300, 14.0F);
      instance.drawSvgIcon(l, SvgIcons.infoIcon, (float)(n + 20), (float)(n2 + 604), 24.0F, 24.0F);
      instance.drawTextLeftTop(l, "Info", (float)(n + 52), (float)(n2 + 618), -436207617, 24.0F, FontRegistry.defaultFont);
      instance.drawRoundedRect(l, (float)(n + 16), (float)(n2 + 644), 1024.0F, 51467338689617L, 64.0F, -14539994, 20.0F);
      float f = (float)(n + 100);
      float f2 = (float)(n2 + 205);
      Font defaultFont = FontRegistry.defaultFont;
      Object[] objs = new Object[]{null, null, null, null, null, 24.0F, defaultFont, renderContext};
      objs[4] = f2;
      objs[3] = f;
      objs[2] = "https://www.youtube.com/watch?v=dQw4w9WgXcQ";
      objs[1] = 135552303074954L;
      objs[0] = l;
      instance.renderEasterEggWatermark(objs);
   }

   @Override
   public boolean showInNavigation() {
      return true;
   }

   public HomeDashboardPage() {
      super(24723, 'ꡞ', "Home Dashboard", 27329);
   }
}
