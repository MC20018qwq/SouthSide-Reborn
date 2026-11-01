package dev.southside.gui.animation;

public class EaseOutExpoAnimation extends Animation {
   @Override
   public float applyEasing(float progress) {
      return progress == 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, (double)(-10.0F * progress));
   }

   public EaseOutExpoAnimation(int duration, float startValue, float endValue, boolean reversed) {
      super((float)duration, startValue, endValue, reversed);
   }
}
