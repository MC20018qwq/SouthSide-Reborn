package dev.southside.data;

import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public record InventorySlot(int slotIndex, int count) {

   @Override
   public int hashCode() {
      return this.slotIndex;
   }

   public boolean isHotbar() {
      String marker = Rotation.getMarker();
      int n;
      if (marker == null) {
         n = this.slotIndex;
      } else {
         if (this.slotIndex < 0) {
            return false;
         }

         n = this.slotIndex;
      }

      if (marker == null) {
         return n != 0;
      } else {
         return n <= 8;
      }
   }

   public int getSlot() {
      return this.slotIndex;
   }

   public boolean isValid() {
      String marker = Rotation.getMarker();
      int n;
      if (marker == null) {
         n = this.slotIndex;
      } else {
         if (this.slotIndex == -1) {
            return false;
         }

         n = 1;
      }

      return n != 0;
   }

   public boolean isMainHand() {
      boolean flag;
      if (this.getHand() == Hand.MAIN_HAND) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public boolean equals(Object obj) {
      String marker = Rotation.getMarker();
      Object obj2;
      if (marker == null) {
         obj2 = this;
      } else {
         if (this == obj) {
            return true;
         }

         obj2 = obj;
      }

      if (obj2 != null) {
         Class classValue = this.getClass();
         Object obj3;
         if (marker == null) {
            obj3 = classValue;
         } else {
            if (classValue != obj.getClass()) {
               return false;
            }

            obj3 = obj;
         }

         InventorySlot inventorySlot = (InventorySlot)obj3;
         int n;
         if (marker == null) {
            n = this.slotIndex;
         } else {
            if (this.slotIndex != inventorySlot.slotIndex) {
               return false;
            }

            n = 1;
         }

         return n != 0;
      } else {
         return false;
      }
   }

   public ItemStack getStack() {
      return MinecraftInstance.client.player.getInventory().getStack(this.slotIndex);
   }

   public boolean isArmorSlot() {
      String marker = Rotation.getMarker();
      int n;
      byte b;
      if (marker == null) {
         b = 36;
         n = this.slotIndex;
      } else {
         if (this.slotIndex < 36) {
            return false;
         }

         if (marker == null) {
            return this.slotIndex != 0;
         }

         b = 39;
         n = this.slotIndex;
      }

      return n <= b;
   }

   public boolean isMainInventory() {
      String marker = Rotation.getMarker();
      int n;
      byte b;
      if (marker == null) {
         b = 9;
         n = this.slotIndex;
      } else {
         if (this.slotIndex < 9) {
            return false;
         }

         if (marker == null) {
            return this.slotIndex != 0;
         }

         b = 35;
         n = this.slotIndex;
      }

      return n <= b;
   }

   public boolean isOffHand() {
      boolean flag;
      if (this.getHand() == Hand.OFF_HAND) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public int getCount() {
      return this.count;
   }

   public Hand getHand() {
      return this.slotIndex == 45 ? Hand.OFF_HAND : null;
   }
}
