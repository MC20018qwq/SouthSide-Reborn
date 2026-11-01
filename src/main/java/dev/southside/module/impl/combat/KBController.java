package dev.southside.module.impl.combat;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.orbit.EventHandler;
import dev.southside.event.Stage;
import dev.southside.event.events.AttackEntityEvent;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.utils.EnchantmentUtil;
import dev.southside.utils.misc.Pair;
import dev.southside.utils.types.Rotation;
import dev.southside.utils.rotation.RotationUtils;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

public class KBController extends Module {
   public final Slider horizontalAngle = new Slider("Horizontal Angle", 0.0, -180.0, 180.0, 1.0);
   public final Switch onlyKnockbackEnchantment = new Switch("Only KB Enchant", false);
   private Entity target;
   private Rotation targetRotation;
   private boolean rotationReached;
   private boolean replayingAttack;

   public KBController() {
      super(Category.Combat, "KB Controller", "Control attack knockback direction");
   }

   @Override
   public int rotationPriority() {
      return 2;
   }

   public boolean hasActiveRotation() {
      return this.isEnabled() && this.target != null;
   }

   @Override
   public void onEnable() {
      this.resetState();
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      this.resetState();
   }

   private void resetState() {
      this.target = null;
      this.targetRotation = null;
      this.rotationReached = false;
      this.replayingAttack = false;
   }

   @EventHandler(priority = 200)
   public void onAttackEntity(AttackEntityEvent event) {
      if (event.phase != Stage.PRE || minecraftClient.player == null || minecraftClient.world == null) {
         return;
      }
      if (this.replayingAttack) {
         this.replayingAttack = false;
         return;
      }
      if (event.entity == null || !event.entity.isAlive()) {
         return;
      }
      if (this.onlyKnockbackEnchantment.getValue()
         && EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, minecraftClient.player.getMainHandStack()) <= 0) {
         return;
      }
      event.setCancelled(true);
      this.target = event.entity;
      Rotation rotation = RotationUtils.getRotation();
      if (rotation == null) {
         rotation = RotationUtils.client.player == null
            ? new Rotation(0.0F, 0.0F)
            : new Rotation(RotationUtils.client.player.getYaw(), RotationUtils.client.player.getPitch());
      }
      float yaw = MathHelper.wrapDegrees(rotation.yaw + this.horizontalAngle.getValue().floatValue());
      this.targetRotation = new Rotation(yaw, rotation.pitch);
      this.rotationReached = false;
   }

   @EventHandler(priority = 100)
   public void onUpdate(RotationEvent event) {
      if (minecraftClient.player == null || minecraftClient.world == null || this.target == null || this.targetRotation == null) {
         return;
      }
      if (!this.target.isAlive()) {
         this.resetState();
      } else if (!this.rotationReached) {
         RotationUtils.rotationList.add(new Pair<>(this.targetRotation, this.rotationPriority()));
      }
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (event.getPhase() != Stage.POST || minecraftClient.player == null || minecraftClient.world == null
         || this.target == null || this.targetRotation == null) {
         return;
      }
      if (!this.target.isAlive()) {
         this.resetState();
      } else if (!this.rotationReached) {
         float yawError = Math.abs(MathHelper.wrapDegrees(event.getYaw() - this.targetRotation.yaw));
         float pitchError = Math.abs(event.getPitch() - this.targetRotation.pitch);
         if (yawError < 1.0F && pitchError < 1.0F) {
            this.rotationReached = true;
         }
      }
   }

   @EventHandler(priority = -200)
   public void onPlayerTick(PlayerTickEvent event) {
      if (!this.rotationReached || minecraftClient.player == null || minecraftClient.world == null
         || this.target == null || minecraftClient.interactionManager == null) {
         return;
      }
      if (!this.target.isAlive()) {
         this.resetState();
         return;
      }
      this.replayingAttack = true;
      minecraftClient.interactionManager.attackEntity(minecraftClient.player, this.target);
      minecraftClient.player.swingHand(Hand.MAIN_HAND);
      this.resetState();
   }
}
