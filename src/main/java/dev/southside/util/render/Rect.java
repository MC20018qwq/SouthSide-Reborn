package dev.southside.util.render;

import dev.southside.config.Configurable;

public class Rect {
   public float x;
   public float y;
   public float width;
   public float height;
   public static int defaultSize;

   public static void setDefaultSize() {
      defaultSize = 28;
   }

   public static int getResizeFlag() {
      int defaultSize = getDefaultSize();
      return defaultSize == 0 ? 28 : 0;
   }

   public boolean contains(float f, float f2) {
      int n;
      int n2;
      label47: {
         int n3;
         label46: {
            label50: {
               n = getResizeFlag();
               float f3;
               int n4 = (f3 = f - this.x) == 0.0F ? 0 : (f3 < 0.0F ? -1 : 1);
               int n5;
               if (n != 0) {
                  n5 = n4;
               } else {
                  if (n4 < 0) {
                     break label50;
                  }

                  float f4;
                  n5 = (f4 = f - (this.x + this.width)) == 0.0F ? 0 : (f4 < 0.0F ? -1 : 1);
               }

               int n6;
               if (n != 0) {
                  n6 = n5;
               } else {
                  if (n5 > 0) {
                     break label50;
                  }

                  float f5;
                  n6 = (f5 = f2 - this.y) == 0.0F ? 0 : (f5 < 0.0F ? -1 : 1);
               }

               int n7;
               if (n != 0) {
                  n7 = n6;
               } else {
                  if (n6 < 0) {
                     break label50;
                  }

                  float f6;
                  n7 = (f6 = f2 - (this.y + this.height)) == 0.0F ? 0 : (f6 < 0.0F ? -1 : 1);
               }

               if (n != 0) {
                  n3 = n7;
                  break label46;
               }

               if (n7 <= 0) {
                  n3 = 1;
                  break label46;
               }
            }

            n2 = 0;
            break label47;
         }

         n2 = n3;
      }

      int n8;
      if (n == 0) {
         n8 = n2;
      } else {
         Configurable.setGlobalFlag(true);
         n8 = n2;
      }

      return n8 != 0;
   }

   public Rect(float f, float f2, float f3, float f4) {
      this.x = f;
      this.y = f2;
      this.width = f3;
      this.height = f4;
   }

   public Rect(Rect rect) {
      this.x = rect.x;
      this.y = rect.y;
      this.width = rect.width;
      this.height = rect.height;
   }

   static {
      clinit$body();
   }

   public static int getDefaultSize() {
      return defaultSize;
   }

   private static void clinit$body() {
      if (getDefaultSize() == 0) {
         setDefaultSize();
      }
   }
}
