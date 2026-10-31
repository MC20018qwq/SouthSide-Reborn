package dev.southside.detector;

import dev.southside.util.MinecraftInstance;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public class FastWebCheck implements PlayerCheck {
   public static final double maxWebSpeed = 0.04;
   public static final int flagCooldownTicks = 20;

   @Override
   public void checkPlayer(HackerProfile hackerProfile) {
      PlayerEntity player = hackerProfile.getPlayer();
      int age = player.age;
      if (MinecraftInstance.client.world != null && player.isAlive()) {
         boolean flag = this.isInCobweb(player);
         if (flag) {
            double d = player.getVelocity().x;
            double d2 = player.getVelocity().z;
            double d3 = Math.sqrt(d * d + d2 * d2);
            if (d3 > 0.04) {
               hackerProfile.setFastWebCounter(hackerProfile.getFastWebCounter() + 1);
               if (hackerProfile.getFastWebCounter() >= 5) {
                  boolean flag2;
                  if (age - hackerProfile.getLastFastWebFlagAge() > 20) {
                     flag2 = true;
                  } else {
                     flag2 = false;
                  }

                  if (flag2) {
                     float f = Math.min((float)(d3 / 0.04), 5.0F);
                     hackerProfile.flagPlayer(f, "FastWeb");
                     hackerProfile.setLastFastWebFlagTick(age);
                  }

                  hackerProfile.setFastWebCounter(0);
               }
            }
         } else if (hackerProfile.getFastWebCounter() > 0) {
            hackerProfile.setFastWebCounter(hackerProfile.getFastWebCounter() - 1);
         }
      }
   }

   public boolean isInCobweb(PlayerEntity playerEntity) {
      BlockPos blockPos = playerEntity.getBlockPos();

      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
               if (MinecraftInstance.client.world.getBlockState(blockPos.add(i, j, k)).getBlock() == Blocks.COBWEB) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
