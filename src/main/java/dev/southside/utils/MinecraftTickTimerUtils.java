package dev.southside.utils;

import lombok.Generated;

public class MinecraftTickTimerUtils {
   public static float multiplier = 1.0F;
   public static String marker;

   @Generated
   public static float getMultiplier() {
      return multiplier;
   }

   public static String getMarker() {
      return marker;
   }

   public static void setMarker(String str) {
      marker = str;
   }

   public static void setMultiplier(float value) {
      multiplier = value;
   }

   static {
      setMarker("bnu0r");
   }
}
