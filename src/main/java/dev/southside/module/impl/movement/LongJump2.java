package dev.southside.module.impl.movement;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.EntityUpdateVelocityPostEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.network.PacketDispatcher;
import lombok.Generated;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.OnGroundOnly;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public class LongJump2 extends Module {
   public int boostStarted;
   public int boostTicks;
   public int pendingMoveCancel;
   public int unusedCounter;
   public int jumpTick;
   public int phase;
   public double lastYOffset;
   public final NumberSetting timer;

   @Generated
   public double getLastYOffset() {
      return this.lastYOffset;
   }

   @Override
   public void onEnable$k() {
      super.onEnable$k();
      this.reset();
   }

   public void reset() {
      this.boostStarted = 0;
      this.boostTicks = 0;
      this.pendingMoveCancel = 0;
      this.unusedCounter = 0;
      this.jumpTick = 0;
      this.phase = 0;
      this.lastYOffset = 0.0;
   }

   @EventTarget
   public void onEntityUpdateVelocityPost(EntityUpdateVelocityPostEvent entityUpdateVelocityPostEvent) {
      if (this.jumpTick == 0) {
         Module.minecraftClient.player.jump();
      }

      if (this.jumpTick == 1) {
         this.boostStarted = 1;

         for (int i = 0; i < 10; i++) {
            PacketDispatcher.sendPacket(new OnGroundOnly(true, Module.minecraftClient.player.horizontalCollision));
         }

         Object[] objs = new Object[]{68720743407206L, "321", new Object[0]};
         String str = "321";
         Object[] objs2 = (Object[])objs[2];
         Object[] objs3 = new Object[]{12982386259513L, str, objs2};
         String str2 = "321";
         Object[] objs4 = (Object[])objs3[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str3 = "321";
            Object[] objs6 = (Object[])objs5[2];
            String str4 = str3;

            for (Object obj : objs6) {
               String str5;
               String str6;
               String str7;
               if (obj != null) {
                  String str8 = "\\{}";
                  str7 = obj.toString();
                  str6 = str8;
                  str5 = str4;
               } else {
                  str7 = "null";
                  str6 = "\\{}";
                  str5 = str4;
               }

               str4 = str5.replaceFirst(str6, str7);
            }

            chatHud2.addMessage(mutableText2.append(Text.literal(str4)));
         }

         this.pendingMoveCancel = 1;
         this.phase = 3;
      }

      this.jumpTick++;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof PlayerMoveC2SPacket) {
         if (this.pendingMoveCancel != 1) {
            return;
         }

         this.pendingMoveCancel = 0;
         packetEvent.setCancelled(true);
      }

      if (!packetEvent.getDirection().equals(PacketDirection.SEND)) {
         Packet packet = packetEvent.getPacket();
         if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
            && entityVelocityUpdateS2CPacket.getEntityId() == Module.minecraftClient.player.getId()
            && entityVelocityUpdateS2CPacket.getVelocityY() / 8000.0 < 0.0) {
            this.cja$p2();
         }

         if (packet instanceof PlayerPositionLookS2CPacket) {
            this.phase = 1;
         }
      }
   }

   public boolean isGraceActive() {
      boolean flag;
      if (this.phase > 0 && this.phase < 4) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Generated
   public int getPhase() {
      return this.phase;
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
      if (!motionEvent.getPhase().equals(EventPhase.POST)) {
         TimerSpeed.setSpeed(this.timer.getValue().floatValue());
         motionEvent.setPitch(motionEvent.getPitch() + (float)(Math.random() * 0.1));
         Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().add(0.0, 0.42, 0.0));
         if (this.phase == 1) {
            this.phase = 2;
            this.boostTicks = 0;
         } else if (this.phase == 3) {
            Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().multiply(0.0));
            this.pendingMoveCancel = 1;
            this.boostTicks++;
            if (this.boostTicks > 20) {
               this.cja$p2();
            }
         }
      }
   }

   @Generated
   public void setLastYOffset(double d) {
      this.lastYOffset = d;
   }

   @Override
   public void onDisable() {
      super.onDisable();
      TimerSpeed.setSpeed(1.0F);
      this.reset();
   }

   public LongJump2() {
      super(Category.Movement, "LongJump2");
      int n = (int)((0L ^ 2112983772057L) >>> 32);
      int n2 = (int)((0L ^ 2112983772057L) << 32 >>> 48);
      int n3 = (int)((0L ^ 2112983772057L) << 48 >>> 48);
      this.timer = new NumberSetting("Timer", 2.0F, 1.0F, n, n2, n3, 3.0F, 0.05);
   }
}
