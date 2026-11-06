package dev.southside.event.events;

import dev.southside.event.Event;
import dev.southside.event.PacketDirection;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;

public class PacketEvent extends Event {
   public PacketDirection direction;
   public Packet packet;
   public ClientConnection clientConnection;

   public PacketEvent(PacketDirection direction, Packet<?> packet, ClientConnection clientConnection) {
      this.direction = direction;
      this.packet = packet;
      this.clientConnection = clientConnection;
   }

   public void setPacket(Packet<?> packet) {
      this.packet = packet;
   }

   public PacketDirection getDirection() {
      return this.direction;
   }

   public boolean isSend() {
      return this.direction == PacketDirection.SEND;
   }

   public Packet<?> getPacket() {
      return this.packet;
   }

   public ClientConnection getConnection() {
      return this.clientConnection;
   }
}
