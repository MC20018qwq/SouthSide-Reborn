package dev.southside.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;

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

public class SliderOption extends BasicOption implements FocusableOption {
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
   public Animation handleFillAnimation;
   public Animation handlePopAnimation;
   public float previousHandleValue;
   public float currentHandleValue = 1.0F;
   public boolean isHoverAnimated;
   public float lastRenderX = -1.0F;

   public void setSliderValue(float value) {
      try {
         if (this.isFloatValue) {
            Float boxedFloat = value;
            this.writeFieldValue(boxedFloat);
         } else {
            Integer roundedInteger = Math.round(value);
            this.writeFieldValue(roundedInteger);
         }
      } catch (IllegalAccessException illegalAccessException) {
      }
   }

   public SliderOption(
      Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, float minimum, float maximum, int sliderSteps, boolean commitOnDragEnd, float stepSize
   ) {
      super(field, boundObject, displayName, tooltipText, groupName, categoryName, 2);
      this.min = minimum;
      this.max = maximum;
      this.sliderSteps = sliderSteps;
      this.commitOnDragEnd = commitOnDragEnd;
      this.stepSize = stepSize;
      float inputStep = sliderSteps != 0 ? (float)sliderSteps : 1.0F;
      this.slider = new NumberInputWidget(84, 32, 0.0F, minimum, maximum, inputStep);
      this.trackExpandAnimation = new InstantAnimation(0.0F);
      this.handleFillAnimation = new InstantAnimation(0.0F);
      this.handlePopAnimation = new InstantAnimation(1.0F);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void onCharTyped(int character) {
      this.slider.charTyped(character);
   }

   @Override
   public boolean hasActiveInput() {
      return this.slider.isSelected();
   }

   @Override
   public void onKeyPressed(int keyCode) {
      this.slider.keyPressed(keyCode);
   }

   public SliderOption(Field field, Object boundObject, String displayName, String tooltipText, String groupName, String categoryName, float minimum, float maximum, int sliderSteps) {
      this(field, boundObject, displayName, tooltipText, groupName, categoryName, minimum, maximum, sliderSteps, false, 0.1F);
   }

   public int snapToIntSteps(int mouseX, int baseX) {
      Integer closestX = null;
      float candidateX = (float)(baseX + 352);

      while (candidateX <= (float)(baseX + 864)) {
         if (closestX == null || Math.abs((float)mouseX - candidateX) < (float)Math.abs(mouseX - closestX)) {
            closestX = (int)candidateX;
         }

         candidateX += 512.0F / ((this.max - this.min) / (float)this.sliderSteps);
      }

      int snappedX;
      if (closestX == null) {
         snappedX = 0;
      } else {
         snappedX = closestX;
      }

      return snappedX;
   }

   @Override
   public void renderWidget(long nvgContext, int x, int y, RenderContext renderContext) {
      NanoVGRenderer renderer = NanoVGRenderer.instance;
      int handleX = 0;
      float value = 0.0F;
      boolean trackHovered = renderContext.isMouseOverDirect((float)(x + 352), (float)y, 512.0F, 32.0F) && this.isConditionMet();

      NumberInputWidget inputWidget = this.slider;
      NumberInputWidget disabledWidget;
      boolean inputDisabled;
      if (this.isConditionMet()) {
         inputDisabled = false;
         disabledWidget = inputWidget;
      } else {
         inputDisabled = true;
         disabledWidget = inputWidget;
      }

      disabledWidget.setWidgetDisabled(inputDisabled);
      if (!this.isConditionMet()) {
         renderer.setAlpha(nvgContext, 0.5F);
      }

      boolean leftButtonDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      if (trackHovered && leftButtonDown && !this.wasLeftButtonDown) {
         this.isDragging = true;
      }

      boolean leftButtonPressed = !this.wasLeftButtonDown && leftButtonDown;

      this.wasLeftButtonDown = leftButtonDown;
      if (this.isDragging) {
         float mouseX = renderContext.getMouseX();
         float dragMinX = (float)(x + 352);
         float dragMaxX = (float)(x + 864);
         float clampDragMin = dragMinX;
         float clampMouseX = mouseX;
         handleX = (int)InterpolationUtil.clamp(clampMouseX, clampDragMin, dragMaxX);
         if (this.sliderSteps > 0) {
            handleX = this.snapToIntSteps(handleX, x);
         }

         value = (float)InterpolationUtil.roundToStep(
            (double)handleX, (double)(x + 352), (double)(x + 864), (double)this.min, (double)this.max, (double)this.stepSize
         );
      } else if (this.slider.isSelected() || this.slider.isStepperPressed()) {
         value = this.slider.getValue();
         float valueMappedX = InterpolationUtil.remap(value, this.min, this.max, (float)(x + 352), (float)(x + 864));
         float valueMinX = (float)(x + 352);
         float valueMaxX = (float)(x + 864);
         float clampValueMin = valueMinX;
         float clampValueX = valueMappedX;
         handleX = (int)InterpolationUtil.clamp(clampValueX, clampValueMin, valueMaxX);
      }

      if ((!this.isDragging || !renderContext.isClickReady()) && !this.slider.isSelected() && !this.slider.isStepperPressed()) {
         if (this.isDragging && this.commitOnDragEnd) {
            this.setSliderValue(value);
         }
      } else {
         this.isDragging = false;
         if (this.sliderSteps > 0) {
            handleX = this.snapToIntSteps(handleX, x);
            value = (float)InterpolationUtil.roundToStep(
               (double)handleX, (double)(x + 352), (double)(x + 864), (double)this.min, (double)this.max, (double)this.stepSize
            );
         }

         this.setSliderValue(value);
      }

      float trackProgress = this.trackExpandAnimation.getCurrentValue();
      float handleFillProgress = this.handleFillAnimation.getCurrentValue();
      if (this.isConditionMet()) {
         if (this.isDragging && leftButtonPressed) {
            this.trackExpandAnimation = new EaseOutExpoAnimation(400, trackProgress, 1.0F, false);
            this.handleFillAnimation = new EaseOutExpoAnimation(200, handleFillProgress, 0.625F, false);
            this.isHoverAnimated = true;
         } else if (!this.isDragging && trackHovered) {
            if (this.handleFillAnimation.getEndValue() != 1.0F) {
               this.trackExpandAnimation = new EaseOutExpoAnimation(400, trackProgress, 0.625F, false);
               this.handleFillAnimation = new EaseInOutQuartAnimation(200, handleFillProgress, 1.0F, false);
               this.isHoverAnimated = true;
            }
         } else if (!this.isDragging && this.isHoverAnimated) {
            this.trackExpandAnimation = new EaseOutExpoAnimation(400, trackProgress, 0.0F, false);
            this.handleFillAnimation = new EaseOutExpoAnimation(200, handleFillProgress, 0.0F, false);
            this.isHoverAnimated = false;
         }
      }

      if (!this.isDragging && !this.slider.isSelected()) {
         try {
            Object fieldValue = this.readFieldValue();
            this.isFloatValue = true;

            try {
               if (fieldValue instanceof LazilyParsedNumber lazilyParsedNumber) {
                  value = lazilyParsedNumber.floatValue();
               } else {
                  boolean doubleValuePresent = fieldValue instanceof Double;
                  if (doubleValuePresent) {
                     Double doubleValue = (Double)fieldValue;
                     value = doubleValue.floatValue();
                  } else {
                     boolean integerValuePresent = fieldValue instanceof Integer;
                     if (integerValuePresent) {
                        Integer integerValue = (Integer)fieldValue;
                        value = integerValue.floatValue();
                     } else {
                        boolean floatMode = this.isFloatValue;
                        if (floatMode) {
                           value = (Float)fieldValue;
                        } else {
                           int integralValue = (Integer)fieldValue;
                           value = (float)integralValue;
                        }
                     }
                  }
               }
            } catch (ClassCastException classCastException) {
               System.err.println("?");
            }

            float storedMappedX = InterpolationUtil.remap(value, this.min, this.max, (float)(x + 352), (float)(x + 864));
            float storedMinX = (float)(x + 352);
            float storedMaxX = (float)(x + 864);
            float clampStoredMin = storedMinX;
            float clampStoredX = storedMappedX;
            handleX = (int)InterpolationUtil.clamp(clampStoredX, clampStoredMin, storedMaxX);
         } catch (IllegalAccessException illegalAccessException) {
         }
      }

      if (!this.slider.isSelected()) {
         this.slider.setValueText(value);
      }

      if (this.handlePopAnimation.isFinished()
         && this.currentHandleValue != -1.0F
         && this.currentHandleValue != (float)handleX
         && (!this.isDragging || leftButtonPressed || this.sliderSteps > 0)
         && this.lastRenderX == (float)x) {
         this.previousHandleValue = this.currentHandleValue;
         this.handlePopAnimation = new EaseInOutCubicAnimation(
            ClientPreferences.instance.trackerResponseTime.getValue().intValue(), 0.0F, 1.0F, false
         );
      }

      float handlePopProgress = this.handlePopAnimation.getCurrentValue();
      this.currentHandleValue = (float)handleX;
      this.lastRenderX = (float)x;
      handleX = (int)((float)handleX * handlePopProgress + this.previousHandleValue * (1.0F - handlePopProgress));
      float trackRadius = 4.0F;
      if (this.sliderSteps > 0) {
         trackRadius *= 1.0F - Math.min(trackProgress, 0.625F) * 16.0F / 10.0F;
      }

      renderer.drawTextLeftTop(nvgContext, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, FontRegistry.defaultFont);
      renderer.drawRoundedRect(nvgContext, (float)(x + 352), (float)(y + 13), 512.0F, 4.0F, -11972772, trackRadius);
      renderer.drawRoundedRect(nvgContext, (float)(x + 352), (float)(y + 13 - 1), (float)(handleX - x - 352), 6.0F, -15112193, 4.0F);
      if (this.sliderSteps > 0 && trackProgress > 0.05F) {
         float tickHeight = trackProgress * 16.0F;

         for (float tickX = (float)(x + 354); tickX <= (float)(x + 864); tickX += 512.0F / ((this.max - this.min) / (float)this.sliderSteps)) {
            int tickColor = (float)handleX > tickX - 2.0F ? -15112193 : ThemeColors.INT_VALUE15;

            renderer.drawRoundedRect(nvgContext, tickX - 2.0F, (float)(y + 16 - 1) - tickHeight / 2.0F, 4.0F, tickHeight, tickColor, 2.0F);
         }
      }

      renderer.drawRoundedRect(nvgContext, (float)(handleX - 12), (float)(y + 4), 24.0F, 24.0F, -1, 12.0F);
      if (handleFillProgress > 0.02F) {
         renderer.drawRoundedRect(
            nvgContext, (float)handleX - 8.0F * handleFillProgress, (float)(y + 16) - 8.0F * handleFillProgress, 16.0F * handleFillProgress, 16.0F * handleFillProgress, -15112193, 12.0F
         );
      }

      this.slider.draw(nvgContext, (float)(x + 892), (float)y, renderContext);
      renderer.setAlpha(nvgContext, 1.0F);
   }
}
