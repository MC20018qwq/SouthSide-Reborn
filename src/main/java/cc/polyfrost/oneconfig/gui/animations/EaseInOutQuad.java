package cc.polyfrost.oneconfig.gui.animations;

public class EaseInOutQuad extends Animation {
   public EaseInOutQuad(int duration, float startValue, float endValue, boolean reversed) {
      super(duration, startValue, endValue, reversed);
   }

   @Override
   public float applyEasing(float progress) {
      return (double)progress < 0.5 ? 2.0F * progress * progress : (float)(1.0 - Math.pow((double)(-2.0F * progress + 2.0F), 2.0) / 2.0);
   }
}
