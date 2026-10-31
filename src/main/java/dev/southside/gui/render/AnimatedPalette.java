package dev.southside.gui.render;

import dev.southside.data.ColorPalette;
import dev.southside.gui.animation.Animation;
import dev.southside.gui.animation.InstantAnimation;
import dev.southside.util.anim.EaseInOutQuadAnimation;

public class AnimatedPalette {
   public ColorPalette colorPalette;
   public final int duration;
   public int state = 0;
   public Animation redAnimation;
   public Animation greenAnimation;
   public Animation blueAnimation;
   public Animation alphaAnimation;

   public int getStateColor(boolean flag, boolean flag2) {
      byte b;
      if (flag2) {
         b = 2;
      } else if (flag) {
         b = 1;
      } else {
         b = 0;
      }

      if (b != this.state) {
         float[] fs;
         if (flag2) {
            fs = this.colorPalette.getPressedColorComponents();
         } else if (flag) {
            fs = this.colorPalette.getHoveredColorComponents();
         } else {
            fs = this.colorPalette.getNormalColorComponents();
         }

         this.redAnimation = new EaseInOutQuadAnimation(133128760139964L, this.duration, this.redAnimation.getCurrentValue(), fs[0], false);
         this.greenAnimation = new EaseInOutQuadAnimation(133128760139964L, this.duration, this.greenAnimation.getCurrentValue(), fs[1], false);
         this.blueAnimation = new EaseInOutQuadAnimation(133128760139964L, this.duration, this.blueAnimation.getCurrentValue(), fs[2], false);
         this.alphaAnimation = new EaseInOutQuadAnimation(133128760139964L, this.duration, this.alphaAnimation.getCurrentValue(), fs[3], false);
         this.state = b;
      }

      return (int)(this.alphaAnimation.getCurrentValue() * 255.0F) << 24
         | (int)(this.redAnimation.getCurrentValue() * 255.0F) << 16
         | (int)(this.greenAnimation.getCurrentValue() * 255.0F) << 8
         | (int)(this.blueAnimation.getCurrentValue() * 255.0F);
   }

   public ColorPalette getPalette() {
      return this.colorPalette;
   }

   public AnimatedPalette(ColorPalette colorPalette, int n) {
      this.colorPalette = colorPalette;
      this.duration = n;
      this.redAnimation = new InstantAnimation(44809846834817L, colorPalette.getNormalColorComponents()[0]);
      this.greenAnimation = new InstantAnimation(44809846834817L, colorPalette.getNormalColorComponents()[1]);
      this.blueAnimation = new InstantAnimation(44809846834817L, colorPalette.getNormalColorComponents()[2]);
      this.alphaAnimation = new InstantAnimation(44809846834817L, colorPalette.getNormalColorComponents()[3]);
   }

   public void setPalette(ColorPalette colorPalette) {
      if (!this.colorPalette.equals(colorPalette)) {
         this.colorPalette = colorPalette;
         this.state = 3;
      }
   }

   public void setColors(float[] fs) {
      this.redAnimation = new InstantAnimation(72760932846004L, fs[0]);
      this.greenAnimation = new InstantAnimation(72760932846004L, fs[1]);
      this.blueAnimation = new InstantAnimation(72760932846004L, fs[2]);
      this.alphaAnimation = new InstantAnimation(72760932846004L, fs[3]);
   }

   public AnimatedPalette(long l, ColorPalette colorPalette) {
      this(colorPalette, 100);
   }

   public float getAlpha() {
      float f = 0.0F;
      return this.alphaAnimation.advance(f);
   }
}
