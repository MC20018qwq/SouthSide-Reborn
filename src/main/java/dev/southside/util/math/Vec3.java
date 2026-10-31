package dev.southside.util.math;

public class Vec3 {
   public double x;
   public double y;
   public double z;

   public double getX() {
      return this.x;
   }

   public Vec3 subtract(Vec3 vec3) {
      return this.add(-vec3.x, -vec3.y, -vec3.z);
   }

   public double getZ() {
      return this.z;
   }

   public Vec3 add(double d, double d2, double d3) {
      return new Vec3(this.x + d, this.y + d2, this.z + d3);
   }

   public double length() {
      return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
   }

   public Vec3 scale(double d) {
      return new Vec3(this.x * d, this.y * d, this.z * d);
   }

   public Vec3 subtract(double d, double d2, double d3) {
      return this.add(-d, -d2, -d3);
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof Vec3 vec3)) {
         return false;
      } else {
         boolean flag;
         if (Math.floor(this.x) == Math.floor(vec3.x) && Math.floor(this.y) == Math.floor(vec3.y) && Math.floor(this.z) == Math.floor(vec3.z)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public Vec3 add(Vec3 vec3) {
      return this.add(vec3.x, vec3.y, vec3.z);
   }

   public void setX(double d) {
      this.x = d;
   }

   public double distanceTo(Vec3 vec3) {
      return Math.sqrt(Math.pow(vec3.x - this.x, 2.0) + Math.pow(vec3.y - this.y, 2.0) + Math.pow(vec3.z - this.z, 2.0));
   }

   public Vec3(double d, double d2, double d3) {
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public double getY() {
      return this.y;
   }

   public void setY(double d) {
      this.y = d;
   }

   public void setZ(double d) {
      this.z = d;
   }
}
