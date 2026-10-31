package dev.southside.module.impl.combat;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.AttackEntityEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.EnchantmentUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;

public class KBController extends Module {
   public final NumberSetting horizontalAngle = new NumberSetting("Horizontal Angle", 0.0, -180.0, 20288, 6821, 10986, 180.0, 1.0);
   public final BooleanSetting onlyKBEnchant = new BooleanSetting("Only KB Enchant", false);
   public Entity entity;
   public Rotation targetRotation;
   public boolean rotationReached;
   public boolean attackPending;

   public boolean hasActiveRotation() {
      boolean flag;
      if (this.isEnabled() && this.entity != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onDisable() {
      this.resetState();
   }

   @EventTarget(
      priority = 100
   )
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && this.entity != null && this.targetRotation != null) {
         if (!this.entity.isAlive()) {
            this.resetState();
         } else {
            if (!this.rotationReached) {
               Rotation targetRotation = this.targetRotation;
               int keyIndex = this.getKeyIndex();
               Rotation rotation = targetRotation;
               Rotation rotation2 = rotation;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation2, keyIndex));
            }
         }
      }
   }

   public KBController() {
      super(Category.Combat, "KB Controller", "Control attack knockback direction");
   }

   @Override
   public int getKeyIndex() {
      return 2;
   }

   @EventTarget(
      priority = 200
   )
   public void onAttackEntity(AttackEntityEvent attackEntityEvent) {
      if (attackEntityEvent.fmv$1 == EventPhase.PRE && Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (this.attackPending) {
            this.attackPending = false;
         } else if (attackEntityEvent.entity != null && attackEntityEvent.entity.isAlive()) {
            if (!this.onlyKBEnchant.getValue() || EnchantmentUtil.getLevel(Enchantments.KNOCKBACK, Module.minecraftClient.player.getMainHandStack()) > 0) {
               attackEntityEvent.setCancelled(true);
               this.entity = attackEntityEvent.entity;
               Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
                  ? RotationUtil.currentRotation
                  : (
                     RotationUtil.client.player == null && RotationUtil.currentRotation == null
                        ? new Rotation(0.0F, 0.0F)
                        : (
                           RotationUtil.currentRotation == null
                              ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                              : RotationUtil.currentRotation
                        )
                  );
               float f = MathHelper.wrapDegrees(rotation.yaw + this.horizontalAngle.getValue().floatValue());
               this.targetRotation = new Rotation(f, rotation.pitch);
               this.rotationReached = false;
            }
         }
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.resetState();
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (motionEvent.getPhase() == EventPhase.POST
         && Module.minecraftClient.player != null
         && Module.minecraftClient.world != null
         && this.entity != null
         && this.targetRotation != null) {
         if (!this.entity.isAlive()) {
            this.resetState();
         } else {
            if (!this.rotationReached) {
               float f = Math.abs(MathHelper.wrapDegrees(motionEvent.getYaw() - this.targetRotation.yaw));
               float f2 = Math.abs(motionEvent.getPitch() - this.targetRotation.pitch);
               if (f < 1.0F && f2 < 1.0F) {
                  this.rotationReached = true;
               }
            }
         }
      }
   }

   @EventTarget(
      priority = -200
   )
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      if (this.rotationReached
         && Module.minecraftClient.player != null
         && Module.minecraftClient.world != null
         && this.entity != null
         && Module.minecraftClient.interactionManager != null) {
         if (!this.entity.isAlive()) {
            this.resetState();
         } else {
            this.attackPending = true;
            Module.minecraftClient.interactionManager.attackEntity(Module.minecraftClient.player, this.entity);
            Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
            this.resetState();
         }
      }
   }

   public void resetState() {
      this.entity = null;
      this.targetRotation = null;
      this.rotationReached = false;
      this.attackPending = false;
   }

   @Override
   public void onEnable$k() {
      this.resetState();
   }
}
