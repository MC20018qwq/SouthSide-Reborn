package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.events.ItemUseEvent;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.manager.PacketOrderManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.combat.Velocity;
import dev.southside.module.impl.movement.LongJump;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.player.InventoryItemSearch;
import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import dev.southside.utils.rotation.Priority;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.types.Rotation;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.AirBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.block.PlantBlock;
import net.minecraft.block.ShortPlantBlock;
import net.minecraft.block.SnowBlock;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.Items;
import net.minecraft.item.MaceItem;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction.Axis;
import net.minecraft.util.math.Vec3d;

public class AutoBucket extends Module {
   public final Switch antiPause = new Switch("AntiPause", true);
   public final Slider minDistance = new Slider("MinDistance", 3, 3, 10);
   public final Switch autoMLG = new Switch("AutoMLG", false);
   public final Switch antiFire = new Switch("AntiFire", false);
   public final Switch macePriority = new Switch("Mace Priority", true);
   public final Switch fireballCooldown = new Switch("Fireball Cooldown", true);

   private int fireballCooldownTicks;
   private boolean rotationPending;
   private boolean collectWaterPending;
   private int previousSlot = -1;
   private int pendingActionTicks;

   public AutoBucket() {
      super(Category.Player, "AutoBucket", "我会落地水，");
   }

   @Override
   public int getRotationPriorityOffset() {
      return 495;
   }

   @Override
   public int rotationPriority() {
      if (macePriority.getValue() && mc.player != null && mc.player.getMainHandStack().getItem() instanceof MaceItem
         && MaceItem.shouldDealAdditionalDamage(mc.player)) {
         return Southside.INSTANCE.getModuleManager().getModuleByClass(KillAura.class).rotationPriority() - 1;
      }
      return Priority.Higher + getRotationPriorityOffset();
   }

   public boolean hasPendingAction() {
      return rotationPending || collectWaterPending;
   }

   public boolean updatePendingAction() {
      if (!hasPendingAction()) {
         pendingActionTicks = 0;
         return false;
      }
      if (++pendingActionTicks <= 20) {
         return true;
      }
      collectWaterPending = false;
      rotationPending = false;
      pendingActionTicks = 0;
      restoreSlot();
      return false;
   }

   @EventHandler(priority = -200)
   public void onItemUse(ItemUseEvent event) {
      if (fireballCooldown.getValue() && !event.isCancelled() && mc.player != null
         && (mc.player.getOffHandStack().isOf(Items.FIRE_CHARGE) || mc.player.getMainHandStack().isOf(Items.FIRE_CHARGE))) {
         fireballCooldownTicks = 10;
      }
   }

   @EventHandler
   public void onRotationApplied(RotationAppliedEvent event) {
      Rotation rotation = RotationUtils.getRotation();
      if (rotation == null || !rotationPending || mc.player == null || mc.interactionManager == null) {
         return;
      }
      BlockHitResult hit = ClientRayTraceUtil.getFacedBlock(rotation.yaw, rotation.pitch, AutoBucket::isIgnoredBlock);
      if (hit != null) {
         rotationPending = false;
         mc.crosshairTarget = hit;
         ActionResult result = mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
         PacketOrderManager.rightClicking = true;
         if (result.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
         }
      }
      if (mc.player.getInventory().getStack(mc.player.getInventory().selectedSlot).isOf(Items.BUCKET)) {
         collectWaterPending = true;
      }
      restoreSlot();
   }

   @EventHandler
   public void onRotation(RotationEvent event) {
      if (mc.player == null || mc.world == null || PlayerUtils.setbackTickCounter < 3) {
         return;
      }
      if (fireballCooldownTicks > 0) {
         fireballCooldownTicks--;
      }
      if (mc.player.isCreative() || Southside.INSTANCE.getModuleManager().getModuleByClass(LongJump.class).isEnabled()
         || mc.player.isUsingItem() || mc.currentScreen != null) {
         return;
      }

      List<LandingTarget> targets = needsFallProtection() ? findLandingTargets() : List.of();
      boolean extinguishFire = shouldExtinguishFire();
      if (!targets.isEmpty() || extinguishFire) {
         int waterSlot = InventoryItemSearch.findSlotWithItem(0, 9, Items.WATER_BUCKET);
         if (waterSlot != -1) {
            if (targets.isEmpty()) {
               targets = findLandingTargets();
            }
            if (targets.isEmpty()) {
               return;
            }
            LandingTarget target = selectLandingTarget(targets);
            previousSlot = mc.player.getInventory().selectedSlot;
            aimBucketAt(waterSlot, target.position);
            collectWaterPending = true;
            return;
         }
      }
      collectPlacedWater();
   }

   private boolean needsFallProtection() {
      if (!autoMLG.getValue()) {
         return false;
      }
      float minimumFall = minDistance.getValue().floatValue();
      if (mc.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
         StatusEffectInstance jumpBoost = mc.player.getStatusEffect(StatusEffects.JUMP_BOOST);
         if (jumpBoost != null) {
            minimumFall += jumpBoost.getAmplifier() + 1;
         }
      }
      return mc.player.fallDistance > minimumFall && !mc.player.isInsideWaterOrBubbleColumn();
   }

