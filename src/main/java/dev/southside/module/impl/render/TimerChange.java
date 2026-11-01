package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.world.WorldTimeOverride;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class TimerChange extends Module {
   public final Dropdown mode = new Dropdown("Mode", "Pinned", "Pinned", "Fast");
   public final Slider timer = new Slider("Timer", 1, 0, 24, 1);
   public final Slider speed = new Slider("Speed", 2.0, 0.5, 20.0, 0.5);
   private final WorldTimeOverride timeOverride = new WorldTimeOverride();

   public TimerChange() {
      super(Category.Render, "TimerChange");
   }

   @Override
   public String getInfoText() {
      return mode.getCurrentValue();
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(timer.getLabel(), () -> !mode.isMode("Pinned"));
      hideIf(speed.getLabel(), () -> !mode.isMode("Fast"));
   }

   @Override
   public void onEnable() {
      timeOverride.capture(mc.world);
   }

   @Override
   public void onDisable() {
      timeOverride.restore(mc.world);
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (!event.isSend() && event.getPacket() instanceof WorldTimeUpdateS2CPacket time) {
         ClientWorld world = mc.world;
         event.setCancelled(true);
         mc.execute(() -> {
            if (mc.world == world) {
               timeOverride.acceptServerTime(world, time);
               if (!isEnabled()) {
                  timeOverride.restore(world);
               }
            }
         });
      }
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (mode.isMode("Pinned")) {
         timeOverride.applyPinned(mc.world, timer.getValue().longValue() * 1000L);
      } else {
         timeOverride.applyFast(mc.world, speed.getValue().doubleValue());
      }
   }
}
