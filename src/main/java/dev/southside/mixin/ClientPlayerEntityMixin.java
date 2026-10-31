package dev.southside.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.authlib.GameProfile;
import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PlayerMoveEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.SprintPacketEvent;
import dev.southside.event.impl.TickMovementEvent;
import dev.southside.module.impl.misc.Disabler;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.MovementUtil;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import lombok.SneakyThrows;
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
public abstract class ClientPlayerEntityMixin extends PlayerEntity {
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
   private static long b;

   @Shadow
   @Override
   public abstract boolean isSneaking();

   @Overwrite
   private void sendMovementPackets() {
      if (!this.isOnGround()) {
         MovementUtil.airTicks++;
         MovementUtil.groundTicks = 0;
      } else {
         MovementUtil.airTicks = 0;
         MovementUtil.groundTicks++;
         MovementUtil.lastGroundTicks = MovementUtil.groundTicks;
      }

      this.sendSprintingPacket();
      MotionEvent motionEvent = new MotionEvent(
         this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch(), this.isOnGround(), this.horizontalCollision, EventPhase.PRE
      );
      Southside.INSTANCE.getEventBus().postCancellable(motionEvent);
      float f = Disabler.wrapAngleTo(motionEvent.getYaw(), this.lastYaw);
      if (this.isCamera()) {
         double lastX = motionEvent.getX() - this.lastX;
         double lastBaseY = motionEvent.getY() - this.lastBaseY;
         double lastZ = motionEvent.getZ() - this.lastZ;
         double d = (double)(f - this.lastYaw);
         double d2 = (double)(motionEvent.getPitch() - this.lastPitch);
         MovementUtil.lastPitchDelta = Math.abs(d2);
         this.ticksSinceLastPositionPacketSent++;
         boolean flag;
         if (!(MathHelper.squaredMagnitude(lastX, lastBaseY, lastZ) > MathHelper.square(2.0E-4)) && this.ticksSinceLastPositionPacketSent < (int)b) {
            flag = false;
         } else {
            flag = true;
         }

         boolean flag2;
         if (d == 0.0 && d2 == 0.0) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         if (flag && flag2) {
            this.networkHandler
               .sendPacket(new Full(motionEvent.getX(), motionEvent.getY(), motionEvent.getZ(), f, motionEvent.getPitch(), motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (flag) {
            this.networkHandler.sendPacket(new PositionAndOnGround(motionEvent.getX(), motionEvent.getY(), motionEvent.getZ(), motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (flag2) {
            this.networkHandler.sendPacket(new LookAndOnGround(f, motionEvent.getPitch(), motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (this.lastOnGround != motionEvent.isOnGround() || this.lastHorizontalCollision != motionEvent.isHorizontalCollision()) {
            this.networkHandler.sendPacket(new OnGroundOnly(motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else if (motionEvent.isForceGroundPacket()) {
            this.networkHandler.sendPacket(new OnGroundOnly(motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         } else {
            PacketDispatcher.ceh$k(new OnGroundOnly(motionEvent.isOnGround(), motionEvent.isHorizontalCollision()));
         }

         Disabler.flushBufferedPackets();
         if (flag) {
            this.lastX = motionEvent.getX();
            this.lastBaseY = motionEvent.getY();
            this.lastZ = motionEvent.getZ();
            this.ticksSinceLastPositionPacketSent = 0;
         }

         if (flag2) {
            this.lastYaw = f;
            this.lastPitch = motionEvent.getPitch();
         }

         this.lastOnGround = motionEvent.isOnGround();
         this.lastHorizontalCollision = motionEvent.isHorizontalCollision();
         this.autoJumpEnabled = this.client.options.getAutoJump().getValue();
         motionEvent.setPhase(EventPhase.POST);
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
      MovementUtil.setbackTickCounter++;
      PlayerTickEvent playerTickEvent = new PlayerTickEvent();
      Southside.INSTANCE.getEventBus().postCancellable(playerTickEvent);
      MinecraftClient.getInstance().handleInputEvents();
      if (MovementUtil.jumpCooldownTicks > 0) {
         MovementUtil.jumpCooldownTicks--;
         callbackInfo.cancel();
      }
   }

   static {
      clinit$body();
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

   @Overwrite
   private void sendSprintingPacket() {
      SprintPacketEvent sprintPacketEvent = new SprintPacketEvent(this.isSprinting());
      Southside.INSTANCE.getEventBus().postCancellable(sprintPacketEvent);
      if (!sprintPacketEvent.isCancelled()) {
         boolean sprinting = sprintPacketEvent.isSprinting();
         if (sprinting != this.lastSprinting) {
            Mode mode;
            if (sprinting) {
               mode = Mode.START_SPRINTING;
            } else {
               mode = Mode.STOP_SPRINTING;
            }

            this.networkHandler.sendPacket(new ClientCommandC2SPacket(this, mode));
            this.lastSprinting = sprinting;
         }
      }
   }

   public ClientPlayerEntityMixin(World world, BlockPos blockPos, float f, GameProfile gameProfile) {
      super(world, blockPos, f, gameProfile);
   }

   @ModifyExpressionValue(
      method = {"Lnet/minecraft/client/network/ClientPlayerEntity;tickMovement()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;isUsingItem()Z"
      )}
   )
   private boolean modifyTickMovement(boolean flag) {
      TickMovementEvent tickMovementEvent = new TickMovementEvent();
      Southside.INSTANCE.getEventBus().postCancellable(tickMovementEvent);
      return tickMovementEvent.isCancelled() ? false : flag;
   }

   @Shadow
   protected abstract boolean isCamera();

   @Inject(
      method = {"Lnet/minecraft/client/network/ClientPlayerEntity;tick()V"},
      at = {@At("HEAD")}
   )
   public void onTickHead(CallbackInfo callbackInfo) {
   }

   @SneakyThrows
   private static void clinit$body() {
      long l = 64175526744905L ^ 54164329808327L;
      Cipher instance = Cipher.getInstance("DES/CBC/NoPadding");
      SecretKeyFactory instance2 = SecretKeyFactory.getInstance("DES");
      byte[] bs = new byte[]{(byte)((int)(l >>> 56)), 0, 0, 0, 0, 0, 0, 0};
      int n = 1;
      byte[] bs2 = bs;
      SecretKeyFactory secretKeyFactory = instance2;
      byte b2 = 2;

      Cipher cipher;
      for (cipher = instance; n < 8; cipher = cipher) {
         bs2[n] = (byte)((int)(l << n * 8 >>> 56));
         n++;
         bs2 = bs2;
         secretKeyFactory = secretKeyFactory;
         b2 = b2;
      }

      cipher.init(b2, secretKeyFactory.generateSecret(new DESKeySpec(bs2)), new IvParameterSpec(new byte[8]));
      byte b3 = -1;
      long l2 = -8386437518150918819L;
      byte[] bs3 = instance.doFinal(new byte[]{-117, -99, 99, -126, -81, -101, 29, 93});
      long l3 = ((long)bs3[0] & 255L) << 56
         | ((long)bs3[1] & 255L) << 48
         | ((long)bs3[2] & 255L) << 40
         | ((long)bs3[3] & 255L) << 32
         | ((long)bs3[4] & 255L) << 24
         | ((long)bs3[5] & 255L) << 16
         | ((long)bs3[6] & 255L) << 8
         | (long)bs3[7] & 255L;
      b = l3;
   }
}
