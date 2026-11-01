package dev.southside.gui.page;

import dev.southside.gui.clickgui.GuiPage;
import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.internal.assets.SVGs;

public class HomeDashboardPage extends GuiPage {
   @Override
   public void renderPage(long l, int n, int n2, RenderContext renderContext) {
      NanoVGHelper instance = NanoVGHelper.INSTANCE;
      instance.drawRoundedRect(l, (float)n, (float)n2, 184.0F, 36.0F, -1, 12.0F);
      instance.drawTextLeftTop(l, "This is a cool string to test pages", (float)(n + 32), (float)(n2 + 72), -1, 36.0F, Fonts.BOLD);
      instance.drawRoundedRect(l, (float)(n + 350), (float)(n2 + 310), 300.0F, 200.0F, -15445300, 14.0F);
      instance.drawSvgIcon(l, SVGs.INFO_CIRCLE, (float)(n + 20), (float)(n2 + 604), 24.0F, 24.0F);
      instance.drawTextLeftTop(l, "Info", (float)(n + 52), (float)(n2 + 618), -436207617, 24.0F, Fonts.defaultFont);
      instance.drawRoundedRect(l, (float)(n + 16), (float)(n2 + 644), 1024.0F, 64.0F, -14539994, 20.0F);
      float f = (float)(n + 100);
      float f2 = (float)(n2 + 205);
      Font defaultFont = Fonts.defaultFont;
      float watermarkFontSize = 24.0F;
      instance.renderEasterEggWatermark(l, f, f2, watermarkFontSize, defaultFont, renderContext);
   }

   @Override
   public boolean showInNavigation() {
      return true;
   }

   public HomeDashboardPage() {
      super("Home Dashboard");
   }
}
