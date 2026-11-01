package dev.southside.gui.clickgui;

import dev.southside.config.ModuleSettings;
import cc.polyfrost.oneconfig.config.elements.BasicOption;
import dev.southside.data.ColorPalette;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.util.ClientPlatform;
import dev.southside.util.render.SvgIcons;
import java.lang.reflect.Field;

public class ObjectSettingEntry extends BasicOption {
   public final GuiPage targetPage;
   public final String description;
   public final AnimatedPalette palette;

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      byte entryHeight;
      if (this.description.equals("")) {
         entryHeight = 64;
      } else {
         entryHeight = 96;
      }

      boolean hoveredAndEnabled = renderContext.isMouseOverDirect((float)(x - 16), (float)y, 1024.0F, (float)entryHeight) && this.isConditionMet();

      boolean clicked = hoveredAndEnabled && renderContext.isClickReady();

      NanoVGRenderer renderer = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      float drawX = (float)(x - 16);
      float drawY = (float)y;
      float drawHeight = (float)entryHeight;
      AnimatedPalette backgroundPalette = this.palette;
      boolean pressed = false;
      if (!hoveredAndEnabled) {
         backgroundPalette = this.palette;
      } else {
         pressed = ClientPlatform.getMouseInput().isLeftButtonDown();
      }

      int stateColor = backgroundPalette.getStateColor(hoveredAndEnabled, pressed);
      renderer.drawRoundedRect(nvgContext, drawX, drawY, 1024.0F, drawHeight, stateColor, 20.0F);
      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)(x + 10), (float)(y + 32), -436207617, 24.0F, FontRegistry.defaultFont);
      if (!this.description.equals("")) {
         renderer.drawTextLeftTop(nvgContext, this.description, (float)(x + 10), (float)(y + 70), -436207617, 14.0F, FontRegistry.defaultFont);
      }

      SvgIcon settingsIcon = SvgIcons.settingsIcon;
      float f13 = (float)x + 981.0F;
      float f14 = (float)y;
      NanoVGRenderer nanoVGRenderer3;
      long l4;
      SvgIcon svgIcon;
      float f15;
      float f16;
      float f17;
      if (!this.description.equals("")) {
         float f18 = f14;
         float f19 = f13;
         f17 = 36.0F;
         f16 = f18;
         f15 = f19;
         svgIcon = settingsIcon;
         l4 = nvgContext;
         nanoVGRenderer3 = renderer;
      } else {
         f17 = 20.0F;
         f16 = f14;
         f15 = f13;
         svgIcon = settingsIcon;
         l4 = nvgContext;
         nanoVGRenderer3 = renderer;
      }

      nanoVGRenderer3.drawSvgIcon(l4, svgIcon, f15, f16 + f17, 13.0F, 22.0F);
      if (clicked) {
         ClickGuiScreen.instance.openPage(this.targetPage);
      }

      renderer.setAlpha(nvgContext, 1.0F);
   }

   public ObjectSettingEntry(Field field, Object obj, String str, String str2, String str3, String str4, ModuleSettings moduleSettings) {
      super(field, obj, str, "", str3, str4, 2);
      this.palette = new AnimatedPalette(ColorPalette.secondary);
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
      this.palette = new AnimatedPalette(ColorPalette.secondary);
      this.description = str2;
      this.targetPage = guiPage;
   }
}
