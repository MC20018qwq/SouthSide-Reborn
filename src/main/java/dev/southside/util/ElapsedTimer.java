package dev.southside.util;

import dev.southside.config.Configurable;
import lombok.Generated;

public class ElapsedTimer {
   public long startTime;
   public static int guardState;

   @Generated
   public long getStartTime() {
      return this.startTime;
   }

   public ElapsedTimer() {
      this.reset();
   }

   public static int getGuardSentinel() {
      int guardState = getGuardState();
      return guardState == 0 ? 112 : 0;
   }

   @Generated
   public void setStartTime(long startTimeMillis) {
      this.startTime = startTimeMillis;
   }

   public static int getGuardState() {
      return guardState;
   }

   public void reset() {
      this.startTime = System.currentTimeMillis();
   }

   public static void initializeGuardState() {
      guardState = 39;
   }

   public long getElapsed() {
      return System.currentTimeMillis() - this.startTime;
   }

   public boolean hasElapsed(long delayMillis) {
      int guardState = getGuardState();
      long difference = System.currentTimeMillis() - delayMillis - this.startTime;
      int comparison = difference == 0L ? 0 : (difference < 0L ? -1 : 1);
      if (guardState != 0) {
         Configurable.setGlobalFlag(false);
         return comparison != 0;
      }

      return comparison >= 0;
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      if (getGuardState() != 0) {
         initializeGuardState();
      }
   }
}
