package dev.southside.util.combat;

import dev.southside.Southside;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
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
   public static int sortFallback;

   public static int ensureSortFallback() {
      int sortFallback = getSortFallback();
      return sortFallback == 0 ? 74 : 0;
   }

   static {
      clinit$body();
   }

   public static int compareByDistance(Entity entity, Entity entity2) {
      return (int)(entity.distanceTo(MinecraftClient.getInstance().player) - entity2.distanceTo(MinecraftClient.getInstance().player));
   }

   public static List<Entity> distanceComparator(float f) {
      Iterable<Entity> entities2 = MinecraftClient.getInstance().world.getEntities();
      ArrayList<Entity> entities = new ArrayList<>();

      for (Entity entity : entities2) {
         boolean flag = true;
         boolean flag2 = true;
         boolean flag3;
         if (entity instanceof LivingEntity livingEntity) {
            if (entity == MinecraftClient.getInstance().player) {
               flag3 = false;
            } else {
               boolean flag4;
               label183: {
                  if (flag) {
                     boolean flag5;
                     if (entity != null && !(entity instanceof FakePlayerEntity)) {
                        Targets targets = Targets.targets;
                        if (entity instanceof PlayerEntity) {
                           flag5 = targets.players.getValue();
                        } else if (entity instanceof MobEntity && !(entity instanceof VillagerEntity) && !(entity instanceof AnimalEntity)) {
                           flag5 = targets.mobs.getValue();
                        } else if (entity instanceof VillagerEntity) {
                           flag5 = targets.villagers.getValue();
                        } else if (entity instanceof AnimalEntity) {
                           flag5 = targets.animals.getValue();
                        } else {
                           flag5 = false;
                        }
                     } else {
                        flag5 = false;
                     }

                     if (!flag5) {
                        flag4 = false;
                        break label183;
                     }
                  }

                  flag4 = true;
               }

               if (!flag4) {
                  flag3 = false;
               } else if (!(entity instanceof PlayerEntity)) {
                  flag3 = true;
               } else {
                  label200: {
                     if (flag2) {
                        Entity entity4 = livingEntity;
                        boolean flag6;
                        if (!(entity4 instanceof PlayerEntity)) {
                           flag6 = false;
                        } else if (Module.minecraftClient.player == null) {
                           flag6 = false;
                        } else {
                           ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                           Class<Teams> clazz = Teams.class;
                           Class clazz2 = clazz;
                           Class clazz3 = clazz2;
                           if (!moduleManager.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
                              flag6 = false;
                           } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                              int teamColorValue = entity4.getTeamColorValue();
                              int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                              boolean flag7 = teamColorValue == teamColorValue2;

                              flag6 = flag7;
                           } else {
                              String scoreboardTeamName = Teams.getScoreboardTeamName(entity4);
                              String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                              flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                           }
                        }

                        if (flag6) {
                           flag3 = false;
                           break label200;
                        }
                     }

                     for (OnlineUser onlineUser : UserUUIDList.onlineUsers) {
                        if (onlineUser.getUuids().contains(entity.getUuid().toString())) {
                           flag3 = false;
                           break label200;
                        }
                     }

                     FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                     String string = livingEntity.getName().getString();
                     if (friendManager.friends.contains(string)) {
                        flag3 = false;
                     } else {
                        Entity entity5 = livingEntity;
                        ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                        Class<AntiBot> clazz4 = AntiBot.class;
                        Class clazz5 = clazz4;
                        Class clazz6 = clazz5;
                        boolean flag8;
                        if (!moduleManager3.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz6, var1)).findFirst().orElseThrow().isEnabled()) {
                           flag8 = false;
                        } else if (entity5 instanceof PlayerEntity playerEntity) {
                           if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                              flag8 = true;
                           } else {
                              label204: {
                                 if (AntiBot.checkLatestBot.getValue()) {
                                    if (AntiBot.latestBotList.contains(entity5)) {
                                       flag8 = false;
                                       break label204;
                                    }

                                    boolean flag9 = true;

                                    for (ItemStack itemStack : playerEntity.getInventory().armor) {
                                       if (!itemStack.isEmpty()) {
                                          flag9 = false;
                                          break;
                                       }
                                    }

                                    boolean flag10 = playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty();

                                    if (flag9 && flag10) {
                                       float f2 = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                                       boolean flag11 = (f2 <= 0.0F || Math.abs(f2 - 90.0F) <= 0.0F || Math.abs(f2 - 180.0F) <= 0.0F);

                                       if (flag11) {
                                          flag8 = true;
                                          break label204;
                                       }

                                       AntiBot.latestBotList.add(entity5);
                                    }
                                 }

                                 if (playerEntity.isAlive() && !playerEntity.isInvisible() && playerEntity.getHealth() != 0.0F) {
                                    flag8 = false;
                                 } else {
                                    flag8 = true;
                                 }
                              }
                           }
                        } else {
                           flag8 = true;
                        }

                        boolean flag12 = !flag8;

                        flag3 = flag12;
                     }
                  }
               }
            }
         } else {
            flag3 = false;
         }

         if (flag3 && entity.distanceTo(MinecraftClient.getInstance().player) <= f) {
            entities.add(entity);
         }
      }

      entities.sort(TargetFilter::compareByDistance);
      return entities;
   }

   public static int getSortFallback() {
      return sortFallback;
   }

   public static int distanceComparator(Entity entity, Entity entity2) {
      return (int)(entity.distanceTo(MinecraftClient.getInstance().player) - entity2.distanceTo(MinecraftClient.getInstance().player));
   }

   public static void initSortFallback() {
      sortFallback = 9;
   }

   private static void clinit$body() {
      if (getSortFallback() == 0) {
         initSortFallback();
      }
   }
}
