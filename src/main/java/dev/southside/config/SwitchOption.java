package dev.southside.config;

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

public class SwitchOption extends Option {
   public AnimatedPalette switchPalette;
   public Animation toggleAnimation;

   public SwitchOption(Field field, Object obj, String str, long l, String str2, String str3, String str4, int n) {
      super(field, obj, str, str2, str3, str4, n);
   }

   @Override
   public float getContentOffsetX(int n) {
      return (float)(n + 50);
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      boolean flag = false;

      try {
         flag = (Boolean)this.readFieldValue();
         if (this.toggleAnimation == null) {
            float f;
            if (!flag) {
               f = 0.0F;
            } else {
               f = 1.0F;
            }

            long l2 = 121613485929193L;
            this.toggleAnimation = new InstantAnimation(l2, f);
            ColorPalette colorPalette;
            if (!flag) {
               colorPalette = ColorPalette.secondary;
            } else {
               colorPalette = ColorPalette.primary;
            }

            long l3 = 61111935540575L;
            this.switchPalette = new AnimatedPalette(l3, colorPalette);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      float currentValue = this.toggleAnimation.getCurrentValue();
      int n3 = n + 3 + (int)(currentValue * 18.0F);
      boolean flag2 = renderContext.isMouseOverDirect((float)n, (float)n2, 19324751501460L, 42.0F, 32.0F);
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      NanoVGRenderer nanoVGRenderer;
      long l4;
      float f2;
      float f3;
      float f4;
      float f5;
      AnimatedPalette animatedPalette;
      boolean flag3;
      boolean flag4;
      label91: {
         float f6 = (float)n;
         float f7 = (float)(n2 + 4);
         AnimatedPalette switchPalette = this.switchPalette;
         NanoVGRenderer nanoVGRenderer2;
         long l5;
         float f8;
         float f9;
         float f10;
         float f11;
         AnimatedPalette animatedPalette2;
         boolean flag5;
         if (!flag2) {
            flag5 = flag2;
            animatedPalette2 = this.switchPalette;
            f11 = 24.0F;
            f10 = 42.0F;
            f9 = f7;
            f8 = f6;
            l5 = l;
            nanoVGRenderer2 = instance;
         } else {
            if (ClientPlatform.getMouseInput().isLeftButtonDown()) {
               flag4 = true;
               flag3 = flag2;
               animatedPalette = switchPalette;
               f5 = 24.0F;
               f4 = 42.0F;
               f3 = f7;
               f2 = f6;
               l4 = l;
               nanoVGRenderer = instance;
               break label91;
            }

            flag5 = flag2;
            animatedPalette2 = switchPalette;
            f11 = 24.0F;
            f10 = 42.0F;
            f9 = f7;
            f8 = f6;
            l5 = l;
            nanoVGRenderer2 = instance;
         }

         flag4 = false;
         flag3 = flag5;
         animatedPalette = animatedPalette2;
         f5 = f11;
         f4 = f10;
         f3 = f9;
         f2 = f8;
         l4 = l5;
         nanoVGRenderer = nanoVGRenderer2;
      }

      int stateColor = animatedPalette.getStateColor(flag3, flag4);
      float f12 = 12.0F;
      int n4 = stateColor;
      nanoVGRenderer.drawRoundedRect(l4, f2, f3, f4, 51467338689617L, f5, n4, f12);
      instance.drawRoundedRect(l, (float)n3, (float)(n2 + 7), 18.0F, 51467338689617L, 18.0F, -1, 9.0F);
      instance.drawTextLeftTop(l, this.displayName, (float)(n + 50), (float)(n2 + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      if (renderContext.isHoveredDirect((float)n, (float)n2, 42.0F, 32.0F) && this.isConditionMet()) {
         boolean flag6;
         if (!flag) {
            flag6 = true;
         } else {
            flag6 = false;
         }

         flag = flag6;

         try {
            Boolean booleanValue = flag;
            this.writeFieldValue(booleanValue);
         } catch (IllegalAccessException illegalAccessException2) {
            PrintStream err = System.err;
            String str = String.valueOf(this.field);
            String str2 = String.valueOf(this);
            err.println("failed to write config value: class=" + str2 + " fieldWatching=" + str + " valueWrite=" + flag6);
            illegalAccessException2.printStackTrace();
         }
      }

      if (flag == this.toggleAnimation.isReversed()) {
         if (ClientPreferences.instance.toggleSwitchBounce.getValue()) {
            short s;
            float f13;
            float f14;
            boolean flag7;
            if (flag) {
               float f15 = 1.0F;
               float f16 = 0.0F;
               short s2 = 200;
               flag7 = false;
               f14 = f15;
               f13 = f16;
               s = s2;
            } else {
               flag7 = true;
               f14 = 1.0F;
               f13 = 0.0F;
               s = 200;
            }

            this.toggleAnimation = new EaseOutBackAnimation(s, f13, f14, flag7);
         } else {
            float f17;
            float f18;
            boolean flag8;
            if (flag) {
               float f19 = 1.0F;
               float f20 = 0.0F;
               short s3 = 150;
               flag8 = false;
               f18 = f19;
               f17 = f20;
            } else {
               flag8 = true;
               f18 = 1.0F;
               f17 = 0.0F;
               short s4 = 150;
            }

            short s5 = 150;
            long l6 = 133128760139964L;
            this.toggleAnimation = new EaseInOutQuadAnimation(l6, s5, f17, f18, flag8);
         }

         AnimatedPalette animatedPalette3;
         ColorPalette colorPalette2;
         if (!flag) {
            AnimatedPalette switchPalette2 = this.switchPalette;
            colorPalette2 = ColorPalette.secondary;
            animatedPalette3 = switchPalette2;
         } else {
            colorPalette2 = ColorPalette.primary;
            animatedPalette3 = this.switchPalette;
         }

         animatedPalette3.setPalette(colorPalette2);
      }

      instance.setAlpha(l, 1.0F);
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
