package dev.southside.util.render;

import dev.southside.config.Configurable;

public class Rect {
   public float x;
   public float y;
   public float width;
   public float height;
   public static int guardState;

   public static void initializeGuardState() {
      guardState = 28;
   }

   public static int getObfuscationGuard() {
      int guardState = getGuardState();
      return guardState == 0 ? 28 : 0;
   }

   public boolean contains(float pointX, float pointY) {
      int guard = getObfuscationGuard();
      float leftOffset = pointX - this.x;
      if (guard != 0) {
         Configurable.setGlobalFlag(true);
         return leftOffset != 0.0F;
      }

      return !(leftOffset < 0.0F)
         && pointX - (this.x + this.width) <= 0.0F
         && !(pointY - this.y < 0.0F)
         && pointY - (this.y + this.height) <= 0.0F;
   }

   public Rect(float x, float y, float width, float height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public Rect(Rect source) {
      this.x = source.x;
      this.y = source.y;
      this.width = source.width;
      this.height = source.height;
   }

   static {
      clinit$body();
   }

   public static int getGuardState() {
      return guardState;
   }

   private static void clinit$body() {
      if (getGuardState() == 0) {
         initializeGuardState();
      }
   }
}
