package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class TimerChange extends Module {
   public final ModeSetting mode;
   public NumberSetting timer;
   public NumberSetting speed;
   public long serverWorldTime;
   public boolean timeOfDayTickEnabled;
   public long fastTimeCounter;
   public long lastFastTickTime;

   public TimerChange() {
      super(Category.Render, "TimerChange");
      int n = (int)((0L ^ 138189185788248L) >>> 32);
      int n2 = (int)((0L ^ 138189185788248L) << 32 >>> 48);
      int n3 = (int)((0L ^ 138189185788248L) << 48 >>> 48);
      this.mode = new ModeSetting("Mode", "Pinned", "Pinned", "Fast");
      this.timer = new NumberSetting("Timer", 1, 0, 24, 1);
      this.speed = new NumberSetting("Speed", 2.0, 0.5, n, n2, n3, 20.0, 0.5);
   }

   @Override
   public String cja$p() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Pinned";
      ModeSetting modeSetting = mode;
      String str = "Pinned";
      String str2;
      if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         str2 = "Pinned";
      } else {
         str2 = "Fast";
      }

      return str2;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.packet instanceof WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket) {
         this.serverWorldTime = worldTimeUpdateS2CPacket.time();
         packetEvent.setCancelled(true);
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.world != null) {
         ModeSetting mode = this.mode;
         (new Object[1])[0] = "Pinned";
         ModeSetting modeSetting = mode;
         String str = "Pinned";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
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
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.timer.getName(), this::shouldShowTimerSetting);
      this.addOptionVisibilitySupplier(24850799458744L, this.speed.getName(), this::shouldShowSpeedSetting);
   }

   @Override
   public void onDisable() {
      if (Module.minecraftClient.world != null) {
         Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.serverWorldTime, this.timeOfDayTickEnabled);
      }
   }

   public Boolean shouldShowSpeedSetting() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Fast";
      ModeSetting modeSetting = mode;
      String str = "Fast";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean shouldShowTimerSetting() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Pinned";
      ModeSetting modeSetting = mode;
      String str = "Pinned";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onEnable$k() {
      if (Module.minecraftClient.world != null) {
         this.serverWorldTime = Module.minecraftClient.world.getTime();
         this.timeOfDayTickEnabled = Module.minecraftClient.world.shouldTickTimeOfDay;
         this.fastTimeCounter = this.serverWorldTime;
         this.lastFastTickTime = System.currentTimeMillis();
      }
   }
}
