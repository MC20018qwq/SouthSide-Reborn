package dev.southside.event.impl;

import dev.southside.event.Event;
import dev.southside.event.PacketDirection;
import lombok.Generated;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;

public class ChannelRead0Event extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public Object connection;
   public Object packetListener;
   public Packet packet;
   public Object direction;

   @Generated
   public ChannelRead0Event(ClientConnection clientConnection, PacketListener packetListener, Packet<?> packet, PacketDirection packetDirection) {
      this.connection = clientConnection;
      this.packetListener = packetListener;
      this.packet = packet;
      this.direction = packetDirection;
   }
}
