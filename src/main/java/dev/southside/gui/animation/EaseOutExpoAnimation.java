package dev.southside.gui.animation;

public class EaseOutExpoAnimation extends Animation {
   @Override
   public float applyEasing(float f) {
      return f == 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, (double)(-10.0F * f));
   }

   public EaseOutExpoAnimation(int n, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }
}
