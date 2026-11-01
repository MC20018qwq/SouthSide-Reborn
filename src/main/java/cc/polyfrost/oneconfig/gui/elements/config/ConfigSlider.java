package cc.polyfrost.oneconfig.gui.elements.config;

import cc.polyfrost.oneconfig.config.elements.BasicOption;
import cc.polyfrost.oneconfig.internal.assets.Colors;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import com.google.gson.internal.LazilyParsedNumber;
import dev.southside.config.ClientPreferences;
import cc.polyfrost.oneconfig.gui.elements.IFocusable;
import cc.polyfrost.oneconfig.gui.animations.Animation;
import cc.polyfrost.oneconfig.gui.animations.EaseInOutCubic;
import cc.polyfrost.oneconfig.gui.animations.EaseInOutQuart;
import cc.polyfrost.oneconfig.gui.animations.EaseOutExpo;
import cc.polyfrost.oneconfig.gui.animations.DummyAnimation;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import dev.southside.gui.render.RenderContext;
import dev.southside.gui.widget.NumberInputWidget;
import dev.southside.utils.ClientPlatform;
import dev.southside.utils.math.InterpolationUtil;
import java.lang.reflect.Field;

public class ConfigSlider extends BasicOption implements IFocusable {
   private static final int STEP_POPUP_DURATION = 400;
   private static final int INDICATOR_POPUP_DURATION = 200;
   private static final float STEP_HEIGHT = 16.0F;
   private static final float STEP_HOVER_HEIGHT = 10.0F;
   private static final float TOUCH_TARGET_SIZE = 16.0F;
   private static final float TOUCH_TARGET_DRAG_SIZE = 10.0F;
   private static final int TRACK_OFFSET = 352;
   private static final int TRACK_WIDTH = 512;

   private final NumberInputWidget inputField;
   private final float min;
   private final float max;
   private final int step;
   private final boolean instant;
   private final float increment;
   private boolean dragging;
   private boolean mouseWasDown;
   private Animation trackExpandAnimation;
   private Animation handleFillAnimation;
   private Animation handlePopAnimation;
   private float previousHandleValue;
   private float currentHandleValue = 1.0F;
   private boolean hoverAnimated;
   private float lastRenderX = -1.0F;

   public ConfigSlider(
      Field field, Object parent, String name, String description, String category, String subcategory,
      float min, float max, int step, boolean instant, float increment
   ) {
      super(field, parent, name, description, category, subcategory, 2);
      this.min = min;
      this.max = max;
      this.step = step;
      this.instant = instant;
      this.increment = increment;
      this.inputField = new NumberInputWidget(84, 32, 0.0F, min, max, step != 0 ? (float)step : 1.0F);
      this.trackExpandAnimation = new DummyAnimation(0.0F);
      this.handleFillAnimation = new DummyAnimation(0.0F);
      this.handlePopAnimation = new DummyAnimation(1.0F);
   }

   public ConfigSlider(
      Field field, Object parent, String name, String description, String category, String subcategory,
      float min, float max, int step
   ) {
      this(field, parent, name, description, category, subcategory, min, max, step, false, 0.1F);
   }

   @Override
   public int getHeight() {
      return 32;
   }

   @Override
   public void onCharTyped(int character) {
      this.inputField.charTyped(character);
   }

   @Override
   public void onKeyPressed(int keyCode) {
      this.inputField.keyPressed(keyCode);
   }

   @Override
   public boolean hasFocus() {
      return this.inputField.isSelected();
   }

   private void setValue(float value) {
      try {
         this.writeFieldValue(value);
      } catch (IllegalAccessException ignored) {
      }
   }

   private int getStepCoordinate(int mouseX, int baseX) {
      Integer nearest = null;
      for (float candidateX = (float)(baseX + TRACK_OFFSET);
           candidateX <= (float)(baseX + TRACK_OFFSET + TRACK_WIDTH);
           candidateX += (float)TRACK_WIDTH / ((this.max - this.min) / (float)this.step)) {
         if (nearest == null || Math.abs((float)mouseX - candidateX) < (float)Math.abs(mouseX - nearest)) {
            nearest = (int)candidateX;
         }
      }
      return nearest == null ? 0 : nearest;
   }

