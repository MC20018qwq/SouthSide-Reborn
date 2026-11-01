package dev.southside.util.math;

import dev.southside.data.Line;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public record Plane(Vec3d vec3d, Vec3d vec3d2) {

   public static Plane fromPointAndDirections(Vec3d point, Vec3d directionU, Vec3d directionV) {
      Vec3d normal = directionU.crossProduct(directionV).normalize();
      if (MathHelper.approximatelyEquals(normal.lengthSquared(), 0.0)) {
         throw new IllegalArgumentException("Points must not be on the same line");
      } else {
         return new Plane(point, normal);
      }
   }

   public Line intersectPlane(Plane other) {
      double otherNormalX = other.vec3d2.x;
      double otherNormalY = other.vec3d2.y;
      double otherNormalZ = other.vec3d2.z;
      double otherPlaneOffset = other.vec3d2.dotProduct(other.vec3d);
      double normalX = this.vec3d2.x;
      double normalY = this.vec3d2.y;
      double normalZ = this.vec3d2.z;
      double planeOffset = this.vec3d2.dotProduct(this.vec3d);
      double xzDeterminant = normalX * otherNormalZ - otherNormalX * normalZ;
      double xyDeterminant = normalX * otherNormalY - otherNormalX * normalY;
      if (!MathHelper.approximatelyEquals(xzDeterminant, 0.0)) {
         return new Line(
            new Vec3d((-otherPlaneOffset * normalZ + planeOffset * otherNormalZ) / xzDeterminant, 0.0, (otherPlaneOffset * normalX - planeOffset * otherNormalX) / xzDeterminant),
            new Vec3d((-otherNormalZ * normalY + normalZ * otherNormalY) / xzDeterminant, 1.0, (otherNormalX * normalY - normalX * otherNormalY) / xzDeterminant)
         );
      } else {
         return !MathHelper.approximatelyEquals(xyDeterminant, 0.0)
            ? new Line(
               new Vec3d((-otherPlaneOffset * normalY + planeOffset * otherNormalY) / xyDeterminant, (otherPlaneOffset * normalX - planeOffset * otherNormalX) / xyDeterminant, 0.0),
               new Vec3d((-otherNormalY * normalZ + normalY * otherNormalZ) / xyDeterminant, (otherNormalX * normalZ - normalX * otherNormalZ) / xyDeterminant, 1.0)
            )
            : null;
      }
   }

   public static Plane fromPoints(Vec3d pointA, Vec3d pointB, Vec3d pointC) {
      Vec3d directionAB = pointB.subtract(pointA);
      Vec3d directionAC = pointC.subtract(pointA);
      return fromPointAndDirections(pointA, directionAB, directionAC);
   }

   public Vec3d getPoint() {
      return this.vec3d;
   }

   public Double intersectLine(Line line) {
      double planeOffset = this.vec3d.dotProduct(this.vec3d2);
      double directionDotNormal = line.direction.dotProduct(this.vec3d2);
      return MathHelper.approximatelyEquals(directionDotNormal, 0.0) ? null : (planeOffset - line.origin.dotProduct(this.vec3d2)) / directionDotNormal;
   }

   public Vec3d getNormal() {
      return this.vec3d2;
   }

   public Vec3d intersectWithLine(Line line) {
      Double parameter = this.intersectLine(line);
      return parameter != null ? line.getPointAlong(parameter) : null;
   }
}
