package dev.southside.gui.animation;

public class BackOverShootAnimation extends Animation {
   @Override
   public float applyEasing(float f) {
      float f2 = 1.70158F;
      float f3 = f2 + 1.0F;
      return f3 * f * f * f - f2 * f * f;
   }

   public BackOverShootAnimation(int n, long l, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }
}
