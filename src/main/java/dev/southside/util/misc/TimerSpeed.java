package dev.southside.util.misc;

import lombok.Generated;

public class TimerSpeed {
   public static float speed = 1.0F;
   public static String marker;

   @Generated
   public static float getSpeed() {
      return speed;
   }

   public static String getMarker() {
      return marker;
   }

   public static void setMarker(String str) {
      marker = str;
   }

   public static void setSpeed(float f) {
      speed = f;
   }

   static {
      setMarker("bnu0r");
   }
}
