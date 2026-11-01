package dev.southside.utils.network;

import lombok.Generated;
import net.minecraft.network.packet.Packet;

public class DelayedPacket {
   public final Packet packet;
   public final long queuedAt;

   @Generated
   public Packet getPacket() {
      return this.packet;
   }

   @Generated
   public long getQueuedAt() {
      return this.queuedAt;
   }

   public DelayedPacket(Packet<?> packet) {
      this.packet = packet;
      this.queuedAt = System.currentTimeMillis();
   }
}
