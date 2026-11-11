package dev.southside.mixin.entity;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.event.Stage;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.PlayerMoveEvent;
import dev.southside.event.events.PlayerTickEvent;
import dev.southside.event.events.SprintPacketEvent;
import dev.southside.event.events.PlayerSlowdownEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.utils.network.PacketUtils;
import dev.southside.utils.player.PlayerUtils;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayerEntity.class})
public abstract class MixinClientPlayerEntity extends PlayerEntity {
   @Shadow
   public int ticksSinceLastPositionPacketSent;
   @Shadow
   public double lastX;
   @Shadow
   public double lastBaseY;
   @Shadow
   public double lastZ;
   @Shadow
   public float lastYaw;
   @Shadow
   public float lastPitch;
   @Shadow
   public boolean lastOnGround;
   @Shadow
   public boolean lastSprinting;
   @Shadow
   public boolean lastSneaking;
   @Shadow
   private boolean autoJumpEnabled = true;
   @Shadow
   @Final
   public ClientPlayNetworkHandler networkHandler;
   @Shadow
   @Final
   protected MinecraftClient client;
   @Shadow
   private boolean lastHorizontalCollision;
   private static final int POSITION_PACKET_INTERVAL_TICKS = 20;

   @Shadow
   @Override
   public abstract boolean isSneaking();

   /**
    * @author Southside
    * @reason Fire motion events and apply silent rotations to outgoing movement packets.
    */
   @Overwrite
   private void sendMovementPackets() {
      if (!this.isOnGround()) {
         PlayerUtils.offGroundTicks++;
         PlayerUtils.onGroundTicks = 0;
      } else {
         PlayerUtils.offGroundTicks = 0;
         PlayerUtils.onGroundTicks++;
         PlayerUtils.lastGroundTicks = PlayerUtils.onGroundTicks;
      }

      this.sendSprintingPacket();
      MotionEvent motionEvent = new MotionEvent(
         this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch(), this.isOnGround(), this.horizontalCollision, Stage.PRE
      );
      Southside.INSTANCE.getEventBus().postCancellable(motionEvent);
      float packetYaw = Disabler.wrapAngleTo(motionEvent.getYaw(), this.lastYaw);
      if (this.isCamera()) {
         double deltaX = motionEvent.getX() - this.lastX;
         double deltaY = motionEvent.getY() - this.lastBaseY;
         double deltaZ = motionEvent.getZ() - this.lastZ;
         double deltaYaw = (double)(packetYaw - this.lastYaw);
         double deltaPitch = (double)(motionEvent.getPitch() - this.lastPitch);
         PlayerUtils.lastPitchDiff = Math.abs(deltaPitch);
         this.ticksSinceLastPositionPacketSent++;
         boolean positionChanged = MathHelper.squaredMagnitude(deltaX, deltaY, deltaZ) > MathHelper.square(2.0E-4)
             || this.ticksSinceLastPositionPacketSent >= POSITION_PACKET_INTERVAL_TICKS
             || motionEvent.isForceFullPacket();

         boolean rotationChanged = deltaYaw != 0.0 || deltaPitch != 0.0 || motionEvent.isForceFullPacket();

         if (positionChanged && rotationChanged) {
            this.networkHandler
               .sendPacket(new Full(motionEvent.getX(), motionEvent.getY(), motionEvent.getZ(), packetYaw, motionEvent.getPitch(), motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (positionChanged) {
            this.networkHandler.sendPacket(new PositionAndOnGround(motionEvent.getX(), motionEvent.getY(), motionEvent.getZ(), motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (rotationChanged) {
            this.networkHandler.sendPacket(new LookAndOnGround(packetYaw, motionEvent.getPitch(), motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (this.lastOnGround != motionEvent.isOnGround() || this.lastHorizontalCollision != motionEvent.isHorizontalCollision()) {
            this.networkHandler.sendPacket(new OnGroundOnly(motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (motionEvent.isForceGroundPacket()) {
            this.networkHandler.sendPacket(new OnGroundOnly(motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else {
            PacketUtils.trackMovementPacket(new OnGroundOnly(motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         }

         Disabler.flushBufferedPackets();
         if (positionChanged) {
            this.lastX = motionEvent.getX();
            this.lastBaseY = motionEvent.getY();
            this.lastZ = motionEvent.getZ();
            this.ticksSinceLastPositionPacketSent = 0;
         }

         if (rotationChanged) {
            this.lastYaw = packetYaw;
            this.lastPitch = motionEvent.getPitch();
         }

         this.lastOnGround = motionEvent.isOnGround();
         this.lastHorizontalCollision = motionEvent.isHorizontalCollision();
         this.autoJumpEnabled = this.client.options.getAutoJump().getValue();
         motionEvent.setPhase(Stage.POST);
         Southside.INSTANCE.getEventBus().postCancellable(motionEvent);
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerEntity;tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V",
         shift = Shift.BEFORE,
         ordinal = 0
      )},
      cancellable = true
   )
   private void onTickInvoke(CallbackInfo callbackInfo) {
      PlayerUtils.setbackTickCounter++;
      PlayerTickEvent playerTickEvent = new PlayerTickEvent();
      Southside.INSTANCE.getEventBus().postCancellable(playerTickEvent);
      MinecraftClient.getInstance().handleInputEvents();
      if (PlayerUtils.jumpCooldownTicks > 0) {
         PlayerUtils.jumpCooldownTicks--;
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"
      )},
      cancellable = true
   )
   public void onMoveInvoke(MovementType movementType, Vec3d vec3d, CallbackInfo callbackInfo) {
      PlayerMoveEvent playerMoveEvent = new PlayerMoveEvent(vec3d.x, vec3d.y, vec3d.z);
      Southside.INSTANCE.getEventBus().postCancellable(playerMoveEvent);
      if (playerMoveEvent.isCancelled()) {
         super.move(movementType, new Vec3d(playerMoveEvent.getX(), playerMoveEvent.getY(), playerMoveEvent.getZ()));
         callbackInfo.cancel();
      }
   }

   /**
    * @author Southside
    * @reason Let SprintPacketEvent override the sprint state sent to the server.
    */
   @Overwrite
   private void sendSprintingPacket() {
      SprintPacketEvent sprintPacketEvent = new SprintPacketEvent(this.isSprinting());
      Southside.INSTANCE.getEventBus().postCancellable(sprintPacketEvent);
      if (!sprintPacketEvent.isCancelled()) {
         boolean sprinting = sprintPacketEvent.isSprinting();
         if (sprinting != this.lastSprinting) {
            Mode mode = sprinting ? Mode.START_SPRINTING : Mode.STOP_SPRINTING;

            this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, mode));
            this.lastSprinting = sprinting;
         }
      }
   }

   public MixinClientPlayerEntity(World world, BlockPos blockPos, float yaw, GameProfile gameProfile) {
      super(world, blockPos, yaw, gameProfile);
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/client/network/ClientPlayerEntity;tickMovement()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"
      )}
   )
   private boolean modifyTickMovement(boolean originalSlowdown) {
      PlayerSlowdownEvent tickMovementEvent = new PlayerSlowdownEvent();
      Southside.INSTANCE.getEventBus().postCancellable(tickMovementEvent);
      return tickMovementEvent.isCancelled() ? false : originalSlowdown;
   }

   @Shadow
   protected abstract boolean isCamera();

}
