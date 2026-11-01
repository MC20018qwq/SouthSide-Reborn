package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutBackAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.AnimatedPalette;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.util.ClientPlatform;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.io.PrintStream;
import java.lang.reflect.Field;

public class SwitchOption extends BasicOption {
   public AnimatedPalette switchPalette;
   public Animation toggleAnimation;

   public SwitchOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, int layoutColumn) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, layoutColumn);
   }

   @Override
   public float getContentOffsetX(int x) {
      return (float)(x + 50);
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      boolean checked = false;

      try {
         checked = (Boolean)this.readFieldValue();
         if (this.toggleAnimation == null) {
            float initialProgress = !checked ? 0.0F : 1.0F;

            this.toggleAnimation = new InstantAnimation(initialProgress);
            ColorPalette initialPalette = !checked ? ColorPalette.secondary : ColorPalette.primary;

            this.switchPalette = new AnimatedPalette(initialPalette);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      float toggleProgress = this.toggleAnimation.getCurrentValue();
      int knobX = x + 3 + (int)(toggleProgress * 18.0F);
      boolean hovered = renderContext.isMouseOverDirect((float)x, (float)y, 42.0F, 32.0F);
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      float drawX = (float)x;
      float drawY = (float)(y + 4);
      AnimatedPalette backgroundPalette = this.switchPalette;
      boolean pressed = false;
      if (!hovered) {
         backgroundPalette = this.switchPalette;
      } else {
         pressed = ClientPlatform.getMouseInput().isLeftButtonDown();
      }

      int stateColor = backgroundPalette.getStateColor(hovered, pressed);
      renderer.drawRoundedRect(nvgContext, drawX, drawY, 42.0F, 24.0F, stateColor, 12.0F);
      renderer.drawRoundedRect(nvgContext, (float)knobX, (float)(y + 7), 18.0F, 18.0F, -1, 9.0F);
      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)(x + 50), (float)(y + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      if (renderContext.isHoveredDirect((float)x, (float)y, 42.0F, 32.0F) && this.isConditionMet()) {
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

      if (checked == this.toggleAnimation.isReversed()) {
         if (ClientPreferences.instance.toggleSwitchBounce.getValue()) {
            short bounceDurationMillis;
            float bounceStart;
            float bounceEnd;
            boolean bounceReversed;
            if (checked) {
               float checkedBounceEnd = 1.0F;
               float checkedBounceStart = 0.0F;
               short checkedBounceDuration = 200;
               bounceReversed = false;
               bounceEnd = checkedBounceEnd;
               bounceStart = checkedBounceStart;
               bounceDurationMillis = checkedBounceDuration;
            } else {
               bounceReversed = true;
               bounceEnd = 1.0F;
               bounceStart = 0.0F;
               bounceDurationMillis = 200;
            }

            this.toggleAnimation = new EaseOutBackAnimation(bounceDurationMillis, bounceStart, bounceEnd, bounceReversed);
         } else {
            float quadStart;
            float quadEnd;
            boolean quadReversed;
            if (checked) {
               float checkedQuadEnd = 1.0F;
               float checkedQuadStart = 0.0F;
               quadReversed = false;
               quadEnd = checkedQuadEnd;
               quadStart = checkedQuadStart;
            } else {
               quadReversed = true;
               quadEnd = 1.0F;
               quadStart = 0.0F;
            }

            short quadDurationMillis = 150;
            this.toggleAnimation = new EaseInOutQuadAnimation(quadDurationMillis, quadStart, quadEnd, quadReversed);
         }

         AnimatedPalette paletteToUpdate;
         ColorPalette nextPalette;
         if (!checked) {
            AnimatedPalette inactivePalette = this.switchPalette;
            nextPalette = ColorPalette.secondary;
            paletteToUpdate = inactivePalette;
         } else {
            nextPalette = ColorPalette.primary;
            paletteToUpdate = this.switchPalette;
         }

         paletteToUpdate.setPalette(nextPalette);
      }

      renderer.setAlpha(nvgContext, 1.0F);
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
