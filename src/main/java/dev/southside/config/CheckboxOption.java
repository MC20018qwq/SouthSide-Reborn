package dev.southside.config;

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

public class CheckboxOption extends Option {
   public final AnimatedPalette checkboxPalette = new AnimatedPalette(92294996779127L, ColorPalette.secondary);
   public Animation checkAnimation;

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      boolean flag = false;

      try {
         flag = (Boolean)this.readFieldValue();
         if (this.checkAnimation == null) {
            float f;
            if (!flag) {
               f = 0.0F;
            } else {
               f = 1.0F;
            }

            long l2 = 121613485929193L;
            this.checkAnimation = new InstantAnimation(l2, f);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      boolean flag2 = renderContext.isMouseOverDirect((float)n, (float)(n2 + 4), 19324751501460L, 24.0F, 24.0F);
      boolean flag3;
      if (renderContext.isClickReady() && flag2) {
         flag3 = true;
      } else {
         flag3 = false;
      }

      if (flag3 && this.isConditionMet()) {
         boolean flag4;
         if (!flag) {
            flag4 = true;
         } else {
            flag4 = false;
         }

         flag = flag4;

         try {
            Boolean booleanValue = flag;
            this.writeFieldValue(booleanValue);
         } catch (IllegalAccessException illegalAccessException2) {
            PrintStream err = System.err;
            String str = String.valueOf(this.field);
            String str2 = String.valueOf(this);
            err.println("failed to write config value: class=" + str2 + " fieldWatching=" + str + " valueWrite=" + flag4);
            illegalAccessException2.printStackTrace();
         }
      }

      if (flag == this.checkAnimation.isReversed()) {
         float f2;
         float f3;
         boolean flag5;
         if (flag) {
            float f4 = 1.0F;
            float f5 = 0.0F;
            byte b = 100;
            flag5 = false;
            f3 = f4;
            f2 = f5;
         } else {
            flag5 = true;
            f3 = 1.0F;
            f2 = 0.0F;
            byte b2 = 100;
         }

         byte b3 = 100;
         long l3 = 133128760139964L;
         this.checkAnimation = new EaseInOutQuadAnimation(l3, b3, f2, f3, flag5);
      }

      float f6;
      NanoVGRenderer nanoVGRenderer;
      long l4;
      float f7;
      float f8;
      float f9;
      float f10;
      AnimatedPalette animatedPalette;
      boolean flag6;
      boolean flag7;
      label73: {
         f6 = this.checkAnimation.getCurrentValue();
         instance.drawTextLeftTop(l, this.displayName, (float)(n + 32), (float)(n2 + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
         float f11 = (float)n;
         float f12 = (float)(n2 + 4);
         AnimatedPalette checkboxPalette = this.checkboxPalette;
         NanoVGRenderer nanoVGRenderer2;
         long l5;
         float f13;
         float f14;
         float f15;
         float f16;
         AnimatedPalette animatedPalette2;
         boolean flag8;
         if (!flag2) {
            flag8 = flag2;
            animatedPalette2 = this.checkboxPalette;
            f16 = 24.0F;
            f15 = 24.0F;
            f14 = f12;
            f13 = f11;
            l5 = l;
            nanoVGRenderer2 = instance;
         } else {
            if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
               flag7 = true;
               flag6 = flag2;
               animatedPalette = checkboxPalette;
               f10 = 24.0F;
               f9 = 24.0F;
               f8 = f12;
               f7 = f11;
               l4 = l;
               nanoVGRenderer = instance;
               break label73;
            }

            flag8 = flag2;
            animatedPalette2 = checkboxPalette;
            f16 = 24.0F;
            f15 = 24.0F;
            f14 = f12;
            f13 = f11;
            l5 = l;
            nanoVGRenderer2 = instance;
         }

         flag7 = false;
         flag6 = flag8;
         animatedPalette = animatedPalette2;
         f10 = f16;
         f9 = f15;
         f8 = f14;
         f7 = f13;
         l4 = l5;
         nanoVGRenderer = nanoVGRenderer2;
      }

      int stateColor = animatedPalette.getStateColor(flag6, flag7);
      float f17 = 6.0F;
      int n3 = stateColor;
      nanoVGRenderer.drawRoundedRect(l4, f7, f8, f9, 51467338689617L, f10, n3, f17);
      instance.drawRoundedOutline(l, (float)n, (float)(n2 + 4), 23.5F, 82259409755868L, 23.5F, -11972772, 6.0F, 1.0F);
      instance.drawRoundedRect(l, (float)n, (float)(n2 + 4), 24.0F, 51467338689617L, 24.0F, ColorUtil.packAlphaRgb(-15112193, (int)(f6 * 255.0F)), 6.0F);
      instance.drawSvgIconTinted(l, SvgIcons.checkboxCheckIcon, (float)n, (float)(n2 + 4), 24.0F, 24.0F, new Color(1.0F, 1.0F, 1.0F, f6).getRGB());
      if (flag && flag2) {
         instance.drawRoundedOutline(l, (float)(n - 1), (float)(n2 + 3), 24.0F, 82259409755868L, 24.0F, -15445300, 6.0F, 2.0F);
      }

      instance.setAlpha(l, 1.0F);
   }

   @Override
   public float getContentOffsetX(int n) {
      return (float)(n + 32);
   }

   public CheckboxOption(Field field, Object obj, String str, String str2, String str3, String str4, int n) {
      super(field, obj, str, str2, str3, str4, n);
   }
}
