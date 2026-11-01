package cc.polyfrost.oneconfig.libs.universal;

public class UResolution {
   public static float getScaleFactor() {
      return (float)UMinecraft.getMinecraft().getWindow().getScaleFactor();
   }

   public static int getScaledWidth() {
      return UMinecraft.getMinecraft().getWindow().getScaledWidth();
   }

   public static int getScaledHeight() {
      return UMinecraft.getMinecraft().getWindow().getScaledHeight();
   }

   public static int getWindowWidth() {
      return UMinecraft.getMinecraft().getWindow().getFramebufferWidth();
   }

   public static int getWindowHeight() {
      return UMinecraft.getMinecraft().getWindow().getFramebufferHeight();
   }

   public static int getViewportWidth() {
      return UMinecraft.getMinecraft().getWindow().getFramebufferWidth();
   }

   public static int getViewportHeight() {
      return UMinecraft.getMinecraft().getWindow().getFramebufferHeight();
   }
}
