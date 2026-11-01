package dev.southside.event.events;

import lombok.Generated;
import net.minecraft.client.world.ClientWorld;

public class SetWorldEvent {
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
