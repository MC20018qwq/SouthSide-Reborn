package dev.southside.gui.animation;

import dev.southside.gui.ScreenManager;

public abstract class Animation {
   public final boolean reversed;
   public final float duration;
   public final float from;
   public final float range;
   public float elapsed = 0.0F;
   public static String debugString;

   public float advance(float elapsedIncrement) {
      this.elapsed += elapsedIncrement;
      return this.elapsed >= this.duration ? this.from + this.range : this.applyEasing(this.elapsed / this.duration) * this.range + this.from;
   }

   public float getCurrentValue() {
      return this.advance(ScreenManager.getFrameDelta());
   }

   public boolean isReversed() {
      return this.reversed;
   }

   public static String getDebugString() {
      return debugString;
   }

   public Animation(float duration, float startValue, float endValue, boolean reversed) {
      this.duration = duration;
      if (reversed) {
         float originalStartValue = startValue;
         startValue = endValue;
         endValue = originalStartValue;
      }

      this.from = startValue;
      this.range = endValue - startValue;
      this.reversed = reversed;
   }

   public boolean isFinished() {
      return this.elapsed >= this.duration;
   }

   public float getStartValue() {
      return this.from;
   }

   public abstract float applyEasing(float progress);

   public float getEndValue() {
      return this.from + this.range;
   }

   public static void setDebugString(String debugValue) {
      debugString = debugValue;
   }
}
