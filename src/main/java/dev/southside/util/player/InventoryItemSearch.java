package dev.southside.util.player;

import dev.southside.util.MinecraftInstance;
import dev.southside.utils.MinecraftTickTimerUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class InventoryItemSearch {
   public static int findSlotWithItem(int n, int n2, int n3, Item item) {
      MinecraftTickTimerUtils.getMarker();
      int n4 = n;

      while (n4 < n3) {
         ItemStack stack = MinecraftInstance.client.player.getInventory().getStack(n4);
         if (n2 >= 0) {
            if (stack != null && stack.getItem() == item) {
               return n4;
            }

            n4++;
         }
      }

      return -1;
   }
}
