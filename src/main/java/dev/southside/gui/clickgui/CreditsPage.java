package dev.southside.gui.clickgui;

import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.render.SvgIcons;

public class CreditsPage extends GuiPage {
   @Override
   public boolean showInNavigation() {
      return true;
   }

   @Override
   public void renderPage(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      instance.drawSvgIcon(l, SvgIcons.brandLogoIcon, (float)n + 15.0F, (float)n2, 110.0F, 110.0F);
      int n3 = n2 + 10;
      instance.drawTextLeftTop(l, "OneConfig 兼容层编写团队", (float)(n + 20), (float)(n3 + 110), -1, 24.0F, FontRegistry.interSemiBold);
      instance.drawTextLeftTop(l, " - 花花派对 & ...", (float)(n + 20), (float)(n3 + 135), -1, 12.0F, FontRegistry.interRegular);
      instance.drawTextLeftTop(l, "版权说明", (float)(n + 20), (float)(n3 + 175), -1, 24.0F, FontRegistry.interSemiBold);
      instance.drawTextLeftTop(
         l,
         "   OneConfig 以 LGPL 协议开源于 https://github.com/Polyfrost/OneConfig。",
         (float)(n + 20),
         (float)(n3 + 200),
         -1,
         12.0F,
         FontRegistry.interRegular
      );
      instance.drawTextLeftTop(
         l, "   SouthsideNG 团队以编写 fabric 兼容层的方法给客户端导入了 OneConfig 作为配置管理系统。", (float)(n + 20), (float)(n3 + 215), -1, 12.0F, FontRegistry.interRegular
      );
      instance.drawTextLeftTop(
         l, "   符合 LGPL 的标准，仅仅用到了 OneConfig 的功能，故可保持本软件闭源。", (float)(n + 20), (float)(n3 + 230), -1, 12.0F, FontRegistry.interRegular
      );
      n3 += 240;
      instance.drawSvgIcon(l, SvgIcons.logoIcon, (float)n + 15.0F, (float)n3 + 20.0F, 474.0F, 102.0F);
      n3 -= 52;
      String[] strs = new String[]{
         " - Wyvest - OG Team - Gradle, NanoVGHelper, VCAL, Utilities, GUI Frontend",
         " - Caledonian - Designer",
         " - nextdaydelivery - OG Team - GUI Frontend, NanoVGHelper, Utilities",
         " - Pauline - Utilities",
         " - DeDiamondPro - OG Team -  Config Backend, GUI Frontend, HUD",
         " - xtrm - Multiversion support, GUI Frontend",
         " - MoonTidez - OG Team - Designer"
      };
      float f = (float)(n3 + 205);

      for (String str : strs) {
         instance.drawTextLeftTop(l, str, (float)(n + 20), f, -1, 12.0F, FontRegistry.interRegular);
         f += 15.0F;
      }

      instance.drawTextLeftTop(l, "Libraries", (float)(n + 20), (float)(n3 + 333), -1, 24.0F, FontRegistry.interSemiBold);
      String[] strs2 = new String[]{
         " - #getResourceAsStream (SpinyOwl) - IO Utility and shadow", " - NanoVG (memononen) - NanoVG Library", " - https://easings.net/ - Easing functions"
      };
      f = (float)(n3 + 355);

      for (String str2 : strs2) {
         instance.drawTextLeftTop(l, str2, (float)(n + 20), f, -1, 12.0F, FontRegistry.interRegular);
         f += 15.0F;
      }
   }

   public CreditsPage() {
      super(9454, 'ꎲ', "Credits", 61237);
   }
}
