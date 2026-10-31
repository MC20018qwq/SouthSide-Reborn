package dev.southside.gui.animation;

import lombok.Generated;

public class EasedValue {
   public Easing easing;
   public long duration;
   public long lastUpdateTime;
   public long startTime;
   public double startValue;
   public double targetValue = Double.NaN;
   public double currentValue;
   public boolean finished;

   @Generated
   public void setLastUpdateTime(long l) {
      this.lastUpdateTime = l;
   }

   public EasedValue(Easing easing, long l) {
      this.easing = easing;
      this.startTime = System.currentTimeMillis();
      this.duration = l;
   }

   @Generated
   public double getValue() {
      return this.currentValue;
   }

   @Generated
   public void setDuration(long l) {
      this.duration = l;
   }

   @Generated
   public boolean isFinished() {
      return this.finished;
   }

   public double getProgress() {
      return (double)(System.currentTimeMillis() - this.startTime) / (double)this.duration;
   }

   public void restart() {
      this.startTime = System.currentTimeMillis();
      this.startValue = this.currentValue;
      this.finished = false;
   }

   @Generated
   public void setCurrentValue(double d) {
      this.currentValue = d;
   }

   @Generated
   public long getLastUpdateTime() {
      return this.lastUpdateTime;
   }

   @Generated
   public void setTargetValue(double d) {
      this.targetValue = d;
   }

   @Generated
   public void setEasing(Easing easing) {
      this.easing = easing;
   }

   @Generated
   public Easing getEasing() {
      return this.easing;
   }

   @Generated
   public double getTargetValue() {
      return this.targetValue;
   }

   @Generated
   public void setStartTime(long l) {
      this.startTime = l;
   }

   public double getValueAnimated(double d) {
      this.lastUpdateTime = System.currentTimeMillis();
      if (this.targetValue != d) {
         if (!Double.isNaN(this.targetValue)) {
            this.restart();
         }

         this.targetValue = d;
      } else {
         boolean flag;
         if (this.lastUpdateTime - this.duration <= this.startTime) {
            flag = false;
         } else {
            flag = true;
         }

         this.finished = flag;
         if (this.finished) {
            this.currentValue = d;
            return this.currentValue;
         }
      }

      double d2 = this.easing.getFunction().apply(this.getProgress());
      if (this.currentValue > d) {
         this.currentValue = this.startValue - (this.startValue - d) * d2;
      } else {
         this.currentValue = this.startValue + (d - this.startValue) * d2;
      }

      return this.currentValue;
   }

   @Generated
   public long getStartTime() {
      return this.startTime;
   }

   @Generated
   public void setFinished(boolean flag) {
      this.finished = flag;
   }

   @Generated
   public double getStartValue() {
      return this.startValue;
   }

   @Generated
   public void setStartValue(double d) {
      this.startValue = d;
   }

   @Generated
   public long getDuration() {
      return this.duration;
   }
}
