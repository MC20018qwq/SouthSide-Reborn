package dev.southside.module.impl.misc.hackerdetector.check.impl;

import dev.southside.module.impl.misc.hackerdetector.check.NormalCheck;
import dev.southside.module.impl.misc.hackerdetector.player.PlayerData;

import dev.southside.utils.MinecraftInstance;
import net.minecraft.block.Blocks;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;

public class FastWebCheck implements NormalCheck {
   private static final double MAX_WEB_SPEED = 0.04;
   private static final int FLAG_COOLDOWN_TICKS = 20;

   @Override
   public void onUpdate(PlayerData profile) {
      PlayerEntity player = profile.getPlayer();
      int age = player.age;
      if (MinecraftInstance.client.world == null || !player.isAlive()) {
         return;
      }
      if (isInCobweb(player)) {
         double velocityX = player.getVelocity().x;
         double velocityZ = player.getVelocity().z;
         double speed = Math.sqrt(velocityX * velocityX + velocityZ * velocityZ);
         if (speed > MAX_WEB_SPEED) {
            profile.setFastWebCounter(profile.getFastWebCounter() + 1);
            if (profile.getFastWebCounter() >= 5) {
               if (age - profile.getLastFastWebFlagTick() > FLAG_COOLDOWN_TICKS) {
                  profile.flagPlayer(Math.min((float) (speed / MAX_WEB_SPEED), 5.0F), "FastWeb");
                  profile.setLastFastWebFlagTick(age);
               }
               profile.setFastWebCounter(0);
            }
         }
      } else if (profile.getFastWebCounter() > 0) {
         profile.setFastWebCounter(profile.getFastWebCounter() - 1);
      }
   }

   public boolean isInCobweb(PlayerEntity player) {
      BlockPos position = player.getBlockPos();
      for (int x = -1; x <= 1; x++) {
         for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
               if (MinecraftInstance.client.world.getBlockState(position.add(x, y, z)).getBlock() == Blocks.COBWEB) {
                  return true;
               }
            }
         }
      }
      return false;
   }
}
