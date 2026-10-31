package dev.southside.detector;

import java.util.LinkedList;
import net.minecraft.entity.player.PlayerEntity;

public class ScaffoldRotationCheck implements PlayerCheck {
   public static final double rotationDeltaThreshold = 35.0;
   public static final double rotationSumThreshold = 360.0;
   public static final double rotationVarianceThreshold = 70.0;
   public static final double largeDeltaThreshold = 20.0;
   public static final int yawHistorySize = 10;
   public static final int sampleCooldownTicks = 40;
   public static boolean enabled = true;

   public boolean hasActiveSample(HackerProfile hackerProfile) {
      boolean flag;
      if (hackerProfile.getTargetBlockPos() != null && !hackerProfile.getEventTimestamps().isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void checkPlayer(HackerProfile hackerProfile) {
      PlayerEntity player = hackerProfile.getPlayer();
      int age = player.age;
      float yaw = player.getYaw();
      LinkedList yawHistory = hackerProfile.getYawHistory();
      yawHistory.addLast(yaw);
      if (yawHistory.size() > 10) {
         yawHistory.removeFirst();
      }

      if (this.hasActiveSample(hackerProfile)) {
         if (yawHistory.size() >= 4) {
            if (age - hackerProfile.getLastTowerFlagTick() >= 40 || age - hackerProfile.getScaffoldSampleTick() >= 40) {
               double[] ds = new double[yawHistory.size() - 1];

               for (int i = 0; i < ds.length; i++) {
                  ds[i] = wrapDegrees((double)((Float)yawHistory.get(i + 1) - (Float)yawHistory.get(i)));
               }

               boolean flag = false;

               for (int j = Math.max(0, ds.length - 2); j < ds.length; j++) {
                  if (Math.abs(ds[j]) > 35.0) {
                     flag = true;
                     break;
                  }
               }

               if (flag) {
                  hackerProfile.setRotationSnapCounter(hackerProfile.getRotationSnapCounter() + 1);
                  if (hackerProfile.getRotationSnapCounter() >= 3) {
                     hackerProfile.flagPlayer(3.0F, "Scaffold (Rotation Snap)");
                     hackerProfile.setRotationSnapCounter(0);
                  }
               } else if (hackerProfile.getRotationSnapCounter() > 0) {
                  hackerProfile.setRotationSnapCounter(hackerProfile.getRotationSnapCounter() - 1);
               }

               double d = 0.0;

               for (double d2 : ds) {
                  d += Math.abs(d2);
               }

               if (d > 360.0) {
                  hackerProfile.setRotationSumFlags(hackerProfile.getRotationSumFlags() + 1);
                  if (hackerProfile.getRotationSumFlags() >= 2) {
                     hackerProfile.flagPlayer(2.0F, "Scaffold (Rotation Sum)");
                     hackerProfile.setRotationSumFlags(0);
                  }
               } else if (hackerProfile.getRotationSumFlags() > 0) {
                  hackerProfile.setRotationSumFlags(hackerProfile.getRotationSumFlags() - 1);
               }

               double length = d / (double)ds.length;
               double d3 = 0.0;

               for (double d4 : ds) {
                  double d5 = Math.abs(d4) - length;
                  d3 += d5 * d5;
               }

               double length2 = d3 / (double)ds.length;
               if (length2 > 70.0) {
                  hackerProfile.setRotationVarianceFlags(hackerProfile.getRotationVarianceFlags() + 1);
                  if (hackerProfile.getRotationVarianceFlags() >= 3) {
                     hackerProfile.flagPlayer(1.5F, "Scaffold (Rotation Variance)");
                     hackerProfile.setRotationVarianceFlags(0);
                  }
               } else if (hackerProfile.getRotationVarianceFlags() > 0) {
                  hackerProfile.setRotationVarianceFlags(hackerProfile.getRotationVarianceFlags() - 1);
               }

               int n = 0;

               for (double d6 : ds) {
                  if (Math.abs(d6) > 20.0) {
                     n++;
                  }
               }

               if (n > 4) {
                  hackerProfile.setRotationSwitchCounter(hackerProfile.getRotationSwitchCounter() + 1);
                  if (hackerProfile.getRotationSwitchCounter() >= 2) {
                     hackerProfile.flagPlayer(1.5F, "Scaffold (Rotation Switch)");
                     hackerProfile.setRotationSwitchCounter(0);
                  }
               } else if (hackerProfile.getRotationSwitchCounter() > 0) {
                  hackerProfile.setRotationSwitchCounter(hackerProfile.getRotationSwitchCounter() - 1);
               }
            }
         }
      }
   }

   public static void setCheckEnabled(boolean flag) {
      enabled = flag;
   }

   public static double wrapDegrees(double d) {
      double d2 = d % 360.0;
      if (d2 > 180.0) {
         d2 -= 360.0;
      }

      if (d2 < -180.0) {
         d2 += 360.0;
      }

      return d2;
   }
}
