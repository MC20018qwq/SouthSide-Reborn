package cc.polyfrost.oneconfig.gui.animations;

import dev.southside.gui.ScreenManager;

public abstract class Animation {
   protected final boolean reversed;
   protected final float duration;
   protected final float from;
   protected final float range;
   protected float elapsed = 0.0F;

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

}
