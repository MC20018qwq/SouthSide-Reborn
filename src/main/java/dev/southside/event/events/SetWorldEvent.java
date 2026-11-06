package dev.southside.event.events;

import net.minecraft.client.world.ClientWorld;

public class SetWorldEvent {
   public ClientWorld clientWorld;

   public ClientWorld getWorld() {
      return this.clientWorld;
   }

   public SetWorldEvent(ClientWorld clientWorld) {
      this.clientWorld = clientWorld;
   }
}
