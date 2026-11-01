package dev.southside.utils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.world.ClientWorld;

public class MinecraftUtil {
   public static void setGuiScale(int n) {
      setGuiScaleImpl(n);
   }

   public static int getGuiScale() {
      return getGuiScaleValue();
   }

   public static long getWindowHandle() {
      return getClient().getWindow().getHandle();
   }

   public static int getGuiScaleValue() {
      return getOptions().getGuiScale().getValue();
   }

   public static ClientWorld getWorld() {
      return getClient().world;
   }

   public static GameOptions getOptions() {
      return getClient().options;
   }

   public static MinecraftClient getClient() {
      return MinecraftClient.getInstance();
   }

   public static void setGuiScaleImpl(int n) {
      getOptions().getGuiScale().setValue(n);
   }
}
