package dev.southside.utils.misc;

public class TimerUtil {
   public long startTime;

   public long nowMillis() {
      return System.nanoTime() / 1000000L;
   }

   public long elapsedMillis() {
      return this.nowMillis() - this.startTime;
   }

   public void reset() {
      this.startTime = this.nowMillis();
   }

   public TimerUtil startAfter(int delayMillis) {
      this.startTime = this.nowMillis() + (long)delayMillis;
      return this;
   }

   public boolean hasElapsedMillis(long durationMillis) {
      return this.nowMillis() - this.startTime > durationMillis;
   }

   public boolean hasElapsed(double durationMillis) {
      return durationMillis == 0.0 || (double)(this.nowMillis() - this.startTime) >= durationMillis;
   }

   public void setStartTime(long timestampMillis) {
      this.startTime = timestampMillis;
   }
}
