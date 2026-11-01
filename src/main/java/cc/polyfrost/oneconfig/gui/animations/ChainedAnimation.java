package cc.polyfrost.oneconfig.gui.animations;

public class ChainedAnimation extends Animation {
   private final Animation[] animations;
   private int currentIndex;
   private float lastValue;

   @Override
   public float advance(float elapsedIncrement) {
      if (this.currentIndex >= this.animations.length) {
         return this.lastValue;
      }
      this.lastValue = this.animations[this.currentIndex].advance(elapsedIncrement);
      if (this.animations[this.currentIndex].isFinished()) {
         this.currentIndex++;
      }
      return this.lastValue;
   }

   @Override
   public boolean isFinished() {
      return this.currentIndex >= this.animations.length;
   }

   public ChainedAnimation(Animation... animations) {
      super(1.0F, 0.0F, 0.0F, false);
      this.animations = animations;
   }

   @Override
   public float applyEasing(float progress) {
      return 0.0F;
   }
}
