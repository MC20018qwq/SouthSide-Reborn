package dev.southside.util.math;

import dev.southside.data.Line;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public record Plane(Vec3d vec3d, Vec3d vec3d2) {

   public static Plane fromPointAndDirections(Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5) {
      Vec3d vec3d6 = vec3d4.crossProduct(vec3d5).normalize();
      if (MathHelper.approximatelyEquals(vec3d6.lengthSquared(), 0.0)) {
         throw new IllegalArgumentException("Points must not be on the same line");
      } else {
         return new Plane(vec3d3, vec3d6);
      }
   }

   public Line intersectPlane(Plane plane) {
      double d = plane.vec3d2.x;
      double d2 = plane.vec3d2.y;
      double d3 = plane.vec3d2.z;
      double d4 = plane.vec3d2.dotProduct(plane.vec3d);
      double d5 = this.vec3d2.x;
      double d6 = this.vec3d2.y;
      double d7 = this.vec3d2.z;
      double d8 = this.vec3d2.dotProduct(this.vec3d);
      double d9 = d5 * d3 - d * d7;
      double d10 = d5 * d2 - d * d6;
      if (!MathHelper.approximatelyEquals(d9, 0.0)) {
         return new Line(
            new Vec3d((-d4 * d7 + d8 * d3) / d9, 0.0, (d4 * d5 - d8 * d) / d9),
            new Vec3d((-d3 * d6 + d7 * d2) / d9, 1.0, (d * d6 - d5 * d2) / d9)
         );
      } else {
         return !MathHelper.approximatelyEquals(d10, 0.0)
            ? new Line(
               new Vec3d((-d4 * d6 + d8 * d2) / d10, (d4 * d5 - d8 * d) / d10, 0.0),
               new Vec3d((-d2 * d7 + d6 * d3) / d10, (d * d7 - d5 * d3) / d10, 1.0)
            )
            : null;
      }
   }

   public static Plane fromPoints(Vec3d vec3d3, Vec3d vec3d4, Vec3d vec3d5) {
      Vec3d vec3d6 = vec3d4.subtract(vec3d3);
      Vec3d vec3d7 = vec3d5.subtract(vec3d3);
      return fromPointAndDirections(vec3d3, vec3d6, vec3d7);
   }

   public Vec3d getPoint() {
      return this.vec3d;
   }

   public Double intersectLine(Line line2) {
      double d = this.vec3d.dotProduct(this.vec3d2);
      double d2 = line2.vec3d2.dotProduct(this.vec3d2);
      return MathHelper.approximatelyEquals(d2, 0.0) ? null : (d - line2.vec3d.dotProduct(this.vec3d2)) / d2;
   }

   public Vec3d getNormal() {
      return this.vec3d2;
   }

   public Vec3d intersectWithLine(Line line2) {
      Double doubleValue = this.intersectLine(line2);
      Vec3d vec3d3;
      if (doubleValue != null) {
         vec3d3 = line2.getPointAlong(doubleValue);
      } else {
         vec3d3 = null;
      }

      return vec3d3;
   }
}
