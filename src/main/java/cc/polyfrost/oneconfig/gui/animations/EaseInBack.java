package cc.polyfrost.oneconfig.gui.animations;

public class EaseInBack extends Animation {
   @Override
   public float applyEasing(float progress) {
      float overshoot = 1.70158F;
      float cubicCoefficient = overshoot + 1.0F;
      return cubicCoefficient * progress * progress * progress - overshoot * progress * progress;
   }

   public EaseInBack(int duration, float startValue, float endValue, boolean reversed) {
      super(duration, startValue, endValue, reversed);
   }
}
