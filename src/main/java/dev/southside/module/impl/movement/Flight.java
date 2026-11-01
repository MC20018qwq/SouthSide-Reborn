package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.PacketDirection;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.PlayerMoveEvent;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.player.FakePlayerEntity;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.ItemUseUtil;
import dev.southside.utils.TimerUtil;
import dev.southside.utils.math.RandomUtils;
import dev.southside.utils.misc.BlinkUtils;
import dev.southside.utils.player.PlayerUtils;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity.RemovalReason;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.Full;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.LookAndOnGround;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

public class Flight extends Module {
   public final Dropdown mode = new Dropdown("Mode", "Vanilla", "Vanilla", "Cubecraft", "CubeZoom");
   public final Slider horizontal = new Slider("Horizontal", 1.0F, 0.0F, 10.0F);
   public final Slider vertical = new Slider("Vertical", 0.78F, 0.0F, 5.0F);
   public final Slider speed = new Slider("Speed", 0.33, 0.1, 0.34, 0.01);
   public final Slider releaseDelay = new Slider("Release Delay", 300, 100, 2000, 50);
   public final Switch viewBobbing = new Switch("View Bobbing", true);
   private final TimerUtil releaseTimer = new TimerUtil();
   private final TimerUtil idleTimer = new TimerUtil();
   private boolean jumpCooldownSet;
   private boolean holdingPackets;
   private FakePlayerEntity fakePlayer;

   public Flight() {
      super(Category.Movement, "Flight");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(horizontal.getLabel(), () -> mode.isMode("Cubecraft"));
      hideIf(vertical.getLabel(), () -> mode.isMode("Cubecraft"));
      hideIf(speed.getLabel(), () -> !mode.isMode("Cubecraft"));
      hideIf(releaseDelay.getLabel(), () -> !mode.isMode("CubeZoom"));
      hideIf(viewBobbing.getLabel(), () -> !mode.isMode("CubeZoom"));
   }

   @Override
   public void onEnable() {
      jumpCooldownSet = false;
      idleTimer.reset();
      if (mode.isMode("CubeZoom")) {
         if (mc.player != null && mc.world != null) {
            fakePlayer = new FakePlayerEntity(mc.player, mc.player.getGameProfile().getName(), 20.0F, true);
            fakePlayer.spawned = true;
            fakePlayer.targeted = true;
            fakePlayer.spawn();
         }
         holdingPackets = BlinkUtils.startLag();
         releaseTimer.reset();
      }
   }

   @Override
   public void onDisable() {
      jumpCooldownSet = false;
      releasePackets();
      removeFakePlayer();
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      jumpCooldownSet = false;
      releasePackets();
      removeFakePlayer();
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (mc.player != null && mode.isMode("CubeZoom") && event.getDirection() == PacketDirection.SEND
         && fakePlayer != null && releaseTimer.hasElapsed(releaseDelay.getValue().intValue())) {
         applyPacketToFakePlayer(event.getPacket());
      }
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      setSuffix(mode.getCurrentValue());
      if (mc.player == null) {
         return;
      }
      if (holdingPackets && !BlinkUtils.blinking) {
         holdingPackets = false;
      }
      if (mode.isMode("Vanilla")) {
         applyFlightVelocity();
      } else if (mode.isMode("CubeZoom")) {
         if (!PlayerUtils.isMoving()) {
            releasePackets();
            return;
         }
         applyFlightVelocity();
         if (releaseTimer.hasElapsed(releaseDelay.getValue().intValue())) {
            if (holdingPackets) {
               BlinkUtils.flush();
            } else {
               holdingPackets = BlinkUtils.startLag();
            }
            releaseTimer.reset();
            if (fakePlayer != null) {
               fakePlayer.setPosition(mc.player.getPos());
               fakePlayer.setYaw(mc.player.getYaw());
               fakePlayer.setPitch(mc.player.getPitch());
            }
         }
      }
   }

