package dev.southside.util.network;

import lombok.Generated;
import net.minecraft.network.packet.CustomPayload;

public class CustomPayloadWrapper {
   public static Object scratchBuffer = new Object[0][9];
   public CustomPayload customPayload;

   @Generated
   public CustomPayloadWrapper(CustomPayload customPayload) {
      this.customPayload = customPayload;
   }

   @Generated
   public CustomPayload getPayload() {
      return this.customPayload;
   }
}
