package dev.southside.module.impl.world;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.client.Notification;
import dev.southside.setting.BooleanSetting;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import net.minecraft.entity.EntityType;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.sound.SoundEvents;

public class LightningTracker extends Module {
   public final BooleanSetting useAddEntity = new BooleanSetting("Use AddEntity", false);
   public final BooleanSetting useSound = new BooleanSetting("Use Sound", false);

   public LightningTracker() {
      super(Category.World, "LightningTracker");
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (this.useAddEntity.getValue() && packetEvent.getPacket() instanceof EntitySpawnS2CPacket entitySpawnS2CPacket && entitySpawnS2CPacket.getEntityType() == EntityType.LIGHTNING_BOLT) {
         double x = entitySpawnS2CPacket.getX();
         double y = entitySpawnS2CPacket.getY();
         double z = entitySpawnS2CPacket.getZ();
         String str = String.format("[Lightning Tracker] X=%.1f, Y=%.1f, Z=%.1f", x, y, z);
         this.sendChatCaution(104986827456796L, str, new Object[0]);
         double d = 10.0;
         Notification.NotificationType notificationType = Notification.NotificationType.WARN;
         String str2 = str;
         Notification.NotificationType notificationType2 = notificationType;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance = NotificationManager.instance;
            Notification.NotificationType notificationType3 = notificationType2;

            instance.show("LightningTracker", str2, switch (notificationType3) {
               case INFO -> Notification.iconInfo;
               case WARN -> Notification.iconWarn;
               case ERROR -> Notification.iconError;
               case ENABLED -> Notification.iconEnabled;
               case DISABLED -> Notification.iconDisabled;
            }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
         }
      }

      if (this.useSound.getValue()
         && packetEvent.getPacket() instanceof PlaySoundS2CPacket playSoundS2CPacket
         && (playSoundS2CPacket.getSound().equals(SoundEvents.ENTITY_LIGHTNING_BOLT_THUNDER) || playSoundS2CPacket.getSound().equals(SoundEvents.ENTITY_LIGHTNING_BOLT_IMPACT))) {
         double x2 = playSoundS2CPacket.getX();
         double y2 = playSoundS2CPacket.getY();
         double z2 = playSoundS2CPacket.getZ();
         String str3 = String.format("[Lightning Tracker] X=%.1f, Y=%.1f, Z=%.1f", x2, y2, z2);
         this.sendChatCaution(104986827456796L, str3, new Object[0]);
         double d2 = 10.0;
         Notification.NotificationType notificationType4 = Notification.NotificationType.WARN;
         String str4 = str3;
         Notification.NotificationType notificationType5 = notificationType4;
         if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
            System.currentTimeMillis();
            EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation(133128760139964L, (int)(d2 * 1000.0), 0.0F, 1.0F, false);
            NotificationManager instance2 = NotificationManager.instance;
            Notification.NotificationType notificationType6 = notificationType5;

            instance2.show("LightningTracker", str4, switch (notificationType6) {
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
