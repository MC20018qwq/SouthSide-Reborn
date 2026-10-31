package dev.southside.gui.animation;

public class EaseOutBackAnimation extends Animation {
   public static final double DOUBLE_VALUE = 1.7;
   public static final double DOUBLE_VALUE2 = 2.7;

   @Override
   public float applyEasing(float f) {
      return (float)(1.0 + 2.7 * Math.pow((double)(f - 1.0F), 3.0) + 2.04 * Math.pow((double)(f - 1.0F), 2.0));
   }

   public EaseOutBackAnimation(int n, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }
}
