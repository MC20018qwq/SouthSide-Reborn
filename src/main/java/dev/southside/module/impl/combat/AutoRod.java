package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.TimerUtil;
import dev.southside.utils.combat.TargetFilter;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.rotation.RotationUtils;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;

public class AutoRod extends Module {
   private static final double ROD_SPEED = 1.5;
   private static final double ROD_GRAVITY = 0.03;
   private static final int NO_ROD_SLOT = -1;
   private static final int OFFHAND_SLOT = -2;
   public final Slider delay = new Slider("Delay", 500, 100, 1000, 10);
   public final Slider minRange = new Slider("MinRange", 3.5, 3, 20, 0.1);
   public final Slider maxRange = new Slider("MaxRange", 12, 3, 20, 0.1);
   public final Slider fov = new Slider("Fov", 180.0F, 0.0F, 180.0F, 1.0F);
   public final Slider predictTicks = new Slider("Predict Ticks", 2, 0, 5, 1);
   public final Slider keepTime = new Slider("KeepTime", 500, 100, 2000, 10);
   private Rotation targetRotation;
   private final TimerUtil rodTimer = new TimerUtil();
   public boolean rodThrown;
   private long retractAt;
   private int previousSlot = -1;
   private Hand rodHand;
   private PlayerEntity target;
   private boolean castPending;

   public AutoRod() {
      super(Category.Combat, "AutoRod", "Automatically uses fishing rods");
   }

   @Override
   public void initPostRunnable() {
      this.linkMinMax(this.minRange, this.maxRange);
   }

