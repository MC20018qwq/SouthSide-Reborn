package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.misc.TimerSpeed;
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

public class TimerRange extends Module {
   public final NumberSetting range = new NumberSetting("Range", 3.0, 3.0, 20288, 6821, 10986, 6.0, 0.02);
   public final NumberSetting boost = new NumberSetting("Boost", 4.0, 1.0, 20288, 6821, 10986, 9.0, 0.1);
   public final NumberSetting slowSpeed = new NumberSetting("SlowSpeed", 0.2, 0.1, 20288, 6821, 10986, 0.9, 0.02);
   public final BooleanSetting onlyGround = new BooleanSetting("OnlyGround", true);
   public final BooleanSetting notOnEat = new BooleanSetting("NotOnEat", true);
   public final BooleanSetting onlyKillaura = new BooleanSetting("OnlyKillaura", true);
   public String phase = "out";
   public PlayerEntity playerEntity;

   public PlayerEntity findTarget() {
      if (KillAura.entity != null
         && Module.minecraftClient.player.distanceTo(KillAura.entity) < this.range.getValue().floatValue()
         && KillAura.entity instanceof PlayerEntity) {
         return (PlayerEntity)KillAura.entity;
      } else {
         double d = Double.MAX_VALUE;
         PlayerEntity playerEntity = null;

         for (PlayerEntity playerEntity2 : Module.minecraftClient.world.getPlayers()) {
            if (playerEntity2 != Module.minecraftClient.player) {
               Entity entity = playerEntity2;
               boolean flag = true;
               boolean flag2 = true;
               boolean flag3;
               if (entity instanceof LivingEntity livingEntity) {
                  if (entity == MinecraftClient.getInstance().player) {
                     flag3 = false;
                  } else {
                     boolean flag4;
                     label199: {
                        if (flag) {
                           Entity entity2 = entity;
                           boolean flag5;
                           if (entity2 != null && !(entity2 instanceof FakePlayerEntity)) {
                              Targets targets = Targets.targets;
                              if (entity2 instanceof PlayerEntity) {
                                 flag5 = targets.players.getValue();
                              } else if (entity2 instanceof MobEntity && !(entity2 instanceof VillagerEntity) && !(entity2 instanceof AnimalEntity)) {
                                 flag5 = targets.mobs.getValue();
                              } else if (entity2 instanceof VillagerEntity) {
                                 flag5 = targets.villagers.getValue();
                              } else if (entity2 instanceof AnimalEntity) {
                                 flag5 = targets.animals.getValue();
                              } else {
                                 flag5 = false;
                              }
                           } else {
                              flag5 = false;
                           }

                           if (!flag5) {
                              flag4 = false;
                              break label199;
                           }
                        }

                        flag4 = true;
                     }

                     if (!flag4) {
                        flag3 = false;
                     } else if (!(entity instanceof PlayerEntity)) {
                        flag3 = true;
                     } else {
                        label217: {
                           if (flag2) {
                              Entity entity3 = livingEntity;
                              boolean flag6;
                              if (!(entity3 instanceof PlayerEntity)) {
                                 flag6 = false;
                              } else if (Module.minecraftClient.player == null) {
                                 flag6 = false;
                              } else {
                                 ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                                 Class<Teams> clazz = Teams.class;
                                 ModuleManager moduleManager2 = moduleManager;
                                 Class clazz2 = clazz;
                                 Class clazz3 = clazz2;
                                 if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()
                                    )
                                  {
                                    flag6 = false;
                                 } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                                    int teamColorValue = entity3.getTeamColorValue();
                                    int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                                    boolean flag7;
                                    if (teamColorValue == teamColorValue2) {
                                       flag7 = true;
                                    } else {
                                       flag7 = false;
                                    }

                                    flag6 = flag7;
                                 } else {
                                    String scoreboardTeamName = Teams.getScoreboardTeamName(entity3);
                                    String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                                    flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                                 }
                              }

                              if (flag6) {
                                 flag3 = false;
                                 break label217;
                              }
                           }

                           for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                              if (onlineUser.N().contains(entity.getUuid().toString())) {
                                 flag3 = false;
                                 break label217;
                              }
                           }

                           FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                           String string = livingEntity.getName().getString();
                           FriendManager friendManager2 = friendManager;
                           String str = string;
                           if (friendManager2.friends.contains(str)) {
                              flag3 = false;
                           } else {
                              Entity entity4 = livingEntity;
                              ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                              Class<AntiBot> clazz4 = AntiBot.class;
                              ModuleManager moduleManager4 = moduleManager3;
                              Class clazz5 = clazz4;
                              Class clazz6 = clazz5;
                              boolean flag8;
                              if (!moduleManager4.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz6, var1)).findFirst().orElseThrow().isEnabled()) {
                                 flag8 = false;
                              } else if (entity4 instanceof PlayerEntity playerEntity3) {
                                 if (playerEntity3.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                                    flag8 = true;
                                 } else {
                                    label221: {
                                       if (AntiBot.checkLatestBot.getValue()) {
                                          if (AntiBot.latestBotList.contains(entity4)) {
                                             flag8 = false;
                                             break label221;
                                          }

                                          boolean flag9 = true;

                                          for (ItemStack itemStack : playerEntity3.getInventory().armor) {
                                             if (!itemStack.isEmpty()) {
                                                flag9 = false;
                                                break;
                                             }
                                          }

                                          boolean flag10;
                                          if (playerEntity3.getMainHandStack().isEmpty() && playerEntity3.getOffHandStack().isEmpty()) {
                                             flag10 = true;
                                          } else {
                                             flag10 = false;
                                          }

                                          if (flag9 && flag10) {
                                             float f = Math.abs(MathHelper.wrapDegrees(playerEntity3.getYaw()));
                                             boolean flag11;
                                             if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                                flag11 = false;
                                             } else {
                                                flag11 = true;
                                             }

                                             if (flag11) {
                                                flag8 = true;
                                                break label221;
                                             }

                                             AntiBot.latestBotList.add(entity4);
                                          }
                                       }

                                       if (playerEntity3.isAlive() && !playerEntity3.isInvisible() && playerEntity3.getHealth() != 0.0F) {
                                          flag8 = false;
                                       } else {
                                          flag8 = true;
                                       }
                                    }
                                 }
                              } else {
                                 flag8 = true;
                              }

                              boolean flag12;
                              if (!flag8) {
                                 flag12 = true;
                              } else {
                                 flag12 = false;
                              }

                              flag3 = flag12;
                           }
                        }
                     }
                  }
               } else {
                  flag3 = false;
               }

               if (flag3) {
                  double d2 = (double)Module.minecraftClient.player.distanceTo(playerEntity2);
                  if (d2 <= (double)this.range.getValue().floatValue() && d2 < d) {
                     d = d2;
                     playerEntity = playerEntity2;
                  }
               }
            }
         }

         return playerEntity;
      }
   }

   @Override
   public void onDisable() {
      if (Module.minecraftClient.player != null) {
         TimerSpeed.setSpeed(1.0F);
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() != EventPhase.POST) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            if (this.onlyGround.getValue() && !Module.minecraftClient.player.isOnGround()) {
               TimerSpeed.setSpeed(1.0F);
            } else if (this.notOnEat.getValue() && Module.minecraftClient.player.isUsingItem()) {
               TimerSpeed.setSpeed(1.0F);
            } else {
               if (this.onlyKillaura.getValue()) {
                  ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<KillAura> clazz = KillAura.class;
                  ModuleManager moduleManager2 = moduleManager;
                  Class clazz2 = clazz;
                  Class clazz3 = clazz2;
                  if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                     TimerSpeed.setSpeed(1.0F);
                     return;
                  }
               }

               this.playerEntity = this.findTarget();
               if (this.playerEntity == null) {
                  if (Objects.equals(this.phase, "in")) {
                     this.phase = "slow";
                  } else {
                     this.phase = "out";
                  }
               } else if (Objects.equals(this.phase, "out")) {
                  this.phase = "teleport";
               } else {
                  this.phase = "in";
               }

               float f;
               if (Objects.equals(this.phase, "teleport")) {
                  f = this.boost.getValue().floatValue();
               } else if (Objects.equals(this.phase, "slow")) {
                  f = this.slowSpeed.getValue().floatValue();
               } else {
                  f = 1.0F;
               }

               TimerSpeed.setSpeed(f);
            }
         }
      }
   }

   public TimerRange() {
      super(Category.Combat, "TimerRange", "Boost timer when enemies enter range");
   }
}
