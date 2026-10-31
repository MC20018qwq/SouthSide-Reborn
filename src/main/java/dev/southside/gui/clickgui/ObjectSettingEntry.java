package dev.southside.gui.clickgui;

import dev.southside.config.ModuleSettings;
import dev.southside.config.Option;
import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.SvgIcons;
import java.lang.reflect.Field;

public class ObjectSettingEntry extends Option {
   public final GuiPage targetPage;
   public final String description;
   public final AnimatedPalette palette;

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      byte b;
      if (this.description.equals("")) {
         b = 64;
      } else {
         b = 96;
      }

      boolean flag;
      if (renderContext.isMouseOverDirect((float)(n - 16), (float)n2, 19324751501460L, 1024.0F, (float)b) && this.isConditionMet()) {
         flag = true;
      } else {
         flag = false;
      }

      boolean flag2;
      if (flag && renderContext.isClickReady()) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      NanoVGRenderer nanoVGRenderer;
      long l2;
      float f;
      float f2;
      float f3;
      float f4;
      AnimatedPalette animatedPalette;
      boolean flag3;
      boolean flag4;
      label44: {
         float f5 = (float)(n - 16);
         float f6 = (float)n2;
         float f7 = (float)b;
         AnimatedPalette palette = this.palette;
         NanoVGRenderer nanoVGRenderer2;
         long l3;
         float f8;
         float f9;
         float f10;
         float f11;
         AnimatedPalette animatedPalette2;
         boolean flag5;
         if (!flag) {
            flag5 = flag;
            animatedPalette2 = this.palette;
            f11 = f7;
            f10 = 1024.0F;
            f9 = f6;
            f8 = f5;
            l3 = l;
            nanoVGRenderer2 = instance;
         } else {
            if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
               flag4 = true;
               flag3 = flag;
               animatedPalette = palette;
               f4 = f7;
               f3 = 1024.0F;
               f2 = f6;
               f = f5;
               l2 = l;
               nanoVGRenderer = instance;
               break label44;
            }

            flag5 = flag;
            animatedPalette2 = palette;
            f11 = f7;
            f10 = 1024.0F;
            f9 = f6;
            f8 = f5;
            l3 = l;
            nanoVGRenderer2 = instance;
         }

         flag4 = false;
         flag3 = flag5;
         animatedPalette = animatedPalette2;
         f4 = f11;
         f3 = f10;
         f2 = f9;
         f = f8;
         l2 = l3;
         nanoVGRenderer = nanoVGRenderer2;
      }

      int stateColor = animatedPalette.getStateColor(flag3, flag4);
      float f12 = 20.0F;
      int n3 = stateColor;
      nanoVGRenderer.drawRoundedRect(l2, f, f2, f3, 51467338689617L, f4, n3, f12);
      instance.drawTextLeftTop(l, this.description, (float)(n + 10), (float)(n2 + 32), -436207617, 24.0F, FontRegistry.defaultFont);
      if (!this.description.equals("")) {
         instance.drawTextLeftTop(l, this.description, (float)(n + 10), (float)(n2 + 70), -436207617, 14.0F, FontRegistry.defaultFont);
      }

      SvgIcon settingsIcon = SvgIcons.settingsIcon;
      float f13 = (float)n + 981.0F;
      float f14 = (float)n2;
      NanoVGRenderer nanoVGRenderer3;
      long l4;
      SvgIcon svgIcon;
      float f15;
      float f16;
      float f17;
      if (!this.description.equals("")) {
         float f18 = f14;
         float f19 = f13;
         SvgIcon svgIcon2 = settingsIcon;
         f17 = 36.0F;
         f16 = f18;
         f15 = f19;
         svgIcon = svgIcon2;
         l4 = l;
         nanoVGRenderer3 = instance;
      } else {
         f17 = 20.0F;
         f16 = f14;
         f15 = f13;
         svgIcon = settingsIcon;
         l4 = l;
         nanoVGRenderer3 = instance;
      }

      nanoVGRenderer3.drawSvgIcon(l4, svgIcon, f15, f16 + f17, 13.0F, 22.0F);
      if (flag2) {
         ClickGuiScreen.instance.openPage(22158873383514L, this.targetPage);
      }

      instance.setAlpha(l, 1.0F);
   }

   public ObjectSettingEntry(Field field, Object obj, String str, String str2, String str3, String str4, ModuleSettings moduleSettings) {
      super(field, obj, str, "", str3, str4, 2);
      this.palette = new AnimatedPalette(114984626425884L, ColorPalette.secondary);
      this.description = str2;
      this.targetPage = new CategoryPage(moduleSettings);
   }

   @Override
   public int getHeight() {
      byte b;
      if (this.description.equals("")) {
         b = 64;
      } else {
         b = 96;
      }

      return b;
   }

   public ObjectSettingEntry(Field field, Object obj, String str, String str2, String str3, String str4, GuiPage guiPage) {
      super(field, obj, str, "", str3, str4, 2);
      this.palette = new AnimatedPalette(102496671587430L, ColorPalette.secondary);
      this.description = str2;
      this.targetPage = guiPage;
   }
}
