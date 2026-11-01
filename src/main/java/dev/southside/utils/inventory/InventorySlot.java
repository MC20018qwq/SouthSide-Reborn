package dev.southside.utils.inventory;

import dev.southside.utils.MinecraftInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public record InventorySlot(int slotIndex, int count) {

   @Override
   public int hashCode() {
      return this.slotIndex;
   }

   public boolean isHotbar() {
      return this.slotIndex >= 0 && this.slotIndex <= 8;
   }

   public int getSlot() {
      return this.slotIndex;
   }

   public boolean isValid() {
      return this.slotIndex != -1;
   }

   public boolean isMainHand() {
      return this.getHand() == Hand.MAIN_HAND;
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof InventorySlot other && this.slotIndex == other.slotIndex;
   }

   public ItemStack getStack() {
      return MinecraftInstance.client.player.getInventory().getStack(this.slotIndex);
   }

   public boolean isArmorSlot() {
      return this.slotIndex >= 36 && this.slotIndex <= 39;
   }

   public boolean isMainInventory() {
      return this.slotIndex >= 9 && this.slotIndex <= 35;
   }

   public boolean isOffHand() {
      return this.getHand() == Hand.OFF_HAND;
   }

   public int getCount() {
      return this.count;
   }

   public Hand getHand() {
      // Matches Meteor Client v0.5.8 FindItemResult: the selected inventory slot is the main hand.
      if (this.slotIndex == 45) {
         return Hand.OFF_HAND;
      }
      if (MinecraftInstance.client.player != null
         && this.slotIndex == MinecraftInstance.client.player.getInventory().selectedSlot) {
         return Hand.MAIN_HAND;
      }
      return null;
   }
}
