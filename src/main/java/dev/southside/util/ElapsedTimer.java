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
   public void setStartTime(long l) {
      this.startTime = l;
   }

   public static int getGuardState() {
      return guardState;
   }

   public void reset() {
      this.startTime = System.currentTimeMillis();
   }

   public static void aut$k() {
      guardState = 39;
   }

   public long getElapsed() {
      return System.currentTimeMillis() - this.startTime;
   }

   public boolean hasElapsed(long l) {
      int n;
      int n2;
      label20: {
         n = getGuardState();
         long l2;
         int n3 = (l2 = System.currentTimeMillis() - l - this.startTime) == 0L ? 0 : (l2 < 0L ? -1 : 1);
         int n4;
         if (n != 0) {
            n4 = n3;
         } else {
            if (n3 < 0) {
               n2 = 0;
               break label20;
            }

            n4 = 1;
         }

         n2 = n4;
      }

      int n5;
      if (n == 0) {
         n5 = n2;
      } else {
         Configurable.setGlobalFlag(false);
         n5 = n2;
      }

      return n5 != 0;
   }

   static {
      clinit$body();
   }

   private static void clinit$body() {
      if (getGuardState() != 0) {
         aut$k();
      }
   }
}
