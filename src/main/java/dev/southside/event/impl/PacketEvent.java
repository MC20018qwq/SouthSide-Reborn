package dev.southside.event.impl;

import dev.southside.event.Event;
import dev.southside.event.PacketDirection;
import lombok.Generated;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;

public class PacketEvent extends Event {
   public PacketDirection fif$0;
   public Packet packet;
   public ClientConnection clientConnection;

   @Generated
   public PacketEvent(PacketDirection packetDirection, Packet<?> packet, ClientConnection clientConnection) {
      this.fif$0 = packetDirection;
      this.packet = packet;
      this.clientConnection = clientConnection;
   }

   @Generated
   public void setPacket(Packet<?> packet) {
      this.packet = packet;
   }

   @Generated
   public PacketDirection getDirection() {
      return this.fif$0;
   }

   public boolean isSend() {
      boolean flag;
      if (this.fif$0 == PacketDirection.SEND) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Generated
   public Packet<?> getPacket() {
      return this.packet;
   }

   @Generated
   public ClientConnection getConnection() {
      return this.clientConnection;
   }
}
