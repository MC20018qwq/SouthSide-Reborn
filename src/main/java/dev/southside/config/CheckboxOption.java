package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ClientPlatform;
import dev.southside.util.ColorUtil;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import dev.southside.util.render.SvgIcons;
import java.awt.Color;
import java.io.PrintStream;
import java.lang.reflect.Field;

public class CheckboxOption extends BasicOption {
   public final AnimatedPalette checkboxPalette = new AnimatedPalette(ColorPalette.secondary);
   public Animation checkAnimation;

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      boolean checked = false;

      try {
         checked = (Boolean)this.readFieldValue();
         if (this.checkAnimation == null) {
            float initialProgress = !checked ? 0.0F : 1.0F;

            this.checkAnimation = new InstantAnimation(initialProgress);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      boolean hovered = renderContext.isMouseOverDirect((float)x, (float)(y + 4), 24.0F, 24.0F);
      boolean clicked = renderContext.isClickReady() && hovered;

      if (clicked && this.isConditionMet()) {
         boolean newChecked = !checked;

         checked = newChecked;

         try {
            Boolean boxedChecked = checked;
            this.writeFieldValue(boxedChecked);
         } catch (IllegalAccessException illegalAccessException2) {
            PrintStream err = System.err;
            String fieldDescription = String.valueOf(this.field);
            String optionDescription = String.valueOf(this);
            err.println("failed to write config value: class=" + optionDescription + " fieldWatching=" + fieldDescription + " valueWrite=" + newChecked);
            illegalAccessException2.printStackTrace();
         }
      }

      if (checked == this.checkAnimation.isReversed()) {
         float animationStart;
         float animationEnd;
         boolean reversed;
         if (checked) {
            float checkedAnimationEnd = 1.0F;
            float checkedAnimationStart = 0.0F;
            reversed = false;
            animationEnd = checkedAnimationEnd;
            animationStart = checkedAnimationStart;
         } else {
            reversed = true;
            animationEnd = 1.0F;
            animationStart = 0.0F;
         }

         byte animationMillis = 100;
         this.checkAnimation = new EaseInOutQuadAnimation(animationMillis, animationStart, animationEnd, reversed);
      }

      float checkOpacity = this.checkAnimation.getCurrentValue();
      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)(x + 32), (float)(y + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      float drawX = (float)x;
      float drawY = (float)(y + 4);
      AnimatedPalette backgroundPalette = this.checkboxPalette;
      boolean pressed = false;
      if (!hovered) {
         backgroundPalette = this.checkboxPalette;
      } else {
         pressed = ClientPlatform.getMouseInput().isLeftButtonDown();
      }

      int stateColor = backgroundPalette.getStateColor(hovered, pressed);
      renderer.drawRoundedRect(nvgContext, drawX, drawY, 24.0F, 24.0F, stateColor, 6.0F);
      renderer.drawRoundedOutline(nvgContext, (float)x, (float)(y + 4), 23.5F, 23.5F, -11972772, 6.0F, 1.0F);
      renderer.drawRoundedRect(nvgContext, (float)x, (float)(y + 4), 24.0F, 24.0F, ColorUtil.packAlphaRgb(-15112193, (int)(checkOpacity * 255.0F)), 6.0F);
      renderer.drawSvgIconTinted(nvgContext, SvgIcons.checkboxCheckIcon, (float)x, (float)(y + 4), 24.0F, 24.0F, new Color(1.0F, 1.0F, 1.0F, checkOpacity).getRGB());
      if (checked && hovered) {
         renderer.drawRoundedOutline(nvgContext, (float)(x - 1), (float)(y + 3), 24.0F, 24.0F, -15445300, 6.0F, 2.0F);
      }

      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public float getContentOffsetX(int x) {
      return (float)(x + 32);
   }

   public CheckboxOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
   }
}
