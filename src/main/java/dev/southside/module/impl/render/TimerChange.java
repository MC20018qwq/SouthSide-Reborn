package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.events.TickEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class TimerChange extends Module {
   public final Dropdown mode;
   public Slider timer;
   public Slider speed;
   public long serverWorldTime;
   public boolean timeOfDayTickEnabled;
   public long fastTimeCounter;
   public long lastFastTickTime;

   public TimerChange() {
      super(Category.Render, "TimerChange");
      this.mode = new Dropdown("Mode", "Pinned", "Pinned", "Fast");
      this.timer = new Slider("Timer", 1, 0, 24, 1);
      this.speed = new Slider("Speed", 2.0, 0.5, 20.0, 0.5);
   }

   @Override
   public String getInfoText() {
      Dropdown mode = this.mode;
      String str = "Pinned";
      return mode.options[mode.getValue()].equalsIgnoreCase(str) ? "Pinned" : "Fast";
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.packet instanceof WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket) {
         this.serverWorldTime = worldTimeUpdateS2CPacket.time();
         packetEvent.setCancelled(true);
      }
   }

   @EventTarget
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      if (Module.minecraftClient.world != null) {
         Dropdown mode = this.mode;
         String str = "Pinned";
         if (mode.options[mode.getValue()].equalsIgnoreCase(str)) {
            Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.timer.getValue().longValue() * 1000L, false);
         } else {
            long l = System.currentTimeMillis();
            long lastFastTickTime = l - this.lastFastTickTime;
            this.lastFastTickTime = l;
            double d = (double)lastFastTickTime / 50.0 * this.speed.getValue().doubleValue();
            this.fastTimeCounter += (long)(d * 20.0);
            Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.fastTimeCounter, false);
         }
      }
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      this.hideIf(this.timer.getLabel(), this::shouldShowTimerSetting);
      this.hideIf(this.speed.getLabel(), this::shouldShowSpeedSetting);
   }

   @Override
   public void onDisable() {
      if (Module.minecraftClient.world != null) {
         Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.serverWorldTime, this.timeOfDayTickEnabled);
      }
   }

   public Boolean shouldShowSpeedSetting() {
      Dropdown mode = this.mode;
      String str = "Fast";
      boolean flag = !mode.options[mode.getValue()].equalsIgnoreCase(str);

      return flag;
   }

   public Boolean shouldShowTimerSetting() {
      Dropdown mode = this.mode;
      String str = "Pinned";
      boolean flag = !mode.options[mode.getValue()].equalsIgnoreCase(str);

      return flag;
   }

   @Override
   public void onEnable() {
      if (Module.minecraftClient.world != null) {
         this.serverWorldTime = Module.minecraftClient.world.getTime();
         this.timeOfDayTickEnabled = Module.minecraftClient.world.shouldTickTimeOfDay;
         this.fastTimeCounter = this.serverWorldTime;
         this.lastFastTickTime = System.currentTimeMillis();
      }
   }
}
