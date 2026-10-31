package dev.southside.util.math;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class BlockVec {
   public double x;
   public double y;
   public double z;

   public BlockVec subtract(BlockVec blockVec) {
      return new BlockVec(blockVec.x - this.x, blockVec.y - this.y, 116002004835780L, blockVec.z - this.z);
   }

   public double distanceSquared(BlockVec blockVec) {
      double d = blockVec.x - this.x;
      double d2 = blockVec.y - this.y;
      double d3 = blockVec.z - this.z;
      return d * d + d2 * d2 + d3 * d3;
   }

   public BlockVec(double d, double d2, long l, double d3) {
      if (d == -0.0) {
         d = 0.0;
      }

      if (d2 == -0.0) {
         d2 = 0.0;
      }

      if (d3 == -0.0) {
         d3 = 0.0;
      }

      this.x = d;
      this.y = d2;
      this.z = d3;
   }

   public BlockVec add(long l, double d, double d2, double d3) {
      return new BlockVec(this.x + d, this.y + d2, 53149070439408L, this.z + d3);
   }

   public double dot(BlockVec blockVec) {
      return this.x * blockVec.x + this.y * blockVec.y + this.z * blockVec.z;
   }

   public BlockVec intersectYPlane(BlockVec blockVec, double d) {
      double d2 = blockVec.x - this.x;
      double d3 = blockVec.y - this.y;
      double d4 = blockVec.z - this.z;
      if (d3 * d3 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - this.y) / d3;
         return d5 >= 0.0 && d5 <= 1.0 ? new BlockVec(this.x + d2 * d5, this.y + d3 * d5, 79424754167890L, this.z + d4 * d5) : null;
      }
   }

   public double length() {
      return (double)((float)Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z));
   }

   public BlockVec intersectZPlane(BlockVec blockVec, double d) {
      double d2 = blockVec.x - this.x;
      double d3 = blockVec.y - this.y;
      double d4 = blockVec.z - this.z;
      if (d4 * d4 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - this.z) / d4;
         return d5 >= 0.0 && d5 <= 1.0 ? new BlockVec(this.x + d2 * d5, this.y + d3 * d5, 10627907600493L, this.z + d4 * d5) : null;
      }
   }

   public void set(Vec3d vec3d) {
      this.x = vec3d.getX();
      this.y = vec3d.getY();
      this.z = vec3d.getZ();
   }

   public BlockVec addVec(BlockVec blockVec) {
      return this.add(46254884420315L, blockVec.x, blockVec.y, blockVec.z);
   }

   public BlockVec multiply(double d, double d2, double d3) {
      return new BlockVec(this.x * d, this.y * d2, 106527839084666L, this.z * d3);
   }

   @Override
   public String toString() {
      double d = this.z;
      double d2 = this.y;
      double d3 = this.x;
      return "(" + d3 + ", " + d2 + ", " + d + ")";
   }

   public BlockVec subtract(long l, double d, double d2, double d3) {
      return this.add(35559193216848L, -d, -d2, -d3);
   }

   public BlockVec intersectXPlane(BlockVec blockVec, double d) {
      double d2 = blockVec.x - this.x;
      double d3 = blockVec.y - this.y;
      double d4 = blockVec.z - this.z;
      if (d2 * d2 < 1.0E-7F) {
         return null;
      } else {
         double d5 = (d - this.x) / d2;
         return d5 >= 0.0 && d5 <= 1.0 ? new BlockVec(this.x + d2 * d5, this.y + d3 * d5, 86555375892037L, this.z + d4 * d5) : null;
      }
   }

   public BlockVec length(BlockVec blockVec) {
      return new BlockVec(this.y * blockVec.z - this.z * blockVec.y, this.z * blockVec.x - this.x * blockVec.z, 112268411490460L, this.x * blockVec.y - this.y * blockVec.x);
   }

   public static BlockVec fromBlockPos(BlockPos blockPos) {
      return new BlockVec((double)blockPos.getX(), (double)blockPos.getY(), 40919850451003L, (double)blockPos.getZ());
   }

   public BlockVec flattenY() {
      return new BlockVec(this.x, 0.0, 9505591987848L, this.z);
   }

   public BlockVec negate(BlockVec blockVec) {
      return this.subtract(79172649208789L, blockVec.x, blockVec.y, blockVec.z);
   }

   public BlockVec scale(double d) {
      return this.multiply(d, d, d);
   }
}
