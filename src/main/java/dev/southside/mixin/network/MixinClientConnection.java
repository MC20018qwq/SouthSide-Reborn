package dev.southside.mixin.network;

import dev.southside.Southside;
import dev.southside.orbit.IEventBus;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.ConnectionPacketEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.player.MovementUtils;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.utils.network.ItemComponentSpoofer;
import dev.southside.manager.ServerPacketManager;
import dev.southside.manager.PingSpoofManager;
import dev.southside.utils.network.PacketUtils;
import dev.southside.event.events.PacketSendPostEvent;
import dev.southside.utils.player.PlayerUtils;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import java.util.List;
import java.util.concurrent.RejectedExecutionException;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.data.DataTracker.SerializedEntry;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.OffThreadException;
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
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class MixinClientConnection {
   @Shadow @Nullable private volatile PacketListener packetListener;
   @Shadow @Nullable private volatile PacketListener prePlayStateListener;
   @Shadow @Final private static Logger LOGGER;
   @Shadow private Channel channel;
   @Shadow private int packetsReceivedCounter;
   @Unique private long southside$metadataWarningAt;
   @Unique private int southside$droppedMetadata;

   @Shadow
   public void send(Packet<?> packet, @Nullable PacketCallbacks callbacks) {
   }

   @Shadow
   private static <T extends PacketListener> void handlePacket(Packet<T> packet, PacketListener listener) {
   }

   @Shadow
   public void disconnect(Text reason) {
   }

   @Inject(
      method = "Lnet/minecraft/network/ClientConnection;channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/packet/Packet;)V",
      at = @At("HEAD"), cancellable = true
   )
   private void beforePacketRead(ChannelHandlerContext context, Packet<?> packet, CallbackInfo callback) {
      if (this.shouldCancelConnectionPacket(packet, PacketDirection.RECEIVE)) {
         callback.cancel();
      }
   }

   @Inject(
      method = "Lnet/minecraft/network/ClientConnection;sendInternal(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/PacketCallbacks;Z)V",
      at = @At("HEAD"), cancellable = true
   )
   private void beforePacketSend(Packet<?> packet, PacketCallbacks callbacks, boolean flush, CallbackInfo callback) {
      if (this.shouldCancelConnectionPacket(packet, PacketDirection.SEND)) {
         callback.cancel();
      }
   }

   @Inject(method = "exceptionCaught", at = @At("HEAD"), cancellable = true)
   private void ignoreTruncatedNelEntityData(ChannelHandlerContext context, Throwable error, CallbackInfo callback) {
      if (!(this.packetListener instanceof net.minecraft.client.network.ClientPlayNetworkHandler)
            || !dev.southside.netease.skin.NelSkins.ownsConnection(context.channel().remoteAddress())
            || !dev.southside.utils.compat.ViaFabricPlusCompatibility.isTruncatedEntityData(error)) return;
      // ViaDecoder already releases the failed frame before forwarding its exception.
      // Cancelling here keeps the next complete frame and the connection intact.
      this.southside$droppedMetadata++;
      long now = System.nanoTime();
      if (this.southside$metadataWarningAt == 0 || now - this.southside$metadataWarningAt >= 0) {
         LOGGER.warn("NEL ignored truncated Via entity metadata; connection retained ({} packets)", this.southside$droppedMetadata);
         this.southside$metadataWarningAt = now + java.util.concurrent.TimeUnit.SECONDS.toNanos(10);
      }
      callback.cancel();
   }

   @Unique
   private boolean shouldCancelConnectionPacket(Packet<?> packet, PacketDirection direction) {
      IEventBus eventBus = Southside.INSTANCE.getEventBus();
      PacketListener listener = this.packetListener == null ? this.prePlayStateListener : this.packetListener;
      ConnectionPacketEvent event = new ConnectionPacketEvent((ClientConnection)(Object)this, listener, packet, direction);
      return eventBus.postCancellable(event).isCancelled();
   }

   /**
    * @author Southside
    * @reason Route every outgoing packet through PacketEvent and Blink buffering.
    */
   @Overwrite
   public void send(Packet<?> packet) {
      PacketEvent event = new PacketEvent(PacketDirection.SEND, packet, (ClientConnection)(Object)this);
      PacketUtils.trackMovementPacket(event.getPacket());
      if (Southside.INSTANCE.getEventBus().postCancellable(event).isCancelled()) {
         return;
      }

      if (BlinkUtils.shouldSendNow(event.getPacket())) {
         this.send(event.getPacket(), null);
         Southside.INSTANCE.getEventBus().post(new PacketSendPostEvent(event.getPacket()));
      }
   }

   /**
    * @author Southside
    * @reason Route every incoming packet through PacketEvent before it reaches the listener.
    */
   @Overwrite
   public void channelRead0(ChannelHandlerContext context, Packet<?> packet) {
      if (!this.channel.isOpen()) {
         return;
      }

      PacketListener listener = this.packetListener;
      if (listener == null) {
         throw new IllegalStateException("Received a packet before the packet listener was initialized");
      }

      if (packet instanceof BundleS2CPacket bundle) {
         for (Packet<?> bundledPacket : bundle.getPackets()) {
            this.handleBundledPacket(bundledPacket, listener);
         }
         return;
      }

      Packet<?> incomingPacket = ItemComponentSpoofer.spoofPacket(packet);
      if (!this.prepareIncomingPacket(incomingPacket) || !listener.accepts(incomingPacket)) {
         return;
      }

      try {
         handlePacket(incomingPacket, listener);
      } catch (OffThreadException ignored) {
      } catch (RejectedExecutionException exception) {
         this.disconnect(Text.translatable("multiplayer.disconnect.server_shutdown"));
      } catch (ClassCastException exception) {
         LOGGER.error("Received {} that couldn't be processed", incomingPacket.getClass(), exception);
         this.disconnect(Text.translatable("multiplayer.disconnect.invalid_packet"));
      }
      this.packetsReceivedCounter++;
   }

   @Unique
   private void handleBundledPacket(Packet<?> packet, PacketListener listener) {
      Packet<?> incomingPacket = ItemComponentSpoofer.spoofPacket(packet);
      if (!this.prepareIncomingPacket(incomingPacket)) {
         return;
      }

      try {
         handlePacket(incomingPacket, listener);
      } catch (OffThreadException ignored) {
      }
   }

   @Unique
   private boolean prepareIncomingPacket(Packet<?> packet) {
      this.updateSprintState(packet);
      if (PingSpoofManager.delayIfKeepAlive(packet)) {
         return false;
      }

      if (Disabler.shouldDelayInboundPackets() && Disabler.isGameplayScreen()) {
         MinecraftClient.getInstance().execute(() -> Disabler.bufferInboundPacket(packet));
         return false;
      }

      if (packet instanceof GameMessageS2CPacket message && message.content().getString().contains("Veta")) {
         Southside.INSTANCE.setInitialized(true);
      }

      PacketEvent event = new PacketEvent(PacketDirection.RECEIVE, packet, (ClientConnection)(Object)this);
      if (Southside.INSTANCE.getEventBus().postCancellable(event).isCancelled() || ServerPacketManager.queuePacket(packet)) {
         return false;
      }

      MovementUtils.onPacketReceived(packet);
      return true;
   }

   @Unique
   private void updateSprintState(Packet<?> packet) {
      if (!(packet instanceof EntityTrackerUpdateS2CPacket update)) {
         return;
      }

      int entityId;
      List<SerializedEntry<?>> entries;
      try {
         entityId = update.id();
         entries = update.trackedValues();
      } catch (Throwable error) {
         throw new MatchException(error.toString(), error);
      }

      if (MinecraftInstance.client.player == null || entityId != MinecraftInstance.client.player.getId()) {
         return;
      }

      for (SerializedEntry<?> entry : entries) {
         if (entry.id() == 0 && entry.value() instanceof Byte flags) {
            PlayerUtils.sprinting = (flags & 8) != 0;
         }
      }
   }
}
