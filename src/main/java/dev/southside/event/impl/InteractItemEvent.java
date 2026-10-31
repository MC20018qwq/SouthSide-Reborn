package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class InteractItemEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public Hand hand;
   public ItemStack itemStack;

   @Generated
   public ItemStack getItemStack() {
      return this.itemStack;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }

   @Generated
   public InteractItemEvent(Hand hand, ItemStack itemStack) {
      this.hand = hand;
      this.itemStack = itemStack;
   }
}
