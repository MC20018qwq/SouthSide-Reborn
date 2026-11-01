package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.internal.assets.Colors;

import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.EaseOutExpo;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import java.lang.reflect.Field;

public class ConfigDualOption extends BasicOption {
   public final String leftLabel;
   public final String rightLabel;
   public Animation sliderAnimation;

   public ConfigDualOption(
      Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn, String leftLabel, String rightLabel
   ) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.leftLabel = leftLabel;
      this.rightLabel = rightLabel;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      boolean rightSelected = false;

      try {
         rightSelected = (Boolean)this.readFieldValue();
         if (this.sliderAnimation == null) {
            float initialOffset = !rightSelected ? 228.0F : 356.0F;

            this.sliderAnimation = new DummyAnimation(initialOffset);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      boolean leftHovered = renderContext.isMouseOverDirect((float)(x + 226), (float)y, 128.0F, 32.0F) && this.isConditionMet();

      boolean rightHovered = renderContext.isMouseOverDirect((float)(x + 354), (float)y, 128.0F, 32.0F) && this.isConditionMet();

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 16), this.textColor, 14.0F, Fonts.defaultFont);
      renderer.drawRoundedRect(nvgContext, (float)(x + 226), (float)y, 256.0F, 32.0F, Colors.GRAY_600, 12.0F);
      renderer.drawRoundedRect(nvgContext, (float)x + this.sliderAnimation.getCurrentValue(), (float)(y + 2), 124.0F, 28.0F, Colors.PRIMARY_600, 10.0F);
      if (!leftHovered && this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.8F);
      }

      renderer.drawTextLeftTop(
         nvgContext,
         this.leftLabel,
         (float)(x + 290) - renderer.getTextWidth(nvgContext, this.leftLabel, 12.0F, Fonts.defaultFont) / 2.0F,
         (float)(y + 17),
         -1,
         12.0F,
         Fonts.defaultFont
      );
      if (this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 1.0F);
      }

      if (!rightHovered && this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.8F);
      }

      renderer.drawTextLeftTop(
         nvgContext,
         this.rightLabel,
         (float)(x + 418) - renderer.getTextWidth(nvgContext, this.rightLabel, 12.0F, Fonts.defaultFont) / 2.0F,
         (float)(y + 17),
         -1,
         12.0F,
         Fonts.defaultFont
      );
      renderer.setAlpha(nvgContext, 1.0F);
      if ((leftHovered && rightSelected || rightHovered && !rightSelected) && renderContext.isClickReady()) {
         rightSelected = !rightSelected;

         try {
            this.writeFieldValue(rightSelected);
         } catch (IllegalAccessException illegalAccessException2) {
            String fieldDescription = String.valueOf(this.field);
            String optionDescription = String.valueOf(this);
            System.err.println("failed to write config value: class=" + optionDescription + " fieldWatching=" + fieldDescription + " valueWrite=" + rightSelected);
            illegalAccessException2.printStackTrace();
         }
      }

      if (rightSelected == this.sliderAnimation.isReversed()) {
         this.sliderAnimation = new EaseOutExpo(300, 228.0F, 356.0F, !rightSelected);
      }
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
