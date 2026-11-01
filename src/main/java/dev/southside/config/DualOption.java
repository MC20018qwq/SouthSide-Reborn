package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import java.io.PrintStream;
import java.lang.reflect.Field;

public class DualOption extends BasicOption {
   public final String leftLabel;
   public final String rightLabel;
   public Animation sliderAnimation;

   public DualOption(
      Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn, String leftLabel, String rightLabel
   ) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
      this.leftLabel = leftLabel;
      this.rightLabel = rightLabel;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      boolean rightSelected = false;

      try {
         rightSelected = (Boolean)this.readFieldValue();
         if (this.sliderAnimation == null) {
            float initialOffset = !rightSelected ? 228.0F : 356.0F;

            this.sliderAnimation = new InstantAnimation(initialOffset);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      boolean leftHovered = renderContext.isMouseOverDirect((float)(x + 226), (float)y, 128.0F, 32.0F) && this.isConditionMet();

      boolean rightHovered = renderContext.isMouseOverDirect((float)(x + 354), (float)y, 128.0F, 32.0F) && this.isConditionMet();

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 16), this.textColor, 14.0F, FontRegistry.defaultFont);
      renderer.drawRoundedRect(nvgContext, (float)(x + 226), (float)y, 256.0F, 32.0F, -14013392, 12.0F);
      renderer.drawRoundedRect(nvgContext, (float)x + this.sliderAnimation.getCurrentValue(), (float)(y + 2), 124.0F, 28.0F, -15445300, 10.0F);
      if (!leftHovered && this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.8F);
      }

      renderer.drawTextLeftTop(
         nvgContext,
         this.leftLabel,
         (float)(x + 290) - renderer.getTextWidth(nvgContext, this.leftLabel, 12.0F, FontRegistry.defaultFont) / 2.0F,
         (float)(y + 17),
         -1,
         12.0F,
         FontRegistry.defaultFont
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
         (float)(x + 418) - renderer.getTextWidth(nvgContext, this.rightLabel, 12.0F, FontRegistry.defaultFont) / 2.0F,
         (float)(y + 17),
         -1,
         12.0F,
         FontRegistry.defaultFont
      );
      renderer.setAlpha(nvgContext, 1.0F);
      if ((leftHovered && rightSelected || rightHovered && !rightSelected) && renderContext.isClickReady()) {
         boolean newRightSelected = !rightSelected;

         rightSelected = newRightSelected;

         try {
            Boolean boxedSelection = rightSelected;
            this.writeFieldValue(boxedSelection);
         } catch (IllegalAccessException illegalAccessException2) {
            PrintStream err = System.err;
            String fieldDescription = String.valueOf(this.field);
            String optionDescription = String.valueOf(this);
            err.println("failed to write config value: class=" + optionDescription + " fieldWatching=" + fieldDescription + " valueWrite=" + newRightSelected);
            illegalAccessException2.printStackTrace();
         }
      }

      if (rightSelected == this.sliderAnimation.isReversed()) {
         short animationMillis;
         float animationStart;
         float animationEnd;
         boolean animationReversed;
         if (rightSelected) {
            float rightAnimationEnd = 356.0F;
            float rightAnimationStart = 228.0F;
            short rightAnimationMillis = 300;
            animationReversed = false;
            animationEnd = rightAnimationEnd;
            animationStart = rightAnimationStart;
            animationMillis = rightAnimationMillis;
         } else {
            animationReversed = true;
            animationEnd = 356.0F;
            animationStart = 228.0F;
            animationMillis = 300;
         }

         this.sliderAnimation = new EaseOutExpoAnimation(animationMillis, animationStart, animationEnd, animationReversed);
      }
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
