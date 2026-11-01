package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.Southside;
import dev.southside.event.events.RotationAppliedEvent;
import dev.southside.event.events.RotationEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ElapsedTimer;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.rotation.RotationUtils;
import dev.southside.utils.types.Rotation;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.potion.Potion;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;
import net.minecraft.util.Hand;

public class AutoPot extends Module {
   public final Slider health = new Slider("Health", 15, 0, 20, 1);
   public final Switch healing = new Switch("Healing", true);
   public final Switch speed = new Switch("Speed", false);
   public final Switch jumpBoost = new Switch("Jump Boost", false);
   public final Switch fireResistance = new Switch("Fire Resistance", false);
   public final Switch onlyGround = new Switch("Only Ground", true);
   public final Switch autoRefill = new Switch("Auto Refill", false);
   public final Slider delay = new Slider("Delay", 500, 100, 2000, 50);

   private final ElapsedTimer throwTimer = new ElapsedTimer();
   private final ElapsedTimer refillTimer = new ElapsedTimer();
   private final Map<PotionKind, Integer> refillSlots = new EnumMap<>(PotionKind.class);
   private boolean throwPending;
   private int potionSlot = -1;
   private int postThrowTicks = -1;

   public AutoPot() {
      super(Category.Player, "AutoPot", "Auto throw splash potions");
   }

   @Override
   public void onDisable() {
      throwPending = false;
      potionSlot = -1;
      postThrowTicks = -1;
      refillSlots.clear();
      super.onDisable();
   }

   @EventHandler
   public void onRotation(RotationEvent event) {
      if (mc.player == null || mc.world == null) {
         return;
      }
      if (postThrowTicks >= 0) {
         if (postThrowTicks > 0) {
            lookDown(89.0F);
         }
         postThrowTicks--;
         return;
      }
      if (mc.player.age <= 10 || onlyGround.getValue() && !mc.player.isOnGround()
         || !throwTimer.hasElapsed(delay.getValue().longValue())) {
         return;
      }
      if (autoRefill.getValue() && !mc.player.lastSprinting && refillTimer.hasElapsed(50L)) {
         refillHotbar();
         refillTimer.reset();
      }
      potionSlot = findNeededPotionSlot();
      throwPending = potionSlot != -1;
      if (throwPending) {
         lookDown(80.0F);
      }
   }

   @EventHandler
   public void onRotationApplied(RotationAppliedEvent event) {
      if (!throwPending || potionSlot == -1 || mc.player == null || mc.interactionManager == null) {
         throwPending = false;
         return;
      }
      throwPending = false;
      int previousSlot = mc.player.getInventory().selectedSlot;
      mc.player.getInventory().selectedSlot = potionSlot;
      try {
         if (mc.interactionManager.interactItem(mc.player, Hand.MAIN_HAND) instanceof Success success
            && success.swingSource() == SwingSource.CLIENT) {
            PacketUtils.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         }
      } finally {
         mc.player.getInventory().selectedSlot = previousSlot;
         mc.interactionManager.syncSelectedSlot();
      }
      potionSlot = -1;
      postThrowTicks = 1;
      throwTimer.reset();
   }

   private void lookDown(float pitch) {
      RotationUtils.setRotation(new Rotation(mc.player.getYaw(), pitch), rotationPriority());
   }

   private int findNeededPotionSlot() {
      for (PotionKind kind : PotionKind.values()) {
         if (!isPotionEnabled(kind)) {
            continue;
         }
         boolean needed = kind == PotionKind.HEALING
            ? mc.player.getHealth() < health.getValue().floatValue()
            : !mc.player.hasStatusEffect(kind.effect);
         if (needed) {
            int slot = findPotionSlot(kind, 0, 9);
            if (slot != -1) {
               return slot;
            }
         }
      }
      return -1;
   }

   private boolean isPotionEnabled(PotionKind kind) {
      return switch (kind) {
         case HEALING -> healing.getValue();
         case SPEED -> speed.getValue();
         case JUMP_BOOST -> jumpBoost.getValue();
         case FIRE_RESISTANCE -> fireResistance.getValue();
      };
   }

   private int findPotionSlot(PotionKind kind, int from, int to) {
      for (int slot = from; slot < to; slot++) {
         if (kind.matches(mc.player.getInventory().getStack(slot))) {
            return slot;
         }
      }
      return -1;
   }

   private void refillHotbar() {
      if (mc.interactionManager == null) {
         return;
      }
      Set<Integer> reserved = Southside.INSTANCE.getModuleManager().getModuleByClass(InvManager.class).getManagedHotbarSlots();
      // Keep the previous assignments reserved for this refill pass.
      reserved.addAll(refillSlots.values());
      for (PotionKind kind : PotionKind.values()) {
         Integer slot = refillSlots.get(kind);
         if (slot != null && !kind.matches(mc.player.getInventory().getStack(slot))) {
            refillSlots.remove(kind);
         }
      }
      for (PotionKind kind : PotionKind.values()) {
         if (!isPotionEnabled(kind) || findPotionSlot(kind, 0, 9) != -1) {
            continue;
         }
         int sourceSlot = findPotionSlot(kind, 9, 36);
         if (sourceSlot == -1) {
            continue;
         }
         int targetSlot = findFreeHotbarSlot(reserved);
         if (targetSlot != -1) {
            mc.interactionManager.clickSlot(0, sourceSlot, targetSlot, SlotActionType.SWAP, mc.player);
            refillSlots.put(kind, targetSlot);
            return;
         }
      }
   }

   private int findFreeHotbarSlot(Set<Integer> reserved) {
      for (int slot = 0; slot < 9; slot++) {
         if (!reserved.contains(slot) && mc.player.getInventory().getStack(slot).isEmpty()) {
            return slot;
         }
      }
      for (int slot = 0; slot < 9; slot++) {
         if (!reserved.contains(slot)) {
            return slot;
         }
      }
      return -1;
   }

   private enum PotionKind {
      HEALING(null, List.of(Potions.HEALING, Potions.STRONG_HEALING)),
      SPEED(StatusEffects.SPEED, List.of(Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS)),
      JUMP_BOOST(StatusEffects.JUMP_BOOST, List.of(Potions.LEAPING, Potions.LONG_LEAPING, Potions.STRONG_LEAPING)),
      FIRE_RESISTANCE(StatusEffects.FIRE_RESISTANCE, List.of(Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE));

      private final RegistryEntry<StatusEffect> effect;
      private final List<RegistryEntry<Potion>> variants;

      PotionKind(RegistryEntry<StatusEffect> effect, List<RegistryEntry<Potion>> variants) {
         this.effect = effect;
         this.variants = variants;
      }

      private boolean matches(ItemStack stack) {
         if (stack.isEmpty() || stack.getItem() != Items.SPLASH_POTION) {
            return false;
         }
         PotionContentsComponent contents = stack.get(DataComponentTypes.POTION_CONTENTS);
         return contents != null && variants.stream().anyMatch(contents::matches);
      }
   }
}
