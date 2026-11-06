package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import cc.polyfrost.oneconfig.renderer.NanoVGHelper;
import cc.polyfrost.oneconfig.renderer.font.Fonts;
import dev.southside.Southside;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.ItemUseEvent;
import dev.southside.event.events.MovementInputEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.manager.ServerPacketManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.misc.AutoGApple;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.AttackCounter;
import dev.southside.utils.combat.TargetFilter;
import dev.southside.utils.math.RayBoxIntersection;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.player.MovementUtils;
import dev.southside.utils.player.PlayerUtils;
import dev.southside.utils.raytrace.ClientRayTraceUtil;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.types.Rotation;
import java.awt.Color;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Velocity extends Module {
   public final Switch debug = new Switch("Debug", false);
   public final Switch debugFails = new Switch("Debug Fails", false);
   public final Switch showDelayHud = new Switch("Delay HUD", false);
   public final Switch fireballCooldown = new Switch("Fireball Cooldown", true);
   public final Switch modernCombat = new Switch("1.9+", false);
   public final Switch partialReplay = new Switch("Test Mode", true);
   public final Switch waitForGround = new Switch("Delay Till Ground", false);
   public final Slider targetHorizontalSpeed = new Slider("Target Motion", 0.15, 0.05, 0.5, 0.05);
   public final Switch multiTarget = new Switch("Multi Target", true);
   public final Slider releaseDistance = new Slider("Release Distance", 1.6, 0.1, 3.0, 0.1);
   public static boolean velocityHeld;
   public static int pendingAttacks;
   private int fireballCooldownTicks;
   private Entity reductionTarget;
   private EntityVelocityUpdateS2CPacket heldVelocityPacket;

   public Velocity() {
      super(Category.Combat, "Velocity", "Reduce KnockBack");
   }

   @Override
   public void onEnable() {
      this.resetHeldVelocity();
   }

   @Override
   public void onDisable() {
      this.resetHeldVelocity();
   }

   @Override
   public void reset() {
      this.resetHeldVelocity();
   }

   private void resetHeldVelocity() {
      if (!velocityHeld) {
         return;
      }
      this.reductionTarget = null;
      if (!NoSlowTest.holding) {
         ServerPacketManager.reset(false);
      }
      velocityHeld = false;
      pendingAttacks = 0;
      this.heldVelocityPacket = null;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      this.reductionTarget = null;
      this.fireballCooldownTicks = 0;
      velocityHeld = false;
      pendingAttacks = 0;
      this.heldVelocityPacket = null;
   }

   private boolean isReadyToReduce() {
      return minecraftClient.player != null && !minecraftClient.player.isUsingItem() && minecraftClient.player.isSprinting()
         && (minecraftClient.player.isOnGround() || !this.waitForGround.getValue());
   }

   @EventHandler
   public void onPreInputTick(RotationAppliedEvent event) {
      if (this.fireballCooldownTicks > 0 || minecraftClient.player == null || minecraftClient.world == null) {
         return;
      }
      if (velocityHeld && ServerPacketManager.deSyncing && this.isReadyToReduce()) {
         Entity target = this.resolveAuraTarget();
         if (target != null && RayBoxIntersection.clampToBox(minecraftClient.player.getEyePos(), KillAura.target.getBoundingBox())
            .distanceTo(minecraftClient.player.getEyePos()) <= this.releaseDistance.getValue().doubleValue()) {
            this.synchronizeHeldVelocity(true);
         }
      }
      if (pendingAttacks > 0) {
         pendingAttacks--;
         if (this.modernCombat.getValue()) {
            this.performModernReduction();
         } else {
            this.performLegacyReduction();
         }
      }
   }

   private Entity resolveAuraTarget() {
      if (KillAura.target == null) {
         return null;
      }
      if (!Southside.INSTANCE.getModuleManager().getModuleByClass(KillAura.class).canAttackThroughRaycast(KillAura.target)) {
         Vec3d eyePosition = ClientRayTraceUtil.eyePos;
         Vec3d closestPoint = RayBoxIntersection.clampToBox(ClientRayTraceUtil.eyePos, KillAura.target.getBoundingBox());
         Vec3d offset = closestPoint.subtract(eyePosition);
         double horizontalDistance = MathHelper.hypot(offset.x, offset.z);
         float yaw = (float)(MathHelper.atan2(offset.z, offset.x) * (180.0 / Math.PI)) - 90.0F;
         float pitch = (float)(-(MathHelper.atan2(offset.y, horizontalDistance) * (180.0 / Math.PI)));
         Rotation rotation = new Rotation(yaw, pitch);
         if (!ClientRayTraceUtil.overBox(rotation.yaw, rotation.pitch, 3.0, KillAura.target.getBoundingBox())) {
            return null;
         }
         RotationUtils.rotation = new Rotation(rotation.yaw, rotation.pitch, rotation.targetPosition, rotation.sourcePosition);
      }
      return KillAura.target;
   }

   private void synchronizeHeldVelocity(boolean stopAfterVelocity) {
      if (this.partialReplay.getValue()) {
         this.replayRetainingHold(stopAfterVelocity);
      } else {
         ServerPacketManager.reset(false);
      }
      velocityHeld = false;
      this.heldVelocityPacket = null;
      if (minecraftClient.player == null) {
         pendingAttacks = 0;
         return;
      }
      double speed = new Vec3d(minecraftClient.player.getVelocity().getX(), 0.0, minecraftClient.player.getVelocity().getZ()).length();
      pendingAttacks = this.calculateRequiredAttacks(speed);
      this.debugInfo("Sync, ticks used: 0 calculated attacks: " + pendingAttacks + ".");
   }

   private int calculateRequiredAttacks(double speed) {
      if (speed < this.targetHorizontalSpeed.getValue().doubleValue()) {
         return 0;
      }
      for (int attacks = 1; attacks <= 8; attacks++) {
         speed *= 0.6;
         if (speed < this.targetHorizontalSpeed.getValue().doubleValue()) {
            return attacks;
         }
      }
      return 9;
   }

   private void replayRetainingHold(boolean stopAfterVelocity) {
      if (ServerPacketManager.client.getNetworkHandler() == null) {
         ServerPacketManager.releaseAll();
         return;
      }
      boolean velocityApplied = false;
      while (true) {
         LinkedBlockingQueue<Object> queue = ServerPacketManager.packetQueue;
         Packet<?> packet;
         synchronized (queue) {
            Object queued = ServerPacketManager.packetQueue.poll();
            if (queued instanceof Packet<?> queuedPacket) {
               packet = queuedPacket;
            } else if (queued instanceof Runnable action) {
               action.run();
               continue;
            } else {
               ServerPacketManager.deSyncTick = 0;
               break;
            }
         }
         if (packet instanceof KeepAliveC2SPacket) {
            ServerPacketManager.deSyncTick = Math.max(0, ServerPacketManager.deSyncTick - 1);
            if (velocityApplied) {
               break;
            }
         } else {
            MovementUtils.onPacketReceived(packet);
            try {
               ServerPacketManager.applyQueuedPacket(packet);
            } catch (Exception exception) {
               Southside.LOGGER.error("Unexpected error in Velocity", exception);
            }
            if (stopAfterVelocity && packet.equals(this.heldVelocityPacket)) {
               velocityApplied = true;
            }
         }
      }
   }

   private void finishPacketReplay() {
      if (pendingAttacks == 0 && this.partialReplay.getValue() && !velocityHeld) {
         this.debugInfo("Hit complete.");
         ServerPacketManager.reset(false);
      }
   }

   private void performModernReduction() {
      if (minecraftClient.player.getAttackCooldownProgress(0.0F) < 1.0F) {
         pendingAttacks = 1;
         return;
      }
      this.finishPacketReplay();
      if (this.reductionTarget == null) {
         this.reductionTarget = this.resolveAuraTarget();
      }
      if (this.reductionTarget == null) {
         this.reportMissingTarget();
         return;
      }
      PacketUtils.sendPacket(PlayerInteractEntityC2SPacket.attack(this.reductionTarget, false));
      PacketUtils.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
      minecraftClient.player.setVelocity(minecraftClient.player.getVelocity().multiply(0.6, 1.0, 0.6));
      AttackCounter.instance.recordAttack();
      KillAura.attackTimer.reset();
      this.debugInfo("1.9+ Reduced!");
      this.reductionTarget = null;
   }

   private void performLegacyReduction() {
      this.finishPacketReplay();
      if (this.reductionTarget == null) {
         this.reductionTarget = this.resolveAuraTarget();
      }
      if (this.reductionTarget != null) {
         if (minecraftClient.player.isSprinting()) {
            PacketUtils.sendPacket(PlayerInteractEntityC2SPacket.attack(this.reductionTarget, minecraftClient.player.isSneaking()));
            minecraftClient.player.setVelocity(minecraftClient.player.getVelocity().multiply(0.6, 1.0, 0.6));
            minecraftClient.player.swingHand(Hand.MAIN_HAND);
            AttackCounter.instance.recordAttack();
            KillAura.attackTimer.reset();
            KillAura.wasSprinting = minecraftClient.player.lastSprinting;
            this.debugInfo("Reduce.");
         } else if (this.debugFails.getValue()) {
            this.sendChatCaution("not sprinting.");
         }
         this.reductionTarget = null;
      } else {
         this.reportMissingTarget();
      }
   }

   private void reportMissingTarget() {
      if (!this.debugFails.getValue()) {
         return;
      }
      if (KillAura.target == null) {
         this.sendChatCaution("raytrace failed. no target.");
      } else {
         double distance = RayBoxIntersection.clampToBox(ClientRayTraceUtil.eyePos, KillAura.target.getBoundingBox()).distanceTo(ClientRayTraceUtil.eyePos);
         this.sendChatCaution("raytrace failed. dist: " + distance);
      }
   }

   @EventHandler(priority = -200)
   public void onUpdate(RotationEvent event) {
      if (minecraftClient.player == null) {
         this.resetHeldVelocity();
         return;
      }
      if (this.fireballCooldownTicks > 0) {
         this.fireballCooldownTicks--;
         this.resetHeldVelocity();
         return;
      }
      if (velocityHeld) {
         if (!ServerPacketManager.deSyncing) {
            this.resetHeldVelocity();
            this.debugCaution("Reset, reason: not desyncing.");
         } else {
            if (KillAura.target == null) {
               this.resetHeldVelocity();
               this.debugCaution("Reset, reason: aura no target.");
               return;
            }
            if ((this.isReadyToReduce() || this.multiTarget.getValue() && KillAura.targetList.size() > 1) && this.selectNearbyTarget()) {
               this.synchronizeHeldVelocity(false);
            }
         }
      }
      if (velocityHeld && pendingAttacks > 0) {
         minecraftClient.options.sprintKey.setPressed(true);
      }
   }

   private boolean selectNearbyTarget() {
      if (KillAura.target == null || minecraftClient.world == null) {
         return false;
      }
      for (Entity entity : minecraftClient.world.getEntities()) {
         if (entity instanceof PlayerEntity player) {
            Box bounds = entity.dimensions.getBoxAt(player.getPos());
            if (TargetFilter.isValidTarget(entity) && RayBoxIntersection.clampToBox(minecraftClient.player.getEyePos(), bounds)
               .distanceTo(minecraftClient.player.getEyePos()) <= this.releaseDistance.getValue().doubleValue()) {
               Vec3d closestPoint = RayBoxIntersection.clampToBox(ClientRayTraceUtil.eyePos, bounds);
               Rotation rotation = RotationUtils.getPlayerRotationToPoint(closestPoint);
               if (ClientRayTraceUtil.overBox(rotation.yaw, rotation.pitch, 3.0, bounds)) {
                  KillAura.targetList.add(entity);
                  KillAura.target = entity;
                  RotationUtils.rotationList.add(new Pair<>(rotation, 2));
                  return true;
               }
            }
         }
      }
      return false;
   }

   @EventHandler
   public void onKeyboardInputTick(MovementInputEvent event) {
      if (minecraftClient.currentScreen == null && (velocityHeld && ServerPacketManager.deSyncing || pendingAttacks > 0)) {
         event.setModified(true);
         event.setForward(true);
         event.setRight(false);
         event.setLeft(false);
         event.setBackward(false);
         event.setSprint(true);
      }
      if (pendingAttacks > 0) {
         event.setJump(false);
      }
      if (velocityHeld && ServerPacketManager.deSyncing && Criticals.mode.getCurrentValue().equalsIgnoreCase("Packet")
         && pendingAttacks <= 0 && PlayerUtils.onGroundTicks <= 1
         && Southside.INSTANCE.getModuleManager().getModuleByClass(Criticals.class).isEnabled() && KillAura.target != null
         && Southside.INSTANCE.getModuleManager().getModuleByClass(KillAura.class).canAttackThroughRaycast(KillAura.target)) {
         event.setJump(false);
      }
   }

   @EventHandler(priority = -200)
   public void onItemUse(ItemUseEvent event) {
      if (this.fireballCooldown.getValue() && !event.isCancelled() && minecraftClient.player != null
         && (minecraftClient.player.getOffHandStack().getItem().equals(Items.FIRE_CHARGE) || minecraftClient.player.getMainHandStack().getItem().equals(Items.FIRE_CHARGE))) {
         this.fireballCooldownTicks = 10;
      }
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (MinecraftClient.getInstance() == null || MinecraftClient.getInstance().player == null || MinecraftClient.getInstance().world == null
         || event.getDirection().equals(PacketDirection.SEND)) {
         return;
      }
      Packet<?> packet = event.getPacket();
      if (packet instanceof EntityVelocityUpdateS2CPacket velocity && velocity.getEntityId() == minecraftClient.player.getId() && this.fireballCooldownTicks <= 0) {
         boolean shouldHold = Southside.INSTANCE.getModuleManager().getModuleByClass(KillAura.class).isEnabled() && !AutoGApple.appleUsed
            && new Vec3d(velocity.getVelocityX(), 0.0, velocity.getVelocityZ()).length() >= this.targetHorizontalSpeed.asDouble();
         if (shouldHold && !NoSlowTest.holding) {
            velocityHeld = true;
            this.heldVelocityPacket = velocity;
            if (!ServerPacketManager.deSyncing) {
               ServerPacketManager.setup();
            }
         }
      }
      if (packet instanceof PlayerPositionLookS2CPacket && velocityHeld) {
         this.debugCaution("Flag Detected");
         this.fireballCooldownTicks = 2;
      }
   }

   private void debugInfo(String message) {
      if (this.debug.getValue()) {
         this.sendChatInfo(message);
      }
   }

   private void debugCaution(String message) {
      if (this.debug.getValue()) {
         this.sendChatCaution(message);
      }
   }

   @EventHandler
   public void onGameRendererRender(Render2DEvent event) {
      if (this.showDelayHud.getValue() && velocityHeld && ServerPacketManager.deSyncing) {
         NanoVGHelper renderer = NanoVGHelper.INSTANCE;
         renderer.setupAndDraw(true, context -> renderDelayHud(renderer, context));
      }
   }

   private static void renderDelayHud(NanoVGHelper renderer, long context) {
      String text = "Delaying SPacket Ticks: " + ServerPacketManager.deSyncTick;
      float textWidth = renderer.getTextWidth(context, text, 8.0F, Fonts.REGULAR);
      float x = ((float)minecraftClient.getWindow().getScaledWidth() - textWidth) / 2.0F;
      float y = (float)minecraftClient.getWindow().getScaledHeight() / 2.0F + 50.0F;
      renderer.drawTextWithFormatting(context, text, x, y, Color.WHITE.getRGB(), 8.0F, Fonts.REGULAR);
   }
}
