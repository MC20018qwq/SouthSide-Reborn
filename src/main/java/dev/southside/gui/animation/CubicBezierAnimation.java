package dev.southside.gui.animation;

public class CubicBezierAnimation extends Animation {
   public static final float FLOAT_VALUE = 0.001F;
   public final float controlX1;
   public final float controlY1;
   public final float controlX2;
   public final float controlY2;

   public CubicBezierAnimation(long l, float f, float f2, float f3, float f4, float f5, float f6, float f7, boolean flag) {
      super(f5, f6, f7, flag);
      this.controlX1 = f;
      this.controlY1 = f2;
      this.controlX2 = f3;
      this.controlY2 = f4;
   }

   public CubicBezierAnimation(float[] fs, float f, float f2, float f3, boolean flag) {
      this(120993499672753L, fs[0], fs[1], fs[2], fs[3], f, f2, f3, flag);
   }

   public float bezier(float f, float f2, float f3) {
      return 3.0F * f * (1.0F - f3) * (1.0F - f3) * f3 + 3.0F * f2 * (1.0F - f3) * f3 * f3 + f3 * f3 * f3;
   }

   @Override
   public float applyEasing(float f) {
      Animation.getDebugString();
      float f2 = 0.0F;
      float f3 = 1.0F;

      while (true) {
         float f4 = (f2 + f3) / 2.0F;
         float f5 = this.bezier(this.controlX1, this.controlX2, f4);
         if (Math.abs(f - f5) < 0.001F) {
            return this.bezier(this.controlY1, this.controlY2, f4);
         }

         if (f5 < f) {
            f2 = f4;
         } else {
            f3 = f4;
         }
      }
   }
}
