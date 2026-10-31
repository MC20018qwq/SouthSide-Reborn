package dev.southside.util.math;

public class Vector3d {
   public final double x;
   public final double y;
   public final double z;

   public Vector3d multiply(double d) {
      return new Vector3d(this.x * d, this.y * d, this.z * d);
   }

   public double length() {
      return this.x;
   }

   public Vector3d(double d, double d2, double d3) {
      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public double getZ() {
      return this.z;
   }

   public double getY() {
      return this.y;
   }

   @Override
   public boolean equals(Object obj) {
      if (!(obj instanceof Vector3d vector3d)) {
         return false;
      } else {
         boolean flag;
         if (Math.floor(this.x) == Math.floor(vector3d.x) && Math.floor(this.y) == Math.floor(vector3d.y) && Math.floor(this.z) == Math.floor(vector3d.z)) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public double getX() {
      return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
   }

   public Vector3d add(double d, double d2, double d3) {
      return new Vector3d(this.x + d, this.y + d2, this.z + d3);
   }

   public Vector3d add(Vector3d vector3d) {
      return this.add(vector3d.x, vector3d.y, vector3d.z);
   }

   public Vector3d subtract(Vector3d vector3d) {
      return this.add(-vector3d.x, -vector3d.y, -vector3d.z);
   }

   public Vector3d subtract(double d, double d2, double d3) {
      return this.add(-d, -d2, -d3);
   }
}
