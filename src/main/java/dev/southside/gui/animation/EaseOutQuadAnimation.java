package dev.southside.gui.animation;

public class EaseOutQuadAnimation extends Animation {
   @Override
   public float applyEasing(float f) {
      return 1.0F - (1.0F - f) * (1.0F - f);
   }

   public EaseOutQuadAnimation(int n, float f, long l, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }
}
