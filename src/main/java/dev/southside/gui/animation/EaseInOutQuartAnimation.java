package dev.southside.gui.animation;

public class EaseInOutQuartAnimation extends Animation {
   public EaseInOutQuartAnimation(int n, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }

   @Override
   public float applyEasing(float f) {
      float f2;
      if ((double)f < 0.5) {
         f2 = 8.0F * f * f * f * f;
      } else {
         f2 = (float)(1.0 - Math.pow((double)(-2.0F * f + 2.0F), 4.0) / 2.0);
      }

      return f2;
   }
}
