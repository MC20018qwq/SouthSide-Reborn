package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class InteractItemEvent extends Event {
   public Hand hand;
   public ItemStack itemStack;

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public Hand getHand() {
      return this.hand;
   }

   public InteractItemEvent(Hand hand, ItemStack itemStack) {
      this.hand = hand;
      this.itemStack = itemStack;
   }
}
