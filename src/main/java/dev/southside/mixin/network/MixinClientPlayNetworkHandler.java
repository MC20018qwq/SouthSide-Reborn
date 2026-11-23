package dev.southside.mixin.network;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.netease.skin.NelSkins;
import dev.southside.event.events.ServerSessionResetEvent;
import dev.southside.event.events.GameJoinPostEvent;
import dev.southside.event.events.GameJoinPreEvent;
import dev.southside.event.events.SendChatMessageEvent;
import dev.southside.module.impl.misc.ChatBypass;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.module.impl.movement.TP2Bed;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.MinecraftInstance;
import dev.southside.utils.types.Rotation;
import dev.southside.event.events.UnknownCustomPayloadEvent;
import dev.southside.manager.ServerPacketManager;
import dev.southside.mixininterfaces.PositionAccess;
import dev.southside.utils.rotation.RotationUtils;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.network.packet.s2c.play.EnterReconfigurationS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayNetworkHandler.class})
public class MixinClientPlayNetworkHandler {
   @Unique
   private float savedClientYaw;
   @Unique
   private float savedClientPitch;
   @Unique
   private boolean restoreClientRotation;
   @Shadow
   private ClientWorld world;
   @Unique
   private boolean worldAlreadyLoaded;

   @Inject(method = "onPlayerList", at = @At("TAIL"))
   private void onNelPlayerList(PlayerListS2CPacket packet, CallbackInfo callbackInfo) {
      NelSkins.onPlayerList((ClientPlayNetworkHandler)(Object)this, packet);
   }

