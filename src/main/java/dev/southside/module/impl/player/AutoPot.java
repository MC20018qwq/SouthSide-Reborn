package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ElapsedTimer;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.RotationUtil;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.potion.Potions;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult.Success;
import net.minecraft.util.ActionResult.SwingSource;

public class AutoPot extends Module {
   public final NumberSetting health = new NumberSetting("Health", 15, 0, 20, 1);
   public final BooleanSetting healing = new BooleanSetting("Healing", true);
   public final BooleanSetting speed = new BooleanSetting("Speed", false);
   public final BooleanSetting jumpBoost = new BooleanSetting("Jump Boost", false);
   public final BooleanSetting fireResistance = new BooleanSetting("Fire Resistance", false);
   public final BooleanSetting onlyGround = new BooleanSetting("Only Ground", true);
   public final BooleanSetting autoRefill = new BooleanSetting("Auto Refill", false);
   public final NumberSetting delay = new NumberSetting("Delay", 500, 100, 2000, 50);
   public final ElapsedTimer elapsedTimer = new ElapsedTimer();
   public final ElapsedTimer refillTimer = new ElapsedTimer();
   public boolean shouldThrow = false;
   public int potionSlot = -1;
   public int previousSlot = -1;
   public int id = -1;
   public int healingPotionSlot = -1;
   public int speedPotionSlot = -1;
   public int jumpBoostPotionSlot = -1;
   public int fireResistancePotionSlot = -1;

