package cc.polyfrost.oneconfig.gui.animations;

public class EaseOutQuad extends Animation {
   @Override
   public float applyEasing(float progress) {
      return 1.0F - (1.0F - progress) * (1.0F - progress);
   }

   public EaseOutQuad(int duration, float startValue, float endValue, boolean reversed) {
      super(duration, startValue, endValue, reversed);
   }
}
