package dev.southside.module.impl.misc.hackerdetector.check.impl;

import dev.southside.module.impl.misc.hackerdetector.check.NormalCheck;
import dev.southside.module.impl.misc.hackerdetector.player.PlayerData;

import dev.southside.utils.MinecraftInstance;
import java.util.List;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ScaffoldPlacementCheck implements NormalCheck {
   private static final int SAMPLE_COUNT = 6;
   private static final int FLAG_COOLDOWN_TICKS = 60;
   private static final double REACH_DISTANCE = 4.0;

   public double expectedPlacementIntervalMillis(boolean useStandingThreshold, boolean sneaking, boolean previouslySneaking, float yaw) {
      if (!useStandingThreshold && sneaking && previouslySneaking) {
         double yawAdjustment = 110.0 * Math.abs(Math.cos(2.0 * Math.toRadians((double) yaw)));
         return 328.0 + yawAdjustment;
      }
      return 238.0;
   }

   public boolean isWithinReach(PlayerEntity player, BlockPos block) {
      Vec3d position = player.getPos();
      double deltaX = position.x - ((double) block.getX() + 0.5);
      double deltaY = position.y - ((double) block.getY() + 0.5);
      double deltaZ = position.z - ((double) block.getZ() + 0.5);
      return Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ) <= REACH_DISTANCE;
   }

   public int countSolidNeighbors(BlockPos position) {
      int count = 0;
      for (Direction direction : new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
         BlockPos neighbor = position.offset(direction);
         if (MinecraftInstance.client.world.getBlockState(neighbor).isSolidBlock(MinecraftInstance.client.world, neighbor)) {
            count++;
         }
      }
      return count;
   }

   public void analyzeTiming(PlayerData profile, int age) {
      if (age - profile.getLastScaffoldSpeedFlagTick() < FLAG_COOLDOWN_TICKS) {
         return;
      }
      List<Long> timestamps = profile.getPlacementTimestamps();
      List<Boolean> sneakingSamples = profile.getPlacementSneaking();
      if (timestamps.size() < 2) {
         return;
      }
      long standingSamples = sneakingSamples.stream().filter(sneaking -> !sneaking).count();
      boolean useStandingThreshold = standingSamples >= (long) (sneakingSamples.size() / 2);
      double totalInterval = 0.0;
      double totalExpectedInterval = 0.0;
      int intervals = 0;
      for (int index = 1; index < timestamps.size(); index++) {
         long interval = timestamps.get(index) - timestamps.get(index - 1);
         boolean sneaking = sneakingSamples.get(index);
         boolean previouslySneaking = sneakingSamples.get(index - 1);
         double expected = expectedPlacementIntervalMillis(useStandingThreshold, sneaking, previouslySneaking, profile.getPlayer().getYaw());
         totalInterval += (double) interval;
         totalExpectedInterval += expected;
         intervals++;
      }
      if (intervals == 0) {
         return;
      }
      double meanInterval = totalInterval / (double) intervals;
      double meanExpectedInterval = totalExpectedInterval / (double) intervals;
      if (meanInterval < meanExpectedInterval) {
         double shortfall = meanExpectedInterval - meanInterval;
         float violation = Math.min(5.0F, (float) (1.1 * shortfall / 50.0 + 1.0));
         profile.flagPlayer(violation, "Scaffold (Speed: " + String.format("%.0f", meanInterval)
            + "ms<" + String.format("%.0f", meanExpectedInterval) + "ms)");
         profile.setLastScaffoldSpeedFlagTick(age);
      }
   }

   @Override
   public void onUpdate(PlayerData profile) {
      PlayerEntity player = profile.getPlayer();
      int age = player.age;
      if (MinecraftInstance.client.world == null || !player.isAlive()) {
         return;
      }
      BlockPos belowPlayer = player.getBlockPos().down();
      BlockPos newTarget = null;
      for (Direction direction : new Direction[]{Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
         BlockPos candidate = direction == Direction.DOWN ? belowPlayer : belowPlayer.offset(direction);
         BlockState state = MinecraftInstance.client.world.getBlockState(candidate);
         if (state.isSolidBlock(MinecraftInstance.client.world, candidate) && player.getY() > (double) candidate.getY() && isWithinReach(player, candidate)) {
            int neighbors = countSolidNeighbors(candidate);
            if (neighbors == 1 && (profile.getTargetBlockPos() == null || !profile.getTargetBlockPos().equals(candidate))) {
               newTarget = candidate;
               break;
            }
         }
      }

      if (newTarget != null) {
         long now = System.currentTimeMillis();
         List<Long> timestamps = profile.getPlacementTimestamps();
         List<Boolean> sneakingSamples = profile.getPlacementSneaking();
         if (profile.getTargetBlockPos() != null) {
            profile.setLastTargetBlockY(profile.getTargetBlockPos().getY());
         }
         timestamps.add(now);
         sneakingSamples.add(player.isSneaking());
         profile.setTargetBlockPos(newTarget);
         if (timestamps.size() >= SAMPLE_COUNT) {
            analyzeTiming(profile, age);
            long lastTime = timestamps.getLast();
            boolean lastSneaking = sneakingSamples.getLast();
            timestamps.clear();
            sneakingSamples.clear();
            timestamps.add(lastTime);
            sneakingSamples.add(lastSneaking);
         }
      }

      if (!profile.getPlacementTimestamps().isEmpty()) {
         long lastTime = profile.getPlacementTimestamps().getLast();
         if (System.currentTimeMillis() - lastTime > 3000L) {
            profile.getPlacementTimestamps().clear();
            profile.getPlacementSneaking().clear();
            profile.setTargetBlockPos(null);
            profile.setLastTargetBlockY(-1);
         }
      }
   }
}
