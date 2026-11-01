package dev.southside.module.impl.movement;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.PacketDirection;
import dev.southside.event.Stage;
import dev.southside.event.events.EntityUpdateVelocityPostEvent;
import dev.southside.event.events.MotionEvent;
import dev.southside.event.events.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.ChatUtils;
import dev.southside.utils.MinecraftTickTimerUtils;
import dev.southside.utils.network.PacketUtils;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.Text;

public class LongJump2 extends Module {
   public final Slider timer = new Slider("Timer", 2.0F, 1.0F, 3.0F, 0.05);
   private Phase phase = Phase.STARTING;
   private int jumpTicks;
   private int waitingTicks;
   private boolean cancelNextMove;

   public LongJump2() {
      super(Category.Movement, "LongJump2");
   }

   @Override
   public void onEnable() {
      resetJumpState();
   }

   @Override
   public void onDisable() {
      MinecraftTickTimerUtils.setMultiplier(1.0F);
      resetJumpState();
   }

   @EventHandler
   public void onVelocityUpdated(EntityUpdateVelocityPostEvent event) {
      if (mc.player == null) {
         return;
      }
      if (jumpTicks == 0) {
         mc.player.jump();
      } else if (jumpTicks == 1) {
         for (int i = 0; i < 10; i++) {
            PacketUtils.sendPacket(new OnGroundOnly(true, mc.player.horizontalCollision));
         }
         if (mc.inGameHud != null) {
            mc.inGameHud.getChatHud().addMessage(Text.empty().append(ChatUtils.chatPrefix).append(Text.literal("321")));
         }
         cancelNextMove = true;
         phase = Phase.WAITING;
      }
      jumpTicks++;
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (mc.player == null) {
         return;
      }
      if (event.getDirection() == PacketDirection.SEND) {
         if (event.getPacket() instanceof PlayerMoveC2SPacket && cancelNextMove) {
            cancelNextMove = false;
            event.setCancelled(true);
         }
      } else if (event.getPacket() instanceof EntityVelocityUpdateS2CPacket velocity
         && velocity.getEntityId() == mc.player.getId() && velocity.getVelocityY() < 0) {
         setEnabled(false);
      } else if (event.getPacket() instanceof PlayerPositionLookS2CPacket) {
         phase = Phase.CORRECTED;
      }
   }

   @EventHandler
   public void onMotion(MotionEvent event) {
      if (mc.player == null || event.getPhase() == Stage.POST) {
         return;
      }
      MinecraftTickTimerUtils.setMultiplier(timer.getValue().floatValue());
      event.setPitch(event.getPitch() + (float)(Math.random() * 0.1));
      mc.player.setVelocity(mc.player.getVelocity().add(0.0, 0.42, 0.0));
      if (phase == Phase.CORRECTED) {
         phase = Phase.BOOSTING;
         waitingTicks = 0;
      } else if (phase == Phase.WAITING) {
         mc.player.setVelocity(mc.player.getVelocity().multiply(0.0));
         cancelNextMove = true;
         if (++waitingTicks > 20) {
            setEnabled(false);
         }
      }
   }

   private void resetJumpState() {
      phase = Phase.STARTING;
      jumpTicks = 0;
      waitingTicks = 0;
      cancelNextMove = false;
   }

   private enum Phase {
      STARTING, CORRECTED, BOOSTING, WAITING
   }
}
