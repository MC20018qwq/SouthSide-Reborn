package dev.southside.gui.animation;

public class EaseInOutCubicAnimation extends Animation {
   public EaseInOutCubicAnimation(int n, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }

   @Override
   public float applyEasing(float f) {
      return (double)f < 0.5 ? 4.0F * f * f * f : (float)(1.0 - Math.pow((double)(-2.0F * f + 2.0F), 3.0) / 2.0);
   }
}
