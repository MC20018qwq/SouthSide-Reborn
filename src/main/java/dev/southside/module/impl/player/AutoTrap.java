package dev.southside.module.impl.player;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.math.RayBoxIntersection;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.player.SmoothRotationUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.minecraft.block.Blocks;
import net.minecraft.block.CobwebBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class AutoTrap extends Module {
   public final List<Item> trapItems = List.of(Items.COBWEB, Items.LAVA_BUCKET);
   public NumberSetting range = new NumberSetting("Range", 3.0, 3.0, 20288, 6821, 10986, 4.0, 0.01);
   public NumberSetting lavaRetrieve = new NumberSetting("LavaRetrieve", 30, 2, 30, 1);
   public final Map<BlockPos, Integer> placedLavaTicks = new HashMap<>();
   public static List<Entity> candidates = new ArrayList<>();
   public static Entity entity;

   public boolean collectRetrievableLava(List list, Entry entry) {
      BlockPos key = (BlockPos)entry.getKey();
      int n = (Integer)entry.getValue();
      if (Module.minecraftClient.world.getBlockState(key).getBlock() != Blocks.LAVA || !Module.minecraftClient.world.getFluidState(key).isStill()) {
         return true;
      } else if (n >= this.lavaRetrieve.getValue().intValue()) {
         list.add(key);
         return true;
      } else {
         entry.setValue(n + 1);
         return false;
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
         Class<Scaffold> clazz = Scaffold.class;
         ModuleManager moduleManager2 = moduleManager;
         Class clazz2 = clazz;
         Class clazz3 = clazz2;
         if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
            moduleManager = Southside.INSTANCE.getModuleManager();
            Class<KillAura> clazz4 = KillAura.class;
            moduleManager2 = moduleManager;
            clazz2 = clazz4;
            Class clazz5 = clazz2;
            if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x)).findFirst().orElseThrow().isEnabled()) {
               this.retrieveLavaBuckets();
               this.updateTargetList();
               if (!candidates.isEmpty()) {
                  candidates.sort(AutoTrap::compareEntityDistance);
                  entity = candidates.get(0);
                  int n = -1;
                  if (entity != null
                     && entity.isAlive()
                     && !entity.isRemoved()
                     && (double)Module.minecraftClient.player.distanceTo(entity) <= this.range.getValue().doubleValue()) {
                     for (int i = 0; i < 9; i++) {
                        if (this.trapItems.contains(Module.minecraftClient.player.getInventory().getStack(i).getItem())) {
                           n = i;
                           break;
                        }
                     }
                  }

                  if (n == -1) {
                     return;
                  }

                  int n2 = Module.minecraftClient.player.getInventory().selectedSlot;
                  if (Module.minecraftClient.player.getInventory().selectedSlot != n) {
                     Module.minecraftClient.player.getInventory().selectedSlot = n;
                  }

                  BlockPos blockPos = entity.getBlockPos().down();
                  SmoothRotationUtil.rotationToFaceCenter(blockPos, Direction.UP);
                  if (Module.minecraftClient.player.getInventory().getStack(n).getItem() == Items.COBWEB) {
                     Rotation rotation = SmoothRotationUtil.rotationToFaceCenter(blockPos, Direction.UP);
                     int keyIndex = this.getKeyIndex();
                     Rotation rotation2 = rotation;
                     Rotation rotation3 = rotation2;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation3, keyIndex));
                     Vec3d vec3d = new Vec3d((double)blockPos.getX() + 0.5, (double)(blockPos.getY() + 1), (double)blockPos.getZ() + 0.5);
                     BlockHitResult blockHitResult = new BlockHitResult(vec3d, Direction.UP, blockPos, false);
                     Module.minecraftClient.interactionManager.interactBlock(Module.minecraftClient.player, Hand.MAIN_HAND, blockHitResult);
                     Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                  } else {
                     Rotation rotation4 = SmoothRotationUtil.rotationToFaceCenter(blockPos, Direction.UP);
                     int keyIndex2 = this.getKeyIndex();
                     Rotation rotation5 = rotation4;
                     Rotation rotation6 = rotation5;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation6, keyIndex2));
                     Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
                     BlockPos blockPos2 = blockPos.up();
                     this.placedLavaTicks.put(blockPos2, 0);
                  }

                  Module.minecraftClient.player.getInventory().selectedSlot = n2;
               }
            }
         }
      }
   }

   @Override
   public int getKeyIndex() {
      return -2;
   }

   public void updateTargetList() {
      entity = null;
      candidates.clear();

      for (Entity entity2 : Module.minecraftClient.world.getEntities()) {
         Entity entity3 = entity2;
         boolean flag = true;
         boolean flag2 = true;
         boolean flag3;
         if (entity3 instanceof LivingEntity livingEntity) {
            if (entity3 == MinecraftClient.getInstance().player) {
               flag3 = false;
            } else {
               boolean flag4;
               label189: {
                  if (flag) {
                     Entity entity4 = entity3;
                     boolean flag5;
                     if (entity4 != null && !(entity4 instanceof FakePlayerEntity)) {
                        Targets targets = Targets.targets;
                        if (entity4 instanceof PlayerEntity) {
                           flag5 = targets.players.getValue();
                        } else if (entity4 instanceof MobEntity && !(entity4 instanceof VillagerEntity) && !(entity4 instanceof AnimalEntity)) {
                           flag5 = targets.mobs.getValue();
                        } else if (entity4 instanceof VillagerEntity) {
                           flag5 = targets.villagers.getValue();
                        } else if (entity4 instanceof AnimalEntity) {
                           flag5 = targets.animals.getValue();
                        } else {
                           flag5 = false;
                        }
                     } else {
                        flag5 = false;
                     }

                     if (!flag5) {
                        flag4 = false;
                        break label189;
                     }
                  }

                  flag4 = true;
               }

               if (!flag4) {
                  flag3 = false;
               } else if (!(entity3 instanceof PlayerEntity)) {
                  flag3 = true;
               } else {
                  label206: {
                     if (flag2) {
                        Entity entity5 = livingEntity;
                        boolean flag6;
                        if (!(entity5 instanceof PlayerEntity)) {
                           flag6 = false;
                        } else if (Module.minecraftClient.player == null) {
                           flag6 = false;
                        } else {
                           ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                           Class<Teams> clazz = Teams.class;
                           ModuleManager moduleManager2 = moduleManager;
                           Class clazz2 = clazz;
                           Class clazz3 = clazz2;
                           if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
                              flag6 = false;
                           } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                              int teamColorValue = entity5.getTeamColorValue();
                              int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                              boolean flag7;
                              if (teamColorValue == teamColorValue2) {
                                 flag7 = true;
                              } else {
                                 flag7 = false;
                              }

                              flag6 = flag7;
                           } else {
                              String scoreboardTeamName = Teams.getScoreboardTeamName(entity5);
                              String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                              flag6 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                           }
                        }

                        if (flag6) {
                           flag3 = false;
                           break label206;
                        }
                     }

                     for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                        if (onlineUser.N().contains(entity3.getUuid().toString())) {
                           flag3 = false;
                           break label206;
                        }
                     }

                     FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                     String string = livingEntity.getName().getString();
                     FriendManager friendManager2 = friendManager;
                     String str = string;
                     if (friendManager2.friends.contains(str)) {
                        flag3 = false;
                     } else {
                        Entity entity6 = livingEntity;
                        ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                        Class<AntiBot> clazz4 = AntiBot.class;
                        ModuleManager moduleManager4 = moduleManager3;
                        Class clazz5 = clazz4;
                        Class clazz6 = clazz5;
                        boolean flag8;
                        if (!moduleManager4.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz6, var1)).findFirst().orElseThrow().isEnabled()) {
                           flag8 = false;
                        } else if (entity6 instanceof PlayerEntity playerEntity) {
                           if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                              flag8 = true;
                           } else {
                              label210: {
                                 if (AntiBot.checkLatestBot.getValue()) {
                                    if (AntiBot.latestBotList.contains(entity6)) {
                                       flag8 = false;
                                       break label210;
                                    }

                                    boolean flag9 = true;

                                    for (ItemStack itemStack : playerEntity.getInventory().armor) {
                                       if (!itemStack.isEmpty()) {
                                          flag9 = false;
                                          break;
                                       }
                                    }

                                    boolean flag10;
                                    if (playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty()) {
                                       flag10 = true;
                                    } else {
                                       flag10 = false;
                                    }

                                    if (flag9 && flag10) {
                                       float f = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                                       boolean flag11;
                                       if (!(f <= 0.0F) && !(Math.abs(f - 90.0F) <= 0.0F) && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                          flag11 = false;
                                       } else {
                                          flag11 = true;
                                       }

                                       if (flag11) {
                                          flag8 = true;
                                          break label210;
                                       }

                                       AntiBot.latestBotList.add(entity6);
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

         if (flag3
            && RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), entity2.getBoundingBox())
                  .distanceTo(Module.minecraftClient.player.getEyePos())
               <= this.range.getValue().doubleValue()
            && !entity2.isInLava()
            && !(Module.minecraftClient.world.getBlockState(entity2.getBlockPos()).getBlock() instanceof CobwebBlock)
            && Module.minecraftClient.world.getBlockState(entity2.getBlockPos().down()).isSolid()) {
            candidates.add(entity2);
         }
      }
   }

   public static int compareEntityDistance(Entity entity, Entity entity2) {
      return (int)(entity.distanceTo(Module.minecraftClient.player) - entity2.distanceTo(Module.minecraftClient.player));
   }

   public void retrieveLavaBuckets() {
      if (!this.placedLavaTicks.isEmpty()) {
         ArrayList arrayList = new ArrayList();
         this.placedLavaTicks.entrySet().removeIf(var2 -> this.collectRetrievableLava(arrayList, var2));
         if (!arrayList.isEmpty()) {
            int n = -1;

            for (int i = 0; i < 9; i++) {
               if (Module.minecraftClient.player.getInventory().getStack(i).getItem() == Items.BUCKET) {
                  n = i;
                  break;
               }
            }

            if (n != -1) {
               BlockPos blockPos = (BlockPos)arrayList.get(0);
               int n2 = Module.minecraftClient.player.getInventory().selectedSlot;
               Module.minecraftClient.player.getInventory().selectedSlot = n;
               Vec3d centerPos = blockPos.toCenterPos();
               Vec3d vec3d = centerPos;
               RotationUtil.getRotationList(vec3d.x, vec3d.y, vec3d.z);
               Rotation rotation = SmoothRotationUtil.rotationToFaceCenter(blockPos, Direction.UP);
               Rotation rotation2 = rotation;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 0));
               ActionResult actionResult = Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
               if (actionResult.isAccepted()) {
                  Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
               }

               Module.minecraftClient.player.getInventory().selectedSlot = n2;
            }
         }
      }
   }

   public AutoTrap() {
      super(Category.Player, "AutoTrap", "我会trap别人。");
   }
}
