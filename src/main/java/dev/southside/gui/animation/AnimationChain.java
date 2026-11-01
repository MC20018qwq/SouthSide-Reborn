package dev.southside.gui.animation;

public class AnimationChain extends Animation {
   public final Animation[] animations;
   public int currentIndex = 0;
   public float lastValue;

   @Override
   public float advance(float elapsedIncrement) {
      if (this.currentIndex >= this.animations.length) {
         return this.lastValue;
      } else {
         this.lastValue = this.animations[this.currentIndex].advance(elapsedIncrement);
         if (this.animations[this.currentIndex].isFinished()) {
            this.currentIndex++;
         }

         return this.lastValue;
      }
   }

   @Override
   public boolean isFinished() {
      return this.currentIndex >= this.animations.length;
   }

   public AnimationChain(Animation... animations) {
      super(1.0F, 0.0F, 0.0F, false);
      this.animations = animations;
   }

   @Override
   public float applyEasing(float progress) {
      return 0.0F;
   }
}
