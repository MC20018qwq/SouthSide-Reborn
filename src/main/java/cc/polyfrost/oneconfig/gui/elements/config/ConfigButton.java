package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.IconButton;

public class ConfigButton extends BasicOption {
   private final IconButton button;

   public ConfigButton(Runnable onClick, Object parent, String name, String description, String category, String subcategory, int size, String text) {
      super(null, parent, name, description, category, subcategory, size);
      this.button = new IconButton(size != 1 ? 256 : 128, 32, text, ColorPalette.PRIMARY);
      this.button.setClickAction(onClick);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long context, int x, int y, RenderContext input) {
      this.button.setWidgetDisabled(!this.isConditionMet());
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (!this.isConditionMet()) {
         renderer.setAlpha(context, 0.5F);
      }
      renderer.drawTextLeftTop(context, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, Fonts.defaultFont);
      this.button.draw(context, (float)(x + (this.layoutColumn != 1 ? 736 : 352)), (float)y, input);
      renderer.setAlpha(context, 1.0F);
   }
}