   @Inject(method = "onPlayerAbilities", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V",
      shift = Shift.AFTER))
   private void onTp2BedAbilities(PlayerAbilitiesS2CPacket packet, CallbackInfo callbackInfo) {
      TP2Bed.onServerAbilities((ClientPlayNetworkHandler)(Object)this, packet.isFlying());
   }

   @Inject(method = "onGameStateChange", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V",
      shift = Shift.AFTER))
   private void onTp2BedGameMode(GameStateChangeS2CPacket packet, CallbackInfo callbackInfo) {
      TP2Bed.onServerGameMode((ClientPlayNetworkHandler)(Object)this, packet);
   }

   @Inject(method = "onPlayerRespawn", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V",
      shift = Shift.AFTER))
   private void onTp2BedRespawn(PlayerRespawnS2CPacket packet, CallbackInfo callbackInfo) {
      TP2Bed.beforeServerRespawn((ClientPlayNetworkHandler)(Object)this);
   }

   @Inject(method = "onPlayerPositionLook", at = @At(value = "INVOKE",
      target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V",
      shift = Shift.AFTER), cancellable = true)
   private void onTp2BedPosition(PlayerPositionLookS2CPacket packet, CallbackInfo callbackInfo) {
      this.restoreClientRotation = false;
      if (TP2Bed.onServerPosition((ClientPlayNetworkHandler)(Object)this, packet)) {
         callbackInfo.cancel();
      }
   }

   @Inject(method = "onPlayerPositionLook", at = @At("TAIL"))
   private void afterTp2BedPosition(PlayerPositionLookS2CPacket packet, CallbackInfo callbackInfo) {
      TP2Bed.afterServerPosition((ClientPlayNetworkHandler)(Object)this);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onPlayerPositionLook(Lnet/minecraft/network/packet/s2c/play/PlayerPositionLookS2CPacket;)V"},
      at = @At("TAIL")
   )
   public void restoreRotationAfterPositionUpdate(PlayerPositionLookS2CPacket packet, CallbackInfo callbackInfo) {
      if (!this.restoreClientRotation) {
         return;
      }
      this.restoreClientRotation = false;
      ClientPlayerEntity player = MinecraftClient.getInstance().player;
      if (player != null) {
         // The teleport acknowledgement must use the resolved server rotation.
         // Match the sent rotation before restoring the camera so the next move sends its look change.
         player.lastYaw = player.getYaw();
         player.lastPitch = player.getPitch();
         player.setYaw(this.savedClientYaw);
         player.setPitch(this.savedClientPitch);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onEnterReconfiguration(Lnet/minecraft/network/packet/s2c/play/EnterReconfigurationS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/NetworkThreadUtils;forceMainThread(Lnet/minecraft/network/packet/Packet;Lnet/minecraft/network/listener/PacketListener;Lnet/minecraft/util/thread/ThreadExecutor;)V",
         shift = Shift.AFTER
      )}
   )
   private void onEnterReconfiguration(EnterReconfigurationS2CPacket packet, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().dispatch(ServerSessionResetEvent.INSTANCE);
   }

   @WrapOperation(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onCustomPayload(Lnet/minecraft/network/packet/CustomPayload;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;warnOnUnknownPayload(Lnet/minecraft/network/packet/CustomPayload;)V"
      )}
   )
   private void wrapOnCustomPayload(ClientPlayNetworkHandler clientPlayNetworkHandler, CustomPayload customPayload, Operation<Void> operation) {
      Southside.INSTANCE.getEventBus().dispatch(new UnknownCustomPayloadEvent(customPayload));
      operation.call(clientPlayNetworkHandler, customPayload);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onPlayerPositionLook(Lnet/minecraft/network/packet/s2c/play/PlayerPositionLookS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;setPosition(Lnet/minecraft/entity/player/PlayerPosition;Ljava/util/Set;Lnet/minecraft/entity/Entity;Z)Z",
         shift = Shift.BEFORE
      )}
   )
   public void applyRotationBeforePositionUpdate(PlayerPositionLookS2CPacket packet, CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().player != null) {
         this.restoreClientRotation = true;
         this.savedClientYaw = MinecraftClient.getInstance().player.getYaw();
         this.savedClientPitch = MinecraftClient.getInstance().player.getPitch();
         ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
         Rotation rotation = getPositionUpdateRotation();
         clientPlayerEntity.setYaw(Disabler.wrapAngleTo(rotation.yaw, RotationUtils.getServerRotation().yaw));
         ClientPlayerEntity clientPlayerEntity2 = MinecraftClient.getInstance().player;
         Rotation rotation2 = getPositionUpdateRotation();
         clientPlayerEntity2.setPitch(rotation2.getPitch());
      }
   }

   @Unique
   private static Rotation getPositionUpdateRotation() {
      if (RotationUtils.rotation != null) {
         return RotationUtils.rotation;
      }
      if (RotationUtils.client.player != null) {
         return new Rotation(RotationUtils.client.player.getYaw(), RotationUtils.client.player.getPitch());
      }
      return new Rotation(0.0F, 0.0F);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;setPosition(Lnet/minecraft/entity/player/PlayerPosition;Ljava/util/Set;Lnet/minecraft/entity/Entity;Z)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void onSetPositionHead(PlayerPosition packetPosition, Set<PositionFlag> positionFlags, Entity entity, boolean interpolate, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (entity instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
         PositionAccess positionAccess = (PositionAccess)otherClientPlayerEntity;
         PlayerPosition previousTarget = PlayerPosition.fromEntityLerpTarget(entity);
         PlayerPosition resolvedPosition = PlayerPosition.apply(previousTarget, packetPosition, positionFlags);
         boolean largeTeleport = previousTarget.position().squaredDistanceTo(resolvedPosition.position()) > 4096.0;

         if (interpolate && !largeTeleport) {
            entity.updateTrackedPositionAndAngles(resolvedPosition.position().getX(), resolvedPosition.position().getY(), resolvedPosition.position().getZ(), resolvedPosition.yaw(), resolvedPosition.pitch(), 3);
            entity.setVelocity(resolvedPosition.deltaMovement());
            callbackInfoReturnable.setReturnValue(true);
         } else {
            if (ServerPacketManager.deSyncing) {
               LinkedBlockingQueue<Object> packetQueue = ServerPacketManager.packetQueue;
               synchronized (packetQueue) {
                  ServerPacketManager.packetQueue.add((Runnable)() -> {
                     positionAccess.setInterpolatedPosition(resolvedPosition.position());
                     positionAccess.setTargetPosition(resolvedPosition.position());
                     entity.setPosition(resolvedPosition.position());
                  });
               }

               entity.setPos(resolvedPosition.position().x, resolvedPosition.position().y, resolvedPosition.position().z);
            } else {
               positionAccess.setInterpolatedPosition(resolvedPosition.position());
               positionAccess.setTargetPosition(resolvedPosition.position());
               entity.setPosition(resolvedPosition.position());
            }

            entity.setVelocity(resolvedPosition.deltaMovement());
            entity.setYaw(resolvedPosition.yaw());
            entity.setPitch(resolvedPosition.pitch());
            PlayerPosition previousRenderPosition = new PlayerPosition(entity.getLastRenderPos(), Vec3d.ZERO, entity.prevYaw, entity.prevPitch);
            PlayerPosition resolvedRenderPosition = PlayerPosition.apply(previousRenderPosition, packetPosition, positionFlags);
            entity.setPrevPositionAndAngles(resolvedRenderPosition.position(), resolvedRenderPosition.yaw(), resolvedRenderPosition.pitch());
            callbackInfoReturnable.setReturnValue(false);
         }
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onGameJoin(Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/world/ClientWorld;addEntity(Lnet/minecraft/entity/Entity;)V",
         shift = Shift.BEFORE
      )}
   )
   private void beforePlayerJoinsWorld(GameJoinS2CPacket packet, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().dispatch(GameJoinPreEvent.INSTANCE);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onGameJoin(Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;init()V",
         shift = Shift.AFTER
      )}
   )
   private void afterPlayerJoinsWorld(GameJoinS2CPacket packet, CallbackInfo callbackInfo) {
      if (this.worldAlreadyLoaded) {
         Southside.INSTANCE.getEventBus().dispatch(ServerSessionResetEvent.INSTANCE);
      }

      Southside.INSTANCE.getEventBus().dispatch(GameJoinPostEvent.INSTANCE);
   }

   @ModifyVariable(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendChatMessage(Ljava/lang/String;)V"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private String modifySendChatMessage(String message) {
      return Southside.INSTANCE.getModuleManager().getModuleByClass(ChatBypass.class).isEnabled()
         ? ChatBypass.bypassFilter(message)
         : message;
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendChatMessage(Ljava/lang/String;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSendChatMessageHead(String message, CallbackInfo callbackInfo) {
      SendChatMessageEvent event = new SendChatMessageEvent(message);
      Southside.INSTANCE.getEventBus().postCancellable(event);
      if (message.startsWith(".")) {
         try {
            Southside.INSTANCE.getCommandManager().executeCommand(message.substring(1));
         } catch (CommandSyntaxException exception) {
            String error = exception.getMessage();
            if (error != null && MinecraftClient.getInstance().inGameHud != null) {
               MinecraftClient.getInstance().inGameHud.getChatHud().addMessage(
                  Text.empty().append(ChatUtils.chatPrefix)
                     .append(Text.literal(error).setStyle(Style.EMPTY.withColor(Formatting.RED)))
               );
            }
         }
         MinecraftInstance.client.inGameHud.getChatHud().addToMessageHistory(message);
         callbackInfo.cancel();
      }
      if (event.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onGameJoin(Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;)V"},
      at = {@At("HEAD")}
   )
   private void captureWorldBeforeJoin(GameJoinS2CPacket packet, CallbackInfo callbackInfo) {
      this.worldAlreadyLoaded = this.world != null;
   }
}
