package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class UpdateHeldItemEvent extends Event {
   public Hand hand;
   public ItemStack itemStack;

   public UpdateHeldItemEvent(Hand hand, ItemStack itemStack) {
      this.hand = hand;
      this.itemStack = itemStack;
   }

   public void setItemStack(ItemStack itemStack) {
      this.itemStack = itemStack;
   }

   public void setItem(ItemStack item) {
      this.itemStack = item;
   }

   public Hand getHand() {
      return this.hand;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }
}
