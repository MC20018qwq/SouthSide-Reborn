package dev.southside.data;

import dev.southside.util.math.Plane;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;

public class Line {
   public final Vec3d origin;
   public final Vec3d direction;

   public Vec3d intersectBox(Box box, Direction face) {
      double originComponent = getAxisComponent(this.origin, face.getAxis());
      double directionComponent = getAxisComponent(this.direction, face.getAxis());
      Double parameter = this.solveParameter(getBoxFaceValue(box, face), originComponent, directionComponent);
      if (parameter == null) {
         return null;
      } else {
         Vec3d faceVector = Vec3d.of(face.getVector()).multiply(parameter);
         Vec3d pointOnNormalizedDirection = this.origin.add(this.direction.normalize().multiply(parameter));
         return combineNonZero(faceVector, pointOnNormalizedDirection);
      }
   }

   public static boolean isNotNull(Vec3d point) {
      return point != null;
   }

   public Vec3d getPointAt(double parameter) {
      return this.origin.add(this.direction.multiply(parameter));
   }

   public Line.LineIntersection intersect(Line other) {
      double[] intersectionParameters = this.getIntersectionParameters(other);
      return intersectionParameters == null ? null : new Line.LineIntersection(this.getPointAt(intersectionParameters[0]), other.getPointAt(intersectionParameters[1]));
   }

   public static double deviationFromAverage(double averageDirectionComponent, double[] axisPair) {
      return Math.abs(axisPair[1] - averageDirectionComponent);
   }

   public Vec3d getPointAlong(double parameter) {
      return this.getPointAt(parameter);
   }

   public static double getBoxFaceValue(Box box, Direction face) {
      return switch (face) {
         case DOWN -> box.minY;
         case UP -> box.maxY;
         case NORTH -> box.minZ;
         case SOUTH -> box.maxZ;
         case WEST -> box.minX;
         case EAST -> box.maxX;
      };
   }

   @Override
   public String toString() {
      return "Line(position=" + this.origin + ", direction=" + this.direction + ")";
   }

   public static double getDirectionComponent(double[] axisPair) {
      return axisPair[1];
   }

   public Line(Vec3d origin, Vec3d direction) {
      this.origin = origin;
      this.direction = direction;
   }

   public static boolean hasNonZeroDirection(double[] axisPair) {
      return !MathHelper.approximatelyEquals(axisPair[1], 0.0);
   }

   public double projectParameter(Vec3d point) {
      Vec3d offset = point.subtract(this.origin);
      double[][] axisPairs = new double[][]{{offset.x, this.direction.x}, {offset.y, this.direction.y}, {offset.z, this.direction.z}};
      List<double[]> usableAxisPairs = Arrays.stream(axisPairs).filter(Line::hasNonZeroDirection).collect(Collectors.toList());
      double averageDirectionComponent = usableAxisPairs.stream().mapToDouble(Line::getDirectionComponent).average().orElse(0.0);
      double[] selectedAxisPair = usableAxisPairs.stream().min(Comparator.comparingDouble(axisPair -> deviationFromAverage(averageDirectionComponent, axisPair))).orElse(usableAxisPairs.get(0));
      return selectedAxisPair[0] / selectedAxisPair[1];
   }

   public Vec3d intersectBoxNearest(Box box) {
      return Arrays.stream(Direction.values())
         .map(face -> this.intersectBox(box, face))
         .filter(Line::isNotNull)
         .min(Comparator.comparingDouble(this::squaredDistanceToOrigin))
         .orElse(null);
   }

   public static Line fromPoints(Vec3d start, Vec3d end, boolean normalizeDirection) {
      Vec3d delta = end.subtract(start);
      Vec3d direction = normalizeDirection ? delta.normalize() : delta;

      return new Line(start, direction);
   }

   public double[] getIntersectionParameters(Line other) {
      Double thisParameter = this.getLineParameter(other);
      Double otherParameter = other.getLineParameter(this);
      return thisParameter != null && otherParameter != null ? new double[]{thisParameter, otherParameter} : null;
   }

   public static double getAxisComponent(Vec3d vector, Axis axis) {
      return axis.choose(vector.x, vector.y, vector.z);
   }

