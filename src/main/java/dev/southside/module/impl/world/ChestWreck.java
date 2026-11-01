package dev.southside.module.impl.world;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.player.Blink;
import dev.southside.utils.player.SlotUtils;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.math.RandomUtils;
import dev.southside.utils.TimerUtil;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.raytrace.RayCastUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.world.ChestTracker;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.entity.Entity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.EmptyBlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class ChestWreck extends Module {
   private static final List<Block> BLACKLISTED_BLOCKS = Arrays.asList(
      Blocks.ENCHANTING_TABLE, Blocks.CHEST, Blocks.ENDER_CHEST, Blocks.TRAPPED_CHEST, Blocks.TORCH,
      Blocks.STONE_PRESSURE_PLATE, Blocks.BAMBOO_PRESSURE_PLATE, Blocks.TNT, Blocks.REDSTONE_TORCH
   );
   public final Slider range = new Slider("Range", 4.0, 1.0, 8.0, 0.1);
   public final Slider minDelay = new Slider("Min Delay", 50, 0, 1000, 10);
   public final Slider maxDelay = new Slider("Max Delay", 150, 0, 1000, 10);
   public final Switch blockAllOpened = new Switch("Block All Opened", false);
   private final TimerUtil delayTimer = new TimerUtil();
   private final List<BlockPos> observedOpenedChests = new ArrayList<>();
   private BlockPlacementSlot placementSlot;
   private boolean previousSneakState;
   private boolean placingPending;
   private BlockPos pendingChest;
   private int previousSlot = -1;
   private long nextDelay;

   public ChestWreck() {
      super(Category.World, "ChestWreck", "esu");
   }

   @Override
   public void onEnable() {
      this.placingPending = false;
      this.previousSneakState = false;
      this.observedOpenedChests.clear();
      this.pendingChest = null;
      this.previousSlot = -1;
      this.placementSlot = null;
      this.updateDelay();
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (minecraftClient.currentScreen != null) {
         this.delayTimer.reset();
         return;
      }
      if (!this.delayTimer.hasPassed(this.nextDelay) || minecraftClient.player == null
         || minecraftClient.world == null || minecraftClient.interactionManager == null) {
         return;
      }
      ModuleManager modules = Southside.INSTANCE.getModuleManager();
      if (KillAura.target != null && modules.getModuleByClass(KillAura.class).isEnabled()
         || minecraftClient.player.isUsingItem() || modules.getModuleByClass(Scaffold.class).isEnabled()
         || modules.getModuleByClass(Blink.class).isEnabled() || minecraftClient.player.hurtTime != 0) {
         this.delayTimer.reset();
         return;
      }
      if (this.placingPending && minecraftClient.player.lastSneaking) {
         this.placeAboveChest();
         return;
      }
      BlockPos chest = this.findTargetChest();
      if (chest == null) {
         this.delayTimer.reset();
         return;
      }
      this.preparePlacement(chest);
   }

   private void placeAboveChest() {
      if (!((double)(this.pendingChest.getY() + 1) > minecraftClient.player.getY() + (double)minecraftClient.player.getEyeHeight(minecraftClient.player.getPose()))) {
         BlockHitResult hit = new BlockHitResult(Scaffold.getVec3(this.pendingChest, Direction.UP), Direction.UP, this.pendingChest, false);
         ActionResult result = minecraftClient.interactionManager.interactBlock(minecraftClient.player, this.placementSlot.hand(), hit);
         if (result == ActionResult.SUCCESS) {
            minecraftClient.player.swingHand(this.placementSlot.hand());
         }
         if (this.placementSlot.hand() != Hand.OFF_HAND) {
            minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         }
      }
      this.delayTimer.reset();
      this.updateDelay();
      minecraftClient.options.sneakKey.setPressed(this.previousSneakState);
      minecraftClient.player.setSneaking(this.previousSneakState);
      this.placingPending = false;
   }

   private void preparePlacement(BlockPos chest) {
      this.previousSlot = minecraftClient.player.getInventory().selectedSlot;
      this.placementSlot = null;
      this.placementSlot = this.findPlacementSlot();
      if (this.placementSlot == null || !this.placementSlot.hasBlockItem()) {
         return;
      }
      if (!((double)(chest.getY() + 1) < minecraftClient.player.getY() + (double)minecraftClient.player.getEyeHeight(minecraftClient.player.getPose()))) {
         return;
      }
      Vec3d aimPoint = this.findAimPoint(chest);
      if (aimPoint == null) {
         return;
      }
      Rotation rotation = RotationUtils.getPlayerRotationToPoint(aimPoint);
      BlockHitResult hit = this.raycastChest(rotation);
      if (hit == null || !hit.getBlockPos().equals(chest)) {
         return;
      }
      RotationUtils.rotationList.add(new Pair<>(rotation, 0));
      RotationUtils.strafeFixMode = Southside.INSTANCE.getModuleManager().getModuleByClass(StrafeFix.class).resolveMoveFixMode();
      if (this.placementSlot.hand() != Hand.OFF_HAND) {
         minecraftClient.player.getInventory().selectedSlot = this.placementSlot.inventorySlot();
      }
      this.pendingChest = chest;
      this.placingPending = true;
      this.previousSneakState = minecraftClient.options.sneakKey.isPressed();
      minecraftClient.options.sneakKey.setPressed(true);
      minecraftClient.player.setSneaking(true);
   }

   private BlockPlacementSlot findPlacementSlot() {
      ItemStack offhand = minecraftClient.player.getOffHandStack();
      if (offhand.getItem() instanceof BlockItem && isPlaceableBlockItem(minecraftClient.player.getOffHandStack().getItem())) {
         return new BlockPlacementSlot(45, Hand.OFF_HAND);
      }
      ItemStack mainHand = minecraftClient.player.getMainHandStack();
      if (mainHand.getItem() instanceof BlockItem && isPlaceableBlockItem(minecraftClient.player.getMainHandStack().getItem())) {
         return new BlockPlacementSlot(minecraftClient.player.getInventory().selectedSlot, Hand.MAIN_HAND);
      }
      BlockPlacementSlot selected = null;
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = minecraftClient.player.getInventory().getStack(slot);
         if (stack.getItem() instanceof BlockItem && isPlaceableBlockItem(stack.getItem())) {
            selected = new BlockPlacementSlot(slot, Hand.MAIN_HAND);
         }
      }
      return selected;
   }

   private Vec3d findAimPoint(BlockPos chest) {
      Vec3d nearestPoint = null;
      double nearestDistance = Double.MAX_VALUE;
      for (double x = 0.1; x <= 0.9; x += 0.1) {
         for (double z = 0.1; z <= 0.9; z += 0.1) {
            Vec3d point = new Vec3d((double)chest.getX() + x, (double)(chest.getY() + 1), (double)chest.getZ() + z);
            double distance = minecraftClient.player.getCameraPosVec(1.0F).squaredDistanceTo(point);
            if (distance < nearestDistance) {
               nearestPoint = point;
               nearestDistance = distance;
            }
         }
      }
      return nearestPoint;
   }

   private BlockHitResult raycastChest(Rotation rotation) {
      Entity camera = RayCastUtils.client.cameraEntity;
      if (camera == null) {
         return null;
      }
      Vec3d origin = RayCastUtils.client.player.getCameraPosVec(1.0F);
      Vec3d direction = RayCastUtils.getRotationVector(rotation.pitch, rotation.yaw);
      Vec3d end = origin.add(direction.x * 4.5, direction.y * 4.5, direction.z * 4.5);
      return RayCastUtils.client.world.raycast(new RaycastContext(origin, end, ShapeType.OUTLINE, FluidHandling.NONE, camera));
   }

   private BlockPos findTargetChest() {
      if (minecraftClient.player == null || minecraftClient.world == null) {
         return null;
      }
      BlockPos origin = minecraftClient.player.getBlockPos();
      Vec3d playerPosition = minecraftClient.player.getPos();
      int radius = (int)Math.ceil((double)this.range.getValue().floatValue());
      BlockPos nearest = null;
      double nearestDistance = Double.MAX_VALUE;
      ChestTracker tracker = Southside.INSTANCE.getChestTracker();
      for (int x = -radius; x <= radius; x++) {
         for (int y = -radius; y <= radius; y++) {
            for (int z = -radius; z <= radius; z++) {
               BlockPos candidate = origin.add(x, y, z);
               double distance = playerPosition.distanceTo(Vec3d.ofCenter(candidate));
               if (distance > (double)this.range.getValue().floatValue()) {
                  continue;
               }
               if (this.blockAllOpened.getValue() ? !tracker.chestPositions.contains(candidate) : !tracker.openedChestHistory.contains(candidate)) {
                  continue;
               }
               if (this.observedOpenedChests.contains(candidate) && this.isContainerBlock(candidate)
                  && !hasSolidBlockAbove(candidate) && this.isSpaceEmptyAt(candidate.up()) && distance < nearestDistance) {
                  nearest = candidate;
                  nearestDistance = distance;
               }
            }
         }
      }
      return nearest;
   }

   private boolean isSpaceEmptyAt(BlockPos pos) {
      return minecraftClient.world != null && minecraftClient.world.isSpaceEmpty(minecraftClient.player, new Box(pos));
   }

   public static boolean hasSolidBlockAbove(BlockPos pos) {
      return minecraftClient.world != null && isPlaceableFullCube(minecraftClient.world.getBlockState(pos.up()).getBlock());
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (minecraftClient.world != null && event.getPacket() instanceof BlockEventS2CPacket packet) {
         BlockState state = minecraftClient.world.getBlockState(packet.getPos());
         if (state.getBlock() instanceof ChestBlock && packet.getType() == 1 && packet.getData() == 1) {
            this.observedOpenedChests.add(packet.getPos());
         }
      }
   }

   private boolean isContainerBlock(BlockPos pos) {
      if (minecraftClient.world == null) {
         return false;
      }
      BlockState state = minecraftClient.world.getBlockState(pos);
      return state.getBlock() instanceof ChestBlock || state.getBlock() instanceof EnderChestBlock || state.getBlock() instanceof ShulkerBoxBlock;
   }

   private static boolean isPlaceableFullCube(Block block) {
      return !BLACKLISTED_BLOCKS.contains(block) && SlotUtils.isFullCubeBlock(block);
   }

   private static boolean isPlaceableBlockItem(Item item) {
      return item instanceof BlockItem blockItem && !BLACKLISTED_BLOCKS.contains(blockItem.getBlock()) && SlotUtils.isGoodForBridging(item);
   }

   private void updateDelay() {
      int minimum = this.minDelay.getValue().intValue();
      int maximum = this.maxDelay.getValue().intValue();
      if (minimum > maximum) {
         this.nextDelay = minimum;
      } else {
         int bound = maximum - minimum + 1;
         int offset = bound <= 1 ? 0 : RandomUtils.random.nextInt(1, bound);
         this.nextDelay = (long)(minimum + offset);
      }
   }

   private record BlockPlacementSlot(int inventorySlot, Hand hand) {
      private static boolean isSolidBottomFace(Block block) {
         BlockState state = block.getDefaultState();
         VoxelShape shape = state.getOutlineShape(EmptyBlockView.INSTANCE, BlockPos.ORIGIN);
         return Block.isFaceFullSquare(shape, Direction.DOWN);
      }

      private boolean hasBlockItem() {
         if (this.hand == Hand.OFF_HAND) {
            ItemStack offhand = minecraftClient.player.getOffHandStack();
            if (!offhand.isEmpty() && offhand.getItem() instanceof BlockItem) {
               return isSolidBottomFace(Block.getBlockFromItem(offhand.getItem()));
            }
         }
         ItemStack stack = minecraftClient.player.getInventory().getStack(this.inventorySlot);
         return !stack.isEmpty() && stack.getItem() instanceof BlockItem && isSolidBottomFace(Block.getBlockFromItem(stack.getItem()));
      }
   }
}
