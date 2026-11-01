package cc.polyfrost.oneconfig.gui.animations;

public class EaseOutExpo extends Animation {
   @Override
   public float applyEasing(float progress) {
      return progress == 1.0F ? 1.0F : 1.0F - (float)Math.pow(2.0, (double)(-10.0F * progress));
   }

   public EaseOutExpo(int duration, float startValue, float endValue, boolean reversed) {
      super(duration, startValue, endValue, reversed);
   }
}
