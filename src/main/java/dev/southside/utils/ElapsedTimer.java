package dev.southside.utils;

import lombok.Generated;

public class ElapsedTimer {
   public long startTime;

   @Generated
   public long getStartTime() {
      return this.startTime;
   }

   public ElapsedTimer() {
      this.reset();
   }

   @Generated
   public void setStartTime(long startTimeMillis) {
      this.startTime = startTimeMillis;
   }

   public void reset() {
      this.startTime = System.currentTimeMillis();
   }

   public long getElapsed() {
      return System.currentTimeMillis() - this.startTime;
   }

   public boolean hasElapsed(long delayMillis) {
      return System.currentTimeMillis() - delayMillis - this.startTime >= 0L;
   }
}
