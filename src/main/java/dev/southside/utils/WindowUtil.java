package dev.southside.utils;

public class WindowUtil {
   public static int getFramebufferHeight() {
      return MinecraftUtil.getClient().getWindow().getFramebufferHeight();
   }

   public static int getFramebufferWidth() {
      return MinecraftUtil.getClient().getWindow().getFramebufferWidth();
   }

   public static float getScaleFactor() {
      return (float)MinecraftUtil.getClient().getWindow().getScaleFactor();
   }

   public static int getScaledWidth() {
      return MinecraftUtil.getClient().getWindow().getScaledWidth();
   }

   public static int getScaledHeight() {
      return MinecraftUtil.getClient().getWindow().getScaledHeight();
   }

}
