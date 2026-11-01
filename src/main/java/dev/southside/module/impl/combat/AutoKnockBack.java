package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.player.KeyPearl;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.Stopwatch;
import dev.southside.utils.TrajectoryUtil;
import dev.southside.utils.combat.TargetFilter;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.rotation.RotationUtils;
import java.util.ArrayDeque;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;

public class AutoKnockBack extends Module {
   public Slider minRange = new Slider("Min Range", 3, 2, 10, 0.1F);
   public Slider maxRange = new Slider("Max Range", 8, 2, 16, 0.1F);
   public Slider delay = new Slider("Delay", 500, 0, 1000, 50);
   public Switch autoSwitchOnlyMainHand = new Switch("AutoSwitch(OnlyMainHand)", true);
   public Switch noSpecialItems = new Switch("No Special Items", true);
   public Switch prediction = new Switch("Prediction", true);
   public Slider predictTicks = new Slider("Predict Ticks", 4, 1, 10, 1);
   public Switch wallCheck = new Switch("Wall Check", true);
   public Stopwatch throwTimer = new Stopwatch();
   public PlayerEntity target;
   public int previousSlot = -1;
   public boolean throwQueued;

   public AutoKnockBack() {
      super(Category.Combat, "AutoKnockBack", "test");
   }

   public static Optional<PlayerEntity> findNearestPlayerInRange(float minRange, float maxRange) {
      double minDistanceSquared = (double)(minRange * minRange);
      double maxDistanceSquared = (double)(maxRange * maxRange);
      PlayerEntity nearestPlayer = null;
      double nearestDistanceSquared = Double.MAX_VALUE;
      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (entity instanceof PlayerEntity player && player.isAlive() && TargetFilter.isValidTarget(player)) {
            double distanceSquared = Module.minecraftClient.player.squaredDistanceTo(player);
            if (distanceSquared <= maxDistanceSquared && distanceSquared >= minDistanceSquared && distanceSquared < nearestDistanceSquared) {
               nearestDistanceSquared = distanceSquared;
               nearestPlayer = player;
            }
         }
      }
      return Optional.ofNullable(nearestPlayer);
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() != Stage.PRE || Module.minecraftClient.player == null || Module.minecraftClient.world == null || !this.prediction.getValue()) {
         return;
      }
      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (entity instanceof PlayerEntity player && player.isAlive() && TargetFilter.isValidTarget(player)) {
            double distanceSquared = Module.minecraftClient.player.squaredDistanceTo(player);
            double maximumDistance = this.maxRange.getValue().floatValue();
            if (distanceSquared <= maximumDistance * maximumDistance) {
               UUID uuid = player.getUuid();
               ArrayDeque<Vec3d> history = TrajectoryUtil.positionHistory.computeIfAbsent(uuid, TrajectoryUtil::createHistory);
               history.addLast(player.getPos());
               while (history.size() > 5) {
                  history.removeFirst();
               }
            }
         }
      }
   }

   @EventHandler
   public void onUpdate(RotationEvent event) {
      if (Module.minecraftClient.player == null || Module.minecraftClient.world == null || Module.minecraftClient.player.isUsingItem()) {
         return;
      }
      if (Southside.INSTANCE.getModuleManager().getModuleByClass(Scaffold.class).isEnabled()
         || Module.minecraftClient.currentScreen != null || Module.minecraftClient.options.attackKey.isPressed()) {
         return;
      }
      if (BowSpammer.active || KeyPearl.isPearlActionPending()) {
         return;
      }

      Optional<PlayerEntity> nearestPlayer = findNearestPlayerInRange(this.minRange.getValue().floatValue(), this.maxRange.getValue().floatValue());
      this.target = null;
      if (nearestPlayer.isEmpty()) {
         return;
      }
      this.target = nearestPlayer.get();
      PlayerEntity player = nearestPlayer.get();
      Rotation rotation;
      if (this.prediction.getValue()) {
         int predictionTicks = this.predictTicks.getValue().intValue();
         Vec3d predictedPosition = TrajectoryUtil.predictPosition(player, predictionTicks, this.wallCheck.getValue());
         rotation = TrajectoryUtil.getRotationTo(predictedPosition);
      } else {
         rotation = RotationUtils.getRotationToEntityPredictive(player);
      }
      if (!Module.minecraftClient.player.canSee(player)) {
         return;
      }
      if (!this.throwTimer.hasElapsed((double)this.delay.getValue().longValue())) {
         return;
      }

      boolean mainHandAvailable = this.autoSwitchOnlyMainHand.getValue() && this.findProjectileSlot() != -1;
      if (!mainHandAvailable && !this.hasUsableOffhandProjectile()) {
         return;
      }
      RotationUtils.rotationList.add(new Pair<>(rotation, 0));
      RotationUtils.strafeFixMode = Southside.INSTANCE.getModuleManager().getModuleByClass(StrafeFix.class).resolveMoveFixMode();
      this.throwQueued = true;
   }

   private static boolean isProjectileItem(ItemStack stack) {
      return stack.getItem() == Items.SNOWBALL || stack.getItem() == Items.EGG;
   }

   private boolean isUsableProjectile(ItemStack stack) {
      return isProjectileItem(stack) && (!this.noSpecialItems.getValue() || !stack.contains(DataComponentTypes.CUSTOM_NAME));
   }

   public boolean hasUsableOffhandProjectile() {
      return this.isUsableProjectile(Module.minecraftClient.player.getOffHandStack());
   }

   private int findProjectileSlot() {
      if (Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof EnderPearlItem
         || Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof BowItem
         || Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof CrossbowItem) {
         return -1;
      }
      for (int slot = 0; slot < 9; slot++) {
         if (this.isUsableProjectile(Module.minecraftClient.player.getInventory().getStack(slot))) {
            return slot;
         }
      }
      return -1;
   }

   @EventHandler
   public void onPreInputTick(RotationAppliedEvent event) {
      if (Module.minecraftClient.player == null) {
         return;
      }
      if (this.previousSlot != -1) {
         Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         this.previousSlot = -1;
      }
      if (!this.throwQueued || Module.minecraftClient.player.usingItem) {
         return;
      }

      if (this.throwTimer.hasElapsed((double)this.delay.getValue().longValue())
         && this.hasUsableOffhandProjectile() && !this.autoSwitchOnlyMainHand.getValue()) {
         this.throwProjectile(Hand.OFF_HAND);
      }
      if (this.throwTimer.hasElapsed((double)this.delay.getValue().longValue())) {
         int projectileSlot = this.findProjectileSlot();
         if (projectileSlot != -1 && this.autoSwitchOnlyMainHand.getValue()) {
            if (KillAura.targetList.isEmpty() && Module.minecraftClient.player.getInventory().getMainHandStack().getItem() != Items.BOW) {
               int slotToSwitch = this.findProjectileSlot();
               if (slotToSwitch != -1) {
                  this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                  Module.minecraftClient.player.getInventory().selectedSlot = slotToSwitch;
               }
            }
            if (isProjectileItem(Module.minecraftClient.player.getMainHandStack())) {
               this.throwProjectile(Hand.MAIN_HAND);
            }
         }
      }
   }

   private void throwProjectile(Hand hand) {
      ClientPlayerEntity player = Module.minecraftClient.player;
      ActionResult result = Module.minecraftClient.interactionManager != null
         ? Module.minecraftClient.interactionManager.interactItem(player, hand)
         : ActionResult.FAIL;
      if (result.isAccepted()) {
         Module.minecraftClient.player.swingHand(hand);
         this.throwTimer.reset();
         this.throwQueued = false;
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      TrajectoryUtil.clearHistory();
   }

   @Override
   public void initPostRunnable() {
      this.linkMinMax(this.minRange, this.maxRange);
      this.hideIf(this.predictTicks.getLabel(), () -> !this.prediction.getValue());
      this.hideIf(this.wallCheck.getLabel(), () -> !this.prediction.getValue());
   }
}
