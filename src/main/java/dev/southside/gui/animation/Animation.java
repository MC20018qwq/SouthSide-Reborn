package dev.southside.gui.animation;

import dev.southside.gui.ScreenManager;

public abstract class Animation {
   public final boolean reversed;
   public final float duration;
   public final float from;
   public final float range;
   public float elapsed = 0.0F;
   public static String debugString;

   public float advance(float f) {
      this.elapsed += f;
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

   public Animation(float f, float f2, float f3, boolean flag) {
      this.duration = f;
      if (flag) {
         float f4 = f2;
         f2 = f3;
         f3 = f4;
      }

      this.from = f2;
      this.range = f3 - f2;
      this.reversed = flag;
   }

   public boolean isFinished() {
      boolean flag;
      if (this.elapsed >= this.duration) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public float getStartValue() {
      return this.from;
   }

   public abstract float applyEasing(float f);

   public float getEndValue() {
      return this.from + this.range;
   }

   public static void setDebugString(String str) {
      debugString = str;
   }
}