   @Override
   public void onEnable() {
      this.rodTimer.reset();
      this.targetRotation = null;
      this.rodHand = null;
      this.target = null;
      this.castPending = false;
      this.rodThrown = false;
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.getPacket() instanceof PlayerInteractEntityC2SPacket) {
         this.cancelPendingCast();
      } else if (event.getPacket() instanceof PlayerInteractItemC2SPacket packet) {
         ItemStack stack = packet.getHand() == Hand.MAIN_HAND
            ? minecraftClient.player.getMainHandStack() : minecraftClient.player.getOffHandStack();
         if (!(stack.getItem() instanceof FishingRodItem)) {
            this.cancelPendingCast();
         }
      } else if (event.getPacket() instanceof PlayerActionC2SPacket packet && packet.getAction() == Action.START_DESTROY_BLOCK) {
         this.cancelPendingCast();
      }
   }

   private void cancelPendingCast() {
      this.castPending = false;
      this.targetRotation = null;
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null
         || minecraftClient.currentScreen != null || minecraftClient.player.isUsingItem()
         || Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class).isEnabled()) {
         return;
      }
      long now = System.currentTimeMillis();
      if (this.rodThrown) {
         if (this.target != null && minecraftClient.player.getPos().distanceTo(this.target.getPos()) < (double)this.minRange.getValue().floatValue()
            || now >= this.retractAt) {
            this.retractRod();
         }
      } else if (this.castPending) {
         this.castRod();
      } else {
         this.prepareCast(now);
      }
   }

   private void retractRod() {
      minecraftClient.interactionManager.interactItem(minecraftClient.player, this.rodHand);
      if (this.previousSlot != -1) {
         minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         this.previousSlot = -1;
      }
      this.rodThrown = false;
      this.cancelPendingCast();
      this.rodHand = null;
      this.target = null;
   }

   private void castRod() {
      int rodSlot = this.findRodSlot();
      if (rodSlot == NO_ROD_SLOT) {
         this.castPending = false;
         return;
      }
      Hand hand = rodSlot == OFFHAND_SLOT ? Hand.OFF_HAND : Hand.MAIN_HAND;
      this.rodHand = hand;
      if (rodSlot != OFFHAND_SLOT) {
         this.previousSlot = minecraftClient.player.getInventory().selectedSlot;
         minecraftClient.player.getInventory().selectedSlot = rodSlot;
      }
      minecraftClient.interactionManager.interactItem(minecraftClient.player, hand);
      this.rodThrown = true;
      this.cancelPendingCast();
   }

   private int findRodSlot() {
      if (minecraftClient.player == null) {
         return NO_ROD_SLOT;
      }
      ItemStack offhand = minecraftClient.player.getOffHandStack();
      if (!offhand.isEmpty() && offhand.getItem() instanceof FishingRodItem) {
         return OFFHAND_SLOT;
      }
      for (int slot = 0; slot < 9; slot++) {
         ItemStack stack = minecraftClient.player.getInventory().getStack(slot);
         if (!stack.isEmpty() && stack.getItem() instanceof FishingRodItem) {
            return slot;
         }
      }
      return NO_ROD_SLOT;
   }

   private void prepareCast(long now) {
      if (!this.rodTimer.hasPassed((long)this.delay.getValue().intValue())) {
         return;
      }
      List<Entity> candidates = KillAura.target != null
         ? KillAura.targetList
         : TargetFilter.getTargetsInRange(this.minRange.getValue().floatValue(), this.maxRange.getValue().floatValue());
      List<Entity> visibleTargets = candidates.stream().filter(this::isWithinFov).toList();
      if (visibleTargets.isEmpty() || this.findRodSlot() == NO_ROD_SLOT) {
         return;
      }
      if (!(visibleTargets.get(0) instanceof PlayerEntity player)) {
         return;
      }
      this.rodTimer.reset();
      double predictionDuration = this.keepTime.getValue().doubleValue() / 50.0;
      this.retractAt = now + (long)this.keepTime.getValue().intValue();
      this.target = player;
      Vec3d predictedPosition = this.predictTargetPosition(player, predictionDuration);
      if (predictedPosition == null || this.isThrowPathBlocked(predictedPosition, predictionDuration)) {
         return;
      }
      this.targetRotation = RotationUtils.getPlayerRotationToPoint(predictedPosition);
      RotationUtils.rotationList.add(new Pair<>(this.targetRotation, 0));
      RotationUtils.strafeFixMode = Southside.INSTANCE.getModuleManager().getModuleByClass(StrafeFix.class).resolveMoveFixMode();
      this.castPending = true;
   }

   private Vec3d predictTargetPosition(Entity entity, double ticks) {
      if (minecraftClient.world == null) {
         return null;
      }
      Vec3d velocity = entity.getPos().subtract(entity.prevX, entity.prevY, entity.prevZ);
      double x = entity.getX() + velocity.x * ticks;
      double y = entity.getY() + velocity.y * ticks;
      double z = entity.getZ() + velocity.z * ticks;
      return new Vec3d(x, y + (double)entity.getStandingEyeHeight(), z);
   }

   private boolean isThrowPathBlocked(Vec3d targetPosition, double ticks) {
      if (minecraftClient.player == null || minecraftClient.world == null) {
         return true;
      }
      List<Vec3d> path = this.traceThrowPath(targetPosition, ticks);
      for (int index = 0; index < path.size() - 1; index++) {
         BlockHitResult hit = minecraftClient.world.raycast(
            new RaycastContext(path.get(index), path.get(index + 1), ShapeType.COLLIDER, FluidHandling.NONE, minecraftClient.player)
         );
         if (hit.getType() == Type.BLOCK) {
            BlockPos pos = hit.getBlockPos();
            if (!minecraftClient.world.getBlockState(pos).isAir()
               && !minecraftClient.world.getBlockState(pos).getCollisionShape(minecraftClient.world, pos).isEmpty()) {
               return true;
            }
         }
      }
      return false;
   }

   public boolean isWithinFov(Entity entity) {
      float maxAngle = this.fov.getValue().floatValue();
      return RotationUtils.getAngleDifferenceToEntity(entity) <= maxAngle;
   }

   public double getPredictScale(Entity entity) {
      double distance = entity.getPos().distanceTo(minecraftClient.player.getPos());
      return Math.max(distance / 8.0, 1.0);
   }

   public List<Vec3d> traceThrowPath(Vec3d targetPosition, double ticks) {
      if (minecraftClient.player == null) {
         return List.of();
      }
      List<Vec3d> path = new ArrayList<>();
      Vec3d origin = new Vec3d(minecraftClient.player.getX(), minecraftClient.player.getEyeY(), minecraftClient.player.getZ());
      Vec3d direction = targetPosition.subtract(origin).normalize();
      Vec3d velocity = direction.multiply(ROD_SPEED);
      Vec3d position = origin;
      path.add(origin);
      int steps = (int)Math.ceil(ticks);
      for (int tick = 0; tick < steps; tick++) {
         position = position.add(velocity);
         velocity = velocity.add(0.0, -ROD_GRAVITY, 0.0);
         path.add(position);
      }
      return path;
   }
}
