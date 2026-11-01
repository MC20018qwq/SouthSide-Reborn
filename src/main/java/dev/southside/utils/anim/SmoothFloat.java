package dev.southside.utils.anim;

import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.time.TickTimer;

public class SmoothFloat implements MinecraftInstance {
   public float value;
   public float previousValue;
   public boolean completed;
   public static TickTimer easingTimer = null;

   public float getEasedValue() {
      return ease((double)this.value, (double)this.previousValue);
   }

   public static float approach(float f, float f2, double d) {
      float f3 = f2 - f;
      double d2 = d * 3.0;
      if ((double)f3 > d) {
         f2 -= (float)(d2 - 0.005);
         if (f2 < f) {
            f2 = f;
         }
      } else if ((double)f3 < -d) {
         f2 += (float)(d2 + 0.005);
         if (f2 > f) {
            f2 = f;
         }
      } else {
         f2 = f;
      }

      return f2;
   }

   public float getValue() {
      return this.value;
   }

   public void setPreviousValue(float f) {
      this.previousValue = f;
   }

   public void setValueImmediate(float f) {
      this.previousValue = f;
      this.value = f;
   }

   public static float ease(double d, double d2) {
      if (easingTimer == null) {
         easingTimer = new TickTimer(20.0F, System.currentTimeMillis());
      }

      float f = (float)easingTimer.update(System.currentTimeMillis());
      return (float)(d * (double)f + d2 * (double)(1.0F - f));
   }

   public SmoothFloat(float f) {
      this.value = f;
   }

   public void animateTo(float f, double d) {
      if (d != 0.0) {
         this.previousValue = this.value;
         double d2 = Math.max((double)(Math.abs(f - this.value) * 0.35F) / (10.0 / d), 0.05);
         if (d <= 0.0) {
            d2 = -d;
         }

         this.value = approach(f, this.value, d2);
         if ((double)Math.abs(f - this.value) <= 0.05) {
            this.value = f;
         }
      }
   }
}