   private boolean shouldExtinguishFire() {
      return antiFire.getValue() && mc.player.isOnFire() && !mc.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)
         && !mc.player.isInsideWaterOrBubbleColumn() && !shouldPauseForCombat() && fireballCooldownTicks <= 0;
   }

   private boolean shouldPauseForCombat() {
      if (!antiPause.getValue()) {
         return false;
      }
      var modules = Southside.INSTANCE.getModuleManager();
      boolean targetInRange = KillAura.target != null
         && (double)mc.player.distanceTo(KillAura.target) <= modules.getModuleByClass(KillAura.class).range.getDouble();
      boolean velocityHeld = modules.getModuleByClass(Velocity.class).isEnabled() && Velocity.velocityHeld;
      return targetInRange || velocityHeld;
   }

   private static List<LandingTarget> findLandingTargets() {
      List<LandingTarget> targets = new ArrayList<>();
      Vec3d velocity = mc.player.getVelocity();
      int rangeX = (int)Math.ceil(velocity.x * velocity.x);
      int rangeY = (int)Math.ceil(velocity.y * velocity.y);
      int rangeZ = (int)Math.ceil(velocity.z * velocity.z);
      BlockPos playerPosition = mc.player.getBlockPos();
      Box playerBounds = mc.player.getBoundingBox();
      for (int x = -rangeX; x <= rangeX; x++) {
         for (int z = -rangeZ; z <= rangeZ; z++) {
            for (int depth = 0; depth <= rangeY; depth++) {
               BlockPos position = playerPosition.add(x, 0, z).down(depth);
               BlockState state = mc.world.getBlockState(position);
               Box bounds = new Box(position).withMaxY(position.getY() + 3);
               if (bounds.intersects(playerBounds) && !state.isAir()) {
                  targets.add(new LandingTarget(position, bounds));
               }
            }
         }
      }
      return targets;
   }

   private static LandingTarget selectLandingTarget(List<LandingTarget> targets) {
      targets.sort(Comparator.comparingInt(target -> target.position.getY()));
      Collections.reverse(targets);
      int highestY = targets.getFirst().position.getY();
      targets.removeIf(target -> target.position.getY() != highestY);
      Box playerBounds = mc.player.getBoundingBox();
      Vec3d feet = playerBounds.getCenter().withAxis(Axis.Y, playerBounds.minY);
      targets.sort(Comparator.comparingDouble(target -> Vec3d.of(target.position).squaredDistanceTo(feet)));
      targets.sort(Comparator.comparing(target -> !target.bounds.contains(mc.player.getPos())));
      return targets.getFirst();
   }

   private void collectPlacedWater() {
      int bucketSlot = InventoryItemSearch.findSlotWithItem(0, 9, Items.BUCKET);
      if (bucketSlot == -1 || !collectWaterPending) {
         return;
      }
      previousSlot = mc.player.getInventory().selectedSlot;
      int range = (int)Math.ceil(mc.player.getBlockInteractionRange());
      BlockPos origin = mc.player.getBlockPos();
      List<BlockPos> sources = new ArrayList<>();
      for (int x = -range; x <= range; x++) {
         for (int y = -range; y <= range; y++) {
            for (int z = -range; z <= range; z++) {
               BlockPos position = origin.add(x, y, z);
               FluidState fluid = mc.player.getWorld().getFluidState(position);
               if (fluid.isStill() && fluid.getFluid() == Fluids.WATER) {
                  sources.add(position);
               }
            }
         }
      }
      sources.removeIf(AutoBucket::isSourceObstructed);
      if (!sources.isEmpty()) {
         aimBucketAt(bucketSlot, sources.getFirst());
         collectWaterPending = false;
      }
   }

   private void aimBucketAt(int slot, BlockPos target) {
      Rotation rotation = rotationToTop(target);
      mc.player.getInventory().selectedSlot = slot;
      RotationUtils.setRotation(rotation, rotationPriority());
      rotationPending = true;
   }

   private static Rotation rotationToTop(BlockPos position) {
      Vec3d offset = RotationUtils.getRandomPointOnBlockFace(position, Direction.UP).subtract(mc.player.getEyePos());
      float yaw = (float)Math.toDegrees(Math.atan2(offset.z, offset.x)) - 90.0F;
      float pitch = (float)Math.toDegrees(-Math.atan2(offset.y, Math.sqrt(offset.x * offset.x + offset.z * offset.z)));
      return new Rotation(yaw, pitch);
   }

   private static boolean isSourceObstructed(BlockPos position) {
      Rotation rotation = rotationToTop(position);
      BlockHitResult hit = ClientRayTraceUtil.getFacedBlock(rotation.yaw, rotation.pitch, AutoBucket::isIgnoredBlock);
      return hit == null || !position.equals(hit.getBlockPos());
   }

   private static boolean isIgnoredBlock(BlockState state) {
      Block block = state.getBlock();
      if (block instanceof FluidBlock) {
         return false;
      }
      return block instanceof PlantBlock || block instanceof SnowBlock || block instanceof AirBlock || block instanceof ShortPlantBlock;
   }

   private void restoreSlot() {
      if (previousSlot != -1 && mc.player != null) {
         mc.player.getInventory().selectedSlot = previousSlot;
         previousSlot = -1;
      }
   }

   private record LandingTarget(BlockPos position, Box bounds) {}
}

