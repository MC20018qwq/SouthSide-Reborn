package dev.southside.config;

import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import java.io.PrintStream;
import java.lang.reflect.Field;

public class DualOption extends Option {
   public final String leftLabel;
   public final String rightLabel;
   public Animation sliderAnimation;

   public DualOption(
      Field field, Object obj, byte b, String str, String str2, String str3, int n, String str4, int n2, int n3, String str5, String str6
   ) {
      super(field, obj, str, str2, str3, str4, n2);
      this.leftLabel = str5;
      this.rightLabel = str6;
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      boolean flag = false;

      try {
         flag = (Boolean)this.readFieldValue();
         if (this.sliderAnimation == null) {
            float f;
            if (!flag) {
               f = 228.0F;
            } else {
               f = 356.0F;
            }

            long l2 = 121613485929193L;
            this.sliderAnimation = new InstantAnimation(l2, f);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }

      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      boolean flag2;
      if (renderContext.isMouseOverDirect((float)(n + 226), (float)n2, 19324751501460L, 128.0F, 32.0F) && this.isConditionMet()) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      boolean flag3;
      if (renderContext.isMouseOverDirect((float)(n + 354), (float)n2, 19324751501460L, 128.0F, 32.0F) && this.isConditionMet()) {
         flag3 = true;
      } else {
         flag3 = false;
      }

      instance.drawTextLeftTop(l, this.leftLabel, (float)n, (float)(n2 + 16), this.textColor, 14.0F, FontRegistry.defaultFont);
      instance.drawRoundedRect(l, (float)(n + 226), (float)n2, 256.0F, 51467338689617L, 32.0F, -14013392, 12.0F);
      instance.drawRoundedRect(l, (float)n + this.sliderAnimation.getCurrentValue(), (float)(n2 + 2), 124.0F, 51467338689617L, 28.0F, -15445300, 10.0F);
      if (!flag2 && this.isConditionMet()) {
         instance.setAlpha(l, 0.8F);
      }

      instance.drawTextLeftTop(
         l,
         this.leftLabel,
         (float)(n + 290) - instance.getTextWidth(l, this.leftLabel, 12.0F, FontRegistry.defaultFont) / 2.0F,
         (float)(n2 + 17),
         -1,
         12.0F,
         FontRegistry.defaultFont
      );
      if (this.isConditionMet()) {
         instance.setAlpha(l, 1.0F);
      }

      if (!flag3 && this.isConditionMet()) {
         instance.setAlpha(l, 0.8F);
      }

      instance.drawTextLeftTop(
         l,
         this.rightLabel,
         (float)(n + 418) - instance.getTextWidth(l, this.rightLabel, 12.0F, FontRegistry.defaultFont) / 2.0F,
         (float)(n2 + 17),
         -1,
         12.0F,
         FontRegistry.defaultFont
      );
      instance.setAlpha(l, 1.0F);
      if ((flag2 && flag || flag3 && !flag) && renderContext.isClickReady()) {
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

      if (flag == this.sliderAnimation.isReversed()) {
         short s;
         float f2;
         float f3;
         boolean flag5;
         if (flag) {
            float f4 = 356.0F;
            float f5 = 228.0F;
            short s2 = 300;
            flag5 = false;
            f3 = f4;
            f2 = f5;
            s = s2;
         } else {
            flag5 = true;
            f3 = 356.0F;
            f2 = 228.0F;
            s = 300;
         }

         this.sliderAnimation = new EaseOutExpoAnimation(s, f2, f3, flag5);
      }
   }

   @Override
   public int getHeight() {
      return 32;
   }
}
