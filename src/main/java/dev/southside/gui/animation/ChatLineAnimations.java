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

   public void animateBackground(int n, float f, float f2, float f3) {
      this.backgroundWidthAnimation = new EaseOutQuadAnimation(n, this.backgroundWidthAnimation.getCurrentValue(), 1063699738154L, f, false);
      this.backgroundHeightAnimation = new EaseOutQuadAnimation(n, this.backgroundHeightAnimation.getCurrentValue(), 1063699738154L, f2, false);
      this.backgroundAlphaAnimation = new EaseOutQuadAnimation(n, this.backgroundAlphaAnimation.getCurrentValue(), 1063699738154L, f3, false);
   }

   public float getBackgroundWidth() {
      return this.backgroundWidthAnimation.getCurrentValue();
   }

   public boolean areAnimationsFinished(boolean flag) {
      boolean flag2;
      if (flag) {
         if (this.backgroundWidthAnimation.isFinished() && this.backgroundHeightAnimation.isFinished() && this.backgroundAlphaAnimation.isFinished()) {
            flag2 = true;
         } else {
            flag2 = false;
         }
      } else if (this.xAnimation.isFinished() && this.yAnimation.isFinished() && this.alphaAnimation.isFinished()) {
         flag2 = true;
      } else {
         flag2 = false;
      }

      return flag2;
   }

   public ChatLineAnimations(int n, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
      this.xAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, f, f6, false);
      this.yAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, f2, f7, false);
      this.alphaAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, f3, f8, false);
      this.backgroundWidthAnimation = new EaseOutQuadAnimation(n, f4, 1063699738154L, f9, false);
      this.backgroundHeightAnimation = new EaseOutQuadAnimation(n, f5, 1063699738154L, f10, false);
      this.backgroundAlphaAnimation = new EaseOutQuadAnimation(n, f3, 1063699738154L, f8, false);
   }

   public ChatLineAnimations(int n, float f, float f2, float f3) {
      this(n, f, f2, f3, 0.0F, 0.0F);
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

   public ChatLineAnimations(int n, float f, float f2, float f3, float f4, float f5) {
      this.xAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, f, f, false);
      this.yAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, f2, f2, false);
      this.alphaAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, f3, f3, false);
      this.backgroundWidthAnimation = new EaseOutQuadAnimation(n, f4, 1063699738154L, f4, false);
      this.backgroundHeightAnimation = new EaseOutQuadAnimation(n, f5, 1063699738154L, f5, false);
      this.backgroundAlphaAnimation = new EaseOutQuadAnimation(n, f3, 1063699738154L, f3, false);
   }

   public void animateTo(int n, float f, float f2, float f3) {
      this.xAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, this.xAnimation.getCurrentValue(), f, false);
      this.yAnimation = new EaseInOutCubicAnimation(1999358948L, 'ᇩ', n, this.yAnimation.getCurrentValue(), f2, false);
      this.alphaAnimation = new EaseOutQuadAnimation(n, this.alphaAnimation.getCurrentValue(), 1063699738154L, f3, false);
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
