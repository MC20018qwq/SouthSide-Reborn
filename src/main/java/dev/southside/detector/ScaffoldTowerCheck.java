package dev.southside.detector;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class ScaffoldTowerCheck implements PlayerCheck {
   public static final int towerCooldownTicks = 50;
   public static final int INT_VALUE2 = 40;
   public static final int towerFlagThreshold = 18;
   public static final double moveSpeedThreshold = 0.05;
   public static final double jumpVelocityThreshold = 0.2;

   @Override
   public void checkPlayer(HackerProfile hackerProfile) {
      PlayerEntity player = hackerProfile.getPlayer();
      int age = player.age;
      if (hackerProfile.getTargetBlockPos() != null) {
         if (!hackerProfile.getEventTimestamps().isEmpty()) {
            if (hackerProfile.getLastTargetBlockY() != -1) {
               int y = hackerProfile.getTargetBlockPos().getY();
               if (y > hackerProfile.getLastTargetBlockY()) {
                  hackerProfile.setLastTowerTick(age);
               }
            }

            Vec3d velocity = player.getVelocity();
            double d = Math.sqrt(velocity.x * velocity.x + velocity.z * velocity.z);
            boolean flag;
            if (d > 0.05) {
               flag = true;
            } else {
               flag = false;
            }

            boolean flag2;
            if (!player.isOnGround() && velocity.y > 0.2) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            boolean flag3;
            if (age - hackerProfile.getLastTowerTick() > 50) {
               flag3 = true;
            } else {
               flag3 = false;
            }

            if (flag && flag2 && flag3) {
               int n = hackerProfile.getTowerJumpCount() + 1;
               hackerProfile.setTowerJumpCount(n);
               if (n >= 3 && age - hackerProfile.getLastTowerFlagTick() > 40) {
                  hackerProfile.flagPlayer(4.0F, "Scaffold (Jumping)");
                  hackerProfile.setLastTowerFlagTick(age);
                  hackerProfile.setTowerJumpCount(0);
               }
            } else {
               int n2 = hackerProfile.getTowerFlags() + 1;
               hackerProfile.setTowerFlags(n2);
               if (n2 >= 18) {
                  if (hackerProfile.getTowerJumpCount() > 0) {
                     hackerProfile.setTowerJumpCount(hackerProfile.getTowerJumpCount() - 1);
                  }

                  hackerProfile.setTowerFlags(0);
               }
            }
         }
      }
   }
}
