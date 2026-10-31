package dev.southside.gui.animation;

public class EaseOutExpoAnimation extends Animation {
   @Override
   public float applyEasing(float f) {
      float f2;
      if (f == 1.0F) {
         f2 = 1.0F;
      } else {
         f2 = 1.0F - (float)Math.pow(2.0, (double)(-10.0F * f));
      }

      return f2;
   }

   public EaseOutExpoAnimation(int n, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }
}
