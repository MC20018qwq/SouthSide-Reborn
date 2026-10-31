package dev.southside.util;

public class WindowUtil {
   public static final int getFramebufferHeight() {
      return MinecraftUtil.getClient().getWindow().getFramebufferHeight();
   }

   public static final int getFramebufferWidth() {
      return MinecraftUtil.getClient().getWindow().getFramebufferWidth();
   }

   public static float getScaleFactor() {
      return (float)MinecraftUtil.getClient().getWindow().getScaleFactor();
   }

   public static final int getScaledWidth() {
      return MinecraftUtil.getClient().getWindow().getScaledWidth();
   }

   public static final int getScaledHeight() {
      return MinecraftUtil.getClient().getWindow().getScaledHeight();
   }

   public static final int getFramebufferHeight2() {
      return MinecraftUtil.getClient().getWindow().getFramebufferHeight();
   }

   public static final int getFramebufferWidth2() {
      return MinecraftUtil.getClient().getWindow().getFramebufferWidth();
   }
}
