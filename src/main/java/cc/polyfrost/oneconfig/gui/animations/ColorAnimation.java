package cc.polyfrost.oneconfig.gui.animations;

import cc.polyfrost.oneconfig.utils.color.ColorPalette;

public class ColorAnimation {
   private static final int NORMAL = 0;
   private static final int HOVERED = 1;
   private static final int PRESSED = 2;
   private static final int PALETTE_CHANGED = 3;

   private ColorPalette palette;
   private final int duration;
   private int state = NORMAL;
   private Animation redAnimation;
   private Animation greenAnimation;
   private Animation blueAnimation;
   private Animation alphaAnimation;

   public ColorAnimation(ColorPalette palette, int duration) {
      this.palette = palette;
      this.duration = duration;
      this.resetAnimations(palette.getNormalColorComponents());
   }

   public ColorAnimation(ColorPalette palette) {
      this(palette, 100);
   }

   public int getColor(boolean hovered, boolean pressed) {
      int nextState = pressed ? PRESSED : hovered ? HOVERED : NORMAL;
      if (nextState != this.state) {
         float[] components = pressed ? this.palette.getPressedColorComponents()
            : hovered ? this.palette.getHoveredColorComponents() : this.palette.getNormalColorComponents();
         this.redAnimation = new EaseInOutQuad(this.duration, this.redAnimation.getCurrentValue(), components[0], false);
         this.greenAnimation = new EaseInOutQuad(this.duration, this.greenAnimation.getCurrentValue(), components[1], false);
         this.blueAnimation = new EaseInOutQuad(this.duration, this.blueAnimation.getCurrentValue(), components[2], false);
         this.alphaAnimation = new EaseInOutQuad(this.duration, this.alphaAnimation.getCurrentValue(), components[3], false);
         this.state = nextState;
      }

      return (int)(this.alphaAnimation.getCurrentValue() * 255.0F) << 24
         | (int)(this.redAnimation.getCurrentValue() * 255.0F) << 16
         | (int)(this.greenAnimation.getCurrentValue() * 255.0F) << 8
         | (int)(this.blueAnimation.getCurrentValue() * 255.0F);
   }

   public ColorPalette getPalette() {
      return this.palette;
   }

   public void setPalette(ColorPalette palette) {
      if (!this.palette.equals(palette)) {
         this.palette = palette;
         this.state = PALETTE_CHANGED;
      }
   }

   public void setColors(float[] components) {
      this.resetAnimations(components);
   }

   private void resetAnimations(float[] components) {
      this.redAnimation = new DummyAnimation(components[0]);
      this.greenAnimation = new DummyAnimation(components[1]);
      this.blueAnimation = new DummyAnimation(components[2]);
      this.alphaAnimation = new DummyAnimation(components[3]);
   }

   public float getAlpha() {
      return this.alphaAnimation.advance(0.0F);
   }
}
