package dev.southside.event.impl;

import dev.southside.event.Event;
import lombok.Generated;
import net.minecraft.network.packet.Packet;

public class QueuedPacketEvent extends Event {
   public static Object unusedPlaceholder = new Object[0][9];
   public Packet packet;

   @Generated
   public QueuedPacketEvent(Packet packet) {
      this.packet = packet;
   }

   @Generated
   public Packet getPacket() {
      return this.packet;
   }
}
