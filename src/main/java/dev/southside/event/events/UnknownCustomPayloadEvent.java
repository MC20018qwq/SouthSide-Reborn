package dev.southside.event.events;

import lombok.Generated;
import net.minecraft.network.packet.CustomPayload;

public class UnknownCustomPayloadEvent {
   public CustomPayload customPayload;

   @Generated
   public UnknownCustomPayloadEvent(CustomPayload customPayload) {
      this.customPayload = customPayload;
   }

   @Generated
   public CustomPayload getPayload() {
      return this.customPayload;
   }
}
