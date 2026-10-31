package dev.southside.config;

import com.google.gson.internal.LazilyParsedNumber;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.EaseInOutCubicAnimation;
import dev.southside.gui.animation.EaseInOutQuartAnimation;
import dev.southside.gui.animation.EaseOutExpoAnimation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.render.ThemeColors;
import dev.southside.gui.widget.NumberInputWidget;
import dev.southside.util.ClientPlatform;
import dev.southside.util.math.InterpolationUtil;
import java.lang.reflect.Field;

public class SliderOption extends Option implements FocusableOption {
   public static final int INT_VALUE = 400;
   public static final int INT_VALUE2 = 200;
   public static final float FLOAT_VALUE = 16.0F;
   public static final float FLOAT_VALUE2 = 10.0F;
   public static final float FLOAT_VALUE3 = 16.0F;
   public static final float FLOAT_VALUE4 = 16.0F;
   public static final float FLOAT_VALUE5 = 16.0F;
   public static final float FLOAT_VALUE6 = 10.0F;
   public final NumberInputWidget slider;
   public final float min;
   public final float max;
   public final int sliderSteps;
   public final boolean commitOnDragEnd;
   public final float stepSize;
   public boolean isFloatValue = true;
   public boolean isDragging = false;
   public boolean wasLeftButtonDown = false;
   public Animation trackExpandAnimation;
   public Animation and;
   public Animation handlePopAnimation;
   public float previousHandleValue;
   public float currentHandleValue = 1.0F;
   public boolean isHoverAnimated;
   public float lastRenderY = -1.0F;

