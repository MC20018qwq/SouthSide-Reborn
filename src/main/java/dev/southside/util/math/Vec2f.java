package dev.southside.util.math;

import java.nio.FloatBuffer;
import lombok.Generated;

public class Vec2f {
   public float x;
   public float y;

   public Vec2f scale(float f) {
      float f2 = this.x * f;
      float f3 = this.y * f;
      return new Vec2f(f2, f3);
   }

   public Vec2f negate() {
      return this.scale(-1.0F);
   }

   public float length() {
      return (float)Math.sqrt((double)this.lengthSquared());
   }

   public float dot(Vec2f vec2f) {
      return this.x * vec2f.x + this.y * vec2f.y;
   }

   public Vec2f subtract(Vec2f vec2f) {
      return this.add(vec2f.negate());
   }

   public float lengthSquared() {
      return this.x * this.x + this.y * this.y;
   }

   public Vec2f lerp(Vec2f vec2f, float f) {
      return this.scale(1.0F - f).add(vec2f.scale(f));
   }

   public void writeToFloatBuffer(FloatBuffer floatBuffer) {
      floatBuffer.put(this.x).put(this.y);
      floatBuffer.flip();
   }

   @Generated
   public float getY() {
      return this.y;
   }

   public Vec2f add(Vec2f vec2f) {
      float f = this.x + vec2f.x;
      float f2 = this.y + vec2f.y;
      return new Vec2f(f, f2);
   }

   public Vec2f normalize() {
      float f = this.length();
      return this.divide(f);
   }

   public Vec2f() {
      this.x = 0.0F;
      this.y = 0.0F;
   }

   public Vec2f divide(float f) {
      return this.scale(1.0F / f);
   }

   public Vec2f(float f, float f2) {
      this.x = f;
      this.y = f2;
   }

   @Generated
   public float getX() {
      return this.x;
   }

   public static void writeToFloatBuffer(String[] strs) {
   }
}
