package cc.polyfrost.oneconfig.gui.animations;

public class CubicBezier extends Animation {
   private static final float SOLVER_TOLERANCE = 0.001F;
   protected final float controlX1;
   protected final float controlY1;
   protected final float controlX2;
   protected final float controlY2;

   public CubicBezier(float controlX1, float controlY1, float controlX2, float controlY2, float duration, float startValue, float endValue, boolean reversed) {
      super(duration, startValue, endValue, reversed);
      this.controlX1 = controlX1;
      this.controlY1 = controlY1;
      this.controlX2 = controlX2;
      this.controlY2 = controlY2;
   }

   public CubicBezier(float[] controlPoints, float duration, float startValue, float endValue, boolean reversed) {
      this(controlPoints[0], controlPoints[1], controlPoints[2], controlPoints[3], duration, startValue, endValue, reversed);
   }

   private float evaluateCubic(float firstControlValue, float secondControlValue, float curveParameter) {
      return 3.0F * firstControlValue * (1.0F - curveParameter) * (1.0F - curveParameter) * curveParameter
         + 3.0F * secondControlValue * (1.0F - curveParameter) * curveParameter * curveParameter
         + curveParameter * curveParameter * curveParameter;
   }

   @Override
   public float applyEasing(float progress) {
      float lowerParameter = 0.0F;
      float upperParameter = 1.0F;

      while (true) {
         float midpointParameter = (lowerParameter + upperParameter) / 2.0F;
         float curveX = this.evaluateCubic(this.controlX1, this.controlX2, midpointParameter);
         if (Math.abs(progress - curveX) < SOLVER_TOLERANCE) {
            return this.evaluateCubic(this.controlY1, this.controlY2, midpointParameter);
         }

         if (curveX < progress) {
            lowerParameter = midpointParameter;
         } else {
            upperParameter = midpointParameter;
         }
      }
   }
}
