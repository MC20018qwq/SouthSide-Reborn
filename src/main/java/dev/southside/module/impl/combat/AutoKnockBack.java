package dev.southside.module.impl.combat;

import dev.southside.Southside;
import net.minecraft.util.ActionResult;
import dev.southside.config.ConfigurableHolder;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.player.KeyPearl;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.Stopwatch;
import dev.southside.util.TrajectoryUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import java.util.ArrayDeque;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.EnderPearlItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class AutoKnockBack extends Module {
   public NumberSetting minRange = new NumberSetting("Min Range", 3, 2, 20288, 6821, 10986, 10, 0.1F);
   public NumberSetting maxRange = new NumberSetting("Max Range", 8, 2, 20288, 6821, 10986, 16, 0.1F);
   public NumberSetting delay = new NumberSetting("Delay", 500, 0, 1000, 50);
   public BooleanSetting autoSwitchOnlyMainHand = new BooleanSetting("AutoSwitch(OnlyMainHand)", true);
   public BooleanSetting noSpecialItems = new BooleanSetting("No Special Items", true);
   public BooleanSetting prediction = new BooleanSetting("Prediction", true);
   public NumberSetting predictTicks = new NumberSetting("Predict Ticks", 4, 1, 10, 1);
   public BooleanSetting wallCheck = new BooleanSetting("Wall Check", true);
   public Stopwatch throwTimer = new Stopwatch();
   public LivingEntity livingEntity;
   public int previousSlot = -1;
   public boolean throwQueued;

   public static Optional findNearestPlayerInRange(float f, float f2) {
      double d = (double)(f * f);
      double d2 = (double)(f2 * f2);
      PlayerEntity playerEntity = null;
      double d3 = Double.MAX_VALUE;

      for (Entity entity : Module.minecraftClient.world.getEntities()) {
         if (entity instanceof PlayerEntity) {
            PlayerEntity playerEntity2 = (PlayerEntity)entity;
            if (playerEntity2.isAlive()) {
               Entity entity2 = playerEntity2;
               boolean flag = true;
               boolean flag2 = true;
               boolean flag3;
               if (entity2 instanceof LivingEntity livingEntity) {
                  if (entity2 == MinecraftClient.getInstance().player) {
                     flag3 = false;
                  } else {
                     boolean flag4;
                     label197: {
                        if (flag) {
                           Entity entity3 = entity2;
                           boolean flag5;
                           if (entity3 != null && !(entity3 instanceof FakePlayerEntity)) {
                              Targets targets = Targets.targets;
                              if (entity3 instanceof PlayerEntity) {
                                 flag5 = targets.players.getValue();
                              } else if (entity3 instanceof MobEntity && !(entity3 instanceof VillagerEntity) && !(entity3 instanceof AnimalEntity)) {
                                 flag5 = targets.mobs.getValue();
                              } else if (entity3 instanceof VillagerEntity) {
                                 flag5 = targets.villagers.getValue();
                              } else if (entity3 instanceof AnimalEntity) {
                                 flag5 = targets.animals.getValue();
                              } else {
                                 flag5 = false;
                              }
                           } else {
                              flag5 = false;
                           }

                           if (!flag5) {
                              flag4 = false;
                              break label197;
                           }
                        }

                        flag4 = true;
                     }

                     if (!flag4) {
                        flag3 = false;
                     } else if (!(entity2 instanceof PlayerEntity)) {
                        flag3 = true;
                     } else {
                        label214: {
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
                                 ModuleManager moduleManager2 = moduleManager;
                                 Class clazz2 = clazz;
                                 Class clazz3 = clazz2;
                                 if (!moduleManager2.modules
                                    .stream()
                                    .filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x))
                                    .findFirst()
                                    .orElseThrow()
                                    .isEnabled()) {
                                    flag6 = false;
                                 } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                                    int teamColorValue = entity4.getTeamColorValue();
                                    int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                                    boolean flag7;
                                    if (teamColorValue == teamColorValue2) {
                                       flag7 = true;
                                    } else {
                                       flag7 = false;
                                    }

                                    flag6 = flag7;
                                 } else {
                                    String scoreboardTeamName = Teams.getScoreboardTeamName(entity4);
                                    String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                                    flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                                 }
                              }

                              if (flag6) {
                                 flag3 = false;
                                 break label214;
                              }
                           }

                           for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                              if (onlineUser.N().contains(entity2.getUuid().toString())) {
                                 flag3 = false;
                                 break label214;
                              }
                           }

                           FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                           String string = livingEntity.getName().getString();
                           FriendManager friendManager2 = friendManager;
                           String str = string;
                           if (friendManager2.friends.contains(str)) {
                              flag3 = false;
                           } else {
                              Entity entity5 = livingEntity;
                              ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                              Class<AntiBot> clazz4 = AntiBot.class;
                              ModuleManager moduleManager4 = moduleManager3;
                              Class clazz5 = clazz4;
                              Class clazz6 = clazz5;
                              boolean flag8;
                              if (!moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x)).findFirst().orElseThrow().isEnabled()) {
                                 flag8 = false;
                              } else if (entity5 instanceof PlayerEntity playerEntity3) {
                                 if (playerEntity3.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                                    flag8 = true;
                                 } else {
                                    label218: {
                                       if (AntiBot.checkLatestBot.getValue()) {
                                          if (AntiBot.latestBotList.contains(entity5)) {
                                             flag8 = false;
                                             break label218;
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
                                             float f3 = Math.abs(MathHelper.wrapDegrees(playerEntity3.getYaw()));
                                             boolean flag11;
                                             if (!(f3 <= 0.0F) && !(Math.abs(f3 - 90.0F) <= 0.0F) && !(Math.abs(f3 - 180.0F) <= 0.0F)) {
                                                flag11 = false;
                                             } else {
                                                flag11 = true;
                                             }

                                             if (flag11) {
                                                flag8 = true;
                                                break label218;
                                             }

                                             AntiBot.latestBotList.add(entity5);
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
                  double d4 = Module.minecraftClient.player.squaredDistanceTo(playerEntity2);
                  if (d4 <= d2 && d4 >= d && d4 < d3) {
                     d3 = d4;
                     playerEntity = playerEntity2;
                  }
               }
            }
         }
      }

      return Optional.ofNullable(playerEntity);
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && this.prediction.getValue()) {
            for (Entity entity : Module.minecraftClient.world.getEntities()) {
               if (entity instanceof PlayerEntity) {
                  PlayerEntity playerEntity = (PlayerEntity)entity;
                  if (playerEntity.isAlive()) {
                     Entity entity2 = playerEntity;
                     boolean flag = true;
                     boolean flag2 = true;
                     boolean flag3;
                     if (entity2 instanceof LivingEntity livingEntity) {
                        if (entity2 == MinecraftClient.getInstance().player) {
                           flag3 = false;
                        } else {
                           boolean flag4;
                           label200: {
                              if (flag) {
                                 Entity entity3 = entity2;
                                 boolean flag5;
                                 if (entity3 != null && !(entity3 instanceof FakePlayerEntity)) {
                                    Targets targets = Targets.targets;
                                    if (entity3 instanceof PlayerEntity) {
                                       flag5 = targets.players.getValue();
                                    } else if (entity3 instanceof MobEntity && !(entity3 instanceof VillagerEntity) && !(entity3 instanceof AnimalEntity)) {
                                       flag5 = targets.mobs.getValue();
                                    } else if (entity3 instanceof VillagerEntity) {
                                       flag5 = targets.villagers.getValue();
                                    } else if (entity3 instanceof AnimalEntity) {
                                       flag5 = targets.animals.getValue();
                                    } else {
                                       flag5 = false;
                                    }
                                 } else {
                                    flag5 = false;
                                 }

                                 if (!flag5) {
                                    flag4 = false;
                                    break label200;
                                 }
                              }

                              flag4 = true;
                           }

                           if (!flag4) {
                              flag3 = false;
                           } else if (!(entity2 instanceof PlayerEntity)) {
                              flag3 = true;
                           } else {
                              label238: {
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
                                       ModuleManager moduleManager2 = moduleManager;
                                       Class clazz2 = clazz;
                                       Class clazz3 = clazz2;
                                       if (!moduleManager2.modules
                                          .stream()
                                          .filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x))
                                          .findFirst()
                                          .orElseThrow()
                                          .isEnabled()) {
                                          flag6 = false;
                                       } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                                          int teamColorValue = entity4.getTeamColorValue();
                                          int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                                          boolean flag7;
                                          if (teamColorValue == teamColorValue2) {
                                             flag7 = true;
                                          } else {
                                             flag7 = false;
                                          }

                                          flag6 = flag7;
                                       } else {
                                          String scoreboardTeamName = Teams.getScoreboardTeamName(entity4);
                                          String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                                          flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                                       }
                                    }

                                    if (flag6) {
                                       flag3 = false;
                                       break label238;
                                    }
                                 }

                                 for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                                    if (onlineUser.N().contains(entity2.getUuid().toString())) {
                                       flag3 = false;
                                       break label238;
                                    }
                                 }

                                 FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                                 String string = livingEntity.getName().getString();
                                 FriendManager friendManager2 = friendManager;
                                 String str = string;
                                 if (friendManager2.friends.contains(str)) {
                                    flag3 = false;
                                 } else {
                                    Entity entity5 = livingEntity;
                                    ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                                    Class<AntiBot> clazz4 = AntiBot.class;
                                    ModuleManager moduleManager4 = moduleManager3;
                                    Class clazz5 = clazz4;
                                    Class clazz6 = clazz5;
                                    boolean flag8;
                                    if (!moduleManager4.modules
                                       .stream()
                                       .filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x))
                                       .findFirst()
                                       .orElseThrow()
                                       .isEnabled()) {
                                       flag8 = false;
                                    } else if (entity5 instanceof PlayerEntity playerEntity2) {
                                       if (playerEntity2.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                                          flag8 = true;
                                       } else {
                                          label242: {
                                             if (AntiBot.checkLatestBot.getValue()) {
                                                if (AntiBot.latestBotList.contains(entity5)) {
                                                   flag8 = false;
                                                   break label242;
                                                }

                                                boolean flag9 = true;

                                                for (ItemStack itemStack : playerEntity2.getInventory().armor) {
                                                   if (!itemStack.isEmpty()) {
                                                      flag9 = false;
                                                      break;
                                                   }
                                                }

                                                boolean flag10;
                                                if (playerEntity2.getMainHandStack().isEmpty() && playerEntity2.getOffHandStack().isEmpty()) {
                                                   flag10 = true;
                                                } else {
                                                   flag10 = false;
                                                }

                                                if (flag9 && flag10) {
                                                   float f = Math.abs(MathHelper.wrapDegrees(playerEntity2.getYaw()));
                                                   boolean flag11;
                                                   if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                                      flag11 = false;
                                                   } else {
                                                      flag11 = true;
                                                   }

                                                   if (flag11) {
                                                      flag8 = true;
                                                      break label242;
                                                   }

                                                   AntiBot.latestBotList.add(entity5);
                                                }
                                             }

                                             if (playerEntity2.isAlive() && !playerEntity2.isInvisible() && playerEntity2.getHealth() != 0.0F) {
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
                        double d = Module.minecraftClient.player.squaredDistanceTo(playerEntity);
                        double d2 = (double)this.maxRange.getValue().floatValue();
                        if (d <= d2 * d2) {
                           LivingEntity livingEntity2 = playerEntity;
                           ConfigurableHolder.get();
                           UUID uuid = livingEntity2.getUuid();
                           ArrayDeque arrayDeque = TrajectoryUtil.positionHistory.computeIfAbsent(uuid, TrajectoryUtil::createHistory);
                           arrayDeque.addLast(livingEntity2.getPos());

                           while (arrayDeque.size() > 5) {
                              arrayDeque.removeFirst();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null && !Module.minecraftClient.player.isUsingItem()) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz = Scaffold.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         if (!((Scaffold)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()
            && Module.minecraftClient.currentScreen == null
            && !Module.minecraftClient.options.attackKey.isPressed()) {
            if (BowSpammer.active) {
               return;
            }

            if (KeyPearl.isPearlActionPending()) {
               return;
            }

            Optional optional = findNearestPlayerInRange(this.minRange.getValue().floatValue(), this.maxRange.getValue().floatValue());
            this.livingEntity = null;
            if (optional.isEmpty()) {
               return;
            }

            this.livingEntity = (LivingEntity)optional.get();
            PlayerEntity playerEntity = (PlayerEntity)optional.get();
            Rotation rotation;
            if (this.prediction.getValue()) {
               int n = this.predictTicks.getValue().intValue();
               Vec3d vec3d = TrajectoryUtil.predictPosition(playerEntity, n, this.wallCheck.getValue());
               rotation = TrajectoryUtil.getRotationTo(vec3d);
            } else {
               rotation = RotationUtil.getRotationToEntityPredictive(playerEntity);
            }

            if (!Module.minecraftClient.player.canSee(playerEntity)) {
               return;
            }

            if (this.throwTimer.hasElapsed((double)this.delay.getValue().longValue())) {
               label76: {
                  if (this.autoSwitchOnlyMainHand.getValue()) {
                     int n2;
                     AutoKnockBack autoKnockBack = this;
                     label72:
                     if (!(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof EnderPearlItem)
                        && !(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof BowItem)
                        && !(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof CrossbowItem)) {
                        int n3 = 0;

                        while (true) {
                           if (n3 >= 9) {
                              n2 = -1;
                              break label72;
                           }

                           ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n3);
                           ItemStack itemStack = stack;
                           boolean flag;
                           if (itemStack.getItem() != Items.SNOWBALL && itemStack.getItem() != Items.EGG) {
                              flag = false;
                           } else {
                              flag = true;
                           }

                           if (flag) {
                              if (!autoKnockBack.noSpecialItems.getValue()) {
                                 break;
                              }

                              itemStack = stack;
                              if (!itemStack.contains(DataComponentTypes.CUSTOM_NAME)) {
                                 break;
                              }
                           }

                           n3++;
                        }

                        n2 = n3;
                     } else {
                        n2 = -1;
                     }

                     if (n2 != -1) {
                        break label76;
                     }
                  }

                  if (this.isOffhandUsable()) {
                     return;
                  }
               }

               Rotation rotation2 = rotation;
               Rotation rotation3 = rotation2;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
               moduleManager = Southside.INSTANCE.getModuleManager();
               Class<StrafeFix> clazz3 = StrafeFix.class;
               ModuleManager moduleManager3 = moduleManager;
               Class clazz4 = clazz3;
               RotationUtil.ddr$3 = ((StrafeFix)moduleManager3.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow())
                  .resolveMoveFixMode();
               this.throwQueued = true;
            }

            return;
         }
      }
   }

   public Boolean isPredictionDisabled() {
      boolean flag;
      if (!this.prediction.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean isOffhandUsable() {
      ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
      ItemStack itemStack = offHandStack;
      boolean flag;
      if (itemStack.getItem() != Items.SNOWBALL && itemStack.getItem() != Items.EGG) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         return true;
      } else {
         if (this.noSpecialItems.getValue()) {
            itemStack = offHandStack;
            if (itemStack.contains(DataComponentTypes.CUSTOM_NAME)) {
               return true;
            }
         }

         return false;
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      TrajectoryUtil.clearHistory();
   }

   public Boolean isWallCheckHidden() {
      boolean flag;
      if (!this.prediction.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public AutoKnockBack() {
      super(Category.Combat, "AutoKnockBack", "test");
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.previousSlot != -1) {
            Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
            this.previousSlot = -1;
         }

         if (this.throwQueued && !Module.minecraftClient.player.usingItem) {
            if (this.throwTimer.hasElapsed((double)this.delay.getValue().longValue()) && !this.isOffhandUsable() && !this.autoSwitchOnlyMainHand.getValue()) {
               long l = 70655615024542L;
               Hand hand = Hand.OFF_HAND;
               ClientPlayerEntity player = Module.minecraftClient.player;
               PlayerEntity playerEntity = player;
               Hand hand2 = hand;
               ActionResult actionResult;
               if (Module.minecraftClient.interactionManager != null) {
                  actionResult = Module.minecraftClient.interactionManager.interactItem(playerEntity, hand2);
               } else {
                  actionResult = ActionResult.FAIL;
               }

               if (actionResult.isAccepted()) {
                  Module.minecraftClient.player.swingHand(Hand.OFF_HAND);
                  this.throwTimer.reset();
                  this.throwQueued = false;
               }
            }

            if (this.throwTimer.hasElapsed((double)this.delay.getValue().longValue())) {
               int n;
               AutoKnockBack autoKnockBack = this;
               label132:
               if (!(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof EnderPearlItem)
                  && !(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof BowItem)
                  && !(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof CrossbowItem)) {
                  int n2 = 0;

                  while (true) {
                     if (n2 >= 9) {
                        n = -1;
                        break label132;
                     }

                     ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n2);
                     ItemStack itemStack = stack;
                     boolean flag;
                     if (itemStack.getItem() != Items.SNOWBALL && itemStack.getItem() != Items.EGG) {
                        flag = false;
                     } else {
                        flag = true;
                     }

                     if (flag) {
                        if (!autoKnockBack.noSpecialItems.getValue()) {
                           break;
                        }

                        itemStack = stack;
                        if (!itemStack.contains(DataComponentTypes.CUSTOM_NAME)) {
                           break;
                        }
                     }

                     n2++;
                  }

                  n = n2;
               } else {
                  n = -1;
               }

               if (n != -1 && this.autoSwitchOnlyMainHand.getValue()) {
                  if (KillAura.targetList.isEmpty() && Module.minecraftClient.player.getInventory().getMainHandStack().getItem() != Items.BOW) {
                     int n3;
                     autoKnockBack = this;
                     label106:
                     if (!(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof EnderPearlItem)
                        && !(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof BowItem)
                        && !(Module.minecraftClient.player.getInventory().getMainHandStack().getItem() instanceof CrossbowItem)) {
                        int n4 = 0;

                        while (true) {
                           if (n4 >= 9) {
                              n3 = -1;
                              break label106;
                           }

                           ItemStack stack2 = Module.minecraftClient.player.getInventory().getStack(n4);
                           ItemStack itemStack2 = stack2;
                           boolean flag2;
                           if (itemStack2.getItem() != Items.SNOWBALL && itemStack2.getItem() != Items.EGG) {
                              flag2 = false;
                           } else {
                              flag2 = true;
                           }

                           if (flag2) {
                              if (!autoKnockBack.noSpecialItems.getValue()) {
                                 break;
                              }

                              itemStack2 = stack2;
                              if (!itemStack2.contains(DataComponentTypes.CUSTOM_NAME)) {
                                 break;
                              }
                           }

                           n4++;
                        }

                        n3 = n4;
                     } else {
                        n3 = -1;
                     }

                     if (n3 != -1) {
                        this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                        Module.minecraftClient.player.getInventory().selectedSlot = n3;
                     }
                  }

                  if (Module.minecraftClient.player.getMainHandStack().getItem() == Items.SNOWBALL
                     || Module.minecraftClient.player.getMainHandStack().getItem() == Items.EGG) {
                     long l2 = 70655615024542L;
                     Hand hand3 = Hand.MAIN_HAND;
                     ClientPlayerEntity player2 = Module.minecraftClient.player;
                     PlayerEntity playerEntity2 = player2;
                     Hand hand4 = hand3;
                     ActionResult actionResult2;
                     if (Module.minecraftClient.interactionManager != null) {
                        actionResult2 = Module.minecraftClient.interactionManager.interactItem(playerEntity2, hand4);
                     } else {
                        actionResult2 = ActionResult.FAIL;
                     }

                     if (actionResult2.isAccepted()) {
                        Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                        this.throwTimer.reset();
                        this.throwQueued = false;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      this.linkMinMax(this.minRange, this.maxRange);
      this.addOptionVisibilitySupplier(24850799458744L, this.predictTicks.getName(), this::isWallCheckHidden);
      this.addOptionVisibilitySupplier(24850799458744L, this.wallCheck.getName(), this::isPredictionDisabled);
   }
}
