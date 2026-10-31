package dev.southside.event.impl;

import lombok.Generated;
import net.minecraft.client.world.ClientWorld;

public class SetWorldEvent {
   public static Object unusedPlaceholder = new Object[0][9];
   public ClientWorld clientWorld;

   @Generated
   public ClientWorld getWorld() {
      return this.clientWorld;
   }

   @Generated
   public SetWorldEvent(ClientWorld clientWorld) {
      this.clientWorld = clientWorld;
   }
}