   public int findPotionTypeSlot(int n, RegistryEntry... registryEntries) {
      if (n == -1) {
         return -1;
      } else {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n);
         return this.isPotionOfType(stack, registryEntries) ? n : -1;
      }
   }

   public int findPotionSlotInInventory(RegistryEntry... registryEntries) {
      for (int i = 9; i < 36; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (this.isPotionOfType(stack, registryEntries)) {
            return i;
         }
      }

      return -1;
   }

   public AutoPot() {
      super(Category.Player, "AutoPot", "Auto throw splash potions");
   }

   public Set getLockedHotbarSlots() {
      HashSet hashSet = new HashSet();
      StealerB.getObfuscatedState();
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<InvManager> clazz = InvManager.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      InvManager invManager = (InvManager)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow();
      if (invManager != null && invManager.isEnabled()) {
         if (invManager.switchSword.getValue()) {
            hashSet.add(invManager.swordSlot.getValue().intValue() - 1);
         }

         if (invManager.switchBlock.getValue()) {
            hashSet.add(invManager.blockSlot.getValue().intValue() - 1);
         }

         if (invManager.switchPickaxe.getValue()) {
            hashSet.add(invManager.pickaxeSlot.getValue().intValue() - 1);
         }

         if (invManager.switchAxe.getValue()) {
            hashSet.add(invManager.axeSlot.getValue().intValue() - 1);
         }

         if (invManager.switchBowOrCrossbow.getValue()) {
            hashSet.add(invManager.bowSlot.getValue().intValue() - 1);
         }

         if (invManager.switchWaterBucket.getValue()) {
            hashSet.add(invManager.waterBucketSlot.getValue().intValue() - 1);
         }

         if (invManager.switchEnderPearl.getValue()) {
            hashSet.add(invManager.enderPearlSlot.getValue().intValue() - 1);
         }

         if (invManager.switchFireball.getValue()) {
            hashSet.add(invManager.fireballSlot.getValue().intValue() - 1);
         }

         if (invManager.switchGoldenApple.getValue()) {
            ModeSetting offhandItems = invManager.offhandItems;
            (new Object[1])[0] = "Golden Apple";
            ModeSetting modeSetting = offhandItems;
            String str = "Golden Apple";
            if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
               hashSet.add(invManager.goldenAppleSlot.getValue().intValue() - 1);
            }
         }

         if (invManager.switchEggsSnowballs.getValue() && InvManager.booleanSetting.getValue()) {
            ModeSetting offhandItems2 = invManager.offhandItems;
            (new Object[1])[0] = "Projectile";
            ModeSetting modeSetting2 = offhandItems2;
            String str2 = "Projectile";
            if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
               hashSet.add(invManager.eggsSnowballsSlot.getValue().intValue() - 1);
            }
         }

         if (invManager.switchRod.getValue()) {
            ModeSetting offhandItems3 = invManager.offhandItems;
            (new Object[1])[0] = "Fishing Rod";
            ModeSetting modeSetting3 = offhandItems3;
            String str3 = "Fishing Rod";
            if (!modeSetting3.options[modeSetting3.getValue()].equalsIgnoreCase(str3)) {
               hashSet.add(invManager.rodSlot.getValue().intValue() - 1);
            }
         }

         return hashSet;
      } else {
         return hashSet;
      }
   }

   public boolean isPotionOfType(ItemStack itemStack, RegistryEntry... registryEntries) {
      if (!itemStack.isEmpty() && itemStack.getItem() == Items.SPLASH_POTION) {
         PotionContentsComponent potionContentsComponent = itemStack.get(DataComponentTypes.POTION_CONTENTS);
         if (potionContentsComponent == null) {
            return false;
         } else {
            for (RegistryEntry registryEntry : registryEntries) {
               if (potionContentsComponent.matches(registryEntry)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public int findHealingPotionInHotbar() {
      return this.findPotionInHotbar(Potions.HEALING, Potions.STRONG_HEALING);
   }

   public int findPotionInHotbar(RegistryEntry... registryEntries) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
         if (this.isPotionOfType(stack, registryEntries)) {
            return i;
         }
      }

      return -1;
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.shouldThrow && this.potionSlot != -1 && Module.minecraftClient.player != null) {
         this.shouldThrow = false;
         this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
         Module.minecraftClient.player.getInventory().selectedSlot = this.potionSlot;
         if (Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND) instanceof Success success
            && success.swingSource() == SwingSource.CLIENT) {
            PacketDispatcher.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
         }

         Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         Module.minecraftClient.interactionManager.syncSelectedSlot();
         this.potionSlot = -1;
         this.previousSlot = -1;
         this.id = 1;
         this.elapsedTimer.reset();
      } else {
         this.shouldThrow = false;
      }
   }

   public int findFreeHotbarSlot(Set set) {
      for (int i = 0; i < 9; i++) {
         if (!set.contains(i) && Module.minecraftClient.player.getInventory().getStack(i).isEmpty()) {
            return i;
         }
      }

      for (int j = 0; j < 9; j++) {
         if (!set.contains(j)) {
            return j;
         }
      }

      return -1;
   }

   @Override
   public void onDisable() {
      this.shouldThrow = false;
      this.potionSlot = -1;
      this.previousSlot = -1;
      this.id = -1;
      this.healingPotionSlot = -1;
      this.speedPotionSlot = -1;
      this.jumpBoostPotionSlot = -1;
      this.fireResistancePotionSlot = -1;
   }

   public void refillPotionsToHotbar() {
      StealerB.getObfuscatedState();
      Set lockedHotbarSlots = this.getLockedHotbarSlots();
      HashSet hashSet = new HashSet(lockedHotbarSlots);
      if (this.healingPotionSlot != -1) {
         hashSet.add(this.healingPotionSlot);
      }

      if (this.speedPotionSlot != -1) {
         hashSet.add(this.speedPotionSlot);
      }

      if (this.jumpBoostPotionSlot != -1) {
         hashSet.add(this.jumpBoostPotionSlot);
      }

      if (this.fireResistancePotionSlot != -1) {
         hashSet.add(this.fireResistancePotionSlot);
      }

      this.healingPotionSlot = this.findPotionTypeSlot(this.healingPotionSlot, Potions.HEALING, Potions.STRONG_HEALING);
      this.speedPotionSlot = this.findPotionTypeSlot(this.speedPotionSlot, Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS);
      this.jumpBoostPotionSlot = this.findPotionTypeSlot(this.jumpBoostPotionSlot, Potions.LEAPING, Potions.LONG_LEAPING, Potions.STRONG_LEAPING);
      this.fireResistancePotionSlot = this.findPotionTypeSlot(this.fireResistancePotionSlot, Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE);
      if (this.healing.getValue() && this.findHealingPotionInHotbar() == -1) {
         int n = this.findPotionSlotInInventory(Potions.HEALING, Potions.STRONG_HEALING);
         if (n != -1) {
            int n2 = this.findFreeHotbarSlot(hashSet);
            if (n2 != -1) {
               Module.minecraftClient.interactionManager.clickSlot(0, n, n2, SlotActionType.SWAP, Module.minecraftClient.player);
               this.healingPotionSlot = n2;
               return;
            }
         }
      }

      if (this.speed.getValue() && this.findPotionInHotbar(Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS) == -1) {
         int n3 = this.findPotionSlotInInventory(Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS);
         if (n3 != -1) {
            int n4 = this.findFreeHotbarSlot(hashSet);
            if (n4 != -1) {
               Module.minecraftClient.interactionManager.clickSlot(0, n3, n4, SlotActionType.SWAP, Module.minecraftClient.player);
               this.speedPotionSlot = n4;
               return;
            }
         }
      }

      if (this.jumpBoost.getValue() && this.findPotionInHotbar(Potions.LEAPING, Potions.LONG_LEAPING, Potions.STRONG_LEAPING) == -1) {
         int n5 = this.findPotionSlotInInventory(Potions.LEAPING, Potions.LONG_LEAPING, Potions.STRONG_LEAPING);
         if (n5 != -1) {
            int n6 = this.findFreeHotbarSlot(hashSet);
            if (n6 != -1) {
               Module.minecraftClient.interactionManager.clickSlot(0, n5, n6, SlotActionType.SWAP, Module.minecraftClient.player);
               this.jumpBoostPotionSlot = n6;
               return;
            }
         }
      }

      if (this.fireResistance.getValue() && this.findPotionInHotbar(Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE) == -1) {
         int n7 = this.findPotionSlotInInventory(Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE);
         if (n7 != -1) {
            int n8 = this.findFreeHotbarSlot(hashSet);
            if (n8 != -1) {
               Module.minecraftClient.interactionManager.clickSlot(0, n7, n8, SlotActionType.SWAP, Module.minecraftClient.player);
               this.fireResistancePotionSlot = n8;
            }
         }
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (this.id >= 0) {
            if (this.id > 0) {
               Rotation rotation = new Rotation(Module.minecraftClient.player.getYaw(), 89.0F);
               int keyIndex = this.getKeyIndex();
               Rotation rotation2 = rotation;
               Rotation rotation3 = rotation2;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation3, keyIndex));
               this.id--;
            } else {
               this.id = -1;
            }
         } else if (Module.minecraftClient.player.age > 10) {
            if (!this.onlyGround.getValue() || Module.minecraftClient.player.isOnGround()) {
               if (this.elapsedTimer.hasElapsed(this.delay.getValue().longValue())) {
                  if (this.autoRefill.getValue() && !Module.minecraftClient.player.lastSprinting && this.refillTimer.hasElapsed(50L)) {
                     this.refillPotionsToHotbar();
                     this.refillTimer.reset();
                  }

                  this.potionSlot = -1;
                  if (this.healing.getValue() && Module.minecraftClient.player.getHealth() < this.health.getValue().floatValue()) {
                     this.potionSlot = this.findHealingPotionInHotbar();
                  }

                  if (this.potionSlot == -1 && this.speed.getValue() && !Module.minecraftClient.player.hasStatusEffect(StatusEffects.SPEED)) {
                     this.potionSlot = this.findPotionInHotbar(Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS);
                  }

                  if (this.potionSlot == -1 && this.jumpBoost.getValue() && !Module.minecraftClient.player.hasStatusEffect(StatusEffects.JUMP_BOOST)) {
                     this.potionSlot = this.findPotionInHotbar(Potions.LEAPING, Potions.LONG_LEAPING, Potions.STRONG_LEAPING);
                  }

                  if (this.potionSlot == -1 && this.fireResistance.getValue() && !Module.minecraftClient.player.hasStatusEffect(StatusEffects.FIRE_RESISTANCE)) {
                     this.potionSlot = this.findPotionInHotbar(Potions.FIRE_RESISTANCE, Potions.LONG_FIRE_RESISTANCE);
                  }

                  if (this.potionSlot == -1) {
                     this.shouldThrow = false;
                  } else {
                     Rotation rotation4 = new Rotation(Module.minecraftClient.player.getYaw(), 80.0F);
                     int keyIndex2 = this.getKeyIndex();
                     Rotation rotation5 = rotation4;
                     Rotation rotation6 = rotation5;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation6, keyIndex2));
                     this.shouldThrow = true;
                  }
               }
            }
         }
      }
   }
}
