package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.BlockBreaker;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.combat.TargetFilter;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class FeetCity extends Module {
   public final Slider range = new Slider("Range", 4.0, 2.5, 6.0, 0.1);
   public final Dropdown mode = new Dropdown("Mode", "Legit", "Legit", "ThroughWall");
   public final Switch autoTool = new Switch("Auto Tool", true);
   public final Switch swing = new Switch("Swing", true);
   public final Slider extraDelayMs = new Slider("Extra Delay (ms)", 0.0, 0.0, 500.0, 5.0);
   private int previousSlot = -1;
   private final BlockBreaker blockBreaker = new BlockBreaker();

   public FeetCity() {
      super(Category.Combat, "FeetCity", "挖掘敌人脚下的方块");
   }

   @Override
   public void onDisable() {
      this.stopBreaking();
      super.onDisable();
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() == Stage.POST
         || MinecraftClient.getInstance() == null
         || MinecraftClient.getInstance().player == null
         || MinecraftClient.getInstance().world == null) {
         return;
      }
      this.blockBreaker.tickBreaking();
      FeetTarget target = this.findTarget();
      if (target == null) {
         this.stopBreaking();
         return;
      }
      if (!this.mode.options[this.mode.getValue()].equalsIgnoreCase("ThroughWall") && !this.canSeeBlock(target.blockPos())) {
         this.stopBreaking();
         return;
      }
      if (!this.isWithinRange(target.blockPos())) {
         this.stopBreaking();
         return;
      }
      this.breakTargetBlock(target.blockPos());
   }

   public FeetTarget findTarget() {
      if (minecraftClient.world == null || minecraftClient.player == null) {
         return null;
      }
      PlayerEntity closestPlayer = null;
      BlockPos closestBlock = null;
      double closestDistanceSquared = Double.MAX_VALUE;
      for (PlayerEntity candidate : minecraftClient.world.getPlayers()) {
         if (candidate == minecraftClient.player || candidate == null || !candidate.isAlive() || candidate.isSpectator()
            || !TargetFilter.isValidTarget(candidate)) {
            continue;
         }
         BlockPos feetBlock = this.getFeetBlock(candidate);
         if (feetBlock == null) {
            continue;
         }
         double distanceSquared = minecraftClient.player.getPos().squaredDistanceTo(Vec3d.ofCenter(feetBlock));
         double maxRange = this.range.getValue().doubleValue();
         if (!(distanceSquared > maxRange * maxRange) && (closestPlayer == null || distanceSquared < closestDistanceSquared)) {
            closestPlayer = candidate;
            closestBlock = feetBlock;
            closestDistanceSquared = distanceSquared;
         }
      }
      return closestPlayer != null && closestBlock != null ? new FeetTarget(closestPlayer, closestBlock) : null;
   }

   public BlockPos getFeetBlock(PlayerEntity player) {
      if (minecraftClient.world == null) {
         return null;
      }
      BlockPos feetBlock = BlockPos.ofFloored(player.getX(), player.getY() - 0.2, player.getZ());
      if (this.isBreakableBlock(feetBlock)) {
         return feetBlock;
      }
      BlockPos blockBelow = feetBlock.down();
      return this.isBreakableBlock(blockBelow) ? blockBelow : null;
   }

   public boolean isBreakableBlock(BlockPos pos) {
      if (minecraftClient.world == null) {
         return false;
      }
      BlockState state = minecraftClient.world.getBlockState(pos);
      return !state.isAir() && state.getHardness(minecraftClient.world, pos) >= 0.0F;
   }

   public boolean isWithinRange(BlockPos pos) {
      if (minecraftClient.player == null) {
         return false;
      }
      double distanceSquared = minecraftClient.player.getPos().squaredDistanceTo(Vec3d.ofCenter(pos));
      double maxRange = this.range.getValue().doubleValue();
      return distanceSquared <= maxRange * maxRange;
   }

   public boolean canSeeBlock(BlockPos pos) {
      if (minecraftClient.player == null || minecraftClient.world == null) {
         return false;
      }
      Vec3d eyePos = minecraftClient.player.getEyePos();
      BlockHitResult hit = minecraftClient.world.raycast(
         new RaycastContext(eyePos, Vec3d.ofCenter(pos), ShapeType.COLLIDER, FluidHandling.NONE, minecraftClient.player)
      );
      return hit.getType() == Type.MISS || hit.getType() == Type.BLOCK && hit.getBlockPos().equals(pos);
   }

   public Direction getHitSide(BlockPos pos) {
      if (minecraftClient.player == null) {
         return null;
      }
      if (minecraftClient.player.raycast(5.0, minecraftClient.getRenderTickCounter().getTickDelta(false), false) instanceof BlockHitResult hit
         && hit.getBlockPos().equals(pos)) {
         return hit.getSide();
      }
      Vec3d eyePos = minecraftClient.player.getEyePos();
      Vec3d delta = Vec3d.ofCenter(pos).subtract(eyePos);
      return Direction.getFacing(delta.x, delta.y, delta.z).getOpposite();
   }

   public void breakTargetBlock(BlockPos pos) {
      if (minecraftClient.world == null || minecraftClient.interactionManager == null || minecraftClient.player == null) {
         return;
      }
      BlockState state = minecraftClient.world.getBlockState(pos);
      if (state.isAir() || state.getHardness(minecraftClient.world, pos) < 0.0F) {
         this.stopBreaking();
         return;
      }
      this.switchToBestTool(state);
      Direction side = this.getHitSide(pos);
      if (side == null) {
         this.stopBreaking();
         return;
      }
      Rotation rotation = RotationUtils.getRotationByVector(
         RotationUtils.client.player.getEyePos(), Vec3d.ofCenter(pos).add(Vec3d.of(side.getVector()).multiply(0.5)), false
      );
      if (rotation != null) {
         RotationUtils.rotationList.add(new Pair<>(rotation, 1));
      }
      if (!this.blockBreaker.isBreakingAt(pos)) {
         this.blockBreaker.startBreaking(pos, side, this.extraDelayMs.getValue().longValue(), this::onBreakFinished);
      }
      if (this.swing.getValue() && minecraftClient.player.handSwingProgress <= 0.0F) {
         minecraftClient.player.swingHand(Hand.MAIN_HAND);
      }
   }

   public void switchToBestTool(BlockState state) {
      if (!this.autoTool.getValue() || minecraftClient.player == null) {
         return;
      }
      int bestSlot = -1;
      float bestSpeed = 1.0F;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = minecraftClient.player.getInventory().getStack(slot);
         if (!stack.isEmpty()) {
            float speed = stack.getMiningSpeedMultiplier(state);
            if (speed > bestSpeed) {
               bestSpeed = speed;
               bestSlot = slot;
            }
         }
      }
      if (bestSlot != -1 && minecraftClient.player.getInventory().selectedSlot != bestSlot) {
         if (this.previousSlot == -1) {
            this.previousSlot = minecraftClient.player.getInventory().selectedSlot;
         }
         minecraftClient.player.getInventory().selectedSlot = bestSlot;
      }
   }

   private void stopBreaking() {
      this.blockBreaker.abortBreaking();
      this.restoreSlot();
   }

   public void onBreakFinished(BlockPos pos, BlockState state) {
      this.restoreSlot();
   }

   public void restoreSlot() {
      if (minecraftClient.player != null && this.previousSlot != -1) {
         minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         this.previousSlot = -1;
      }
   }

   public record FeetTarget(PlayerEntity player, BlockPos blockPos) {
      public BlockPos getBlockPos() {
         return this.blockPos;
      }

      public PlayerEntity getPlayer() {
         return this.player;
      }
   }
}
