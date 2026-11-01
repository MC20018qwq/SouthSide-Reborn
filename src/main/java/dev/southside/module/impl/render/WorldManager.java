package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.PacketEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.world.WorldTimeOverride;
import java.util.StringJoiner;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class WorldManager extends Module {
   public final Switch time = new Switch("Time", false);
   public final Dropdown timeMode = new Dropdown("Time Mode", "Pinned", "Pinned", "Fast");
   public final Slider timeValue = new Slider("Time Value", 1, 0, 24, 1);
   public final Slider timeSpeed = new Slider("Time Speed", 2.0, 0.5, 20.0, 0.5);
   public final Switch weather = new Switch("Weather", false);
   public final Dropdown weatherMode = new Dropdown("Weather Mode", "Clear", "Clear", "Rain", "Thunder", "Snow");
   public static boolean forceSnow;
   public static boolean forceRain;

   private final WorldTimeOverride timeOverride = new WorldTimeOverride();
   private ClientWorld weatherWorld;
   private float serverRainGradient;
   private float serverThunderGradient;
   private boolean serverRaining;
   private boolean weatherOverridden;

   public WorldManager() {
      super(Category.Render, "WorldManager");
   }

   @Override
   public void initPostRunnable() {
      super.initPostRunnable();
      hideIf(timeMode.getLabel(), () -> !time.getValue());
      hideIf(timeValue.getLabel(), () -> !time.getValue() || !timeMode.isMode("Pinned"));
      hideIf(timeSpeed.getLabel(), () -> !time.getValue() || !timeMode.isMode("Fast"));
      hideIf(weatherMode.getLabel(), () -> !weather.getValue());
   }

   @Override
   public String getInfoText() {
      StringJoiner info = new StringJoiner(" ");
      if (time.getValue()) {
         info.add("Time:" + timeMode.getCurrentValue());
      }
      if (weather.getValue()) {
         info.add("Weather:" + weatherMode.getCurrentValue());
      }
      return info.toString();
   }

   @Override
   public void onEnable() {
      timeOverride.capture(mc.world);
      captureWeather(mc.world);
   }

   @Override
   public void onDisable() {
      timeOverride.restore(mc.world);
      restoreWeather();
      weatherWorld = null;
   }

   @EventHandler
   public void onPacket(PacketEvent event) {
      if (event.isSend()) {
         return;
      }
      ClientWorld world = mc.world;
      if (time.getValue() && event.getPacket() instanceof WorldTimeUpdateS2CPacket packet) {
         event.setCancelled(true);
         mc.execute(() -> {
            if (mc.world == world) {
               timeOverride.acceptServerTime(world, packet);
               if (!isEnabled() || !time.getValue()) {
                  timeOverride.restore(world);
               }
            }
         });
      } else if (weather.getValue() && event.getPacket() instanceof GameStateChangeS2CPacket packet
         && isWeatherUpdate(packet)) {
         event.setCancelled(true);
         mc.execute(() -> {
            if (world != null && mc.world == world) {
               if (weatherWorld != world) {
                  captureWeather(world);
               }
               if (packet.getReason() == GameStateChangeS2CPacket.RAIN_STARTED) {
                  serverRaining = true;
               } else if (packet.getReason() == GameStateChangeS2CPacket.RAIN_STOPPED) {
                  serverRaining = false;
               } else if (packet.getReason() == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED) {
                  serverRainGradient = packet.getValue();
               } else if (packet.getReason() == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED) {
                  serverThunderGradient = packet.getValue();
               }
               if (!weatherOverridden || !isEnabled() || !weather.getValue()) {
                  applyServerWeather(world);
               }
               if (!isEnabled()) {
                  weatherWorld = null;
               }
            }
         });
      }
   }

   private boolean isWeatherUpdate(GameStateChangeS2CPacket packet) {
      return packet.getReason() == GameStateChangeS2CPacket.RAIN_STARTED
         || packet.getReason() == GameStateChangeS2CPacket.RAIN_STOPPED
         || packet.getReason() == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED
         || packet.getReason() == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED;
   }

   @EventHandler
   public void onTick(TickEvent event) {
      ClientWorld world = mc.world;
      if (weatherWorld != world) {
         captureWeather(world);
      }
      if (world == null) {
         timeOverride.capture(null);
         return;
      }
      if (!time.getValue()) {
         timeOverride.restore(world);
      } else if (timeMode.isMode("Pinned")) {
         timeOverride.applyPinned(world, timeValue.getValue().longValue() * 1000L);
      } else {
         timeOverride.applyFast(world, timeSpeed.getValue().doubleValue());
      }
      if (weather.getValue()) {
         applyWeather(world);
      } else {
         restoreWeather();
      }
   }

   private void applyWeather(ClientWorld world) {
      if (!weatherOverridden) {
         captureWeather(world);
      }
      weatherOverridden = true;
      forceSnow = weatherMode.isMode("Snow");
      forceRain = weatherMode.isMode("Rain") || weatherMode.isMode("Thunder");
      boolean raining = !weatherMode.isMode("Clear");
      world.getLevelProperties().setRaining(raining);
      world.setRainGradient(raining ? 1.0F : 0.0F);
      world.setThunderGradient(weatherMode.isMode("Thunder") ? 1.0F : 0.0F);
   }

   private void captureWeather(ClientWorld world) {
      weatherWorld = world;
      weatherOverridden = false;
      forceSnow = false;
      forceRain = false;
      if (world != null) {
         serverRainGradient = world.getRainGradient(1.0F);
         serverThunderGradient = world.getThunderGradient(1.0F);
         serverRaining = world.getLevelProperties().isRaining();
      }
   }

   private void restoreWeather() {
      forceSnow = false;
      forceRain = false;
      if (weatherOverridden && weatherWorld != null && weatherWorld == mc.world) {
         applyServerWeather(weatherWorld);
      }
      weatherOverridden = false;
   }

   private void applyServerWeather(ClientWorld world) {
      world.getLevelProperties().setRaining(serverRaining);
      world.setRainGradient(serverRainGradient);
      world.setThunderGradient(serverThunderGradient);
   }
}