   private void applyFlightVelocity() {
      if (PlayerUtils.isMoving()) {
         double[] movement = PlayerUtils.getMovementVector(horizontal.getValue().floatValue());
         mc.player.setVelocity(movement[0], 0.0, movement[1]);
      } else {
         mc.player.setVelocity(Vec3d.ZERO);
      }
      if (mc.options.jumpKey.isPressed()) {
         mc.player.setVelocity(mc.player.getVelocity().add(0.0, vertical.getValue().floatValue(), 0.0));
      }
      if (mc.options.sneakKey.isPressed()) {
         mc.player.setVelocity(mc.player.getVelocity().add(0.0, -vertical.getValue().floatValue(), 0.0));
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (mc.player == null) {
         return;
      }
      if (mode.isMode("CubeZoom")) {
         if (mc.isInSingleplayer()) {
            setEnabled(false);
            return;
         }
         if (!mc.player.isOnGround() && !PlayerUtils.isMoving()) {
            if (idleTimer.hasElapsed(3000L)) {
               if (mc.inGameHud != null) {
                  mc.inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(Text.literal("想死号?!")));
               }
               setEnabled(false);
            }
         } else {
            idleTimer.reset();
         }
      } else if (mode.isMode("Cubecraft") && !mc.player.isOnGround()) {
         double y = mc.player.isSneaking() ? -0.4 : mc.player.input.playerInput.jump() ? 0.42 : 0.2;
         Vec3d velocity = new Vec3d(mc.player.getVelocity().x, y, mc.player.getVelocity().z);
         double horizontalSpeed = (float)(RandomUtils.random.nextDouble() * (speed.getMax() - speed.getMin()) + speed.getMin());
         mc.player.setVelocity(applyCubecraftMovement(velocity, horizontalSpeed));
         if (!jumpCooldownSet) {
            PlayerUtils.setJumpCooldown(6);
            jumpCooldownSet = true;
         }
      }
   }

   @EventHandler
   public void onPlayerMove(PlayerMoveEvent event) {
      if (mc.player != null && mode.isMode("Cubecraft")) {
         Vec3d movement = applyCubecraftMovement(new Vec3d(event.getX(), event.getY(), event.getZ()), 1.0);
         event.setX(movement.x);
         event.setY(movement.y);
         event.setZ(movement.z);
      }
   }

   private Vec3d applyCubecraftMovement(Vec3d velocity, double horizontalSpeed) {
      boolean forward = mc.options.forwardKey.isPressed();
      boolean backward = mc.options.backKey.isPressed();
      boolean left = mc.options.leftKey.isPressed();
      boolean right = mc.options.rightKey.isPressed();
      float yaw = mc.player.getYaw();
      if (forward) {
         yaw += left ? 45.0F : right ? -45.0F : 0.0F;
      } else if (backward) {
         yaw += 180.0F;
         yaw += left ? -45.0F : right ? 45.0F : 0.0F;
      } else if (left) {
         yaw += 90.0F;
      } else if (right) {
         yaw -= 90.0F;
      }
      return ItemUseUtil.applyHorizontalFriction(velocity, horizontalSpeed, 1.0, forward || backward || left || right, yaw);
   }

   private void applyPacketToFakePlayer(Packet<?> packet) {
      if (packet instanceof PlayerMoveC2SPacket move
         && (packet instanceof PositionAndOnGround || packet instanceof LookAndOnGround || packet instanceof Full)) {
         fakePlayer.setPosition(move.getX(fakePlayer.getX()), move.getY(fakePlayer.getY()), move.getZ(fakePlayer.getZ()));
         if (!(packet instanceof PositionAndOnGround)) {
            fakePlayer.setYaw(move.getYaw(fakePlayer.getYaw()));
            fakePlayer.setHeadYaw(fakePlayer.getYaw());
            fakePlayer.setPitch(move.getPitch(fakePlayer.getPitch()));
         }
         fakePlayer.setOnGround(move.isOnGround());
      } else if (packet instanceof ClientCommandC2SPacket command) {
         switch (command.getMode()) {
            case START_SPRINTING -> fakePlayer.setSprinting(true);
            case STOP_SPRINTING -> fakePlayer.setSprinting(false);
            case PRESS_SHIFT_KEY -> fakePlayer.setSneaking(true);
            case RELEASE_SHIFT_KEY -> fakePlayer.setSneaking(false);
         }
      } else if (packet instanceof HandSwingC2SPacket swing) {
         fakePlayer.swingHand(swing.getHand());
      }
   }

   private void releasePackets() {
      if (holdingPackets) {
         BlinkUtils.reset();
         holdingPackets = false;
      }
   }

   private void removeFakePlayer() {
      if (fakePlayer != null) {
         if (fakePlayer.getWorld() instanceof ClientWorld world) {
            world.removeEntity(fakePlayer.getId(), RemovalReason.DISCARDED);
         }
         fakePlayer = null;
      }
   }
}
