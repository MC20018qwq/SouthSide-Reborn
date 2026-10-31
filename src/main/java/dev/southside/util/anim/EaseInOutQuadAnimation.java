package dev.southside.util.anim;

import dev.southside.gui.animation.Animation;

public class EaseInOutQuadAnimation extends Animation {
   public EaseInOutQuadAnimation(int n, float f, float f2, boolean flag) {
      super((float)n, f, f2, flag);
   }

   @Override
   public float applyEasing(float f) {
      return (double)f < 0.5 ? 2.0F * f * f : (float)(1.0 - Math.pow((double)(-2.0F * f + 2.0F), 2.0) / 2.0);
   }
}
