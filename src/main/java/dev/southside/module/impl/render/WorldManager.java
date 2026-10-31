package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import java.util.ArrayList;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;

public class WorldManager extends Module {
   public final BooleanSetting time = new BooleanSetting("Time", false);
   public final ModeSetting timeMode = new ModeSetting("Time Mode", "Pinned", "Pinned", "Fast");
   public NumberSetting timeValue = new NumberSetting("Time Value", 1, 0, 24, 1);
   public NumberSetting timeSpeed = new NumberSetting("Time Speed", 2.0, 0.5, 20288, 6821, 10986, 20.0, 0.5);
   public final BooleanSetting weather = new BooleanSetting("Weather", false);
   public final ModeSetting weatherMode = new ModeSetting("Weather Mode", "Clear", "Clear", "Rain", "Thunder", "Snow");
   public long worldTime;
   public boolean shouldTickTimeOfDay;
   public long fastTime;
   public long lastFrameTime;
   public float rainGradient;
   public float thunderGradient;
   public boolean raining;
   public static boolean snowing = false;
   public static boolean thundering = false;
   public static final String[] STRING_ARRAY = new String[]{
      "Thunder",
      "Time:Fast",
      "Snow",
      "Weather:",
      "Rain",
      "Time Mode",
      "Pinned",
      "Fast",
      "Rain",
      "WorldManager",
      "Time:Pinned",
      "Time Speed",
      "Weather Mode",
      "Thunder",
      "Pinned",
      "Snow",
      "Clear",
      "Clear",
      "Time Value",
      "Fast",
      "Time",
      "Weather"
   };

   @Override
   public void onEnable$k() {
      if (Module.minecraftClient.world != null) {
         this.worldTime = Module.minecraftClient.world.getTime();
         this.shouldTickTimeOfDay = Module.minecraftClient.world.shouldTickTimeOfDay;
         this.fastTime = this.worldTime;
         this.lastFrameTime = System.currentTimeMillis();
         this.rainGradient = Module.minecraftClient.world.getRainGradient(1.0F);
         this.thunderGradient = Module.minecraftClient.world.getThunderGradient(1.0F);
         this.raining = Module.minecraftClient.world.getLevelProperties().isRaining();
      }
   }

