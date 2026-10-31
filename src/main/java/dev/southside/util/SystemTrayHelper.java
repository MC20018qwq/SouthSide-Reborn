package dev.southside.util;

import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import net.minecraft.util.Identifier;

public class SystemTrayHelper implements MinecraftInstance {
   public static void addIcon(SystemTray systemTray, TrayIcon trayIcon) {
      try {
         systemTray.add(trayIcon);
      } catch (Exception exception) {
      }
   }

   public static boolean isTraySupported() {
      boolean flag;
      if (SystemTray.getSystemTray() != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static TrayIcon addIcon(Identifier identifier, String str) {
      TrayIcon trayIcon = null;

      try {
         BufferedImage bufferedImage = ImageIO.read(client.getResourceManager().getResource(identifier).orElse(null).getInputStream());
         trayIcon = new TrayIcon(bufferedImage, str);
         trayIcon.setImageAutoSize(true);
      } catch (Exception exception) {
      }

      return trayIcon;
   }
}
