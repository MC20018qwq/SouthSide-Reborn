package dev.southside.utils.player;

import dev.southside.utils.MinecraftInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class InventoryItemSearch {
   public static int findSlotWithItem(int startSlot, int endSlot, Item item) {
      for (int slot = startSlot; slot < endSlot; slot++) {
         ItemStack stack = MinecraftInstance.client.player.getInventory().getStack(slot);
         if (stack != null && stack.getItem() == item) {
            return slot;
         }
      }

      return -1;
   }
}
