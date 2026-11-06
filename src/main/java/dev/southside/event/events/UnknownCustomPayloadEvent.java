package dev.southside.event.events;

import net.minecraft.network.packet.CustomPayload;

public class UnknownCustomPayloadEvent {
   public CustomPayload customPayload;

   public UnknownCustomPayloadEvent(CustomPayload customPayload) {
      this.customPayload = customPayload;
   }

   public CustomPayload getPayload() {
      return this.customPayload;
   }
}
