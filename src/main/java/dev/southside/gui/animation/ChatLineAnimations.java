package dev.southside.gui.animation;

public class ChatLineAnimations {
   public Animation xAnimation;
   public Animation yAnimation;
   public Animation alphaAnimation;
   public Animation backgroundWidthAnimation;
   public Animation backgroundHeightAnimation;
   public Animation backgroundAlphaAnimation;

   public float getYOffset() {
      return this.yAnimation.getCurrentValue();
   }

   public void animateBackground(int duration, float targetWidth, float targetHeight, float targetAlpha) {
      this.backgroundWidthAnimation = new EaseOutQuadAnimation(duration, this.backgroundWidthAnimation.getCurrentValue(), targetWidth, false);
      this.backgroundHeightAnimation = new EaseOutQuadAnimation(duration, this.backgroundHeightAnimation.getCurrentValue(), targetHeight, false);
      this.backgroundAlphaAnimation = new EaseOutQuadAnimation(duration, this.backgroundAlphaAnimation.getCurrentValue(), targetAlpha, false);
   }

   public float getBackgroundWidth() {
      return this.backgroundWidthAnimation.getCurrentValue();
   }

   public boolean areAnimationsFinished(boolean background) {
      boolean finished;
      if (background) {
         if (this.backgroundWidthAnimation.isFinished() && this.backgroundHeightAnimation.isFinished() && this.backgroundAlphaAnimation.isFinished()) {
            finished = true;
         } else {
            finished = false;
         }
      } else if (this.xAnimation.isFinished() && this.yAnimation.isFinished() && this.alphaAnimation.isFinished()) {
         finished = true;
      } else {
         finished = false;
      }

      return finished;
   }

   public ChatLineAnimations(int duration, float startX, float startY, float startAlpha, float startBackgroundWidth, float startBackgroundHeight, float targetX, float targetY, float targetAlpha, float targetBackgroundWidth, float targetBackgroundHeight) {
      this.xAnimation = new EaseInOutCubicAnimation(duration, startX, targetX, false);
      this.yAnimation = new EaseInOutCubicAnimation(duration, startY, targetY, false);
      this.alphaAnimation = new EaseInOutCubicAnimation(duration, startAlpha, targetAlpha, false);
      this.backgroundWidthAnimation = new EaseOutQuadAnimation(duration, startBackgroundWidth, targetBackgroundWidth, false);
      this.backgroundHeightAnimation = new EaseOutQuadAnimation(duration, startBackgroundHeight, targetBackgroundHeight, false);
      this.backgroundAlphaAnimation = new EaseOutQuadAnimation(duration, startAlpha, targetAlpha, false);
   }

   public ChatLineAnimations(int duration, float x, float y, float alpha) {
      this(duration, x, y, alpha, 0.0F, 0.0F);
   }

   public float getAlphaTarget() {
      return this.alphaAnimation.getEndValue();
   }

   public float getAlpha() {
      return this.alphaAnimation.getCurrentValue();
   }

   public float getXOffset() {
      return this.xAnimation.getCurrentValue();
   }

   public float getYTarget() {
      return this.yAnimation.getEndValue();
   }

   public ChatLineAnimations(int duration, float x, float y, float alpha, float backgroundWidth, float backgroundHeight) {
      this.xAnimation = new EaseInOutCubicAnimation(duration, x, x, false);
      this.yAnimation = new EaseInOutCubicAnimation(duration, y, y, false);
      this.alphaAnimation = new EaseInOutCubicAnimation(duration, alpha, alpha, false);
      this.backgroundWidthAnimation = new EaseOutQuadAnimation(duration, backgroundWidth, backgroundWidth, false);
      this.backgroundHeightAnimation = new EaseOutQuadAnimation(duration, backgroundHeight, backgroundHeight, false);
      this.backgroundAlphaAnimation = new EaseOutQuadAnimation(duration, alpha, alpha, false);
   }

   public void animateTo(int duration, float targetX, float targetY, float targetAlpha) {
      this.xAnimation = new EaseInOutCubicAnimation(duration, this.xAnimation.getCurrentValue(), targetX, false);
      this.yAnimation = new EaseInOutCubicAnimation(duration, this.yAnimation.getCurrentValue(), targetY, false);
      this.alphaAnimation = new EaseOutQuadAnimation(duration, this.alphaAnimation.getCurrentValue(), targetAlpha, false);
   }

   public float getXTarget() {
      return this.xAnimation.getEndValue();
   }

   public float getBackgroundAlpha() {
      return this.backgroundAlphaAnimation.getCurrentValue();
   }

   public float getBackgroundHeight() {
      return this.backgroundHeightAnimation.getCurrentValue();
   }
}
