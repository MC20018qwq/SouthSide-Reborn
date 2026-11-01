package cc.polyfrost.oneconfig.gui.animations;

public class EaseOutBump extends Animation {
   private static final double CUBIC_COEFFICIENT = 2.7;
   private static final double QUADRATIC_COEFFICIENT = 2.04;

   @Override
   public float applyEasing(float progress) {
      float shiftedProgress = progress - 1.0F;
      return (float)(1.0 + CUBIC_COEFFICIENT * Math.pow(shiftedProgress, 3.0) + QUADRATIC_COEFFICIENT * Math.pow(shiftedProgress, 2.0));
   }

   public EaseOutBump(int duration, float startValue, float endValue, boolean reversed) {
      super((float)duration, startValue, endValue, reversed);
   }
}
