package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.Southside;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.combat.TargetFilter;
import dev.southside.utils.math.RayBoxIntersection;
import dev.southside.utils.player.SmoothRotationUtil;
import dev.southside.utils.rotation.RotationUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Blocks;
import net.minecraft.block.CobwebBlock;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class AutoTrap extends Module {
   private static final List<Item> TRAP_ITEMS = List.of(Items.COBWEB, Items.LAVA_BUCKET);

   public final Slider range = new Slider("Range", 3.0, 3.0, 4.0, 0.01);
   public final Slider lavaRetrieve = new Slider("LavaRetrieve", 30, 2, 30, 1);

   private final Map<BlockPos, Integer> placedLavaTicks = new HashMap<>();

   public AutoTrap() {
      super(Category.Player, "AutoTrap", "我会trap别人。");
   }

   @Override
   public int rotationPriority() {
      return -2;
   }

   @EventHandler
   public void onRotation(RotationEvent event) {
      if (mc.player == null || mc.world == null || mc.interactionManager == null) {
         return;
      }
      ModuleManager modules = Southside.INSTANCE.getModuleManager();
      if (modules.getModuleByClass(Scaffold.class).isEnabled() || modules.getModuleByClass(KillAura.class).isEnabled()) {
         return;
      }
      retrieveLava();
      Entity target = findTarget();
      if (target == null || !target.isAlive() || target.isRemoved() || mc.player.distanceTo(target) > range.getValue().doubleValue()) {
         return;
      }
      int trapSlot = findTrapSlot();
      if (trapSlot != -1) {
         placeTrap(target, trapSlot);
      }
   }

   private Entity findTarget() {
      List<Entity> candidates = new ArrayList<>();
      Vec3d eyePosition = mc.player.getEyePos();
      for (Entity entity : mc.world.getEntities()) {
         if (TargetFilter.isValidTarget(entity)
            && RayBoxIntersection.clampToBox(eyePosition, entity.getBoundingBox()).distanceTo(eyePosition) <= range.getValue().doubleValue()
            && !entity.isInLava() && !(mc.world.getBlockState(entity.getBlockPos()).getBlock() instanceof CobwebBlock)
            && mc.world.getBlockState(entity.getBlockPos().down()).isSolid()) {
            candidates.add(entity);
         }
      }
      candidates.sort((first, second) -> (int)(first.distanceTo(mc.player) - second.distanceTo(mc.player)));
      return candidates.isEmpty() ? null : candidates.getFirst();
   }

   private int findTrapSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (TRAP_ITEMS.contains(mc.player.getInventory().getStack(slot).getItem())) {
            return slot;
         }
      }
      return -1;
   }

   private void placeTrap(Entity target, int slot) {
      int previousSlot = mc.player.getInventory().selectedSlot;
      mc.player.getInventory().selectedSlot = slot;
      try {
         BlockPos support = target.getBlockPos().down();
         RotationUtils.setRotation(SmoothRotationUtil.rotationToFaceCenter(support, Direction.UP), rotationPriority());
         if (mc.player.getInventory().getStack(slot).getItem() == Items.COBWEB) {
            Vec3d hitPosition = new Vec3d(support.getX() + 0.5, support.getY() + 1, support.getZ() + 0.5);
            BlockHitResult hit = new BlockHitResult(hitPosition, Direction.UP, support, false);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
            mc.player.swingHand(Hand.MAIN_HAND);
         } else {
            mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
            placedLavaTicks.put(support.up(), 0);
         }
      } finally {
         mc.player.getInventory().selectedSlot = previousSlot;
      }
   }

   private void retrieveLava() {
      if (placedLavaTicks.isEmpty()) {
         return;
      }
      List<BlockPos> ready = new ArrayList<>();
      placedLavaTicks.entrySet().removeIf(entry -> {
         BlockPos position = entry.getKey();
         if (!mc.world.getBlockState(position).isOf(Blocks.LAVA) || !mc.world.getFluidState(position).isStill()) {
            return true;
         }
         if (entry.getValue() >= lavaRetrieve.getValue().intValue()) {
            ready.add(position);
            return true;
         }
         entry.setValue(entry.getValue() + 1);
         return false;
      });
      if (ready.isEmpty()) {
         return;
      }
      int bucketSlot = findEmptyBucketSlot();
      if (bucketSlot == -1) {
         return;
      }
      int previousSlot = mc.player.getInventory().selectedSlot;
      mc.player.getInventory().selectedSlot = bucketSlot;
      try {
         RotationUtils.setRotation(SmoothRotationUtil.rotationToFaceCenter(ready.getFirst(), Direction.UP), 0);
         ActionResult result = mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND);
         if (result.isAccepted()) {
            mc.player.swingHand(Hand.MAIN_HAND);
         }
      } finally {
         mc.player.getInventory().selectedSlot = previousSlot;
      }
   }

   private int findEmptyBucketSlot() {
      for (int slot = 0; slot < 9; slot++) {
         if (mc.player.getInventory().getStack(slot).getItem() == Items.BUCKET) {
            return slot;
         }
      }
      return -1;
   }
}
