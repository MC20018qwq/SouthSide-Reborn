package dev.southside.hud;

public class DragOffset {
   public float offsetX;
   public float offsetY;

   public DragOffset() {
      this(0.0F, 0.0F);
   }

   public float getY() {
      return this.offsetY;
   }

   public void set(float f, float f2) {
      this.offsetX = f;
      this.offsetY = f2;
   }

   public float getX() {
      return this.offsetX;
   }

   public DragOffset(float f, float f2) {
      this.set(f, f2);
   }
}
