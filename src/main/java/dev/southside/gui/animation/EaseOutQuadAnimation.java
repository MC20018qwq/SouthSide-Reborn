package dev.southside.gui.animation;

public class EaseOutQuadAnimation extends Animation {
   @Override
   public float applyEasing(float progress) {
      return 1.0F - (1.0F - progress) * (1.0F - progress);
   }

   public EaseOutQuadAnimation(int duration, float startValue, float endValue, boolean reversed) {
      super((float)duration, startValue, endValue, reversed);
   }
}
