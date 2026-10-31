package dev.southside.util.network;

import lombok.Generated;
import net.minecraft.network.packet.Packet;

public class PacketWrapper {
   public static Object unusedPlaceholder = new Object[0][9];
   public Packet packet;

   @Generated
   public PacketWrapper(Packet packet) {
      this.packet = packet;
   }

   @Generated
   public Packet getPacket() {
      return this.packet;
   }
}
