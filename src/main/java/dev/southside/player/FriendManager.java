package dev.southside.player;

import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.ArrayList;

public class FriendManager {
   public final ArrayList<String> friends = new ArrayList<>();

   public void toggleFriend(String str) {
      if (this.friends.contains(str)) {
         this.friends.remove(str);
         String str2 = "Removed friend: " + str;
         Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
         String str3 = str2;
         String str4 = str3;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str5 = str4;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Friend Manager", str5, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         String str6 = "Friend not found: " + str;
         Notification.NotificationType notificationType5 = Notification.NotificationType.ENABLED;
         String str7 = str6;
         String str8 = str7;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str9 = str8;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Friend Manager", str9, switch (notificationType8) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
            }
         }
      }
   }

   public void addFriend(String str) {
      if (!this.friends.contains(str)) {
         this.friends.add(str);
         String str2 = "Added friend: " + str;
         Notification.NotificationType notificationType = Notification.NotificationType.ENABLED;
         String str3 = str2;
         String str4 = str3;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d = Notification.notification.keepTime.getValue().doubleValue();
            String str5 = str4;
            Notification.NotificationType notificationType3 = notificationType2;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType4 = notificationType3;

               instance.show("Friend Manager", str5, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
            }
         }
      } else {
         String str6 = str + " is already your friend!";
         Notification.NotificationType notificationType5 = Notification.NotificationType.WARN;
         String str7 = str6;
         String str8 = str7;
         Notification.NotificationType notificationType6 = notificationType5;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            double d2 = Notification.notification.keepTime.getValue().doubleValue();
            String str9 = str8;
            Notification.NotificationType notificationType7 = notificationType6;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;
               Notification.NotificationType notificationType8 = notificationType7;

               instance2.show("Friend Manager", str9, switch (notificationType8) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
            }
         }
      }
   }
}
