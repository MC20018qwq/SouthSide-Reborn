package dev.southside.gui.animation;

public class CubicBezierAnimation extends Animation {
   public static final float FLOAT_VALUE = 0.001F;
   public final float controlX1;
   public final float controlY1;
   public final float controlX2;
   public final float controlY2;

   public CubicBezierAnimation(float controlX1, float controlY1, float controlX2, float controlY2, float duration, float startValue, float endValue, boolean reversed) {
      super(duration, startValue, endValue, reversed);
      this.controlX1 = controlX1;
      this.controlY1 = controlY1;
      this.controlX2 = controlX2;
      this.controlY2 = controlY2;
   }

   public CubicBezierAnimation(float[] controlPoints, float duration, float startValue, float endValue, boolean reversed) {
      this(controlPoints[0], controlPoints[1], controlPoints[2], controlPoints[3], duration, startValue, endValue, reversed);
   }

   public float bezier(float firstControlValue, float secondControlValue, float curveParameter) {
      return 3.0F * firstControlValue * (1.0F - curveParameter) * (1.0F - curveParameter) * curveParameter + 3.0F * secondControlValue * (1.0F - curveParameter) * curveParameter * curveParameter + curveParameter * curveParameter * curveParameter;
   }

   @Override
   public float applyEasing(float progress) {
      Animation.getDebugString();
      float lowerParameter = 0.0F;
      float upperParameter = 1.0F;

      while (true) {
         float midpointParameter = (lowerParameter + upperParameter) / 2.0F;
         float curveX = this.bezier(this.controlX1, this.controlX2, midpointParameter);
         if (Math.abs(progress - curveX) < 0.001F) {
            return this.bezier(this.controlY1, this.controlY2, midpointParameter);
         }

         if (curveX < progress) {
            lowerParameter = midpointParameter;
         } else {
            upperParameter = midpointParameter;
         }
      }
   }
}
