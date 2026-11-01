package dev.southside.utils.combat;

import dev.southside.Southside;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.player.FakePlayerEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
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

   public static boolean isValidTarget(Entity entity) {
      if (!(entity instanceof LivingEntity)
         || entity == MinecraftClient.getInstance().player
         || entity instanceof FakePlayerEntity
         || !isTargetTypeEnabled(entity)) {
         return false;
      }
      if (!(entity instanceof PlayerEntity player)) {
         return true;
      }
      if (Teams.isTeammate(player)) {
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
      return !AntiBot.isBot(player);
   }

   public static boolean isTargetTypeEnabled(Entity entity) {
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

}
