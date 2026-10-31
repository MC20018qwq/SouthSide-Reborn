package dev.southside.module.impl.misc;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.gui.ComponentScreen;
import dev.southside.hud.NotificationManager;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Notification;
import dev.southside.module.impl.client.Targets;
import dev.southside.player.FakePlayerEntity;
import dev.southside.util.anim.EaseInOutQuadAnimation;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.SwordItem;

public class MurderFinder extends Module {
   public final Set<UUID> detectedUuids = new HashSet<>();
   public final Map<UUID, String> lastHeldItems = new HashMap<>();
   public static final Set<Entity> murdererEntities = new HashSet<>();

   @Override
   public void onDisable() {
      murdererEntities.clear();
      this.detectedUuids.clear();
      this.lastHeldItems.clear();
      super.onDisable();
   }

   public void checkMurderItem(LivingEntity livingEntity, ItemStack itemStack) {
      UUID uuid = livingEntity.getUuid();
      if (!itemStack.isEmpty() && !this.detectedUuids.contains(uuid)) {
         String string = livingEntity.getDisplayName().getString();
         if (livingEntity instanceof PlayerEntity playerEntity && playerEntity.getGameProfile() != null) {
            string = playerEntity.getGameProfile().getName();
         }

         if (itemStack.getItem() instanceof SwordItem) {
            murdererEntities.add(livingEntity);
            this.detectedUuids.add(uuid);
            String str = string + " is Murder";
            long l = 111612717158454L;
            double d = 4.0;
            Notification.NotificationType notificationType = Notification.NotificationType.WARN;
            String str2 = str;
            String str3 = str2;
            Notification.NotificationType notificationType2 = notificationType;
            if (Module.minecraftClient.world != null || Module.minecraftClient.currentScreen instanceof ComponentScreen) {
               System.currentTimeMillis();
               EaseInOutQuadAnimation easeInOutQuadAnimation = new EaseInOutQuadAnimation(133128760139964L, (int)(d * 1000.0), 0.0F, 1.0F, false);
               NotificationManager instance = NotificationManager.instance;
               Notification.NotificationType notificationType3 = notificationType2;

               instance.show("Murder Finder!", str3, switch (notificationType3) {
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

   public static boolean isMurderer(Entity entity) {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<MurderFinder> clazz = MurderFinder.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      boolean flag;
      if (((MurderFinder)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).isEnabled()
         && murdererEntities.contains(entity)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      murdererEntities.clear();
      this.detectedUuids.clear();
      this.lastHeldItems.clear();
   }

   public MurderFinder() {
      super(Category.Misc, "MurderFinder", "Finds players who are murdering you.");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         for (Entity entity : Module.minecraftClient.world.getEntities()) {
            Entity entity2 = entity;
            boolean flag;
            if (entity2 != null && !(entity2 instanceof FakePlayerEntity)) {
               Targets targets = Targets.targets;
               if (entity2 instanceof PlayerEntity) {
                  flag = targets.players.getValue();
               } else if (entity2 instanceof MobEntity && !(entity2 instanceof VillagerEntity) && !(entity2 instanceof AnimalEntity)) {
                  flag = targets.mobs.getValue();
               } else if (entity2 instanceof VillagerEntity) {
                  flag = targets.villagers.getValue();
               } else if (entity2 instanceof AnimalEntity) {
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
               String str;
               if (mainHandStack.isEmpty()) {
                  str = "";
               } else {
                  str = mainHandStack.getItem().toString() + mainHandStack.getComponents();
               }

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

               this.checkMurderItem(livingEntity, mainHandStack);
               this.checkMurderItem(livingEntity, offHandStack);
            }
         }
      }
   }
}
