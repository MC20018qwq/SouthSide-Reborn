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
   public void setLastUpdateTime(long lastUpdateTimeMillis) {
      this.lastUpdateTime = lastUpdateTimeMillis;
   }

   public EasedValue(Easing easing, long durationMillis) {
      this.easing = easing;
      this.startTime = System.currentTimeMillis();
      this.duration = durationMillis;
   }

   @Generated
   public double getValue() {
      return this.currentValue;
   }

   @Generated
   public void setDuration(long durationMillis) {
      this.duration = durationMillis;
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
   public void setCurrentValue(double currentValue) {
      this.currentValue = currentValue;
   }

   @Generated
   public long getLastUpdateTime() {
      return this.lastUpdateTime;
   }

   @Generated
   public void setTargetValue(double targetValue) {
      this.targetValue = targetValue;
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
   public void setStartTime(long startTimeMillis) {
      this.startTime = startTimeMillis;
   }

   public double getValueAnimated(double targetValue) {
      this.lastUpdateTime = System.currentTimeMillis();
      if (this.targetValue != targetValue) {
         if (!Double.isNaN(this.targetValue)) {
            this.restart();
         }

         this.targetValue = targetValue;
      } else {
         boolean durationElapsed = (this.lastUpdateTime - this.duration > this.startTime);

         this.finished = durationElapsed;
         if (this.finished) {
            this.currentValue = targetValue;
            return this.currentValue;
         }
      }

      double easedProgress = this.easing.getFunction().apply(this.getProgress());
      if (this.currentValue > targetValue) {
         this.currentValue = this.startValue - (this.startValue - targetValue) * easedProgress;
      } else {
         this.currentValue = this.startValue + (targetValue - this.startValue) * easedProgress;
      }

      return this.currentValue;
   }

   @Generated
   public long getStartTime() {
      return this.startTime;
   }

   @Generated
   public void setFinished(boolean finished) {
      this.finished = finished;
   }

   @Generated
   public double getStartValue() {
      return this.startValue;
   }

   @Generated
   public void setStartValue(double startValue) {
      this.startValue = startValue;
   }

   @Generated
   public long getDuration() {
      return this.duration;
   }
}
