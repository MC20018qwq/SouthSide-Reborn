package dev.southside.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.southside.Southside;
import dev.southside.event.impl.Event_oc;
import dev.southside.event.impl.Event_zw;
import dev.southside.event.impl.SendChatMessageEvent;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.misc.ChatBypass;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.module.impl.movement.TP2Bed;
import dev.southside.util.ChatUtil;
import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.StaticSingleton;
import dev.southside.util.network.CustomPayloadWrapper;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.player.PositionAccess;
import dev.southside.util.player.RotationUtil;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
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
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.text.MutableText;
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
public class ClientPlayNetworkHandlerMixin {
   @Unique
   private float S;
   @Unique
   private float C;
   @Shadow
   private ClientWorld world;
   @Unique
   private boolean b;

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
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;setPosition(Lnet/minecraft/entity/player/PlayerPosition;Ljava/util/Set;Lnet/minecraft/entity/Entity;Z)Z",
         shift = Shift.AFTER
      )}
   )
   public void onOnPlayerPositionLookInvoke(PlayerPositionLookS2CPacket playerPositionLookS2CPacket, CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().player != null) {
         MinecraftClient.getInstance().player.setYaw(this.S);
         MinecraftClient.getInstance().player.setPitch(this.C);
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
   private void onOnEnterReconfigurationInvoke(EnterReconfigurationS2CPacket enterReconfigurationS2CPacket, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().dispatch(Event_oc.eventOc);
   }

   @WrapOperation(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onCustomPayload(Lnet/minecraft/network/packet/CustomPayload;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;warnOnUnknownPayload(Lnet/minecraft/network/packet/CustomPayload;)V"
      )}
   )
   private void wrapOnCustomPayload(ClientPlayNetworkHandler clientPlayNetworkHandler, CustomPayload customPayload, Operation<Void> operation) {
      CustomPayloadWrapper customPayloadWrapper = new CustomPayloadWrapper(customPayload);
      Southside.INSTANCE.getEventBus().dispatch(customPayloadWrapper);
      operation.call(new Object[]{clientPlayNetworkHandler, customPayload});
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onPlayerPositionLook(Lnet/minecraft/network/packet/s2c/play/PlayerPositionLookS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayNetworkHandler;setPosition(Lnet/minecraft/entity/player/PlayerPosition;Ljava/util/Set;Lnet/minecraft/entity/Entity;Z)Z",
         shift = Shift.BEFORE
      )}
   )
   public void onOnPlayerPositionLookInvoke2(PlayerPositionLookS2CPacket playerPositionLookS2CPacket, CallbackInfo callbackInfo) {
      if (MinecraftClient.getInstance().player != null) {
         this.S = MinecraftClient.getInstance().player.getYaw();
         this.C = MinecraftClient.getInstance().player.getPitch();
         ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
         Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         clientPlayerEntity.setYaw(Disabler.wrapAngleTo(rotation.yaw, RotationUtil.getServerRotation().yaw));
         ClientPlayerEntity clientPlayerEntity2 = MinecraftClient.getInstance().player;
         Rotation rotation2 = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         clientPlayerEntity2.setPitch(rotation2.getPitch());
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;setPosition(Lnet/minecraft/entity/player/PlayerPosition;Ljava/util/Set;Lnet/minecraft/entity/Entity;Z)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   @SneakyThrows
   private static void onSetPositionHead(PlayerPosition playerPosition, Set<PositionFlag> positionFlags, Entity entity, boolean flag, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (entity instanceof OtherClientPlayerEntity otherClientPlayerEntity) {
         PositionAccess positionAccess = (PositionAccess)otherClientPlayerEntity;
         PlayerPosition playerPosition2 = PlayerPosition.fromEntityLerpTarget(entity);
         PlayerPosition playerPosition3 = PlayerPosition.apply(playerPosition2, playerPosition, positionFlags);
         boolean flag2 = playerPosition2.position().squaredDistanceTo(playerPosition3.position()) > 4096.0;

         if (flag && !flag2) {
            entity.updateTrackedPositionAndAngles(playerPosition3.position().getX(), playerPosition3.position().getY(), playerPosition3.position().getZ(), playerPosition3.yaw(), playerPosition3.pitch(), 3);
            entity.setVelocity(playerPosition3.deltaMovement());
            callbackInfoReturnable.setReturnValue(true);
         } else {
            if (OutboundPacketQueue.holding) {
               LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
               synchronized (packetQueue) {
                  OutboundPacketQueue.packetQueue.add((Runnable)() -> {
                     positionAccess.setPosition(playerPosition3.position());
                     positionAccess.setPrevPosition(playerPosition3.position());
                     entity.setPosition(playerPosition3.position());
                  });
               }

               entity.setPos(playerPosition3.position().x, playerPosition3.position().y, playerPosition3.position().z);
            } else {
               positionAccess.setPosition(playerPosition3.position());
               positionAccess.setPrevPosition(playerPosition3.position());
               entity.setPosition(playerPosition3.position());
            }

            entity.setVelocity(playerPosition3.deltaMovement());
            entity.setYaw(playerPosition3.yaw());
            entity.setPitch(playerPosition3.pitch());
            PlayerPosition playerPosition4 = new PlayerPosition(entity.getLastRenderPos(), Vec3d.ZERO, entity.prevYaw, entity.prevPitch);
            PlayerPosition playerPosition5 = PlayerPosition.apply(playerPosition4, playerPosition, positionFlags);
            entity.setPrevPositionAndAngles(playerPosition5.position(), playerPosition5.yaw(), playerPosition5.pitch());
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
   private void onOnGameJoinInvoke(GameJoinS2CPacket gameJoinS2CPacket, CallbackInfo callbackInfo) {
      Southside.INSTANCE.getEventBus().dispatch(StaticSingleton.instance);
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onGameJoin(Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;init()V",
         shift = Shift.AFTER
      )}
   )
   private void onOnGameJoinInvoke2(GameJoinS2CPacket gameJoinS2CPacket, CallbackInfo callbackInfo) {
      if (this.b) {
         Southside.INSTANCE.getEventBus().dispatch(Event_oc.eventOc);
      }

      Southside.INSTANCE.getEventBus().dispatch(Event_zw.eventZw);
   }

   @ModifyVariable(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendChatMessage(Ljava/lang/String;)V"},
      at = @At("HEAD"),
      ordinal = 0,
      argsOnly = true
   )
   private String modifySendChatMessage(String str) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<ChatBypass> clazz = ChatBypass.class;
      Class clazz2 = clazz;
      return ((ChatBypass)moduleManager.modules.stream().filter(var1x -> ModuleManager.hasExactClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()
         ? ChatBypass.bypassFilter(str)
         : str;
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;sendChatMessage(Ljava/lang/String;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onSendChatMessageHead(String str, CallbackInfo callbackInfo) {
      SendChatMessageEvent sendChatMessageEvent = new SendChatMessageEvent(str);
      Southside.INSTANCE.getEventBus().postCancellable(sendChatMessageEvent);
      String str2 = ".";
      if (str.startsWith(str2)) {
         try {
            Southside.INSTANCE.getCommandManager().executeCommand(str.substring(str2.length()));
         } catch (CommandSyntaxException commandSyntaxException) {
            String message = commandSyntaxException.getMessage();
            Object[] objs = new Object[0];
            if (message != null && MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
               String str6 = message;

               for (Object obj : objs) {
                  String str7;
                  String str8;
                  String str9;
                  if (obj != null) {
                     String str10 = "\\{}";
                     str9 = obj.toString();
                     str8 = str10;
                     str7 = str6;
                  } else {
                     str9 = "null";
                     str8 = "\\{}";
                     str7 = str6;
                  }

                  str6 = str7.replaceFirst(str8, str9);
               }

               chatHud.addMessage(mutableText.append(Text.literal(str6).setStyle(Style.EMPTY.withColor(Formatting.RED))));
            }
         }

         MinecraftInstance.client.inGameHud.getChatHud().addToMessageHistory(str);
         callbackInfo.cancel();
      }

      if (sendChatMessageEvent.isCancelled()) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayNetworkHandler;onGameJoin(Lnet/minecraft/network/packet/s2c/play/GameJoinS2CPacket;)V"},
      at = {@At("HEAD")}
   )
   private void onOnGameJoinHead(GameJoinS2CPacket gameJoinS2CPacket, CallbackInfo callbackInfo) {
      boolean flag = (this.world != null);

      this.b = flag;
   }
}