   public void setSliderValue(float f) {
      try {
         if (this.isFloatValue) {
            Float floatValue = f;
            this.writeFieldValue(floatValue);
         } else {
            Integer integer = Math.round(f);
            this.writeFieldValue(integer);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }
   }

   public SliderOption(
      Field field, Object obj, String str, String str2, String str3, String str4, float f, float f2, int n, boolean flag, float f3
   ) {
      super(field, obj, str, str2, str3, str4, 2);
      this.min = f;
      this.max = f2;
      this.sliderSteps = n;
      this.commitOnDragEnd = flag;
      this.stepSize = f3;
      byte b;
      byte b2;
      float f4;
      float f5;
      float f6;
      float f7;
      if (n != 0) {
         float f8 = 0.0F;
         byte b3 = 32;
         byte b4 = 84;
         f7 = (float)n;
         f6 = f2;
         f5 = f;
         f4 = f8;
         b2 = b3;
         b = b4;
      } else {
         f7 = 1.0F;
         f6 = f2;
         f5 = f;
         f4 = 0.0F;
         b2 = 32;
         b = 84;
      }

      this.slider = new NumberInputWidget(b, b2, f4, f5, f6, f7);
      this.trackExpandAnimation = new InstantAnimation(121613485929193L, 0.0F);
      this.and = new InstantAnimation(121613485929193L, 0.0F);
      this.handlePopAnimation = new InstantAnimation(121613485929193L, 1.0F);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void onCharTyped(int n) {
      this.slider.charTyped(n);
   }

   @Override
   public boolean hasActiveInput() {
      return this.slider.isSelected();
   }

   @Override
   public void onKeyPressed(int n) {
      this.slider.keyPressed(n);
   }

   public SliderOption(Field field, Object obj, String str, String str2, String str3, String str4, float f, float f2, int n) {
      this(field, obj, str, str2, str3, str4, f, f2, n, false, 0.1F);
   }

   public int snapToIntSteps(int n, int n2) {
      Integer integer = null;
      float f = (float)(n2 + 352);

      while (f <= (float)(n2 + 864)) {
         if (integer == null || Math.abs((float)n - f) < (float)Math.abs(n - integer)) {
            integer = (int)f;
         }

         f += 512.0F / ((this.max - this.min) / (float)this.sliderSteps);
      }

      int n3;
      if (integer == null) {
         n3 = 0;
      } else {
         n3 = integer;
      }

      return n3;
   }

   @Override
   public void renderWidget(long l, int n, int n2, RenderContext renderContext) {
      NanoVGRenderer instance = NanoVGRenderer.instance;
      int n3 = 0;
      float f = 0.0F;
      boolean flag;
      if (renderContext.isMouseOverDirect((float)(n + 352), (float)n2, 19324751501460L, 512.0F, 32.0F) && this.isConditionMet()) {
         flag = true;
      } else {
         flag = false;
      }

      NumberInputWidget slider = this.slider;
      NumberInputWidget numberInputWidget;
      boolean flag2;
      if (this.isConditionMet()) {
         NumberInputWidget numberInputWidget2 = slider;
         flag2 = false;
         numberInputWidget = numberInputWidget2;
      } else {
         flag2 = true;
         numberInputWidget = slider;
      }

      numberInputWidget.setDisabled2(flag2);
      if (!this.isConditionMet()) {
         instance.setAlpha(l, 0.5F);
      }

      boolean flag3 = ClientPlatform.getMouseInput().isLeftButtonDown();
      if (flag && flag3 && !this.wasLeftButtonDown) {
         this.isDragging = true;
      }

      boolean flag4;
      if (!this.wasLeftButtonDown && flag3) {
         flag4 = true;
      } else {
         flag4 = false;
      }

      this.wasLeftButtonDown = flag3;
      if (this.isDragging) {
         float mouseX = renderContext.getMouseX();
         long l2 = 1486185357L;
         float f2 = (float)(n + 352);
         short s = -18202;
         float f3 = (float)(n + 864);
         float f4 = f2;
         float f5 = mouseX;
         n3 = (int)InterpolationUtil.clamp(f5, f4, f3);
         if (this.sliderSteps > 0) {
            n3 = this.snapToIntSteps(n3, n);
         }

         f = (float)InterpolationUtil.roundToStep(
            (double)n3, (double)(n + 352), (double)(n + 864), (double)this.min, (double)this.max, (double)this.stepSize
         );
      } else if (this.slider.isSelected() || this.slider.isStepperPressed()) {
         f = this.slider.getValue();
         float f6 = InterpolationUtil.remap(f, this.min, this.max, (float)(n + 352), (float)(n + 864));
         long l3 = 1486185357L;
         float f7 = (float)(n + 352);
         short s2 = -18202;
         float f8 = (float)(n + 864);
         float f9 = f7;
         float f10 = f6;
         n3 = (int)InterpolationUtil.clamp(f10, f9, f8);
      }

      if ((!this.isDragging || !renderContext.isClickReady()) && !this.slider.isSelected() && !this.slider.isStepperPressed()) {
         if (this.isDragging && this.commitOnDragEnd) {
            this.setSliderValue(f);
         }
      } else {
         this.isDragging = false;
         if (this.sliderSteps > 0) {
            n3 = this.snapToIntSteps(n3, n);
            f = (float)InterpolationUtil.roundToStep(
               (double)n3, (double)(n + 352), (double)(n + 864), (double)this.min, (double)this.max, (double)this.stepSize
            );
         }

         this.setSliderValue(f);
      }

      float currentValue = this.trackExpandAnimation.getCurrentValue();
      float currentValue2 = this.and.getCurrentValue();
      if (this.isConditionMet()) {
         if (this.isDragging && flag4) {
            this.trackExpandAnimation = new EaseOutExpoAnimation(400, currentValue, 1.0F, false);
            this.and = new EaseOutExpoAnimation(200, currentValue2, 0.625F, false);
            this.isHoverAnimated = true;
         } else if (!this.isDragging && flag) {
            if (this.and.getEndValue() != 1.0F) {
               this.trackExpandAnimation = new EaseOutExpoAnimation(400, currentValue, 0.625F, false);
               this.and = new EaseInOutQuartAnimation(200, currentValue2, 1.0F, false);
               this.isHoverAnimated = true;
            }
         } else if (!this.isDragging && this.isHoverAnimated) {
            this.trackExpandAnimation = new EaseOutExpoAnimation(400, currentValue, 0.0F, false);
            this.and = new EaseOutExpoAnimation(200, currentValue2, 0.0F, false);
            this.isHoverAnimated = false;
         }
      }

      if (!this.isDragging && !this.slider.isSelected()) {
         try {
            Object fieldValue = this.readFieldValue();
            this.isFloatValue = true;

            try {
               if (fieldValue instanceof LazilyParsedNumber lazilyParsedNumber) {
                  f = lazilyParsedNumber.floatValue();
               } else {
                  boolean flag5 = fieldValue instanceof Double;
                  if (flag5) {
                     Double doubleValue = (Double)fieldValue;
                     f = doubleValue.floatValue();
                  } else {
                     boolean flag6 = fieldValue instanceof Integer;
                     if (flag6) {
                        Integer integer = (Integer)fieldValue;
                        f = integer.floatValue();
                     } else {
                        boolean isFloatValue = this.isFloatValue;
                        if (isFloatValue) {
                           f = (Float)fieldValue;
                        } else {
                           int n4 = (Integer)fieldValue;
                           f = (float)n4;
                        }
                     }
                  }
               }
            } catch (ClassCastException classCastException) {
               System.err.println("?");
            }

            float f11 = InterpolationUtil.remap(f, this.min, this.max, (float)(n + 352), (float)(n + 864));
            long l4 = 1486185357L;
            float f12 = (float)(n + 352);
            short s3 = -18202;
            float f13 = (float)(n + 864);
            float f14 = f12;
            float f15 = f11;
            n3 = (int)InterpolationUtil.clamp(f15, f14, f13);
         } catch (IllegalAccessException illegalAccessException) {
         }
      }

      if (!this.slider.isSelected()) {
         this.slider.setValueText(f);
      }

      if (this.handlePopAnimation.isFinished()
         && this.currentHandleValue != -1.0F
         && this.currentHandleValue != (float)n3
         && (!this.isDragging || flag4 || this.sliderSteps > 0)
         && this.lastRenderY == (float)n) {
         this.previousHandleValue = this.currentHandleValue;
         this.handlePopAnimation = new EaseInOutCubicAnimation(
            1999358948L, 'ᇩ', ClientPreferences.instance.trackerResponseTime.getValue().intValue(), 0.0F, 1.0F, false
         );
      }

      float currentValue3 = this.handlePopAnimation.getCurrentValue();
      this.currentHandleValue = (float)n3;
      this.lastRenderY = (float)n;
      n3 = (int)((float)n3 * currentValue3 + this.previousHandleValue * (1.0F - currentValue3));
      float f16 = 4.0F;
      if (this.sliderSteps > 0) {
         f16 *= 1.0F - Math.min(currentValue, 0.625F) * 16.0F / 10.0F;
      }

      instance.drawTextLeftTop(l, this.displayName, (float)n, (float)(n2 + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      instance.drawRoundedRect(l, (float)(n + 352), (float)(n2 + 13), 512.0F, 51467338689617L, 4.0F, -11972772, f16);
      instance.drawRoundedRect(l, (float)(n + 352), (float)(n2 + 13 - 1), (float)(n3 - n - 352), 51467338689617L, 6.0F, -15112193, 4.0F);
      if (this.sliderSteps > 0 && currentValue > 0.05F) {
         float f17 = currentValue * 16.0F;

         for (float f18 = (float)(n + 354); f18 <= (float)(n + 864); f18 += 512.0F / ((this.max - this.min) / (float)this.sliderSteps)) {
            int n5;
            if ((float)n3 > f18 - 2.0F) {
               n5 = -15112193;
            } else {
               n5 = ThemeColors.INT_VALUE15;
            }

            instance.drawRoundedRect(l, f18 - 2.0F, (float)(n2 + 16 - 1) - f17 / 2.0F, 4.0F, 51467338689617L, f17, n5, 2.0F);
         }
      }

      instance.drawRoundedRect(l, (float)(n3 - 12), (float)(n2 + 4), 24.0F, 51467338689617L, 24.0F, -1, 12.0F);
      if (currentValue2 > 0.02F) {
         instance.drawRoundedRect(
            l, (float)n3 - 8.0F * currentValue2, (float)(n2 + 16) - 8.0F * currentValue2, 16.0F * currentValue2, 51467338689617L, 16.0F * currentValue2, -15112193, 12.0F
         );
      }

      this.slider.draw(l, 4616839855180L, (float)(n + 892), (float)n2, renderContext);
      instance.setAlpha(l, 1.0F);
   }
}
