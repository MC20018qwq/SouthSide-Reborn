package dev.southside.utils.world;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public final class WorldTimeOverride {
   private ClientWorld world;
   private long serverTimeOfDay;
   private boolean serverTicksTimeOfDay;
   private long fastTime;
   private long lastFastTickMillis;
   private boolean fastMode;
   private boolean active;

   public void capture(ClientWorld world) {
      this.world = world;
      active = false;
      fastMode = false;
      lastFastTickMillis = System.currentTimeMillis();
      if (world != null) {
         serverTimeOfDay = world.getTimeOfDay();
         serverTicksTimeOfDay = world.shouldTickTimeOfDay;
         fastTime = serverTimeOfDay;
      }
   }

   private void bind(ClientWorld world) {
      if (this.world != world) {
         capture(world);
      }
   }

   public void applyPinned(ClientWorld world, long timeOfDay) {
      bind(world);
      if (world == null) {
         return;
      }
      if (!active) {
         capture(world);
      }
      active = true;
      fastMode = false;
      world.setTime(world.getTime(), timeOfDay, false);
   }

   public void applyFast(ClientWorld world, double speed) {
      bind(world);
      if (world == null) {
         return;
      }
      if (!active) {
         capture(world);
      }
      long now = System.currentTimeMillis();
      if (!fastMode) {
         fastTime = world.getTimeOfDay();
         lastFastTickMillis = now;
         fastMode = true;
      }
      long elapsed = Math.max(0L, now - lastFastTickMillis);
      lastFastTickMillis = now;
      fastTime += (long)(elapsed / 50.0 * speed * 20.0);
      active = true;
      world.setTime(world.getTime(), fastTime, false);
   }

   public void acceptServerTime(ClientWorld world, WorldTimeUpdateS2CPacket packet) {
      bind(world);
      if (world == null) {
         return;
      }
      serverTimeOfDay = packet.timeOfDay();
      serverTicksTimeOfDay = packet.tickDayTime();
      world.setTime(packet.time(), active ? world.getTimeOfDay() : serverTimeOfDay,
         !active && serverTicksTimeOfDay);
   }

   public void restore(ClientWorld currentWorld) {
      if (active && world != null && world == currentWorld) {
         world.setTime(world.getTime(), serverTimeOfDay, serverTicksTimeOfDay);
      }
      active = false;
      fastMode = false;
      world = null;
   }
}
