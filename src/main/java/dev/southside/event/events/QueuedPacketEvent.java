package dev.southside.event.events;

import dev.southside.event.Event;
import net.minecraft.network.packet.Packet;

public class QueuedPacketEvent extends Event {
   public Packet packet;

   public QueuedPacketEvent(Packet packet) {
      this.packet = packet;
   }

   public Packet getPacket() {
      return this.packet;
   }
}
