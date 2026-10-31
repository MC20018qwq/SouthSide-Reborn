package dev.southside.module.impl.movement;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.MovementUtil;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import net.minecraft.entity.player.PlayerPosition;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;

public class GrimFly extends Module {
   public int tickCounter = 0;
   public final LinkedBlockingQueue<Packet<?>> linkedBlockingQueue = new LinkedBlockingQueue<>();
   public final ModeSetting mode;
   public final BooleanSetting velocityHUD;
   public final BooleanSetting selectMaxVelocity;
   public boolean shouldFly;
   public boolean reachedPeak;
   public double peakY;
   public boolean wasSelectMaxVelocity;
   public boolean prevJumpKey;
   public boolean prevSneakKey;
   public boolean fallingPending;
   public double maxJumpY;
   public double maxHorizontalSpeed;
   public boolean risingPhase;

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null) {
         if (packetEvent.getDirection() == PacketDirection.RECEIVE) {
            Packet packet = packetEvent.getPacket();
            if (packetEvent.isCancelled()) {
               return;
            }

            if (packetEvent.getPacket() instanceof CommonPingS2CPacket) {
               packetEvent.setCancelled(true);
               this.linkedBlockingQueue.add(packet);
            }

            if (packetEvent.getPacket() instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
               ModeSetting mode = this.mode;
               (new Object[1])[0] = "2随意";
               ModeSetting modeSetting = mode;
               String str = "2随意";
               if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) && !this.reachedPeak) {
                  PlayerPosition playerPosition = playerPositionLookS2CPacket.change();
                  Set set = playerPositionLookS2CPacket.relatives();
                  long l = 110686196113571L;
                  Set set2 = set;
                  PlayerPosition playerPosition2 = playerPosition;
                  PlayerPosition playerPosition3 = playerPosition2;
                  Set set3 = set2;
                  PlayerPosition playerPosition4;
                  if (MovementUtil.client.player == null) {
                     playerPosition4 = playerPosition3;
                  } else {
                     PlayerPosition playerPosition5 = PlayerPosition.fromEntity(MovementUtil.client.player);
                     playerPosition4 = PlayerPosition.apply(playerPosition5, playerPosition3, set3);
                  }

                  this.peakY = playerPosition4.position().y;
                  this.reachedPeak = true;
               }

               this.flushPendingPackets();
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (!this.linkedBlockingQueue.isEmpty()) {
         this.flushPendingPackets();
      }

      this.shouldFly = false;
      this.tickCounter = 0;
      this.reachedPeak = false;
      this.peakY = 0.0;
      this.wasSelectMaxVelocity = false;
      this.prevJumpKey = false;
      this.prevSneakKey = false;
      this.fallingPending = false;
      this.maxJumpY = 0.0;
      this.maxHorizontalSpeed = 0.0;
      this.risingPhase = false;
   }

   public void flushPendingPackets() {
      while (!this.linkedBlockingQueue.isEmpty()) {
         Packet packet = this.linkedBlockingQueue.poll();
         long l = 82100827599884L;
         if (!OutboundPacketQueue.queuePacket(packet)) {
            l = 119286489488984L;
            PacketDispatcher.sendOrQueuePacket(packet);
         }
      }
   }

   @Override
   public void onEnable$k() {
      this.shouldFly = false;
      this.tickCounter = 0;
      this.reachedPeak = false;
      this.peakY = 0.0;
      this.wasSelectMaxVelocity = false;
      this.prevJumpKey = false;
      this.prevSneakKey = false;
      this.fallingPending = false;
      this.maxJumpY = 0.0;
      this.maxHorizontalSpeed = 0.0;
      this.risingPhase = false;
      super.onEnable$k();
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.isEnabled() && Module.minecraftClient.player != null && this.velocityHUD.getValue()) {
         Vec3d velocity = Module.minecraftClient.player.getVelocity();
         velocity.length();
         String str = String.format(Locale.US, "x: %.3f y: %.3f z: %.3f", velocity.x, velocity.y, velocity.z);
         int n = (Module.minecraftClient.getWindow().getScaledWidth() - Module.minecraftClient.textRenderer.getWidth(str)) / 2;
         int n2 = Module.minecraftClient.getWindow().getScaledHeight() / 2 + 30;
         gameRendererRenderEvent.getDrawContext().drawText(Module.minecraftClient.textRenderer, str, n, n2, 16777215, true);
      }
   }

   public GrimFly() {
      super(Category.Movement, "GrimFly", "Grim CNMBBB");
      String[] strs = new String[]{"1平", "2随意", "3一直"};
      Integer integer = 0;
      String str = "Mode";
      String[] strs2 = strs;
      this.mode = new ModeSetting("Mode", strs2, str, 1, integer);
      this.velocityHUD = new BooleanSetting("Velocity HUD", "Velocity HUD", true);
      this.selectMaxVelocity = new BooleanSetting("Select Max Velocity", "Select Max Velocity", false);
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (Module.minecraftClient.player != null && motionEvent.getPhase() != EventPhase.POST) {
         ModeSetting mode = this.mode;
         (new Object[1])[0] = "2随意";
         ModeSetting modeSetting = mode;
         String str = "2随意";
         boolean flag = modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
         if (flag && !this.wasSelectMaxVelocity) {
            this.reachedPeak = false;
            this.peakY = 0.0;
            this.prevJumpKey = false;
            this.prevSneakKey = false;
            this.fallingPending = false;
            this.maxJumpY = 0.0;
            this.maxHorizontalSpeed = 0.0;
            this.risingPhase = false;
         }

         String currentValue = this.mode.getCurrentValue();
         switch (currentValue) {
            case "1平":
               if (Math.abs(Module.minecraftClient.player.getY() % 1.0 - 0.24919) < 1.0E-4) {
                  boolean flag2;
                  if (!(Math.abs(Module.minecraftClient.player.getY() % 1.0 - 0.24919) < 0.001)) {
                     flag2 = false;
                  } else {
                     flag2 = true;
                  }

                  this.shouldFly = flag2;
               }
               break;
            case "2随意":
               boolean pressed = Module.minecraftClient.options.jumpKey.isPressed();
               boolean pressed2 = Module.minecraftClient.options.sneakKey.isPressed();
               if (this.selectMaxVelocity.getValue()) {
                  double d = 0.4;
                  if (pressed && !this.prevJumpKey) {
                     this.maxJumpY = Module.minecraftClient.player.getY();
                     this.maxHorizontalSpeed = 0.0;
                     this.risingPhase = false;
                  }

                  if (pressed) {
                     Vec3d velocity = Module.minecraftClient.player.getVelocity();
                     if (!this.risingPhase && Math.abs(velocity.y) >= d) {
                        this.risingPhase = true;
                     }

                     if (this.risingPhase) {
                        double d2 = Math.hypot(velocity.x, velocity.z);
                        if (d2 > this.maxHorizontalSpeed) {
                           this.maxHorizontalSpeed = d2;
                        }

                        if (Module.minecraftClient.player.getY() > this.maxJumpY) {
                           this.maxJumpY = Module.minecraftClient.player.getY();
                        }

                        if (Module.minecraftClient.player.getY() > this.peakY) {
                           this.peakY = Module.minecraftClient.player.getY();
                           this.reachedPeak = true;
                        }
                     }
                  }

                  if (!pressed && this.prevJumpKey && this.risingPhase) {
                     this.fallingPending = true;
                  }

                  if (this.fallingPending) {
                     if (Module.minecraftClient.player.getY() > this.maxJumpY) {
                        this.maxJumpY = Module.minecraftClient.player.getY();
                     }

                     if (Module.minecraftClient.player.getVelocity().y <= 0.0) {
                        this.peakY = this.maxJumpY;
                        this.reachedPeak = true;
                        this.fallingPending = false;
                     }
                  }
               } else {
                  if (pressed && Module.minecraftClient.player.getY() > this.peakY) {
                     this.peakY = Module.minecraftClient.player.getY();
                     this.reachedPeak = true;
                  }

                  if (!pressed && this.prevJumpKey) {
                     this.peakY = Module.minecraftClient.player.getY();
                     this.reachedPeak = true;
                  }
               }

               if (!pressed2 && this.prevSneakKey) {
                  this.peakY = Module.minecraftClient.player.getY();
                  this.reachedPeak = true;
                  this.fallingPending = false;
               }

               boolean flag3;
               if (this.reachedPeak && !this.fallingPending) {
                  flag3 = true;
               } else {
                  flag3 = false;
               }

               if (pressed) {
                  this.shouldFly = true;
               } else {
                  boolean flag4;
                  if (flag3 && Module.minecraftClient.player.getY() <= this.peakY) {
                     flag4 = true;
                  } else {
                     flag4 = false;
                  }

                  this.shouldFly = flag4;
               }

               this.prevJumpKey = pressed;
               this.prevSneakKey = pressed2;
               break;
            case "3一直":
               this.shouldFly = true;
         }

         if (Module.minecraftClient.options.sneakKey.isPressed()) {
            this.shouldFly = false;
         }

         this.wasSelectMaxVelocity = flag;
         if (++this.tickCounter % 2 == 0 && this.shouldFly) {
            Module.minecraftClient.getNetworkHandler().sendPacket(new ClientCommandC2SPacket(Module.minecraftClient.player, Mode.START_FALL_FLYING));
         }
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.tickCounter = 0;
      this.reachedPeak = false;
      this.peakY = 0.0;
      this.wasSelectMaxVelocity = false;
      this.prevJumpKey = false;
      this.prevSneakKey = false;
      this.fallingPending = false;
      this.maxJumpY = 0.0;
      this.maxHorizontalSpeed = 0.0;
      this.risingPhase = false;
   }
}
