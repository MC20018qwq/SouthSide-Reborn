package dev.southside.gui.animation;

public class AnimationChain extends Animation {
   public final Animation[] animations;
   public int currentIndex = 0;
   public float lastValue;

   @Override
   public float advance(float f) {
      if (this.currentIndex >= this.animations.length) {
         return this.lastValue;
      } else {
         this.lastValue = this.animations[this.currentIndex].advance(f);
         if (this.animations[this.currentIndex].isFinished()) {
            this.currentIndex++;
         }

         return this.lastValue;
      }
   }

   @Override
   public boolean isFinished() {
      boolean flag;
      if (this.currentIndex >= this.animations.length) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public AnimationChain(long l, Animation... animations) {
      super(1.0F, 0.0F, 0.0F, false);
      this.animations = animations;
   }

   @Override
   public float applyEasing(float f) {
      return 0.0F;
   }
}
