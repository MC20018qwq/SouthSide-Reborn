package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.Render3DEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.UpdateHeldItemEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.render.ProgressBarOverlay;
import dev.southside.utils.BlockBreakingUtil;
import dev.southside.utils.OwnBedTracker;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.render.Render3D;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BedAura extends Module {
   private static final long TARGET_CHANGE_DELAY_MILLIS = 250L;
   public final Slider range = new Slider("Range", 4.5, 1.0, 8.0, 0.1);
   public final Slider miningDelay = new Slider("Rate", 0.2, 0.05, 3.0, 0.05);
   public final Slider fov = new Slider("FOV", 360, 30, 360, 5);
   public final Dropdown breakMode = new Dropdown("Break Mode", "BreakNearBlock", "BreakNearBlock", "Full", "OnlyBed");
   public final Switch autoTool = new Switch("Auto Tool", true);
   public final Switch ignoreSelf = new Switch("Ignore Self", false);
   public final Switch pauseForKillAura = new Switch("Pause KillAura", true);
   public final Switch renderBox = new Switch("Render Box", true);
   public final cc.polyfrost.oneconfig.config.options.impl.Color bedSideColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Bed Side Color", true, new OneColor(80, 255, 80, 60));
   public final cc.polyfrost.oneconfig.config.options.impl.Color bedLineColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Bed Line Color", true, new OneColor(80, 255, 80, 170));
   public final cc.polyfrost.oneconfig.config.options.impl.Color currentBreakSideColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Current Break Side Color", true, new OneColor(255, 90, 90, 90));
   public final cc.polyfrost.oneconfig.config.options.impl.Color currentBreakLineColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Current Break Line Color", true, new OneColor(255, 90, 90, 180));
   public final cc.polyfrost.oneconfig.config.options.impl.Color pathSideColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Path Side Color", true, new OneColor(80, 220, 255, 55));
   public final cc.polyfrost.oneconfig.config.options.impl.Color pathLineColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Path Line Color", true, new OneColor(80, 220, 255, 160));
   private BedTarget targetBed;
   private BlockPos currentBreakPos;
   private BlockPos lastMinedPos;
   private float breakProgress;
   private boolean breaking;
   private long nextTargetTime;
   private long lastTargetSearchTime;
   private long nextMineTime;
   private int bestToolSlot;
   private int previousToolSlot = -1;
   private boolean toolSwitched;
   private ProgressBarOverlay.ProgressHandle progressHandle;
   private final List<BlockPos> breakPath = new ArrayList<>();

   public BedAura() {
      super(Category.Combat, "BedAura", "Breaks enemy beds");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      this.hideIf(this.bedSideColor.getLabel(), this::areRenderColorsHidden);
      this.hideIf(this.bedLineColor.getLabel(), this::areRenderColorsHidden);
      this.hideIf(this.currentBreakSideColor.getLabel(), this::areRenderColorsHidden);
      this.hideIf(this.currentBreakLineColor.getLabel(), this::areRenderColorsHidden);
      this.hideIf(this.pathSideColor.getLabel(), this::areRenderColorsHidden);
      this.hideIf(this.pathLineColor.getLabel(), this::areRenderColorsHidden);
   }

   private boolean areRenderColorsHidden() {
      return !this.renderBox.getValue();
   }

   @Override
   public void onEnable() {
      this.resetCurrentBreak();
      this.dismissProgressBar();
      this.targetBed = null;
      this.lastTargetSearchTime = 0L;
      this.nextMineTime = 0L;
   }

   @Override
   public void onDisable() {
      this.resetBreaking();
      this.previousToolSlot = -1;
      this.toolSwitched = false;
      this.targetBed = null;
      super.onDisable();
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() == Stage.POST || minecraftClient.player == null || minecraftClient.level == null || minecraftClient.gameMode == null) {
         return;
      }
      this.updateProgressBar();
      if (this.pauseForKillAura.getValue() && KillAura.target != null) {
         this.resetBreaking();
         return;
      }
      if (this.currentBreakPos != null && !this.isInRange(this.currentBreakPos)) {
         this.resetBreaking();
         this.targetBed = null;
         return;
      }
      if (this.targetBed == null) {
         long now = System.currentTimeMillis();
         if (!this.breaking && now - this.lastTargetSearchTime >= (long)(this.miningDelay.getValue().doubleValue() * 1000.0)) {
            this.lastTargetSearchTime = now;
            this.targetBed = this.findNearbyBed();
            this.breakPath.clear();
         }
         if (this.targetBed == null) {
            this.dismissProgressBar();
            return;
         }
      } else if (!(minecraftClient.level.getBlockState(this.targetBed.foot()).getBlock() instanceof BedBlock)) {
         this.resetBreaking();
         this.targetBed = null;
         return;
      }
      if (!this.breaking && System.currentTimeMillis() < this.nextTargetTime) {
         this.dismissProgressBar();
         return;
      }
      BlockPos target = switch (this.breakMode.getCurrentValue()) {
         case "OnlyBed" -> this.targetBed.foot();
         case "Full" -> this.getNextPathTarget();
         default -> this.getBestNeighborBlock();
      };
      if (target == null) {
         this.resetBreaking();
      } else {
         this.mineBlock(target);
      }
   }

   private BedTarget findNearbyBed() {
      if (minecraftClient.player == null || minecraftClient.level == null) {
         return null;
      }
      BlockPos origin = minecraftClient.player.blockPosition();
      int radius = (int)Math.ceil(this.range.getValue().doubleValue());
      BlockPos ownBed = this.ignoreSelf.getValue() ? OwnBedTracker.INSTANCE.getBedPos() : null;
      List<BlockPos> candidates = new ArrayList<>();
      for (int y = radius; y >= -radius; y--) {
         for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
               BlockPos candidate = origin.offset(x, y, z);
               if (this.isInRange(candidate)) {
                  BlockState state = minecraftClient.level.getBlockState(candidate);
                  if (state.getBlock() instanceof BedBlock && state.getValue(BedBlock.PART) == BedPart.FOOT
                     && (ownBed == null || !this.isSameBed(candidate, ownBed, state))
                     && (!(this.fov.getValue().doubleValue() < 360.0) || this.isWithinFov(candidate))) {
                     candidates.add(candidate.immutable());
                  }
               }
            }
         }
      }
      candidates.sort(Comparator.comparingDouble(BedAura::getDistanceToBlockCenter));
      if (candidates.isEmpty()) {
         return null;
      }
      BlockPos foot = candidates.getFirst();
      BlockPos head = this.getBedHeadPos(foot, minecraftClient.level.getBlockState(foot));
      return head == null ? null : new BedTarget(foot, head);
   }

   private BlockPos getBedHeadPos(BlockPos pos, BlockState state) {
      if (!(state.getBlock() instanceof BedBlock)) {
         return null;
      }
      Direction facing = state.getValue(BedBlock.FACING);
      return state.getValue(BedBlock.PART) == BedPart.HEAD ? pos.immutable() : pos.relative(facing).immutable();
   }

   private boolean isSameBed(BlockPos candidate, BlockPos ownBed, BlockState state) {
      if (candidate.equals(ownBed)) {
         return true;
      }
      BlockPos ownHead = this.getBedHeadPos(ownBed, minecraftClient.level.getBlockState(ownBed));
      BlockPos candidateHead = this.getBedHeadPos(candidate, state);
      return ownHead != null && candidateHead != null
         && (candidate.equals(ownHead) || candidateHead.equals(ownBed) || candidateHead.equals(ownHead));
   }

   private boolean hasNoAirNeighbors(BlockPos pos) {
      if (minecraftClient.level == null) {
         return false;
      }
      for (Direction direction : Direction.values()) {
         if (minecraftClient.level.getBlockState(pos.relative(direction)).isAir()) {
            return false;
         }
      }
      return true;
   }

   private BlockPos getBestNeighborBlock() {
      if (this.targetBed == null || minecraftClient.level == null || minecraftClient.player == null) {
         return null;
      }
      if (!this.hasNoAirNeighbors(this.targetBed.foot()) || !this.hasNoAirNeighbors(this.targetBed.head())) {
         return this.targetBed.foot();
      }
      BlockPos nearest = null;
      double bestScore = Double.MAX_VALUE;
      for (BlockPos bedPart : List.of(this.targetBed.foot(), this.targetBed.head())) {
         for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN) {
               continue;
            }
            BlockPos neighbor = bedPart.relative(direction);
            if (!neighbor.equals(this.targetBed.foot()) && !neighbor.equals(this.targetBed.head()) && this.isInRange(neighbor)
               && !minecraftClient.level.getBlockState(neighbor).isAir()) {
               double score = minecraftClient.player.getEyePosition().distanceTo(Vec3.atCenterOf(neighbor));
               if (neighbor.equals(this.lastMinedPos)) {
                  score--;
               }
               if (score < bestScore) {
                  bestScore = score;
                  nearest = neighbor.immutable();
               }
            }
         }
      }
      return nearest;
   }

   private BlockPos getNextPathTarget() {
      if (this.targetBed == null || minecraftClient.level == null || minecraftClient.player == null) {
         return null;
      }
      if (this.canSeeBlock(this.targetBed.foot())) {
         this.breakPath.clear();
         return this.targetBed.foot();
      }
      if (this.breakPath.isEmpty()) {
         this.breakPath.addAll(this.findPathToTarget(this.targetBed.foot()));
      }
      while (!this.breakPath.isEmpty() && minecraftClient.level.getBlockState(this.breakPath.getFirst()).isAir()) {
         this.breakPath.removeFirst();
      }
      return this.breakPath.isEmpty() ? this.getBestNeighborBlock() : this.breakPath.getFirst();
   }

   private List<BlockPos> findPathToTarget(BlockPos target) {
      if (minecraftClient.player == null || minecraftClient.level == null) {
         return List.of();
      }
      BlockHitResult hit = this.raycastToBlock(target);
      if (hit == null || hit.getBlockPos().equals(target)) {
         return List.of();
      }
      BlockPos start = hit.getBlockPos();
      ArrayDeque<BlockPos> frontier = new ArrayDeque<>();
      Map<BlockPos, BlockPos> previous = new HashMap<>();
      Set<BlockPos> visited = new HashSet<>();
      frontier.add(start);
      visited.add(start);
      previous.put(start, null);
      while (!frontier.isEmpty()) {
         BlockPos current = frontier.poll();
         if (this.isAdjacent(current, target)) {
            ArrayDeque<BlockPos> path = new ArrayDeque<>();
            for (BlockPos pos = current; pos != null; pos = previous.get(pos)) {
               path.push(pos.immutable());
            }
            return new ArrayList<>(path);
         }
         for (Direction direction : Direction.values()) {
            if (direction == Direction.DOWN) {
               continue;
            }
            BlockPos neighbor = current.relative(direction);
            if (visited.add(neighbor) && this.isInRange(neighbor)) {
               BlockState state = minecraftClient.level.getBlockState(neighbor);
               if (!state.isAir() && !(state.getBlock() instanceof BedBlock)) {
                  previous.put(neighbor, current);
                  frontier.add(neighbor);
               }
            }
         }
      }
      return List.of(start.immutable());
   }

   private boolean isAdjacent(BlockPos first, BlockPos second) {
      for (Direction direction : Direction.values()) {
         if (first.relative(direction).equals(second)) {
            return true;
         }
      }
      return false;
   }

   private void mineBlock(BlockPos pos) {
      if (pos == null || minecraftClient.player == null || minecraftClient.level == null || !this.isInRange(pos)) {
         this.resetBreaking();
         return;
      }
      if (this.fov.getValue().doubleValue() < 360.0 && !this.isWithinFov(pos)) {
         return;
      }
      BlockState state = minecraftClient.level.getBlockState(pos);
      if (state.isAir()) {
         this.resetBreaking();
         return;
      }
      this.currentBreakPos = pos;
      this.selectBestTool(state);
      long now = System.currentTimeMillis();
      long delay = (long)(this.miningDelay.getValue().doubleValue() * 1000.0);
      if (!this.breaking) {
         if (now < this.nextMineTime) {
            return;
         }
         BlockHitResult hit = this.raycastOrFaceHit(pos);
         if (hit == null) {
            return;
         }
         this.requestRotation(pos);
         this.runWithBestTool(() -> BlockBreakingUtil.startBreaking(hit));
         this.breaking = true;
         this.breakProgress = 0.0F;
         this.nextMineTime = now + delay;
      }
      this.breakProgress += this.getBreakProgressPerTick(state);
      this.breakProgress = Math.min(1.0F, this.breakProgress);
      int stage = Math.min(9, Math.max(0, (int)(this.breakProgress * 10.0F) - 1));
      minecraftClient.level.destroyBlockProgress(minecraftClient.player.getId(), pos, stage);
      this.updateProgressBar();
      if ((!(this.breakProgress < 1.0F) || minecraftClient.level.getBlockState(pos).isAir()) && now >= this.nextMineTime) {
         BlockHitResult hit = this.raycastOrFaceHit(pos);
         if (hit != null) {
            this.requestRotation(pos);
            this.runWithBestTool(() -> BlockBreakingUtil.breakInstantly(hit));
            this.nextMineTime = now + delay;
            this.finishCurrentBlock(pos);
         }
      }
   }

   private void requestRotation(BlockPos pos) {
      RotationUtils.rotationList.add(new Pair<>(this.rotationToBlock(pos), 2));
   }

   private Rotation rotationToBlock(BlockPos pos) {
      return RotationUtils.getRotationByVector(RotationUtils.client.player.getEyePosition(), Vec3.atCenterOf(pos), false);
   }

   private BlockHitResult raycastToBlock(BlockPos pos) {
      Rotation rotation = this.rotationToBlock(pos);
      if (net.minecraft.client.Minecraft.getInstance().player != null) {
         ClientRayTraceUtil.eyePos = net.minecraft.client.Minecraft.getInstance().player.getEyePosition();
      }
      return ClientRayTraceUtil.getFacedBlock(rotation.yaw, rotation.pitch, ClientRayTraceUtil::isIgnoredBlock);
   }

   private BlockHitResult raycastOrFaceHit(BlockPos pos) {
      BlockHitResult hit = this.raycastToBlock(pos);
      return hit != null && hit.getBlockPos().equals(pos) ? hit : this.createFaceHitResult(pos);
   }

   private BlockHitResult createFaceHitResult(BlockPos pos) {
      if (minecraftClient.player == null) {
         return null;
      }
      Vec3 eyePosition = minecraftClient.player.getEyePosition();
      Vec3 center = Vec3.atCenterOf(pos);
      Vec3 offset = center.subtract(eyePosition);
      Direction face = Direction.getApproximateNearest(offset.x, offset.y, offset.z).getOpposite();
      return new BlockHitResult(center, face, pos, false);
   }

   private boolean canSeeBlock(BlockPos pos) {
      if (minecraftClient.player == null || minecraftClient.level == null) {
         return false;
      }
      BlockHitResult hit = this.raycastToBlock(pos);
      return hit != null && hit.getBlockPos().equals(pos);
   }

   private void selectBestTool(BlockState state) {
      if (!this.autoTool.getValue() || minecraftClient.player == null) {
         this.bestToolSlot = minecraftClient.player == null ? 0 : minecraftClient.player.getInventory().getSelectedSlot();
         this.toolSwitched = false;
         return;
      }
      int selected = -1;
      float bestScore = 1.0F;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = minecraftClient.player.getInventory().getItem(slot);
         if (!stack.isEmpty()) {
            float score = stack.getDestroySpeed(state);
            if (stack.isCorrectToolForDrops(state)) {
               score += 5.0F;
            }
            if (score > bestScore) {
               bestScore = score;
               selected = slot;
            }
         }
      }
      if (this.previousToolSlot == -1) {
         this.previousToolSlot = minecraftClient.player.getInventory().getSelectedSlot();
      }
      if (selected != -1) {
         this.bestToolSlot = selected;
         this.toolSwitched = selected != this.previousToolSlot;
      } else {
         this.bestToolSlot = minecraftClient.player.getInventory().getSelectedSlot();
         this.toolSwitched = false;
      }
   }

   private void runWithBestTool(Runnable action) {
      if (minecraftClient.player != null && minecraftClient.gameMode != null && this.autoTool.getValue()
         && this.bestToolSlot != minecraftClient.player.getInventory().getSelectedSlot()) {
         int previousSlot = minecraftClient.player.getInventory().getSelectedSlot();
         minecraftClient.player.getInventory().setSelectedSlot(this.bestToolSlot);
         minecraftClient.gameMode.ensureHasSentCarriedItem();
         try {
            action.run();
         } finally {
            minecraftClient.player.getInventory().setSelectedSlot(previousSlot);
            minecraftClient.gameMode.ensureHasSentCarriedItem();
         }
      } else {
         action.run();
      }
   }

   private float getBreakProgressPerTick(BlockState state) {
      if (minecraftClient.player == null || minecraftClient.level == null) {
         return 0.0F;
      }
      BlockPos pos = this.currentBreakPos != null ? this.currentBreakPos : BlockPos.ZERO;
      if (this.bestToolSlot >= 0 && this.bestToolSlot < 9) {
         ItemStack stack = minecraftClient.player.getInventory().getItem(this.bestToolSlot);
         if (!stack.isEmpty()) {
            float speed = stack.getDestroySpeed(state);
            if (speed > 1.0F && stack.isCorrectToolForDrops(state)) {
               float hardness = state.getDestroySpeed(minecraftClient.level, pos);
               if (hardness > 0.0F) {
                  return speed / hardness / 30.0F;
               }
            }
         }
      }
      return state.getDestroyProgress(minecraftClient.player, minecraftClient.level, pos);
   }

   @EventHandler
   public void onUpdateHeldItems(UpdateHeldItemEvent event) {
      if (this.autoTool.getValue() && this.toolSwitched && minecraftClient.player != null
         && event.getHand() == InteractionHand.MAIN_HAND && this.previousToolSlot != -1) {
         ItemStack stack = minecraftClient.player.getInventory().getItem(this.previousToolSlot);
         if (!stack.isEmpty()) {
            event.setItemStack(stack);
         }
      }
   }

   private void finishCurrentBlock(BlockPos pos) {
      this.lastMinedPos = pos != null ? pos.immutable() : null;
      if (minecraftClient.player != null && minecraftClient.level != null && pos != null) {
         minecraftClient.level.destroyBlockProgress(minecraftClient.player.getId(), pos, -1);
      }
      if (this.breakMode.getCurrentValue().equalsIgnoreCase("Full") && !this.breakPath.isEmpty() && this.breakPath.getFirst().equals(pos)) {
         this.breakPath.removeFirst();
      }
      this.dismissProgressBar();
      this.resetCurrentBreak();
      if (!this.breakMode.getCurrentValue().equalsIgnoreCase("Full") || this.breakPath.isEmpty()) {
         this.targetBed = null;
      }
      this.nextTargetTime = System.currentTimeMillis() + TARGET_CHANGE_DELAY_MILLIS;
   }

   private void resetCurrentBreak() {
      this.breakProgress = 0.0F;
      this.currentBreakPos = null;
      this.breaking = false;
      this.bestToolSlot = minecraftClient.player == null ? 0 : minecraftClient.player.getInventory().getSelectedSlot();
      this.toolSwitched = false;
   }

   private void resetBreaking() {
      if (this.currentBreakPos != null && minecraftClient.level != null && minecraftClient.player != null) {
         minecraftClient.level.destroyBlockProgress(minecraftClient.player.getId(), this.currentBreakPos, -1);
      }
      BlockBreakingUtil.abortBreak();
      this.dismissProgressBar();
      this.breakPath.clear();
      this.resetCurrentBreak();
   }

   private void dismissProgressBar() {
      if (this.progressHandle != null) {
         this.progressHandle.cancel();
         this.progressHandle = null;
      }
   }

   private void updateProgressBar() {
      if (!this.breaking || this.breakProgress <= 0.0F) {
         this.dismissProgressBar();
         return;
      }
      ProgressBarOverlay overlay = Southside.INSTANCE.getProgressBarOverlay();
      if (overlay != null) {
         if (this.progressHandle == null || !this.progressHandle.isActive()) {
            this.progressHandle = overlay.show(1000, "BedAura");
         }
         this.progressHandle.update((int)(Math.min(1.0F, this.breakProgress) * 1000.0F));
      }
   }

   private boolean isInRange(BlockPos pos) {
      return minecraftClient.player != null && getDistanceToBlockCenter(pos) <= this.range.getValue().doubleValue();
   }

   private static double getDistanceToBlockCenter(BlockPos pos) {
      return minecraftClient.player.getEyePosition().distanceTo(Vec3.atCenterOf(pos));
   }

   private boolean isWithinFov(BlockPos pos) {
      if (minecraftClient.player == null) {
         return false;
      }
      Vec3 offset = Vec3.atCenterOf(pos).subtract(minecraftClient.player.getEyePosition());
      double yaw = Math.toDegrees(Math.atan2(offset.z, offset.x)) - 90.0;
      double difference = Math.abs(Mth.wrapDegrees(yaw - (double)minecraftClient.player.getYRot()));
      return difference <= this.fov.getValue().doubleValue() / 2.0;
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (!this.renderBox.getValue() || minecraftClient.level == null) {
         return;
      }
      if (this.targetBed != null) {
         this.drawBedPart(this.targetBed.foot());
         this.drawBedPart(this.targetBed.head());
      }
      for (BlockPos pos : this.breakPath) {
         if (this.currentBreakPos == null || !this.currentBreakPos.equals(pos)) {
            BlockState state = minecraftClient.level.getBlockState(pos);
            if (!state.isAir()) {
               this.drawBlockBox(pos, state, this.pathSideColor.getValue().toJavaColor(), this.pathLineColor.getValue().toJavaColor());
            }
         }
      }
      if (this.currentBreakPos != null) {
         BlockState state = minecraftClient.level.getBlockState(this.currentBreakPos);
         if (!state.isAir()) {
            this.drawBlockBox(this.currentBreakPos, state, this.currentBreakSideColor.getValue().toJavaColor(), this.currentBreakLineColor.getValue().toJavaColor());
         }
      }
   }

   private void drawBedPart(BlockPos pos) {
      BlockState state = minecraftClient.level.getBlockState(pos);
      if (state.getBlock() instanceof BedBlock) {
         this.drawBlockBox(pos, state, this.bedSideColor.getValue().toJavaColor(), this.bedLineColor.getValue().toJavaColor());
      }
   }

   private void drawBlockBox(BlockPos pos, BlockState state, Color fill, Color outline) {
      VoxelShape shape = state.getShape(minecraftClient.level, pos);
      AABB bounds = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
      Render3D.quadBatch.addBoxFaces(bounds, fill);
      Render3D.lineBatch.addBoxEdges(bounds, outline);
   }

   private record BedTarget(BlockPos foot, BlockPos head) {
   }
}
