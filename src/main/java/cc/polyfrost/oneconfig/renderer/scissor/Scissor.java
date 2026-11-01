package cc.polyfrost.oneconfig.renderer.scissor;

public class Scissor {
   public float x;
   public float y;
   public float width;
   public float height;

   public boolean contains(float pointX, float pointY) {
      float leftOffset = pointX - this.x;
      return !(leftOffset < 0.0F)
         && pointX - (this.x + this.width) <= 0.0F
         && !(pointY - this.y < 0.0F)
         && pointY - (this.y + this.height) <= 0.0F;
   }

   public Scissor(float x, float y, float width, float height) {
      this.x = x;
      this.y = y;
      this.width = width;
      this.height = height;
   }

   public Scissor(Scissor source) {
      this.x = source.x;
      this.y = source.y;
      this.width = source.width;
      this.height = source.height;
   }

}
