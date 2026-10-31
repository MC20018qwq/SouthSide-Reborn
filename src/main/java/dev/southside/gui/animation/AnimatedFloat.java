package dev.southside.gui.animation;

import dev.southside.util.ElapsedTimer;

public class AnimatedFloat {
   public final ElapsedTimer timer;
   public final float duration;
   public float startValue;
   public float delta;
   public float targetValue;
   public boolean frozen;
   public float frozenValue;
   public static int durationMs;

   public void setTarget(float f) {
      if (this.targetValue != f) {
         this.startValue = this.getValue();
         this.timer.reset();
         this.delta = f - this.startValue;
         this.targetValue = f;
      }
   }

   public void freeze() {
      this.frozen = false;
      this.frozenValue = this.getValue();
      this.frozen = true;
   }

   public static int getDurationMs() {
      return durationMs;
   }

   public static float cubicBezierEase(float f) {
      float f2 = 1.0F - f;
      float f3 = 0.0F;
      float f4 = 0.01F;
      float f5 = 0.0F;
      float f6 = 1.0F;
      float f7 = f2 * f2;
      float f8 = f7 * f2;
      float f9 = -f3 * f8 + 3.0F * f3 * f7 - 3.0F * f3 * f2 + f3;
      float f10 = 3.0F * f4 * f8 - 6.0F * f4 * f7 + 3.0F * f4 * f2;
      float f11 = -3.0F * f5 * f8 + 3.0F * f5 * f7;
      float f12 = f6 * f8;
      return 1.0F - (f9 + f10 + f11 + f12);
   }

   public static void initDefaults() {
      durationMs = 21;
   }

   public float getValue() {
      if (this.frozen) {
         return this.frozenValue;
      } else {
         long elapsed = this.timer.getElapsed();
         return this.startValue + this.delta * cubicBezierEase(Math.min((float)elapsed / 1000.0F * this.duration, 1.0F));
      }
   }

   public static int getObfuscationGuard() {
      int durationMs = getDurationMs();
      return durationMs == 0 ? 91 : 0;
   }

   public AnimatedFloat(float f, float f2) {
      this.duration = f;
      this.timer = new ElapsedTimer();
      this.setTarget(f2);
      this.setValue(f2);
   }

   public void setValue(float f) {
      this.timer.reset();
      this.startValue = f;
      this.delta = this.targetValue - this.startValue;
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      if (getObfuscationGuard() == 0) {
         initDefaults();
      }
   }
}
