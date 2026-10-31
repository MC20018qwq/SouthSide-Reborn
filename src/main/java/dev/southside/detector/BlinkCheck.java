package dev.southside.detector;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public class BlinkCheck implements PlayerCheck {
   public static final double stillDistance = 0.01;
   public static final int blinkThreshold = 5;
   public static final double teleportDistance = 1.5;
   public static final int flagCooldownTicks = 30;

   @Override
   public void checkPlayer(HackerProfile hackerProfile) {
      PlayerEntity player = hackerProfile.getPlayer();
      int age = player.age;
      Vec3d pos = player.getPos();
      Vec3d lastPosition = hackerProfile.getLastPosition();
      if (lastPosition == null) {
         hackerProfile.setLastPosition(pos);
      } else {
         double d = pos.x - lastPosition.x;
         double d2 = pos.z - lastPosition.z;
         double d3 = Math.sqrt(d * d + d2 * d2);
         if (d3 < 0.01 && player.isAlive() && !player.hasVehicle()) {
            hackerProfile.setBlinkCounter(hackerProfile.getBlinkCounter() + 1);
         } else if (hackerProfile.getBlinkCounter() >= 5) {
            if (d3 > 1.5 && age - hackerProfile.getLastBlinkTick() > 30) {
               float f = Math.min((float)hackerProfile.getBlinkCounter() / 10.0F, 3.0F);
               float f2 = Math.min((float)(d3 / 1.5), 3.0F);
               float f3 = 1.0F + f + f2;
               hackerProfile.flagPlayer(f3, "Blink");
               hackerProfile.setLastBlinkTick(age);
               hackerProfile.setStutterCounter(0);
            }

            hackerProfile.setBlinkCounter(0);
         } else {
            if (hackerProfile.getBlinkCounter() >= 2 && d3 > 0.5) {
               hackerProfile.setStutterCounter(hackerProfile.getStutterCounter() + 1);
               if (hackerProfile.getStutterCounter() >= 4 && age - hackerProfile.getLastBlinkTick() > 30) {
                  hackerProfile.flagPlayer(2.0F, "Blink (Stutter)");
                  hackerProfile.setLastBlinkTick(age);
                  hackerProfile.setStutterCounter(0);
               }
            } else if (d3 > 0.01 && hackerProfile.getStutterCounter() > 0) {
               hackerProfile.setStutterCounter(hackerProfile.getStutterCounter() - 1);
            }

            hackerProfile.setBlinkCounter(0);
         }

         hackerProfile.setLastPosition(pos);
      }
   }
}
