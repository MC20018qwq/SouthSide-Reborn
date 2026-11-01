package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import cc.polyfrost.oneconfig.utils.color.ColorUtils;
import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.utils.ClientPlatform;
import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuad;
import java.awt.Color;
import java.lang.reflect.Field;

public class ConfigCheckbox extends BasicOption {
   private final ColorAnimation checkboxPalette = new ColorAnimation(ColorPalette.SECONDARY);
   private Animation checkAnimation;

   public ConfigCheckbox(Field field, Object parent, String name, String description, String category, String subcategory, int size) {
      super(field, parent, name, description, category, subcategory, size);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public float getContentOffsetX(int x) {
      return (float)(x + 32);
   }

   @Override
   public void renderWidget(long context, int x, int y, RenderContext input) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      if (!this.isConditionMet()) {
         renderer.setAlpha(context, 0.5F);
      }
      boolean checked = false;
      try {
         checked = (Boolean)this.readFieldValue();
         if (this.checkAnimation == null) {
            this.checkAnimation = new DummyAnimation(checked ? 1.0F : 0.0F);
         }
      } catch (IllegalAccessException ignored) {
      }

      boolean hovered = input.isMouseOverDirect((float)x, (float)(y + 4), 24.0F, 24.0F);
      boolean clicked = input.isClickReady() && hovered;
      if (clicked && this.isConditionMet()) {
         checked = !checked;
         try {
            this.writeFieldValue(checked);
         } catch (IllegalAccessException exception) {
            String fieldDescription = String.valueOf(this.field);
            String optionDescription = String.valueOf(this);
            System.err.println("failed to write config value: class=" + optionDescription + " fieldWatching=" + fieldDescription + " valueWrite=" + checked);
            exception.printStackTrace();
         }
      }
      if (checked == this.checkAnimation.isReversed()) {
         this.checkAnimation = new EaseInOutQuad(100, 0.0F, 1.0F, !checked);
      }

      float checkOpacity = this.checkAnimation.getCurrentValue();
      renderer.drawTextLeftTop(context, this.displayName, (float)(x + 32), (float)(y + 17), this.textColor, 14.0F, Fonts.defaultFont);
      boolean pressed = hovered && ClientPlatform.getMouseInput().isLeftButtonDown();
      renderer.drawRoundedRect(context, (float)x, (float)(y + 4), 24.0F, 24.0F, this.checkboxPalette.getColor(hovered, pressed), 6.0F);
      renderer.drawRoundedOutline(context, (float)x, (float)(y + 4), 23.5F, 23.5F, Colors.GRAY_300, 6.0F, 1.0F);
      renderer.drawRoundedRect(context, (float)x, (float)(y + 4), 24.0F, 24.0F, ColorUtils.packAlphaRgb(Colors.PRIMARY_500, (int)(checkOpacity * 255.0F)), 6.0F);
      renderer.drawSvgIconTinted(context, SVGs.CHECKBOX_TICK, (float)x, (float)(y + 4), 24.0F, 24.0F, new Color(1.0F, 1.0F, 1.0F, checkOpacity).getRGB());
      if (checked && hovered) {
         renderer.drawRoundedOutline(context, (float)(x - 1), (float)(y + 3), 24.0F, 24.0F, Colors.PRIMARY_600, 6.0F, 2.0F);
      }
      renderer.setAlpha(context, 1.0F);
   }
}
