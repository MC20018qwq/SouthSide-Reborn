package dev.southside.utils;

import lombok.Generated;

public final class TimerUtil {
   public long lastTime = -1L;

   public boolean hasElapsed(long l) {
      return System.currentTimeMillis() - this.lastTime > l;
   }

   public long getRemaining(long l) {
      return l + this.lastTime - System.currentTimeMillis();
   }

   @Generated
   public void setLastTime(long l) {
      this.lastTime = l;
   }

   public boolean hasPassed(long l) {
      return System.currentTimeMillis() >= this.lastTime + l;
   }

   public void reset() {
      this.lastTime = System.currentTimeMillis();
   }

   public long getElapsedMillis() {
      return System.currentTimeMillis() - this.lastTime;
   }

}
