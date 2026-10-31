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
   public final Vec3d vec3d;
   public final Vec3d vec3d2;

   public Vec3d intersectBox(Box box, Direction direction) {
      double d = getAxisComponent(this.vec3d, direction.getAxis());
      double d2 = getAxisComponent(this.vec3d2, direction.getAxis());
      Double doubleValue = this.solveParameter(getBoxFaceValue(box, direction), d, d2);
      if (doubleValue == null) {
         return null;
      } else {
         Vec3d vec3d = Vec3d.of(direction.getVector()).multiply(doubleValue);
         Vec3d vec3d2 = this.vec3d.add(this.vec3d2.normalize().multiply(doubleValue));
         return combineNonZero(vec3d, vec3d2);
      }
   }

   public static boolean isNotNull(Vec3d vec3d) {
      boolean flag;
      if (vec3d != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Vec3d getPointAt(double d) {
      return this.vec3d.add(this.vec3d2.multiply(d));
   }

   public Line.LineIntersection intersect(Line line) {
      double[] intersectionParameters = this.getIntersectionParameters(line);
      return intersectionParameters == null ? null : new Line.LineIntersection(this.getPointAt(intersectionParameters[0]), line.getPointAt(intersectionParameters[1]));
   }

   public static double deviationFromAverage(double d, double[] ds) {
      return Math.abs(ds[1] - d);
   }

   public Vec3d getPointAlong(double d) {
      return this.getPointAt(d);
   }

   public static double getBoxFaceValue(Box box, Direction direction) {
      return switch (direction) {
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
      return "Line(position=" + this.vec3d + ", direction=" + this.vec3d2 + ")";
   }

   public static double getParameter(double[] ds) {
      return ds[1];
   }

   public Line(Vec3d vec3d, Vec3d vec3d2) {
      this.vec3d = vec3d;
      this.vec3d2 = vec3d2;
   }

   public static boolean hasNonZeroDirection(double[] ds) {
      boolean flag;
      if (!MathHelper.approximatelyEquals(ds[1], 0.0)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public double projectParameter(Vec3d vec3d) {
      Vec3d vec3d2 = vec3d.subtract(this.vec3d);
      double[][] ds = new double[][]{{vec3d2.x, this.vec3d2.x}, {vec3d2.y, this.vec3d2.y}, {vec3d2.z, this.vec3d2.z}};
      List<double[]> dArrays = Arrays.stream(ds).filter(Line::hasNonZeroDirection).collect(Collectors.toList());
      double d = dArrays.stream().mapToDouble(Line::getParameter).average().orElse(0.0);
      double[] ds2 = dArrays.stream().min(Comparator.comparingDouble(var2 -> deviationFromAverage(d, var2))).orElse(dArrays.get(0));
      return ds2[0] / ds2[1];
   }

   public Vec3d intersectBoxNearest(Box box) {
      return Arrays.stream(Direction.values())
         .map(var2 -> this.intersectBox(box, var2))
         .filter(Line::isNotNull)
         .min(Comparator.comparingDouble(this::squaredDistanceTo))
         .orElse(null);
   }

   public static Line fromPoints(Vec3d vec3d, Vec3d vec3d2, boolean flag) {
      Vec3d vec3d3 = vec3d2.subtract(vec3d);
      Vec3d vec3d4;
      if (flag) {
         vec3d4 = vec3d3.normalize();
      } else {
         vec3d4 = vec3d3;
      }

      return new Line(vec3d, vec3d4);
   }

   public double[] getIntersectionParameters(Line line) {
      Double lineParameter = this.getLineParameter(line);
      Double lineParameter2 = line.getLineParameter(this);
      return lineParameter != null && lineParameter2 != null ? new double[]{lineParameter, lineParameter2} : null;
   }

   public static double getAxisComponent(Vec3d vec3d, Axis axis) {
      return axis.choose(vec3d.x, vec3d.y, vec3d.z);
   }

   public static Vec3d combineNonZero(Vec3d vec3d, Vec3d vec3d2) {
      double d;
      if (vec3d.x == 0.0) {
         d = vec3d2.x;
      } else {
         d = vec3d.x;
      }

      double d2;
      if (vec3d.y == 0.0) {
         d2 = vec3d2.y;
      } else {
         d2 = vec3d.y;
      }

      double d3;
      if (vec3d.z == 0.0) {
         d3 = vec3d2.z;
      } else {
         d3 = vec3d.z;
      }

      return new Vec3d(d, d2, d3);
   }

   public Double getLineParameter(Line line) {
      double d = line.vec3d.x;
      double d2 = line.vec3d.y;
      double d3 = line.vec3d.z;
      double d4 = line.vec3d2.x;
      double d5 = line.vec3d2.y;
      double d6 = line.vec3d2.z;
      double d7 = this.vec3d.x;
      double d8 = this.vec3d.y;
      double d9 = this.vec3d.z;
      double d10 = this.vec3d2.x;
      double d11 = this.vec3d2.y;
      double d12 = this.vec3d2.z;
      double d13 = (d5 * d5 + d4 * d4) * d12 * d12
         + (-2.0 * d5 * d6 * d11 - 2.0 * d4 * d6 * d10) * d12
         + (d6 * d6 + d4 * d4) * d11 * d11
         - 2.0 * d4 * d5 * d10 * d11
         + (d6 * d6 + d5 * d5) * d10 * d10;
      if (MathHelper.approximatelyEquals(d13, 0.0)) {
         return null;
      } else {
         double d14 = -(
               ((d5 * d5 + d4 * d4) * d12 - d5 * d6 * d11 - d4 * d6 * d10) * d9
                  + (-d5 * d6 * d12 + (d6 * d6 + d4 * d4) * d11 - d4 * d5 * d10) * d8
                  + (-d4 * d6 * d12 - d4 * d5 * d11 + (d6 * d6 + d5 * d5) * d10) * d7
                  + ((-d5 * d5 - d4 * d4) * d12 + d5 * d6 * d11 + d4 * d6 * d10) * d3
                  + (d5 * d6 * d12 + (-d6 * d6 - d4 * d4) * d11 + d4 * d5 * d10) * d2
                  + (d4 * d6 * d12 + d4 * d5 * d11 + (-d6 * d6 - d5 * d5) * d10) * d
            )
            / d13;
         return d14;
      }
   }

   public Vec3d projectOntoPlane(Vec3d vec3d) {
      Plane plane = new Plane(vec3d, this.vec3d2);
      Vec3d vec3d2 = plane.intersectWithLine(this);
      Vec3d vec3d3;
      if (vec3d2 != null) {
         vec3d3 = vec3d2;
      } else {
         vec3d3 = vec3d;
      }

      return vec3d3;
   }

   public Double solveParameter(double d, double d2, double d3) {
      if (MathHelper.approximatelyEquals(d3, 0.0)) {
         return null;
      } else {
         double d4 = (d - d2) / d3;
         Double doubleValue;
         if (d4 > 0.0) {
            doubleValue = d4;
         } else {
            doubleValue = null;
         }

         return doubleValue;
      }
   }

   public double squaredDistanceTo(Vec3d vec3d) {
      return this.vec3d.squaredDistanceTo(vec3d);
   }

   public double fn$k(Vec3d vec3d) {
      return this.projectOntoPlane(vec3d).squaredDistanceTo(vec3d);
   }

   public static class LineIntersection {
      public final Vec3d firstPoint;
      public final Vec3d secondPoint;

      public LineIntersection(Vec3d vec3d, Vec3d vec3d2) {
         this.firstPoint = vec3d;
         this.secondPoint = vec3d2;
      }
   }
}
