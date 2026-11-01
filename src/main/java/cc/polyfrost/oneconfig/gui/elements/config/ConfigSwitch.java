package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.gui.animations.ColorAnimation;
import cc.polyfrost.oneconfig.gui.animations.EaseOutBump;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.utils.color.ColorPalette;
import dev.southside.config.ClientPreferences;
import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.utils.ClientPlatform;
import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuad;
import java.lang.reflect.Field;

public class ConfigSwitch extends BasicOption {
   private ColorAnimation switchPalette;
   private Animation toggleAnimation;

   public ConfigSwitch(Field field, Object parent, String name, String description, String category, String subcategory, int size) {
      super(field, parent, name, description, category, subcategory, size);
   }

   @Override
   public float getContentOffsetX(int x) {
      return (float)(x + 50);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long context, int x, int y, RenderContext input) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      boolean checked = false;
      try {
         checked = (Boolean)this.readFieldValue();
         if (this.toggleAnimation == null) {
            this.toggleAnimation = new DummyAnimation(checked ? 1.0F : 0.0F);
            this.switchPalette = new ColorAnimation(checked ? ColorPalette.PRIMARY : ColorPalette.SECONDARY);
         }
      } catch (IllegalAccessException ignored) {
      }

      float toggleProgress = this.toggleAnimation.getCurrentValue();
      int knobX = x + 3 + (int)(toggleProgress * 18.0F);
      boolean hovered = input.isMouseOverDirect((float)x, (float)y, 42.0F, 32.0F);
      if (!this.isConditionMet()) {
         renderer.setAlpha(context, 0.5F);
      }
      boolean pressed = hovered && ClientPlatform.getMouseInput().isLeftButtonDown();
      renderer.drawRoundedRect(context, (float)x, (float)(y + 4), 42.0F, 24.0F, this.switchPalette.getColor(hovered, pressed), 12.0F);
      renderer.drawRoundedRect(context, (float)knobX, (float)(y + 7), 18.0F, 18.0F, Colors.WHITE, 9.0F);
      renderer.drawTextLeftTop(context, this.displayName, (float)(x + 50), (float)(y + 17), this.textColor, 14.0F, Fonts.defaultFont);
      if (input.isHoveredDirect((float)x, (float)y, 42.0F, 32.0F) && this.isConditionMet()) {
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
      if (checked == this.toggleAnimation.isReversed()) {
         this.toggleAnimation = ClientPreferences.instance.toggleSwitchBounce.getValue()
            ? new EaseOutBump(200, 0.0F, 1.0F, !checked)
            : new EaseInOutQuad(150, 0.0F, 1.0F, !checked);
         this.switchPalette.setPalette(checked ? ColorPalette.PRIMARY : ColorPalette.SECONDARY);
      }
      renderer.setAlpha(context, 1.0F);
   }
}
