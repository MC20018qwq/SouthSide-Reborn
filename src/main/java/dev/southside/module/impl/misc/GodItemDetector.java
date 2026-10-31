package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Notification;
import dev.southside.module.impl.client.Targets;
import dev.southside.player.FakePlayerEntity;
import dev.southside.setting.ModeSetting;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;

public class GodItemDetector extends Module {
   public final Set<UUID> detectedUuids = new HashSet<>();
   public final Map<UUID, String> lastHeldItems = new HashMap<>();
   public static final Set<Entity> godAxeEntities = new HashSet<>();
   public static final Set<Entity> maceEntities = new HashSet<>();
   public static final Set<Entity> endCrystalEntities = new HashSet<>();
   public static final Set<Entity> godAppleEntities = new HashSet<>();
   public static final Set<Entity> knockbackBallEntities = new HashSet<>();
   public final ModeSetting godItemTags;
   public static boolean debugFlag = true;

   public void checkGodItem(LivingEntity livingEntity, ItemStack itemStack, boolean flag) {
      UUID uuid = livingEntity.getUuid();
      if (!itemStack.isEmpty() && !this.detectedUuids.contains(uuid)) {
         String string = livingEntity.getDisplayName().getString();
         if (livingEntity instanceof PlayerEntity playerEntity && playerEntity.getGameProfile() != null) {
            string = playerEntity.getGameProfile().getName();
         }

         String str = flag ? " on offhand" : "";

         if (itemStack.getItem().equals(Items.GOLDEN_AXE)) {
            if (itemStack.getComponents() != null && itemStack.getComponents().toString().contains("一刀999!")) {
               godAxeEntities.add(livingEntity);
               this.detectedUuids.add(uuid);
               String string2 = itemStack.getName().getString();
               String str2 = string + " has " + string2 + str;
               double d = 4.0;
               Notification.NotificationType notificationType = Notification.NotificationType.WARN;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation((int)(d * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance = NotificationManager.instance;

                  instance.show("GodAxe Detected!", str2, switch (notificationType) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }
         } else if (itemStack.getItem().equals(Items.MACE)) {
            maceEntities.add(livingEntity);
            this.detectedUuids.add(uuid);
            String string3 = itemStack.getName().getString();
            String str5 = string + " has " + string3 + str;
            double d2 = 4.0;
            Notification.NotificationType notificationType4 = Notification.NotificationType.WARN;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation2 = new EaseInOutQuadAnimation((int)(d2 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance2 = NotificationManager.instance;

               instance2.show("Mace Detected!", str5, switch (notificationType4) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d2 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation2));
            }
         } else if (itemStack.getItem().equals(Items.ENCHANTED_GOLDEN_APPLE)) {
            godAppleEntities.add(livingEntity);
            this.detectedUuids.add(uuid);
            String string4 = itemStack.getName().getString();
            String str8 = string + " has " + string4 + str;
            double d3 = 4.0;
            Notification.NotificationType notificationType7 = Notification.NotificationType.WARN;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation3 = new EaseInOutQuadAnimation((int)(d3 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance3 = NotificationManager.instance;

               instance3.show("AppleCare+ Detected!", str8, switch (notificationType7) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d3 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation3));
            }
         } else if (itemStack.getItem().equals(Items.END_CRYSTAL)) {
            endCrystalEntities.add(livingEntity);
            this.detectedUuids.add(uuid);
            String string5 = itemStack.getName().getString();
            String str11 = string + " has " + string5 + str;
            double d4 = 4.0;
            Notification.NotificationType notificationType10 = Notification.NotificationType.WARN;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation4 = new EaseInOutQuadAnimation((int)(d4 * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance4 = NotificationManager.instance;

               instance4.show("EndCrystal Detected!", str11, switch (notificationType10) {
                  case INFO -> Notification.iconInfo;
                  case WARN -> Notification.iconWarn;
                  case ERROR -> Notification.iconError;
                  case ENABLED -> Notification.iconEnabled;
                  case DISABLED -> Notification.iconDisabled;
               }, (float)(d4 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation4));
            }
         } else {
            boolean flag2;
            if (itemStack.isEmpty()) {
               flag2 = false;
            } else if (itemStack.getItem() != Items.SLIME_BALL) {
               flag2 = false;
            } else if (!itemStack.contains(DataComponentTypes.CUSTOM_NAME)) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            if (flag2) {
               knockbackBallEntities.add(livingEntity);
               this.detectedUuids.add(uuid);
               String string6 = itemStack.getName().getString();
               String str14 = string + " has " + string6 + str;
               double d5 = 4.0;
               Notification.NotificationType notificationType13 = Notification.NotificationType.WARN;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation5 = new EaseInOutQuadAnimation((int)(d5 * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance5 = NotificationManager.instance;

                  instance5.show("KBBall Detected!", str14, switch (notificationType13) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d5 * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation5));
               }
            }
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         for (Entity entity : Module.minecraftClient.world.getEntities()) {
            boolean flag;
            if (entity != null && !(entity instanceof FakePlayerEntity)) {
               Targets targets = Targets.targets;
               if (entity instanceof PlayerEntity) {
                  flag = targets.players.getValue();
               } else if (entity instanceof MobEntity && !(entity instanceof VillagerEntity) && !(entity instanceof AnimalEntity)) {
                  flag = targets.mobs.getValue();
               } else if (entity instanceof VillagerEntity) {
                  flag = targets.villagers.getValue();
               } else if (entity instanceof AnimalEntity) {
                  flag = targets.animals.getValue();
               } else {
                  flag = false;
               }
            } else {
               flag = false;
            }

            if (flag && entity instanceof LivingEntity livingEntity && livingEntity != Module.minecraftClient.player) {
               UUID uuid = livingEntity.getUuid();
               ItemStack mainHandStack = livingEntity.getMainHandStack();
               ItemStack offHandStack = livingEntity.getOffHandStack();
               String str = mainHandStack.isEmpty() ? "" : mainHandStack.getItem().toString() + mainHandStack.getComponents();

               String str2;
               String str3;
               if (!offHandStack.isEmpty()) {
                  str3 = offHandStack.getItem().toString() + offHandStack.getComponents();
                  str2 = str;
               } else {
                  str3 = "";
                  str2 = str;
               }

               String str4 = str2 + "|" + str3;
               String str5 = this.lastHeldItems.get(uuid);
               if (!str4.equals(str5)) {
                  this.detectedUuids.remove(uuid);
                  this.lastHeldItems.put(uuid, str4);
               }

               this.checkGodItem(livingEntity, mainHandStack, false);
               this.checkGodItem(livingEntity, offHandStack, true);
            }
         }
      }
   }

   public static void clearDetectedEntities() {
      godAxeEntities.clear();
      maceEntities.clear();
      endCrystalEntities.clear();
      godAppleEntities.clear();
      knockbackBallEntities.clear();
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      clearDetectedEntities();
      this.detectedUuids.clear();
      this.lastHeldItems.clear();
   }

   public static GodItemDetector getInstance() {
      try {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<GodItemDetector> clazz = GodItemDetector.class;
         Class clazz2 = clazz;
         return (GodItemDetector)moduleManager.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow();
      } catch (Exception exception) {
         return null;
      }
   }

   public GodItemDetector() {
      super(Category.Misc, "GodItemDetector", "防止被黑客偷袭，，，");
      String[] strs = new String[]{"Disabled", "NameTag", "Detector", "Both"};
      Integer integer = 1;
      String str = "Select which module renders God item tags";
      this.godItemTags = new ModeSetting("God Item Tags", strs, str, 4, integer);
   }

   @Override
   public void onDisable() {
      clearDetectedEntities();
      this.detectedUuids.clear();
      this.lastHeldItems.clear();
      super.onDisable();
   }

   public static boolean hasKnockbackBall(Entity entity) {
      GodItemDetector instance = getInstance();
      return instance != null && instance.isEnabled() && knockbackBallEntities.contains(entity);
   }

   public static void setDebugFlag(boolean flag) {
      debugFlag = flag;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getDirection() == PacketDirection.RECEIVE) {
         if (Module.minecraftClient.world != null) {
            if (packetEvent.getPacket() instanceof EntityAnimationS2CPacket entityAnimationS2CPacket && entityAnimationS2CPacket.getAnimationId() == 0) {
               Entity entity = Module.minecraftClient.world.getEntityById(entityAnimationS2CPacket.getEntityId());
               if (entity == null || !godAxeEntities.contains(entity)) {
                  return;
               }

               godAxeEntities.remove(entity);
               this.detectedUuids.remove(entity.getUuid());
               this.lastHeldItems.remove(entity.getUuid());
               String string = entity.getDisplayName().getString();
               if (entity instanceof PlayerEntity playerEntity && playerEntity.getGameProfile() != null) {
                  string = playerEntity.getGameProfile().getName();
               }

               String str = string + "'s GodAxe has been used up!";
               double d = 4.0;
               Notification.NotificationType notificationType = Notification.NotificationType.INFO;
               if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
                  System.currentTimeMillis();
                  EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation((int)(d * 1000.0), 0.0F, 1.0F, false);
                  NotificationManager instance = NotificationManager.instance;

                  instance.show("GodAxe Consumed!", str, switch (notificationType) {
                     case INFO -> Notification.iconInfo;
                     case WARN -> Notification.iconWarn;
                     case ERROR -> Notification.iconError;
                     case ENABLED -> Notification.iconEnabled;
                     case DISABLED -> Notification.iconDisabled;
                  }, (float)(d * 1000.0), 75239580461454L, () -> Notification.getAnimationProgress(easeInOutQuadAnimation));
               }
            }
         }
      }
   }

   public static enum DetectionSource {
      NAMETAG,
      DETECTOR;

      public static final GodItemDetector.DetectionSource[] values = getAll();

      public static GodItemDetector.DetectionSource fromName(String str) {
         return Enum.valueOf(GodItemDetector.DetectionSource.class, str);
      }

      public static GodItemDetector.DetectionSource[] getAll() {
         return new GodItemDetector.DetectionSource[]{NAMETAG, DETECTOR};
      }
   }

   public static enum GodItemTagMode {
      DISABLED,
      NAMETAG,
      DETECTOR,
      BOTH;

      public static final GodItemDetector.GodItemTagMode[] cachedValues = getValues();

      public static GodItemDetector.GodItemTagMode fromName(String str) {
         return Enum.valueOf(GodItemDetector.GodItemTagMode.class, str);
      }

      public static GodItemDetector.GodItemTagMode[] getValues() {
         return new GodItemDetector.GodItemTagMode[]{DISABLED, NAMETAG, DETECTOR, BOTH};
      }
   }
}