   public static Vec3d combineNonZero(Vec3d primary, Vec3d fallback) {
      double x = primary.x == 0.0 ? fallback.x : primary.x;

      double y = primary.y == 0.0 ? fallback.y : primary.y;

      double z = primary.z == 0.0 ? fallback.z : primary.z;

      return new Vec3d(x, y, z);
   }

   public Double getLineParameter(Line other) {
      double otherOriginX = other.origin.x;
      double otherOriginY = other.origin.y;
      double otherOriginZ = other.origin.z;
      double otherDirectionX = other.direction.x;
      double otherDirectionY = other.direction.y;
      double otherDirectionZ = other.direction.z;
      double originX = this.origin.x;
      double originY = this.origin.y;
      double originZ = this.origin.z;
      double directionX = this.direction.x;
      double directionY = this.direction.y;
      double directionZ = this.direction.z;
      double denominator = (otherDirectionY * otherDirectionY + otherDirectionX * otherDirectionX) * directionZ * directionZ
         + (-2.0 * otherDirectionY * otherDirectionZ * directionY - 2.0 * otherDirectionX * otherDirectionZ * directionX) * directionZ
         + (otherDirectionZ * otherDirectionZ + otherDirectionX * otherDirectionX) * directionY * directionY
         - 2.0 * otherDirectionX * otherDirectionY * directionX * directionY
         + (otherDirectionZ * otherDirectionZ + otherDirectionY * otherDirectionY) * directionX * directionX;
      if (MathHelper.approximatelyEquals(denominator, 0.0)) {
         return null;
      } else {
         double parameter = -(
               ((otherDirectionY * otherDirectionY + otherDirectionX * otherDirectionX) * directionZ - otherDirectionY * otherDirectionZ * directionY - otherDirectionX * otherDirectionZ * directionX) * originZ
                  + (-otherDirectionY * otherDirectionZ * directionZ + (otherDirectionZ * otherDirectionZ + otherDirectionX * otherDirectionX) * directionY - otherDirectionX * otherDirectionY * directionX) * originY
                  + (-otherDirectionX * otherDirectionZ * directionZ - otherDirectionX * otherDirectionY * directionY + (otherDirectionZ * otherDirectionZ + otherDirectionY * otherDirectionY) * directionX) * originX
                  + ((-otherDirectionY * otherDirectionY - otherDirectionX * otherDirectionX) * directionZ + otherDirectionY * otherDirectionZ * directionY + otherDirectionX * otherDirectionZ * directionX) * otherOriginZ
                  + (otherDirectionY * otherDirectionZ * directionZ + (-otherDirectionZ * otherDirectionZ - otherDirectionX * otherDirectionX) * directionY + otherDirectionX * otherDirectionY * directionX) * otherOriginY
                  + (otherDirectionX * otherDirectionZ * directionZ + otherDirectionX * otherDirectionY * directionY + (-otherDirectionZ * otherDirectionZ - otherDirectionY * otherDirectionY) * directionX) * otherOriginX
            )
            / denominator;
         return parameter;
      }
   }

   public Vec3d projectPoint(Vec3d point) {
      Plane perpendicularPlane = new Plane(point, this.direction);
      Vec3d projection = perpendicularPlane.intersectWithLine(this);
      return projection != null ? projection : point;
   }

   public Double solveParameter(double planeCoordinate, double originComponent, double directionComponent) {
      if (MathHelper.approximatelyEquals(directionComponent, 0.0)) {
         return null;
      } else {
         double parameter = (planeCoordinate - originComponent) / directionComponent;
         Double positiveParameter;
         if (parameter > 0.0) {
            positiveParameter = parameter;
         } else {
            positiveParameter = null;
         }

         return positiveParameter;
      }
   }

   public double squaredDistanceToOrigin(Vec3d point) {
      return this.origin.squaredDistanceTo(point);
   }

   public double squaredDistanceToLine(Vec3d point) {
      return this.projectPoint(point).squaredDistanceTo(point);
   }

   public static class LineIntersection {
      public final Vec3d firstPoint;
      public final Vec3d secondPoint;

      public LineIntersection(Vec3d firstPoint, Vec3d secondPoint) {
         this.firstPoint = firstPoint;
         this.secondPoint = secondPoint;
      }
   }
}
