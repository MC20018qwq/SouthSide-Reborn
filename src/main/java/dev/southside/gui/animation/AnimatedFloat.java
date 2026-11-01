package dev.southside.gui.animation;

import dev.southside.util.ElapsedTimer;

public class AnimatedFloat {
   public final ElapsedTimer timer;
   public final float progressPerSecond;
   public float startValue;
   public float delta;
   public float targetValue;
   public boolean frozen;
   public float frozenValue;
   public static int guardState;

   public void setTarget(float targetValue) {
      if (this.targetValue != targetValue) {
         this.startValue = this.getValue();
         this.timer.reset();
         this.delta = targetValue - this.startValue;
         this.targetValue = targetValue;
      }
   }

   public void freeze() {
      this.frozen = false;
      this.frozenValue = this.getValue();
      this.frozen = true;
   }

   public static int getGuardState() {
      return guardState;
   }

   public static float cubicBezierEase(float progress) {
      float reversedProgress = 1.0F - progress;
      float curveStart = 0.0F;
      float firstControlValue = 0.01F;
      float secondControlValue = 0.0F;
      float curveEnd = 1.0F;
      float reversedProgressSquared = reversedProgress * reversedProgress;
      float reversedProgressCubed = reversedProgressSquared * reversedProgress;
      float startContribution = -curveStart * reversedProgressCubed + 3.0F * curveStart * reversedProgressSquared - 3.0F * curveStart * reversedProgress + curveStart;
      float firstControlContribution = 3.0F * firstControlValue * reversedProgressCubed - 6.0F * firstControlValue * reversedProgressSquared + 3.0F * firstControlValue * reversedProgress;
      float secondControlContribution = -3.0F * secondControlValue * reversedProgressCubed + 3.0F * secondControlValue * reversedProgressSquared;
      float endContribution = curveEnd * reversedProgressCubed;
      return 1.0F - (startContribution + firstControlContribution + secondControlContribution + endContribution);
   }

   public static void initializeGuardState() {
      guardState = 21;
   }

   public float getValue() {
      if (this.frozen) {
         return this.frozenValue;
      } else {
         long elapsedMillis = this.timer.getElapsed();
         return this.startValue + this.delta * cubicBezierEase(Math.min((float)elapsedMillis / 1000.0F * this.progressPerSecond, 1.0F));
      }
   }

   public static int getObfuscationGuard() {
      int guardState = getGuardState();
      return guardState == 0 ? 91 : 0;
   }

   public AnimatedFloat(float progressPerSecond, float initialValue) {
      this.progressPerSecond = progressPerSecond;
      this.timer = new ElapsedTimer();
      this.setTarget(initialValue);
      this.setValue(initialValue);
   }

   public void setValue(float startValue) {
      this.timer.reset();
      this.startValue = startValue;
      this.delta = this.targetValue - this.startValue;
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      if (getObfuscationGuard() == 0) {
         initializeGuardState();
      }
   }
}
