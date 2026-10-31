package dev.southside.util.math;

import dev.southside.util.MinecraftInstance;
import dev.southside.util.Stopwatch;

public class AnimatedValue {
   public final Stopwatch timer;
   public float durationMs;
   public float startValue;
   public float delta;
   public float targetValue;
   public boolean frozen;
   public float frozenValue;

   public static float easeOutCubic(float f) {
      f = 1.0F - f;
      float f2 = 0.0F;
      float f3 = 0.01F;
      float f4 = 0.0F;
      float f5 = 1.0F;
      float f6 = f * f;
      float f7 = f6 * f;
      float f8 = -f2 * f7 + 3.0F * f2 * f6 - 3.0F * f2 * f + f2;
      float f9 = 3.0F * f3 * f7 - 6.0F * f3 * f6 + 3.0F * f3 * f;
      float f10 = -3.0F * f4 * f7 + 3.0F * f4 * f6;
      float f11 = f5 * f7;
      return 1.0F - (f8 + f9 + f10 + f11);
   }

   public void animateTo(float f) {
      this.timer.reset();
      this.startValue = f;
      this.delta = this.targetValue - this.startValue;
   }

   public static double approachWithLimit(double d, double d2, double d3) {
      boolean flag;
      if (d2 > d) {
         flag = true;
      } else {
         flag = false;
      }

      d3 *= 10.0;
      if (Math.abs(Math.max(d2, d) - Math.min(d2, d)) <= d3) {
         return d2;
      } else {
         double d4;
         double d5;
         if (!flag) {
            d5 = -d3;
            d4 = d;
         } else {
            d5 = d3;
            d4 = d;
         }

         return d4 + d5;
      }
   }

   public float getValue() {
      if (this.frozen) {
         return this.frozenValue;
      } else {
         long l = this.timer.elapsedPrecise();
         return this.startValue + this.delta * easeOutCubic(Math.min((float)l / 1000.0F * this.durationMs, 1.0F));
      }
   }

   public static double lerpByFactor(double d, double d2, double d3) {
      if (d3 >= 1.0) {
         return d2;
      } else {
         return d3 == 0.0 ? d : lerpAbsolute(d, d2, d3);
      }
   }

   public void freeze() {
      this.frozen = false;
      this.frozenValue = this.getValue();
      this.frozen = true;
   }

   public AnimatedValue(float f, float f2) {
      this.durationMs = f;
      this.timer = new Stopwatch();
      this.setTarget(f2);
      this.animateTo(f2);
   }

   public static double lerpByTickDelta(double d, double d2, double d3) {
      if (Math.max(d2, d) - Math.min(d2, d) < 0.001) {
         return d2;
      } else {
         byte b;
         if (d3 < 0.0) {
            b = -1;
         } else {
            b = 1;
         }

         if (b == -1) {
            d3 *= -1.0;
         }

         double d4 = d2 - d;
         double d5 = d4 * (double)MinecraftInstance.client.getRenderTickCounter().getTickDelta(false) * d3;
         if (d4 < 0.0 && d5 < d4) {
            d5 = d4;
         } else if (d4 > 0.0 && d5 >= d4) {
            d5 = d4;
         }

         return d + d5 * (double)b;
      }
   }

   public static double lerpByFactorClamped(double d, double d2, double d3) {
      if (Math.max(d2, d) - Math.min(d2, d) < 0.001) {
         return d2;
      } else {
         byte b;
         if (d3 < 0.0) {
            b = -1;
         } else {
            b = 1;
         }

         if (b == -1) {
            d3 *= -1.0;
         }

         double d4 = d2 - d;
         double d5 = d4 * d3;
         if (d4 < 0.0 && d5 < d4) {
            d5 = d4;
         } else if (d4 > 0.0 && d5 >= d4) {
            d5 = d4;
         }

         return d + d5 * (double)b;
      }
   }

   public void setTarget(float f) {
      if (this.targetValue != f) {
         this.startValue = this.getValue();
         this.timer.reset();
         this.delta = f - this.startValue;
         this.targetValue = f;
      }
   }

   public static double lerpAbsolute(double d, double d2, double d3) {
      boolean flag;
      if (d2 > d) {
         flag = true;
      } else {
         flag = false;
      }

      double d4 = Math.max(d2, d) - Math.min(d2, d);
      if (Math.abs(d4) <= 0.001) {
         return d2;
      } else {
         double d5 = d4 * d3;
         double d6;
         double d7;
         if (!flag) {
            d7 = -d5;
            d6 = d;
         } else {
            d7 = d5;
            d6 = d;
         }

         return d6 + d7;
      }
   }

   public static double lerpFpsScaled(double d, double d2, double d3) {
      if (Math.max(d2, d) - Math.min(d2, d) < 0.001) {
         return d2;
      } else {
         byte b;
         if (d3 < 0.0) {
            b = -1;
         } else {
            b = 1;
         }

         if (b == -1) {
            d3 *= -1.0;
         }

         double d4 = d2 - d;
         double d5 = d4
            * (double)MinecraftInstance.client.getRenderTickCounter().getTickDelta(false)
            / (1.0 / d3 * (Math.min(240.0, (double)MinecraftInstance.client.getCurrentFps()) / 240.0));
         if (d4 < 0.0 && d5 < d4) {
            d5 = d4;
         } else if (d4 > 0.0 && d5 >= d4) {
            d5 = d4;
         }

         return d + d5 * (double)b;
      }
   }
}
