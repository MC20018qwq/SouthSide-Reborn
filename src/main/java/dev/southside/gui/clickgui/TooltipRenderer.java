package dev.southside.gui.clickgui;

import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.EaseOutQuad;
import cc.polyfrost.oneconfig.renderer.font.Font;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import cc.polyfrost.oneconfig.renderer.asset.SVG;
import cc.polyfrost.oneconfig.utils.color.ColorUtils;
import cc.polyfrost.oneconfig.internal.assets.SVGs;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TooltipRenderer {
   public static final NanoVGHelper instance = NanoVGHelper.INSTANCE;

   public static int renderTooltip(
      long context,
      int anchorX,
      int anchorY,
      @NotNull String text,
      @Nullable String secondaryText,
      @NotNull Supplier<Animation> animationGetter,
      @NotNull Consumer<Animation> animationSetter,
      @Nullable SVG icon,
      boolean visible,
      @NotNull TooltipRenderer.HorizontalAlignment alignment,
      @NotNull RenderContext renderContext
   ) {
      Animation animation = (Animation)animationGetter.get();
      EaseOutQuad replacementAnimation = null;
      if (animation.getEndValue() != 1.0F && visible) {
         float openingElapsedIncrement = 0.0F;
         replacementAnimation = new EaseOutQuad(150, animation.advance(openingElapsedIncrement), 1.0F, false);
      } else if (animation.getEndValue() != 0.0F && !visible) {
         float closingElapsedIncrement = 0.0F;
         replacementAnimation = new EaseOutQuad(150, animation.advance(closingElapsedIncrement), 0.0F, false);
      }

      if (replacementAnimation != null) {
         animation = replacementAnimation;
         animationSetter.accept(replacementAnimation);
      }

      if (!visible && animation.isFinished()) {
         return -1;
      } else {
         float[] primaryBounds = instance.getWrappedTextBoxBounds(context, text, 400.0F, 16.0F, 1.0F, Fonts.defaultFont);
         float[] secondaryBounds = null;
         float textHeight;
         float textWidth;
         if (secondaryText == null) {
            textHeight = primaryBounds[3] - primaryBounds[1];
            textWidth = primaryBounds[2] - primaryBounds[0];
         } else {
            secondaryBounds = instance.getWrappedTextBoxBounds(context, secondaryText, 400.0F, 16.0F, 1.0F, Fonts.defaultFont);
            textHeight = primaryBounds[3] - primaryBounds[1] + (secondaryBounds[3] - secondaryBounds[1]);
            textWidth = Math.max(primaryBounds[2] - primaryBounds[0], secondaryBounds[2] - secondaryBounds[0]);
         }

         NanoVGHelper renderer = instance;
         float workingValue = animation.getCurrentValue();
         float alpha = workingValue;
         renderer.setAlpha(context, alpha);
         switch (alignment) {
            case MIDDLE:
               instance.translate(context, -(textWidth / 2.0F + 34.0F), 0.0F);
               break;
            case RIGHT:
               instance.translate(context, -(textWidth + 68.0F), 0.0F);
         }

         int tooltipHeight;
         if (secondaryText != null) {
            tooltipHeight = (int)(91.0F + (textHeight - 32.0F));
            instance.drawRoundedRect(
               context, (float)anchorX - 1.0F, (float)anchorY - 42.0F - 47.0F - (textHeight - 32.0F), textWidth + 70.0F, (float)tooltipHeight, -14539994, 8.0F
            );
            instance.drawRoundedRect(
               context,
               (float)anchorX - 1.0F,
               (float)anchorY - 42.0F - 47.0F - (textHeight - 32.0F),
               textWidth + 70.0F,
               (float)tooltipHeight,
               ColorUtils.packArgb(204, 204, 204, 25),
               8.0F
            );
            instance.drawRoundedRect(
               context, (float)anchorX, (float)anchorY - 42.0F - 46.0F - (textHeight - 32.0F), textWidth + 68.0F, (float)tooltipHeight - 2.0F, -14539994, 8.0F
            );
            instance.drawSvgIconTinted(
               context, SVGs.WARNING, (float)(anchorX + 16), (float)anchorY - 30.0F - (secondaryBounds[3] - secondaryBounds[1] - 16.0F), 20.0F, 20.0F, ColorUtils.fromRgb(223, 51, 39)
            );
            renderer = instance;
            workingValue = (float)(anchorX + 52);
            float secondaryY = (float)anchorY - 19.0F - (secondaryBounds[3] - secondaryBounds[1] - 16.0F);
            int secondaryColor = ColorUtils.fromRgb(223, 51, 39);
            Font secondaryFont = Fonts.defaultFont;
            float lineHeightMultiplier = 1.0F;
            float fontSize = 16.0F;
            int textColor = secondaryColor;
            float wrapWidth = 400.0F;
            float textY = secondaryY;
            float textX = workingValue;
            renderer.drawText(context, secondaryText, textX, textY, wrapWidth, textColor, fontSize, lineHeightMultiplier, secondaryFont);
            instance.drawLine(
               context,
               (float)anchorX + 16.0F,
               (float)anchorY - 42.0F - 47.0F - (textHeight - 32.0F) + (91.0F + (textHeight - 32.0F)) / 2.0F,
               (float)anchorX + textWidth + 68.0F - 16.0F,
               (float)anchorY - 42.0F - 47.0F - (textHeight - 32.0F) + (91.0F + (textHeight - 32.0F)) / 2.0F,
               1.0F,
               ColorUtils.packArgb(204, 204, 204, 25)
            );
            instance.drawSvgIconTinted(context, SVGs.INFO_ARROW, (float)(anchorX + 16), (float)anchorY - 14.0F - 45.0F - (textHeight - 16.0F), 20.0F, 20.0F, -855638017);
            instance.drawText(
               context, text, (float)(anchorX + 52), (float)anchorY - 3.0F - 45.0F - (textHeight - 16.0F), 400.0F, -855638017, 16.0F, 1.0F, Fonts.defaultFont
            );
         } else {
            tooltipHeight = (int)(46.0F + (textHeight - 16.0F));
            instance.drawRoundedRect(
               context, (float)anchorX - 1.0F, (float)anchorY - 42.0F - 1.0F - (textHeight - 16.0F), textWidth + 70.0F, (float)tooltipHeight, -14539994, 8.0F
            );
            instance.drawRoundedRect(
               context,
               (float)anchorX - 1.0F,
               (float)anchorY - 42.0F - 1.0F - (textHeight - 16.0F),
               textWidth + 70.0F,
               (float)tooltipHeight,
               ColorUtils.packArgb(204, 204, 204, 25),
               8.0F
            );
            instance.drawRoundedRect(
               context, (float)anchorX, (float)anchorY - 42.0F - (textHeight - 16.0F), textWidth + 68.0F, (float)tooltipHeight - 2.0F, -14539994, 8.0F
            );
            NanoVGHelper iconRenderer;
            long iconContext;
            SVG selectedIcon;
            if (icon != null) {
               NanoVGHelper rendererSnapshot = instance;
               selectedIcon = icon;
               iconContext = context;
               iconRenderer = rendererSnapshot;
            } else {
               selectedIcon = SVGs.INFO_ARROW;
               iconContext = context;
               iconRenderer = instance;
            }

            iconRenderer.drawSvgIconTinted(iconContext, selectedIcon, (float)(anchorX + 16), (float)anchorY - 30.0F - (textHeight - 16.0F), 20.0F, 20.0F, -855638017);
            instance.drawText(context, text, (float)(anchorX + 52), (float)(anchorY - 19) - (textHeight - 16.0F), 400.0F, -855638017, 16.0F, 1.0F, Fonts.defaultFont);
         }

         switch (alignment) {
            case MIDDLE:
               instance.translate(context, textWidth / 2.0F + 34.0F, 0.0F);
               break;
            case RIGHT:
               instance.translate(context, textWidth + 68.0F, 0.0F);
         }

         instance.setAlpha(context, 1.0F);
         return tooltipHeight;
      }
   }

   public static enum HorizontalAlignment {
      LEFT,
      MIDDLE,
      RIGHT;


      public static TooltipRenderer.HorizontalAlignment byName(String name) {
         return Enum.valueOf(TooltipRenderer.HorizontalAlignment.class, name);
      }
   }
}
