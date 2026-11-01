package dev.southside.utils;

public class Stopwatch {
   public long startTime;

   public long elapsedMillis() {
      return this.nowMillis() - this.startTime;
   }

   public void reset() {
      this.startTime = this.nowMillis();
   }

   public long nowMillis() {
      return System.nanoTime() / 1000000L;
   }

   public Stopwatch startAfter(int n) {
      this.startTime = this.nowMillis() + (long)n;
      return this;
   }

   public long elapsedPrecise() {
      return this.nowMillis() - this.startTime;
   }

   public boolean hasElapsedMillis(long l) {
      return this.nowMillis() - this.startTime > l;
   }

   public boolean hasElapsed(double d) {
      if (d == 0.0) {
         return true;
      } else {
         return (double)(this.nowMillis() - this.startTime) >= d;
      }
   }

   public void setStartTime(long l) {
      this.startTime = l;
   }
}
