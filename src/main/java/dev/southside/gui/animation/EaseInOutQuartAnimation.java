package dev.southside.gui.animation;

public class EaseInOutQuartAnimation extends Animation {
   public EaseInOutQuartAnimation(int duration, float startValue, float endValue, boolean reversed) {
      super((float)duration, startValue, endValue, reversed);
   }

   @Override
   public float applyEasing(float progress) {
      return (double)progress < 0.5 ? 8.0F * progress * progress * progress * progress : (float)(1.0 - Math.pow((double)(-2.0F * progress + 2.0F), 4.0) / 2.0);
   }
}
