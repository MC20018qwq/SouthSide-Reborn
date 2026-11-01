package dev.southside.utils.network;

import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.TickEvent;
import dev.southside.utils.MinecraftInstance;
import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.CustomPayload.Id;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.util.Identifier;

public class CustomPayloadManager implements MinecraftInstance {
   public static final List<Runnable> pendingTasks = new ArrayList<>();
   public static final List<Identifier> channels = new ArrayList<>();

   public static void addChannel(Identifier channel) {
      if (!channels.contains(channel)) {
         channels.add(channel);
      }
   }

   public static void sendPayload(Identifier channel, PacketByteBuf buffer) {
      if (client.getNetworkHandler() != null) {
         client.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(new CustomPayloadManager.RawPayload(channel, buffer)));
      }
   }

   public static void appendBuffer(PacketByteBuf target, PacketByteBuf source) {
      target.writeBytes(source.copy());
   }

   public static void checkSize(PacketByteBuf buffer) {
      int size = buffer.readableBytes();
      if (size < 0 || size > 1145140) {
         throw new IllegalArgumentException("Payload may not be larger than " + 1145140 + " bytes");
      }
   }

   public static void postTask(Runnable runnable) {
      pendingTasks.add(runnable);
   }

   @EventHandler(
      priority = 11451
   )
   public static void onClientTickPost(TickEvent event) {
      if (event.state == Stage.PRE && isInGame() && client.getNetworkHandler() != null) {
         for (Runnable runnable : pendingTasks) {
            runnable.run();
         }

         pendingTasks.clear();
      }
   }

   public static PacketByteBuf copyBufferAndClear(PacketByteBuf buffer) {
      checkSize(buffer);
      PacketByteBuf copy = new PacketByteBuf(Unpooled.buffer());
      copy.writeBytes(buffer.copy());
      buffer.skipBytes(buffer.readableBytes());
      return copy;
   }

   public static boolean isInGame() {
      return client != null && client.player != null && client.world != null;
   }

   public static class RawPayload implements CustomPayload {
      public Identifier channel;
      public PacketByteBuf data;

      public static CustomPayloadManager.RawPayload create(Identifier channel, PacketByteBuf buffer) {
         return new CustomPayloadManager.RawPayload(channel, CustomPayloadManager.copyBufferAndClear(buffer));
      }

      @Override
      public Id<? extends CustomPayload> getId() {
         return new Id<>(this.channel);
      }

      public static PacketCodec<PacketByteBuf, RawPayload> codecForChannel(Identifier channel) {
         return CustomPayload.codecOf(RawPayload::write, buffer -> create(channel, buffer));
      }

      public RawPayload(Identifier channel, PacketByteBuf data) {
         this.channel = channel;
         this.data = data;
      }

      public void write(PacketByteBuf buffer) {
         CustomPayloadManager.appendBuffer(buffer, this.data);
      }
   }
}
