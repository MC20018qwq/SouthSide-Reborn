package dev.southside.event.events;

import dev.southside.event.Event;
import dev.southside.event.PacketDirection;
import lombok.Generated;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;

public class ConnectionPacketEvent extends Event {
   public ClientConnection connection;
   public PacketListener packetListener;
   public Packet<?> packet;
   public PacketDirection direction;

   @Generated
   public ConnectionPacketEvent(ClientConnection clientConnection, PacketListener packetListener, Packet<?> packet, PacketDirection packetDirection) {
      this.connection = clientConnection;
      this.packetListener = packetListener;
      this.packet = packet;
      this.direction = packetDirection;
   }
}