   private int valueToX(float value, int trackStart, int trackEnd) {
      float mapped = InterpolationUtil.remap(value, this.min, this.max, (float)trackStart, (float)trackEnd);
      return (int)InterpolationUtil.clamp(mapped, (float)trackStart, (float)trackEnd);
   }

   private float xToValue(int handleX, int trackStart, int trackEnd) {
      return (float)InterpolationUtil.roundToStep(
         (double)handleX, (double)trackStart, (double)trackEnd, (double)this.min, (double)this.max, (double)this.increment
      );
   }

   @Override
   public void renderWidget(long context, int x, int y, RenderContext input) {
      NanoVGHelper renderer = NanoVGHelper.INSTANCE;
      int trackStart = x + TRACK_OFFSET;
      int trackEnd = trackStart + TRACK_WIDTH;
      int handleX = 0;
      float value = 0.0F;
      boolean hovered = input.isMouseOverDirect((float)trackStart, (float)y, (float)TRACK_WIDTH, 32.0F) && this.isConditionMet();
      this.inputField.setWidgetDisabled(!this.isConditionMet());
      if (!this.isConditionMet()) {
         renderer.setAlpha(context, 0.5F);
      }

      boolean mouseDown = ClientPlatform.getMouseInput().isLeftButtonDown();
      if (hovered && mouseDown && !this.mouseWasDown) {
         this.dragging = true;
      }
      boolean mousePressed = !this.mouseWasDown && mouseDown;
      this.mouseWasDown = mouseDown;
      if (this.dragging) {
         handleX = (int)InterpolationUtil.clamp(input.getMouseX(), (float)trackStart, (float)trackEnd);
         if (this.step > 0) {
            handleX = this.getStepCoordinate(handleX, x);
         }
         value = this.xToValue(handleX, trackStart, trackEnd);
      } else if (this.inputField.isSelected() || this.inputField.isStepperPressed()) {
         value = this.inputField.getValue();
         handleX = this.valueToX(value, trackStart, trackEnd);
      }

      if ((this.dragging && input.isClickReady()) || this.inputField.isSelected() || this.inputField.isStepperPressed()) {
         this.dragging = false;
         if (this.step > 0) {
            handleX = this.getStepCoordinate(handleX, x);
            value = this.xToValue(handleX, trackStart, trackEnd);
         }
         this.setValue(value);
      } else if (this.dragging && this.instant) {
         this.setValue(value);
      }

      float trackProgress = this.trackExpandAnimation.getCurrentValue();
      float fillProgress = this.handleFillAnimation.getCurrentValue();
      if (this.isConditionMet()) {
         if (this.dragging && mousePressed) {
            this.trackExpandAnimation = new EaseOutExpo(STEP_POPUP_DURATION, trackProgress, 1.0F, false);
            this.handleFillAnimation = new EaseOutExpo(INDICATOR_POPUP_DURATION, fillProgress, TOUCH_TARGET_DRAG_SIZE / TOUCH_TARGET_SIZE, false);
            this.hoverAnimated = true;
         } else if (!this.dragging && hovered) {
            if (this.handleFillAnimation.getEndValue() != 1.0F) {
               this.trackExpandAnimation = new EaseOutExpo(STEP_POPUP_DURATION, trackProgress, STEP_HOVER_HEIGHT / STEP_HEIGHT, false);
               this.handleFillAnimation = new EaseInOutQuart(INDICATOR_POPUP_DURATION, fillProgress, 1.0F, false);
               this.hoverAnimated = true;
            }
         } else if (!this.dragging && this.hoverAnimated) {
            this.trackExpandAnimation = new EaseOutExpo(STEP_POPUP_DURATION, trackProgress, 0.0F, false);
            this.handleFillAnimation = new EaseOutExpo(INDICATOR_POPUP_DURATION, fillProgress, 0.0F, false);
            this.hoverAnimated = false;
         }
      }

      if (!this.dragging && !this.inputField.isSelected()) {
         try {
            Object fieldValue = this.readFieldValue();
            try {
               if (fieldValue instanceof LazilyParsedNumber parsed) {
                  value = parsed.floatValue();
               } else if (fieldValue instanceof Double doubleValue) {
                  value = doubleValue.floatValue();
               } else if (fieldValue instanceof Integer integerValue) {
                  value = integerValue.floatValue();
               } else {
                  value = (Float)fieldValue;
               }
            } catch (ClassCastException ignored) {
               System.err.println("?");
            }
            handleX = this.valueToX(value, trackStart, trackEnd);
         } catch (IllegalAccessException ignored) {
         }
      }
      if (!this.inputField.isSelected()) {
         this.inputField.setValueText(value);
      }

      if (this.handlePopAnimation.isFinished()
         && this.currentHandleValue != -1.0F
         && this.currentHandleValue != (float)handleX
         && (!this.dragging || mousePressed || this.step > 0)
         && this.lastRenderX == (float)x) {
         this.previousHandleValue = this.currentHandleValue;
         this.handlePopAnimation = new EaseInOutCubic(
            ClientPreferences.instance.trackerResponseTime.getValue().intValue(), 0.0F, 1.0F, false
         );
      }
      float slideProgress = this.handlePopAnimation.getCurrentValue();
      this.currentHandleValue = (float)handleX;
      this.lastRenderX = (float)x;
      handleX = (int)((float)handleX * slideProgress + this.previousHandleValue * (1.0F - slideProgress));
      float trackRadius = 4.0F;
      if (this.step > 0) {
         trackRadius *= 1.0F - Math.min(trackProgress, STEP_HOVER_HEIGHT / STEP_HEIGHT) * STEP_HEIGHT / STEP_HOVER_HEIGHT;
      }

      renderer.drawTextLeftTop(context, this.displayName, (float)x, (float)(y + 17), this.textColor, 14.0F, Fonts.defaultFont);
      renderer.drawRoundedRect(context, (float)trackStart, (float)(y + 13), (float)TRACK_WIDTH, 4.0F, Colors.GRAY_300, trackRadius);
      renderer.drawRoundedRect(context, (float)trackStart, (float)(y + 13 - 1), (float)(handleX - x - TRACK_OFFSET), 6.0F, Colors.PRIMARY_500, 4.0F);
      if (this.step > 0 && trackProgress > 0.05F) {
         float tickHeight = trackProgress * STEP_HEIGHT;
         for (float tickX = (float)(x + TRACK_OFFSET + 2); tickX <= (float)trackEnd;
              tickX += (float)TRACK_WIDTH / ((this.max - this.min) / (float)this.step)) {
            int color = (float)handleX > tickX - 2.0F ? Colors.PRIMARY_500 : Colors.GRAY_300;
            renderer.drawRoundedRect(context, tickX - 2.0F, (float)(y + 16 - 1) - tickHeight / 2.0F, 4.0F, tickHeight, color, 2.0F);
         }
      }
      renderer.drawRoundedRect(context, (float)(handleX - 12), (float)(y + 4), 24.0F, 24.0F, Colors.WHITE, 12.0F);
      if (fillProgress > 0.02F) {
         renderer.drawRoundedRect(
            context, (float)handleX - TOUCH_TARGET_SIZE / 2.0F * fillProgress, (float)(y + 16) - TOUCH_TARGET_SIZE / 2.0F * fillProgress,
            TOUCH_TARGET_SIZE * fillProgress, TOUCH_TARGET_SIZE * fillProgress, Colors.PRIMARY_500, 12.0F
         );
      }
      this.inputField.draw(context, (float)(x + 892), (float)y, input);
      renderer.setAlpha(context, 1.0F);
   }
}
