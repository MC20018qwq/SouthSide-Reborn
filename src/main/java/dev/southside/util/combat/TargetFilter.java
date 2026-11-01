package dev.southside.util.combat;

import dev.southside.Southside;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.player.FakePlayerEntity;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class TargetFilter {
   public static int compareByDistance(Entity first, Entity second) {
      return (int)(first.distanceTo(MinecraftClient.getInstance().player) - second.distanceTo(MinecraftClient.getInstance().player));
   }

   public static List<Entity> getTargetsWithinRange(float maxDistance) {
      return getTargetsInRange(Float.NEGATIVE_INFINITY, maxDistance);
   }

   public static List<Entity> getTargetsInRange(float minDistance, float maxDistance) {
      List<Entity> targets = new ArrayList<>();
      for (Entity entity : MinecraftClient.getInstance().world.getEntities()) {
         if (isValidTarget(entity)
            && entity.distanceTo(MinecraftClient.getInstance().player) >= minDistance
            && entity.distanceTo(MinecraftClient.getInstance().player) <= maxDistance) {
            targets.add(entity);
         }
      }

      targets.sort(TargetFilter::compareByDistance);
      return targets;
   }

   private static boolean isValidTarget(Entity entity) {
      if (!(entity instanceof LivingEntity)
         || entity == MinecraftClient.getInstance().player
         || entity instanceof FakePlayerEntity
         || !isTargetTypeEnabled(entity)) {
         return false;
      }
      if (!(entity instanceof PlayerEntity player)) {
         return true;
      }
      if (isTeammate(player)) {
         return false;
      }
      for (OnlineUser onlineUser : UserUUIDList.onlineUsers) {
         if (onlineUser.getUuids().contains(player.getUuid().toString())) {
            return false;
         }
      }
      if (Southside.INSTANCE.getFriendManager().friends.contains(player.getName().getString())) {
         return false;
      }
      return !isBot(player);
   }

   private static boolean isTargetTypeEnabled(Entity entity) {
      Targets targets = Targets.targets;
      if (entity instanceof PlayerEntity) {
         return targets.players.getValue();
      }
      if (entity instanceof MobEntity && !(entity instanceof VillagerEntity) && !(entity instanceof AnimalEntity)) {
         return targets.mobs.getValue();
      }
      if (entity instanceof VillagerEntity) {
         return targets.villagers.getValue();
      }
      if (entity instanceof AnimalEntity) {
         return targets.animals.getValue();
      }
      return false;
   }

   private static boolean isTeammate(PlayerEntity player) {
      if (Module.minecraftClient.player == null || !isModuleEnabled(Teams.class)) {
         return false;
      }
      if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
         return player.getTeamColorValue() == Module.minecraftClient.player.getTeamColorValue();
      }
      return Objects.equals(Teams.getScoreboardTeamName(player), Teams.getScoreboardTeamName(Module.minecraftClient.player));
   }

   private static boolean isBot(PlayerEntity player) {
      if (!isModuleEnabled(AntiBot.class)) {
         return false;
      }
      if (player.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
         return true;
      }
      if (AntiBot.checkLatestBot.getValue()) {
         if (AntiBot.latestBotList.contains(player)) {
            return false;
         }
         boolean armorEmpty = true;
         for (ItemStack armor : player.getInventory().armor) {
            if (!armor.isEmpty()) {
               armorEmpty = false;
               break;
            }
         }
         boolean handsEmpty = player.getMainHandStack().isEmpty() && player.getOffHandStack().isEmpty();
         if (armorEmpty && handsEmpty) {
            float yaw = Math.abs(MathHelper.wrapDegrees(player.getYaw()));
            if (yaw <= 0.0F || Math.abs(yaw - 90.0F) <= 0.0F || Math.abs(yaw - 180.0F) <= 0.0F) {
               return true;
            }
            AntiBot.latestBotList.add(player);
         }
      }
      return !player.isAlive() || player.isInvisible() || player.getHealth() == 0.0F;
   }

   private static boolean isModuleEnabled(Class<? extends Module> moduleClass) {
      return Southside.INSTANCE.getModuleManager().modules.stream()
         .filter(module -> ModuleManager.hasExactClass(moduleClass, module))
         .findFirst().orElseThrow().isEnabled();
   }
}
