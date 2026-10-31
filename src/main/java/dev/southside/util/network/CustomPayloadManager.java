package dev.southside.util.network;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.util.MinecraftInstance;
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

   public static void addChannel(Identifier identifier) {
      if (!channels.contains(identifier)) {
         channels.add(identifier);
      }
   }

   public static void sendPayload(Identifier identifier, PacketByteBuf packetByteBuf) {
      if (client.getNetworkHandler() != null) {
         client.getNetworkHandler().sendPacket(new CustomPayloadC2SPacket(new CustomPayloadManager.RawPayload(identifier, packetByteBuf)));
      }
   }

   public static void appendBuffer(PacketByteBuf packetByteBuf, PacketByteBuf packetByteBuf2) {
      packetByteBuf.writeBytes(packetByteBuf2.copy());
   }

   public static void checkSize(PacketByteBuf packetByteBuf) {
      int n = packetByteBuf.readableBytes();
      if (n < 0 || n > 1145140) {
         throw new IllegalArgumentException("Payload may not be larger than " + 1145140 + " bytes");
      }
   }

   public static void postTask(Runnable runnable) {
      pendingTasks.add(runnable);
   }

   @EventTarget(
      priority = 11451
   )
   public static void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.fdx$0 == EventPhase.PRE && isInGame() && client.getNetworkHandler() != null) {
         for (Runnable runnable : pendingTasks) {
            runnable.run();
         }

         pendingTasks.clear();
      }
   }

   public static PacketByteBuf copyBufferAndClear(PacketByteBuf packetByteBuf) {
      checkSize(packetByteBuf);
      PacketByteBuf packetByteBuf2 = new PacketByteBuf(Unpooled.buffer());
      packetByteBuf2.writeBytes(packetByteBuf.copy());
      packetByteBuf.skipBytes(packetByteBuf.readableBytes());
      return packetByteBuf2;
   }

   public static boolean isInGame() {
      boolean flag;
      if (client != null && client.player != null && client.world != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static class RawPayload implements CustomPayload {
      public Identifier channel;
      public PacketByteBuf data;

      public static CustomPayloadManager.RawPayload create(Identifier identifier, PacketByteBuf packetByteBuf) {
         return new CustomPayloadManager.RawPayload(identifier, CustomPayloadManager.copyBufferAndClear(packetByteBuf));
      }

      @Override
      public Id<? extends CustomPayload> getId() {
         return new Id<>(this.channel);
      }

      public static PacketCodec codecForChannel(Identifier identifier) {
         return CustomPayload.codecOf(CustomPayloadManager.RawPayload::write, var1 -> create(identifier, var1));
      }

      public RawPayload(Identifier identifier, PacketByteBuf packetByteBuf) {
         this.channel = identifier;
         this.data = packetByteBuf;
      }

      public void write(PacketByteBuf packetByteBuf) {
         CustomPayloadManager.appendBuffer(packetByteBuf, this.data);
      }
   }
}
