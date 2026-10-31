package dev.southside.gui.clickgui;

import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutQuadAnimation;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.SvgIcon;
import dev.southside.util.ColorUtil;
import dev.southside.util.render.SvgIcons;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class TooltipRenderer {
   public static final NanoVGRenderer instance = NanoVGRenderer.instance;

   public static int renderTooltip(
      long l,
      int n,
      int n2,
      @NotNull String str,
      @Nullable String str2,
      @NotNull Supplier<Animation> supplier,
      @NotNull Consumer<Animation> consumer,
      @Nullable SvgIcon svgIcon,
      boolean flag,
      @NotNull TooltipRenderer.HorizontalAlignment horizontalAlignment,
      @NotNull RenderContext renderContext
   ) {
      Object obj = (Animation)supplier.get();
      EaseOutQuadAnimation easeOutQuadAnimation = null;
      if (((Animation)obj).getEndValue() != 1.0F && flag) {
         float f = 0.0F;
         easeOutQuadAnimation = new EaseOutQuadAnimation(150, ((Animation)obj).advance(f), 1063699738154L, 1.0F, false);
      } else if (((Animation)obj).getEndValue() != 0.0F && !flag) {
         float f2 = 0.0F;
         easeOutQuadAnimation = new EaseOutQuadAnimation(150, ((Animation)obj).advance(f2), 1063699738154L, 0.0F, false);
      }

      if (easeOutQuadAnimation != null) {
         obj = easeOutQuadAnimation;
         consumer.accept(easeOutQuadAnimation);
      }

      if (!flag && ((Animation)obj).isFinished()) {
         return -1;
      } else {
         float[] wrappedTextBoxBounds = instance.getWrappedTextBoxBounds(l, str, 400.0F, 16.0F, 1.0F, FontRegistry.defaultFont);
         float[] fs = new float[0];
         float f3;
         float f4;
         if (str2 == null) {
            f3 = wrappedTextBoxBounds[3] - wrappedTextBoxBounds[1];
            f4 = wrappedTextBoxBounds[2] - wrappedTextBoxBounds[0];
         } else {
            fs = instance.getWrappedTextBoxBounds(l, str2, 400.0F, 16.0F, 1.0F, FontRegistry.defaultFont);
            f3 = wrappedTextBoxBounds[3] - wrappedTextBoxBounds[1] + (fs[3] - fs[1]);
            f4 = Math.max(wrappedTextBoxBounds[2] - wrappedTextBoxBounds[0], fs[2] - fs[0]);
         }

         NanoVGRenderer nanoVGRenderer = instance;
         float currentValue = ((Animation)obj).getCurrentValue();
         long l2 = 100978207465174L;
         float f5 = currentValue;
         nanoVGRenderer.setAlpha(l, f5);
         switch (horizontalAlignment) {
            case MIDDLE:
               instance.translate(l, -(f4 / 2.0F + 34.0F), 0.0F);
               break;
            case RIGHT:
               instance.translate(l, -(f4 + 68.0F), 0.0F);
         }

         int n3;
         if (str2 != null) {
            n3 = (int)(91.0F + (f3 - 32.0F));
            instance.drawRoundedRect(
               l, (float)n - 1.0F, (float)n2 - 42.0F - 47.0F - (f3 - 32.0F), f4 + 70.0F, 51467338689617L, (float)n3, -14539994, 8.0F
            );
            instance.drawRoundedRect(
               l,
               (float)n - 1.0F,
               (float)n2 - 42.0F - 47.0F - (f3 - 32.0F),
               f4 + 70.0F,
               51467338689617L,
               (float)n3,
               ColorUtil.packArgb(204, 204, 204, 25),
               8.0F
            );
            instance.drawRoundedRect(
               l, (float)n, (float)n2 - 42.0F - 46.0F - (f3 - 32.0F), f4 + 68.0F, 51467338689617L, (float)n3 - 2.0F, -14539994, 8.0F
            );
            instance.drawSvgIconTinted(
               l, SvgIcons.alv, (float)(n + 16), (float)n2 - 30.0F - (fs[3] - fs[1] - 16.0F), 20.0F, 20.0F, ColorUtil.fromRgb(223, 51, 39)
            );
            nanoVGRenderer = instance;
            currentValue = (float)(n + 52);
            float f6 = (float)n2 - 19.0F - (fs[3] - fs[1] - 16.0F);
            int n4 = ColorUtil.fromRgb(223, 51, 39);
            long l3 = 107857596514439L;
            Font defaultFont = FontRegistry.defaultFont;
            float f7 = 1.0F;
            float f8 = 16.0F;
            int n5 = n4;
            float f9 = 400.0F;
            float f10 = f6;
            float f11 = currentValue;
            nanoVGRenderer.drawText(l, str2, f11, f10, f9, n5, f8, f7, defaultFont);
            instance.drawLine(
               l,
               (float)n + 16.0F,
               (float)n2 - 42.0F - 47.0F - (f3 - 32.0F) + (91.0F + (f3 - 32.0F)) / 2.0F,
               (float)n + f4 + 68.0F - 16.0F,
               (float)n2 - 42.0F - 47.0F - (f3 - 32.0F) + (91.0F + (f3 - 32.0F)) / 2.0F,
               78467745110131L,
               1.0F,
               ColorUtil.packArgb(204, 204, 204, 25)
            );
            instance.drawSvgIconTinted(l, SvgIcons.errorIcon, (float)(n + 16), (float)n2 - 14.0F - 45.0F - (f3 - 16.0F), 20.0F, 20.0F, -855638017);
            instance.drawText(
               l, str, (float)(n + 52), (float)n2 - 3.0F - 45.0F - (f3 - 16.0F), 400.0F, -855638017, 16.0F, 1.0F, FontRegistry.defaultFont
            );
         } else {
            n3 = (int)(46.0F + (f3 - 16.0F));
            instance.drawRoundedRect(
               l, (float)n - 1.0F, (float)n2 - 42.0F - 1.0F - (f3 - 16.0F), f4 + 70.0F, 51467338689617L, (float)n3, -14539994, 8.0F
            );
            instance.drawRoundedRect(
               l,
               (float)n - 1.0F,
               (float)n2 - 42.0F - 1.0F - (f3 - 16.0F),
               f4 + 70.0F,
               51467338689617L,
               (float)n3,
               ColorUtil.packArgb(204, 204, 204, 25),
               8.0F
            );
            instance.drawRoundedRect(
               l, (float)n, (float)n2 - 42.0F - (f3 - 16.0F), f4 + 68.0F, 51467338689617L, (float)n3 - 2.0F, -14539994, 8.0F
            );
            NanoVGRenderer nanoVGRenderer2;
            long l4;
            SvgIcon svgIcon2;
            if (svgIcon != null) {
               NanoVGRenderer nanoVGRenderer3 = instance;
               svgIcon2 = svgIcon;
               l4 = l;
               nanoVGRenderer2 = nanoVGRenderer3;
            } else {
               svgIcon2 = SvgIcons.errorIcon;
               l4 = l;
               nanoVGRenderer2 = instance;
            }

            nanoVGRenderer2.drawSvgIconTinted(l4, svgIcon2, (float)(n + 16), (float)n2 - 30.0F - (f3 - 16.0F), 20.0F, 20.0F, -855638017);
            instance.drawText(l, str, (float)(n + 52), (float)(n2 - 19) - (f3 - 16.0F), 400.0F, -855638017, 16.0F, 1.0F, FontRegistry.defaultFont);
         }

         switch (horizontalAlignment) {
            case MIDDLE:
               instance.translate(l, f4 / 2.0F + 34.0F, 0.0F);
               break;
            case RIGHT:
               instance.translate(l, f4 + 68.0F, 0.0F);
         }

         instance.setAlpha(l, 1.0F);
         return n3;
      }
   }

   public static enum HorizontalAlignment {
      LEFT,
      MIDDLE,
      RIGHT;

      static {
         values();
      }

      public static TooltipRenderer.HorizontalAlignment byName(String str) {
         return Enum.valueOf(TooltipRenderer.HorizontalAlignment.class, str);
      }
   }
}
