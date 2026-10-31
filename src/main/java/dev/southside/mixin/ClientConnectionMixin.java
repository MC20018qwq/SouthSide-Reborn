package dev.southside.mixin;

import dev.southside.Southside;
import dev.southside.event.IEventBus;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ChannelRead0Event;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.network.BlinkPacketQueue;
import dev.southside.util.network.ItemComponentSpoofer;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDelayQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import dev.southside.util.player.MovementUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.DecoderException;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.OffThreadException;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientConnection.class})
public class ClientConnectionMixin {
   @Shadow
   @Nullable
   private volatile PacketListener packetListener;
   @Shadow
   @Nullable
   private volatile PacketListener prePlayStateListener;
   @Shadow
   @Final
   private static Logger LOGGER;
   @Shadow
   private Channel channel;
   @Shadow
   private int packetsReceivedCounter;

   @Inject(
      method = {"Lnet/minecraft/network/ClientConnection;channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onChannelRead0Head(ChannelHandlerContext channelHandlerContext, Packet<?> packet, CallbackInfo callbackInfo) {
      IEventBus eventBus = Southside.INSTANCE.getEventBus();
      ClientConnection clientConnection = (ClientConnection)(Object)this;
      IEventBus iEventBus;
      ClientConnection clientConnection2;
      PacketListener packetListener;
      if (this.packetListener == null) {
         ClientConnection clientConnection3 = clientConnection;
         IEventBus iEventBus2 = eventBus;
         packetListener = this.prePlayStateListener;
         clientConnection2 = clientConnection3;
         iEventBus = iEventBus2;
      } else {
         packetListener = this.packetListener;
         clientConnection2 = clientConnection;
         iEventBus = eventBus;
      }

      PacketDirection packetDirection = PacketDirection.RECEIVE;
      if (((ChannelRead0Event)iEventBus.postCancellable(new ChannelRead0Event(clientConnection2, packetListener, packet, packetDirection))).isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Shadow
   public void send(Packet<?> packet, @Nullable PacketCallbacks packetCallbacks) {
   }

   @Inject(
      method = {"Lnet/minecraft/network/ClientConnection;sendInternal(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;Z)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSendInternalHead(Packet<?> packet, PacketCallbacks packetCallbacks, boolean flag, CallbackInfo callbackInfo) {
      IEventBus eventBus = Southside.INSTANCE.getEventBus();
      ClientConnection clientConnection = (ClientConnection)(Object)this;
      IEventBus iEventBus;
      ClientConnection clientConnection2;
      PacketListener packetListener;
      if (this.packetListener == null) {
         ClientConnection clientConnection3 = clientConnection;
         IEventBus iEventBus2 = eventBus;
         packetListener = this.prePlayStateListener;
         clientConnection2 = clientConnection3;
         iEventBus = iEventBus2;
      } else {
         packetListener = this.packetListener;
         clientConnection2 = clientConnection;
         iEventBus = eventBus;
      }

      PacketDirection packetDirection = PacketDirection.SEND;
      if (((ChannelRead0Event)iEventBus.postCancellable(new ChannelRead0Event(clientConnection2, packetListener, packet, packetDirection))).isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Shadow
   private static <T extends PacketListener> void handlePacket(Packet<T> packet, PacketListener packetListener) {
   }

   @Overwrite
   public void send(Packet<?> packet) {
      PacketEvent packetEvent = new PacketEvent(PacketDirection.SEND, packet, (ClientConnection)(Object)this);
      PacketDispatcher.ceh$k(packetEvent.getPacket());
      if (!((PacketEvent)Southside.INSTANCE.getEventBus().postCancellable(packetEvent)).isCancelled()) {
         if (BlinkPacketQueue.shouldSendNow(packetEvent.getPacket())) {
            this.send(packetEvent.getPacket(), null);
            Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(packetEvent.getPacket()));
         }
      }
   }

   private byte[] L(PacketByteBuf packetByteBuf, int n) {
      int n2 = packetByteBuf.readVarInt() - 1;
      if (n2 > n) {
         throw new DecoderException("ByteArray with size " + n2 + " is bigger than allowed " + n);
      } else {
         byte[] bs = new byte[n2];
         packetByteBuf.readBytes(bs);
         return bs;
      }
   }

   @Shadow
   public void disconnect(Text text) {
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   @Overwrite
   public void channelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet2) {
      if (this.channel.isOpen()) {
         PacketListener packetListener = this.packetListener;
         if (packetListener == null) {
            throw new IllegalStateException("Received a packet before the packet listener was initialized");
         } else {
            Throwable throwable;
            if (packet2 instanceof BundleS2CPacket bundleS2CPacket) {
               Iterator packetIterator = bundleS2CPacket.getPackets().iterator();

               while (true) {
                  if (!packetIterator.hasNext()) {
                     return;
                  }

                  Packet packet3 = (Packet) packetIterator.next();
                  packet3 = ItemComponentSpoofer.spoofPacket(packet3);
                  if (packet3 instanceof EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket) {
                     EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket2 = entityTrackerUpdateS2CPacket;

                     int n;
                     try {
                        n = entityTrackerUpdateS2CPacket2.id();
                     } catch (Throwable throwable2) {
                        throwable = throwable2;
                        boolean flag = false;
                        break;
                     }

                     EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket3 = entityTrackerUpdateS2CPacket;

                     List<SerializedEntry<?>> serializedEntries;
                     try {
                        serializedEntries = entityTrackerUpdateS2CPacket3.trackedValues();
                     } catch (Throwable throwable3) {
                        throwable = throwable3;
                        boolean flag2 = false;
                        break;
                     }

                     if (MinecraftInstance.client.player != null && n == MinecraftInstance.client.player.getId()) {
                        for (SerializedEntry<?> serializedEntry : serializedEntries) {
                           if (serializedEntry.id() == 0) {
                              Object obj = serializedEntry.value();
                              if (obj instanceof Byte) {
                                 Byte byteValue = (Byte)obj;
                                 boolean flag3;
                                 if ((byteValue & 8) != 0) {
                                    flag3 = true;
                                 } else {
                                    flag3 = false;
                                 }

                                 MovementUtil.sprinting = flag3;
                              }
                           }
                        }
                     }
                  }

                  if (!PacketDelayQueue.delayIfKeepAlive(packet3)) {
                     if (Disabler.shouldDisable() && Disabler.isGameplayScreen()) {
                        final Packet var22_lambda = packet3;
                        MinecraftClient.getInstance().execute(() -> Disabler.bufferedPackets.add(var22_lambda));
                     } else {
                        if (packet3 instanceof GameMessageS2CPacket gameMessageS2CPacket && gameMessageS2CPacket.content().getString().contains("Veta")) {
                           Southside.INSTANCE.setSelfMessageFlag(true);
                        }

                        PacketEvent serializedEntryIterator2 = new PacketEvent(PacketDirection.RECEIVE, packet3, (ClientConnection)(Object)this);
                        if (!((PacketEvent)Southside.INSTANCE.getEventBus().postCancellable(serializedEntryIterator2)).isCancelled()
                           && !OutboundPacketQueue.queuePacket(packet3)) {
                           FreecamBridge.onPacketReceived(packet3);

                           try {
                              handlePacket(packet3, packetListener);
                           } catch (OffThreadException offThreadException) {
                           }
                        }
                     }
                  }
               }
            } else {
               label186: {
                  packet2 = ItemComponentSpoofer.spoofPacket(packet2);
                  if (packet2 instanceof EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket4) {
                     EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket5 = entityTrackerUpdateS2CPacket4;

                     int n2;
                     try {
                        n2 = entityTrackerUpdateS2CPacket5.id();
                     } catch (Throwable throwable4) {
                        throwable = throwable4;
                        boolean flag4 = false;
                        break label186;
                     }

                     EntityTrackerUpdateS2CPacket entityTrackerUpdateS2CPacket6 = entityTrackerUpdateS2CPacket4;

                     List<SerializedEntry<?>> serializedEntries2;
                     try {
                        serializedEntries2 = entityTrackerUpdateS2CPacket6.trackedValues();
                     } catch (Throwable throwable5) {
                        throwable = throwable5;
                        boolean flag5 = false;
                        break label186;
                     }

                     if (MinecraftInstance.client.player != null && n2 == MinecraftInstance.client.player.getId()) {
                        for (SerializedEntry<?> serializedEntry2 : serializedEntries2) {
                           if (serializedEntry2.id() == 0) {
                              Object obj2 = serializedEntry2.value();
                              if (obj2 instanceof Byte) {
                                 Byte byteValue2 = (Byte)obj2;
                                 boolean flag6;
                                 if ((byteValue2 & 8) != 0) {
                                    flag6 = true;
                                 } else {
                                    flag6 = false;
                                 }

                                 MovementUtil.sprinting = flag6;
                              }
                           }
                        }
                     }
                  }

                  if (PacketDelayQueue.delayIfKeepAlive(packet2)) {
                     return;
                  }

                  if (Disabler.shouldDisable() && Disabler.isGameplayScreen()) {
                     final Packet var2_lambda = packet2;
                     MinecraftClient.getInstance().execute(() -> Disabler.bufferedPackets.add(var2_lambda));
                     return;
                  }

                  if (packet2 instanceof GameMessageS2CPacket gameMessageS2CPacket2 && gameMessageS2CPacket2.content().getString().contains("Veta")) {
                     Southside.INSTANCE.setSelfMessageFlag(true);
                  }

                  PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet2, (ClientConnection)(Object)this);
                  if (((PacketEvent)Southside.INSTANCE.getEventBus().postCancellable(packetEvent)).isCancelled()) {
                     return;
                  }

                  if (OutboundPacketQueue.queuePacket(packet2)) {
                     return;
                  }

                  FreecamBridge.onPacketReceived(packet2);
                  if (packetListener.accepts(packet2)) {
                     try {
                        handlePacket(packet2, packetListener);
                     } catch (OffThreadException offThreadException2) {
                     } catch (RejectedExecutionException rejectedExecutionException) {
                        this.disconnect(Text.translatable("multiplayer.disconnect.server_shutdown"));
                     } catch (ClassCastException classCastException) {
                        LOGGER.error("Received {} that couldn't be processed", packet2.getClass(), classCastException);
                        this.disconnect(Text.translatable("multiplayer.disconnect.invalid_packet"));
                     }

                     this.packetsReceivedCounter++;
                  }

                  return;
               }
            }

            Throwable throwable6 = throwable;
            throw new MatchException(throwable6.toString(), throwable6);
         }
      }
   }
}