   public Boolean isTimeValueVisible() {
      if (this.time.getValue()) {
         ModeSetting timeMode = this.timeMode;
         (new Object[1])[0] = "Pinned";
         ModeSetting modeSetting = timeMode;
         String str = "Pinned";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isTimeModeVisible() {
      boolean flag;
      if (!this.time.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean isTimeSpeedVisible() {
      if (this.time.getValue()) {
         ModeSetting timeMode = this.timeMode;
         (new Object[1])[0] = "Fast";
         ModeSetting modeSetting = timeMode;
         String str = "Fast";
         if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            boolean flag = false;
            return flag;
         }
      }

      boolean flag2 = true;
      return flag2;
   }

   public Boolean isWeatherModeVisible() {
      boolean flag;
      if (!this.weather.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public WorldManager() {
      super(Category.Render, "WorldManager");
   }

   @Override
   public void onDisable() {
      snowing = false;
      thundering = false;
      if (Module.minecraftClient.world != null) {
         Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.worldTime, this.shouldTickTimeOfDay);
         Module.minecraftClient.world.getLevelProperties().setRaining(this.raining);
         Module.minecraftClient.world.setRainGradient(this.rainGradient);
         Module.minecraftClient.world.setThunderGradient(this.thunderGradient);
      }
   }

   @Override
   public String cja$p() {
      ArrayList arrayList = new ArrayList();
      if (this.time.getValue()) {
         ModeSetting timeMode = this.timeMode;
         (new Object[1])[0] = "Pinned";
         ModeSetting modeSetting = timeMode;
         String str = "Pinned";
         ArrayList arrayList2;
         String str2;
         if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
            String[] strs = STRING_ARRAY;
            str2 = strs[1];
            arrayList2 = arrayList;
         } else {
            str2 = "Time:Pinned";
            arrayList2 = arrayList;
         }

         arrayList2.add(str2);
      }

      if (this.weather.getValue()) {
         arrayList.add("Weather:" + this.weatherMode.getCurrentValue());
      }

      return String.join(" ", arrayList);
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.timeMode.getName(), this::isTimeModeVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.timeValue.getName(), this::isTimeValueVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.timeSpeed.getName(), this::isTimeSpeedVisible);
      this.addOptionVisibilitySupplier(24850799458744L, this.weatherMode.getName(), this::isWeatherModeVisible);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (!packetEvent.isSend()) {
         if (this.time.getValue() && packetEvent.getPacket() instanceof WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket) {
            this.worldTime = worldTimeUpdateS2CPacket.time();
            packetEvent.setCancelled(true);
         }

         if (this.weather.getValue()
            && packetEvent.getPacket() instanceof GameStateChangeS2CPacket gameStateChangeS2CPacket
            && (
               gameStateChangeS2CPacket.getReason() == GameStateChangeS2CPacket.RAIN_STARTED
                  || gameStateChangeS2CPacket.getReason() == GameStateChangeS2CPacket.RAIN_STOPPED
                  || gameStateChangeS2CPacket.getReason() == GameStateChangeS2CPacket.RAIN_GRADIENT_CHANGED
                  || gameStateChangeS2CPacket.getReason() == GameStateChangeS2CPacket.THUNDER_GRADIENT_CHANGED
            )) {
            packetEvent.setCancelled(true);
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.world != null) {
         if (this.time.getValue()) {
            ModeSetting timeMode = this.timeMode;
            (new Object[1])[0] = "Pinned";
            ModeSetting modeSetting = timeMode;
            String str = "Pinned";
            if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
               Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.timeValue.getValue().longValue() * 1000L, false);
            } else {
               long l = System.currentTimeMillis();
               long lastFrameTime = l - this.lastFrameTime;
               this.lastFrameTime = l;
               double d = (double)lastFrameTime / 50.0 * this.timeSpeed.getValue().doubleValue();
               this.fastTime += (long)(d * 20.0);
               Module.minecraftClient.world.setTime(Module.minecraftClient.world.getTime(), this.fastTime, false);
            }
         }

         if (this.weather.getValue()) {
            ModeSetting weatherMode = this.weatherMode;
            (new Object[1])[0] = "Clear";
            ModeSetting modeSetting2 = weatherMode;
            String str2 = "Clear";
            if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
               snowing = false;
               thundering = false;
               Module.minecraftClient.world.getLevelProperties().setRaining(false);
               Module.minecraftClient.world.setRainGradient(0.0F);
               Module.minecraftClient.world.setThunderGradient(0.0F);
            } else {
               weatherMode = this.weatherMode;
               (new Object[1])[0] = "Rain";
               modeSetting2 = weatherMode;
               str2 = "Rain";
               if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                  snowing = false;
                  thundering = true;
                  Module.minecraftClient.world.getLevelProperties().setRaining(true);
                  Module.minecraftClient.world.setRainGradient(1.0F);
                  Module.minecraftClient.world.setThunderGradient(0.0F);
               } else {
                  weatherMode = this.weatherMode;
                  (new Object[1])[0] = "Thunder";
                  modeSetting2 = weatherMode;
                  str2 = "Thunder";
                  if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                     snowing = false;
                     thundering = true;
                     Module.minecraftClient.world.getLevelProperties().setRaining(true);
                     Module.minecraftClient.world.setRainGradient(1.0F);
                     Module.minecraftClient.world.setThunderGradient(1.0F);
                  } else {
                     weatherMode = this.weatherMode;
                     (new Object[1])[0] = "Snow";
                     modeSetting2 = weatherMode;
                     str2 = "Snow";
                     if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                        snowing = true;
                        thundering = false;
                        Module.minecraftClient.world.getLevelProperties().setRaining(true);
                        Module.minecraftClient.world.setRainGradient(1.0F);
                        Module.minecraftClient.world.setThunderGradient(0.0F);
                     }
                  }
               }
            }
         } else {
            snowing = false;
            thundering = false;
         }
      }
   }
}
