package dev.southside.gui.animation;

public class BackOverShootAnimation extends Animation {
   @Override
   public float applyEasing(float progress) {
      float overshoot = 1.70158F;
      float cubicCoefficient = overshoot + 1.0F;
      return cubicCoefficient * progress * progress * progress - overshoot * progress * progress;
   }

   public BackOverShootAnimation(int duration, float startValue, float endValue, boolean reversed) {
      super((float)duration, startValue, endValue, reversed);
   }
}
