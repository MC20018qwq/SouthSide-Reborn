package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.config.elements.OptionPage;
import cc.polyfrost.oneconfig.gui.pages.ModConfigPage;
import dev.southside.gui.clickgui.ClickGuiScreen;
import dev.southside.gui.clickgui.GuiPage;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.utils.ClientPlatform;
import java.lang.reflect.Field;

public class ConfigPageButton extends BasicOption {
   private final GuiPage targetPage;
   public final String description;
   private final ColorAnimation palette = new ColorAnimation(ColorPalette.SECONDARY);

   public ConfigPageButton(
      Field field, Object parent, String name, String description, String category, String subcategory, OptionPage settings
   ) {
      super(field, parent, name, "", category, subcategory, 2);
      this.description = description;
      this.targetPage = new ModConfigPage(settings);
   }

   public ConfigPageButton(
      Field field, Object parent, String name, String description, String category, String subcategory, GuiPage page
   ) {
      super(field, parent, name, "", category, subcategory, 2);
      this.description = description;
      this.targetPage = page;
   }

   @Override
   public int getHeight() {
      return this.description.isEmpty() ? 64 : 96;
   }

   @Override
   public void renderWidget(long context, int x, int y, RenderContext input) {
      int height = this.description.isEmpty() ? 64 : 96;
      boolean hovered = input.isMouseOverDirect((float)(x - 16), (float)y, 1024.0F, (float)height) && this.isConditionMet();
      boolean clicked = hovered && input.isClickReady();
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (!this.isConditionMet()) {
         renderer.setAlpha(context, 0.5F);
      }
      boolean pressed = hovered && ClientPlatform.getMouseInput().isLeftButtonDown();
      renderer.drawRoundedRect(context, (float)(x - 16), (float)y, 1024.0F, (float)height, this.palette.getColor(hovered, pressed), 20.0F);
      renderer.drawTextLeftTop(context, this.displayName, (float)(x + 10), (float)(y + 32), Colors.WHITE_90, 24.0F, Fonts.defaultFont);
      if (!this.description.isEmpty()) {
         renderer.drawTextLeftTop(context, this.description, (float)(x + 10), (float)(y + 70), Colors.WHITE_90, 14.0F, Fonts.defaultFont);
      }
      renderer.drawSvgIcon(context, SVGs.CARET_RIGHT, (float)x + 981.0F, (float)y + (this.description.isEmpty() ? 20.0F : 36.0F), 13.0F, 22.0F);
      if (clicked) {
         ClickGuiScreen.instance.openPage(this.targetPage);
      }
      renderer.setAlpha(context, 1.0F);
   }
}
