package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;

public class UpdateHeldItemsEvent extends Event {
   public static Object object = new Object[0][9];
   public Hand hand;
   public ItemStack itemStack;

   @Generated
   public UpdateHeldItemsEvent(Hand hand, ItemStack itemStack) {
      this.hand = hand;
      this.itemStack = itemStack;
   }

   @Generated
   public void setItemStack(ItemStack itemStack) {
      this.itemStack = itemStack;
   }

   @Generated
   public Hand getHand() {
      return this.hand;
   }

   @Generated
   public ItemStack getItemStack() {
      return this.itemStack;
   }
}
