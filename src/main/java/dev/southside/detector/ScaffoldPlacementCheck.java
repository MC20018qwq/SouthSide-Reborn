package dev.southside.detector;

import dev.southside.util.MinecraftInstance;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ScaffoldPlacementCheck implements PlayerCheck {
   public static final int INT_VALUE = 6;
   public static final double DOUBLE_VALUE = 238.0;
   public static final double DOUBLE_VALUE2 = 138.0;
   public static final double DOUBLE_VALUE3 = 90.0;
   public static final double DOUBLE_VALUE4 = 110.0;
   public static final int sampleCooldownTicks = 60;
   public static final double reachDistance = 4.0;

   public double computeYawWeight(boolean flag, boolean flag2, boolean flag3, float f) {
      if (!flag && flag2 && flag3) {
         double d = 110.0 * Math.abs(Math.cos(2.0 * Math.toRadians((double)f)));
         return 328.0 + d;
      } else {
         return 238.0;
      }
   }

   public boolean isWithinReach(PlayerEntity playerEntity, BlockPos blockPos) {
      Vec3d pos = playerEntity.getPos();
      double d = pos.x - ((double)blockPos.getX() + 0.5);
      double d2 = pos.y - ((double)blockPos.getY() + 0.5);
      double d3 = pos.z - ((double)blockPos.getZ() + 0.5);
      boolean flag;
      if (Math.sqrt(d * d + d2 * d2 + d3 * d3) <= 4.0) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public int countSolidNeighbors(BlockPos blockPos) {
      int n = 0;

      for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
         BlockPos blockPos2 = blockPos.offset(direction);
         if (MinecraftInstance.client.world.getBlockState(blockPos2).isSolidBlock(MinecraftInstance.client.world, blockPos2)) {
            n++;
         }
      }

      return n;
   }

   public void analyzeTiming(HackerProfile hackerProfile, int n) {
      if (n - hackerProfile.getScaffoldSampleTick() >= 60) {
         List eventTimestamps = hackerProfile.getEventTimestamps();
         List<Boolean> booleans = hackerProfile.getEventFlags();
         if (eventTimestamps.size() >= 2) {
            long l = booleans.stream().filter(ScaffoldPlacementCheck::countSolidNeighbors).count();
            boolean flag;
            if (l >= (long)(booleans.size() / 2)) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag2 = flag;
            double d = 0.0;
            double d2 = 0.0;
            int n2 = 0;

            for (int i = 1; i < eventTimestamps.size(); i++) {
               long l2 = (Long)eventTimestamps.get(i) - (Long)eventTimestamps.get(i - 1);
               boolean flag3 = booleans.get(i);
               boolean flag4 = booleans.get(i - 1);
               double d3 = this.computeYawWeight(flag2, flag3, flag4, hackerProfile.getPlayer().getYaw());
               d += (double)l2;
               d2 += d3;
               n2++;
            }

            if (n2 != 0) {
               double d4 = d / (double)n2;
               double d5 = d2 / (double)n2;
               if (d4 < d5) {
                  double d6 = d5 - d4;
                  float f = Math.min(5.0F, (float)(1.1 * d6 / 50.0 + 1.0));
                  hackerProfile.flagPlayer(f, "Scaffold (Speed: " + String.format("%.0f", d4) + "ms<" + String.format("%.0f", d5) + "ms)");
                  hackerProfile.setLastScaffoldSpeedFlagTick(n);
               }
            }
         }
      }
   }

   @Override
   public void checkPlayer(HackerProfile hackerProfile) {
      PlayerEntity player = hackerProfile.getPlayer();
      int age = player.age;
      if (MinecraftInstance.client.world != null && player.isAlive()) {
         BlockPos blockPos = player.getBlockPos();
         BlockPos blockPos2 = blockPos.down();
         boolean flag = false;
         BlockPos blockPos3 = null;

         for (Direction direction : new Direction[]{Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            BlockPos blockPos4;
            if (direction == Direction.DOWN) {
               blockPos4 = blockPos2;
            } else {
               blockPos4 = blockPos2.offset(direction);
            }

            BlockState blockState = MinecraftInstance.client.world.getBlockState(blockPos4);
            if (blockState.isSolidBlock(MinecraftInstance.client.world, blockPos4) && player.getY() > (double)blockPos4.getY() && this.isWithinReach(player, blockPos4)) {
               int n = this.countSolidNeighbors(blockPos4);
               if (n == 1 && (hackerProfile.getTargetBlockPos() == null || !hackerProfile.getTargetBlockPos().equals(blockPos4))) {
                  flag = true;
                  blockPos3 = blockPos4;
                  break;
               }
            }
         }

         if (flag) {
            long l = System.currentTimeMillis();
            List eventTimestamps = hackerProfile.getEventTimestamps();
            List eventFlags = hackerProfile.getEventFlags();
            if (hackerProfile.getTargetBlockPos() != null) {
               hackerProfile.setLastTargetBlockY(hackerProfile.getTargetBlockPos().getY());
            }

            eventTimestamps.add(l);
            eventFlags.add(player.isSneaking());
            hackerProfile.setTargetBlockPos(blockPos3);
            if (eventTimestamps.size() >= 6) {
               this.analyzeTiming(hackerProfile, age);
               long l2 = (Long)eventTimestamps.get(eventTimestamps.size() - 1);
               boolean flag2 = (Boolean)eventFlags.get(eventFlags.size() - 1);
               eventTimestamps.clear();
               eventFlags.clear();
               eventTimestamps.add(l2);
               eventFlags.add(flag2);
            }
         }

         if (!hackerProfile.getEventTimestamps().isEmpty()) {
            long l3 = (Long)hackerProfile.getEventTimestamps().get(hackerProfile.getEventTimestamps().size() - 1);
            if (System.currentTimeMillis() - l3 > 3000L) {
               hackerProfile.getEventTimestamps().clear();
               hackerProfile.getEventFlags().clear();
               hackerProfile.setTargetBlockPos(null);
               hackerProfile.setLastTargetBlockY(-1);
            }
         }
      }
   }

   public static boolean countSolidNeighbors(Boolean booleanValue) {
      boolean flag;
      if (!booleanValue) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }
}
