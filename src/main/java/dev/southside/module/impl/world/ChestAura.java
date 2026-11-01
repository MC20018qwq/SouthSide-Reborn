package dev.southside.module.impl.world;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.module.impl.player.Blink;
import dev.southside.module.impl.player.Stealer;
import dev.southside.utils.InventoryUtil;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.TimerUtil;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class ChestAura extends Module {
   public final Slider range = new Slider("Range", 4.0, 1.0, 8.0, 0.1);
   public final Slider minDelay = new Slider("Min Delay", 50, 0, 1000, 10);
   public final Slider maxDelay = new Slider("Max Delay", 150, 0, 1000, 10);
   public final Switch openStolenChest = new Switch("OpenStolenChest", false);
   public final Switch rayCast = new Switch("RayCast", true);
   public final Switch enderChest = new Switch("Ender Chest", false);
   public final Switch noMove = new Switch("NoMove", false);
   private final TimerUtil delayTimer = new TimerUtil();
   private final Random random = new Random();
   private long nextDelay;
   private BlockPos pendingChest;
   private int attackCooldownTicks;
   private boolean playerMoving;
   private Rotation lastAimRotation;

   public ChestAura() {
      super(Category.World, "ChestAura");
   }

   @EventHandler
   public void onAttackEntity(AttackEntityEvent event) {
      this.attackCooldownTicks = 10;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      this.playerMoving = false;
   }

   @Override
   public void onEnable() {
      this.delayTimer.reset();
      this.updateDelay();
      this.playerMoving = false;
   }

   @Override
   public void onDisable() {
      this.playerMoving = false;
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (minecraftClient.player == null || minecraftClient.world == null) {
         return;
      }
      if (this.attackCooldownTicks > 0) {
         this.attackCooldownTicks--;
         return;
      }
      if (!this.delayTimer.hasPassed(this.nextDelay)) {
         return;
      }
      ModuleManager modules = Southside.INSTANCE.getModuleManager();
      if (KillAura.target != null && modules.getModuleByClass(KillAura.class).isEnabled()
         || minecraftClient.player.isUsingItem() || modules.getModuleByClass(Scaffold.class).isEnabled()
         || modules.getModuleByClass(Blink.class).isEnabled() || minecraftClient.player.hurtTime != 0
         || minecraftClient.player.fallDistance > 3.0F || NoSlowTest.holding || minecraftClient.currentScreen != null
         || InventoryUtil.isInventoryFull(minecraftClient.player.getInventory()) || this.noMove.getValue() && this.playerMoving) {
         return;
      }
      BlockPos chest = this.findNearestChest();
      if (chest == null || !modules.getModuleByClass(Stealer.class).isEnabled() || modules.getModuleByClass(Scaffold.class).isEnabled()) {
         return;
      }
      this.aimAtChest(chest);
      this.pendingChest = chest;
   }

   private BlockPos findNearestChest() {
      BlockPos origin = minecraftClient.player.getBlockPos();
      Vec3d playerPosition = minecraftClient.player.getPos();
      int radius = (int)Math.ceil((double)this.range.getValue().floatValue());
      BlockPos nearest = null;
      double nearestDistance = Double.MAX_VALUE;
      for (int x = -radius; x <= radius; x++) {
         for (int y = -radius; y <= radius; y++) {
            for (int z = -radius; z <= radius; z++) {
               BlockPos candidate = origin.add(x, y, z);
               double distance = playerPosition.distanceTo(Vec3d.ofCenter(candidate));
               if (!Southside.INSTANCE.getChestTracker().chestPositions.contains(candidate) && this.isTargetContainer(candidate)
                  && !this.isBlockedAbove(candidate) && distance < nearestDistance) {
                  nearest = candidate;
                  nearestDistance = distance;
               }
            }
         }
      }
      return nearest;
   }

   @EventHandler
   public void onKeyboardInputTick(MovementInputEvent event) {
      this.playerMoving = this.noMove.getValue()
         && (event.isForward() || event.isBackward() || event.isLeft() || event.isRight() || event.isJump() || event.isSneak());
   }

   private boolean isTargetContainer(BlockPos pos) {
      if (minecraftClient.world == null) {
         return false;
      }
      BlockState state = minecraftClient.world.getBlockState(pos);
      return state.getBlock() instanceof ChestBlock || state.getBlock() instanceof EnderChestBlock && this.enderChest.getValue()
         || state.getBlock() instanceof ShulkerBoxBlock;
   }

   private boolean isNonContainerBlockState(BlockState state) {
      return !(state.getBlock() instanceof ChestBlock || state.getBlock() instanceof EnderChestBlock || state.getBlock() instanceof ShulkerBoxBlock);
   }

   private boolean isBlockedAbove(BlockPos pos) {
      if (minecraftClient.world == null) {
         return false;
      }
      BlockState above = minecraftClient.world.getBlockState(pos.up());
      return !(above.getBlock() instanceof LeavesBlock) && ChestWreck.hasSolidBlockAbove(pos);
   }

   private void updateDelay() {
      int minimum = this.minDelay.getValue().intValue();
      int maximum = this.maxDelay.getValue().intValue();
      this.nextDelay = minimum > maximum ? (long)minimum : (long)(minimum + this.random.nextInt(maximum - minimum + 1));
   }

   @EventHandler
   public void onPreInputTick(RotationAppliedEvent event) {
      if (this.pendingChest == null) {
         return;
      }
      this.openPendingChest();
      this.playerMoving = false;
      this.delayTimer.reset();
      this.updateDelay();
      this.pendingChest = null;
   }

   private void openPendingChest() {
      if (minecraftClient.player == null || minecraftClient.getNetworkHandler() == null) {
         return;
      }
      ModuleManager modules = Southside.INSTANCE.getModuleManager();
      if (!modules.getModuleByClass(Stealer.class).isEnabled() || modules.getModuleByClass(Scaffold.class).isEnabled()) {
         return;
      }
      Rotation rotation = RotationUtils.getRotation();
      if (rotation == null) {
         return;
      }
      BlockHitResult hit = ClientRayTraceUtil.getFacedBlock(rotation.yaw, rotation.pitch, this::isNonContainerBlockState);
      if (hit != null && (hit.getBlockPos().equals(this.pendingChest) || !this.rayCast.getValue())) {
         PacketUtils.sendSequencedPacket(sequence -> new PlayerInteractBlockC2SPacket(Hand.MAIN_HAND, hit, sequence));
         Southside.INSTANCE.getChestTracker().openedChests.offer(this.pendingChest);
      }
   }

   private void aimAtChest(BlockPos pos) {
      if (minecraftClient.player == null) {
         return;
      }
      ClientPlayerEntity player = RotationUtils.client.player;
      if (pos == null || player == null) {
         return;
      }
      Vec3d eyePosition = player.getEyePos();
      Vec3d point = RotationUtils.getRandomPointOnBlockFace(pos, Direction.UP);
      Vec3d offset = point.subtract(eyePosition);
      float yaw = (float)Math.toDegrees(Math.atan2(offset.z, offset.x)) - 90.0F;
      float pitch = (float)Math.toDegrees(-Math.atan2(offset.y, Math.sqrt(offset.x * offset.x + offset.z * offset.z)));
      Rotation rotation = new Rotation(yaw, pitch);
      BlockHitResult hit = ClientRayTraceUtil.getFacedBlock(rotation.yaw, rotation.pitch, this::isNonContainerBlockState);
      if (hit != null && hit.getBlockPos().equals(pos)) {
         this.lastAimRotation = rotation;
         RotationUtils.rotationList.add(new Pair<>(this.lastAimRotation, 1));
      }
   }
}
