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
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.BlockBreaker;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import java.util.Objects;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class FeetCity extends Module {
   public final NumberSetting range;
   public final ModeSetting mode;
   public final BooleanSetting autoTool;
   public final BooleanSetting swing;
   public final NumberSetting extraDelayMs;
   public int previousSlot;
   public final BlockBreaker blockBreaker;

   public void onBreakFinished(BlockPos blockPos, BlockState blockState) {
      this.restoreSlot();
   }

   @Override
   public void onDisable() {
      this.blockBreaker.abortBreaking();
      this.restoreSlot();
      super.onDisable();
   }

   public void switchToBestTool(BlockState blockState) {
      if (this.autoTool.getValue()) {
         if (Module.minecraftClient.player != null) {
            int n = -1;
            float f = 1.0F;

            for (int i = 0; i < 9; i++) {
               ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
               if (!stack.isEmpty()) {
                  float miningSpeedMultiplier = stack.getMiningSpeedMultiplier(blockState);
                  if (miningSpeedMultiplier > f) {
                     f = miningSpeedMultiplier;
                     n = i;
                  }
               }
            }

            if (n != -1 && Module.minecraftClient.player.getInventory().selectedSlot != n) {
               if (this.previousSlot == -1) {
                  this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
               }

               Module.minecraftClient.player.getInventory().selectedSlot = n;
            }
         }
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() != EventPhase.POST) {
         boolean flag;
         if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
            flag = false;
         } else {
            flag = true;
         }

         if (!flag) {
            this.blockBreaker.tickBreaking();
            FeetCity.FeetTarget target = this.findTarget();
            if (target == null) {
               this.blockBreaker.abortBreaking();
               this.restoreSlot();
               return;
            }

            ModeSetting mode = this.mode;
            (new Object[1])[0] = "ThroughWall";
            ModeSetting modeSetting = mode;
            String str = "ThroughWall";
            if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str) && !this.canSeeBlock(target.getBlockPos())) {
               this.blockBreaker.abortBreaking();
               this.restoreSlot();
               return;
            }

            if (!this.isWithinRange(target.getBlockPos())) {
               this.blockBreaker.abortBreaking();
               this.restoreSlot();
               return;
            }

            this.breakTargetBlock(target.getBlockPos());
            return;
         }
      }
   }

   public boolean isWithinRange(BlockPos blockPos) {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         double d = Module.minecraftClient.player.getPos().squaredDistanceTo(Vec3d.ofCenter(blockPos));
         double d2 = this.range.getValue().doubleValue();
         boolean flag;
         if (d <= d2 * d2) {
            flag = true;
         } else {
            flag = false;
         }

         return flag;
      }
   }

   public boolean canSeeBlock(BlockPos blockPos) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = Vec3d.ofCenter(blockPos);
         BlockHitResult blockHitResult = Module.minecraftClient
            .world
            .raycast(new RaycastContext(eyePos, vec3d, ShapeType.COLLIDER, FluidHandling.NONE, Module.minecraftClient.player));
         if (blockHitResult.getType() == Type.MISS) {
            return true;
         } else if (blockHitResult.getType() == Type.BLOCK) {
            BlockHitResult blockHitResult2 = blockHitResult;
            return blockHitResult2.getBlockPos().equals(blockPos);
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public FeetCity() {
      super(Category.Combat, "FeetCity", "挖掘敌人脚下的方块");
      int n = (int)((((long)0 << 32 | 0L << 32 >>> 32) ^ 125091546032564L ^ 4938555170514L) >>> 32);
      int n2 = (int)((((long)0 << 32 | 0L << 32 >>> 32) ^ 125091546032564L ^ 4938555170514L) << 32 >>> 48);
      int n3 = (int)((((long)0 << 32 | 0L << 32 >>> 32) ^ 125091546032564L ^ 4938555170514L) << 48 >>> 48);
      this.range = new NumberSetting("Range", 4.0, 2.5, n, n2, n3, 6.0, 0.1);
      this.mode = new ModeSetting("Mode", "Legit", "Legit", "ThroughWall");
      this.autoTool = new BooleanSetting("Auto Tool", true);
      this.swing = new BooleanSetting("Swing", true);
      this.extraDelayMs = new NumberSetting("Extra Delay (ms)", 0.0, 0.0, n, n2, n3, 500.0, 5.0);
      this.previousSlot = -1;
      this.blockBreaker = new BlockBreaker();
   }

   public boolean isBreakableBlock(BlockPos blockPos) {
      if (Module.minecraftClient.world == null) {
         return false;
      } else {
         BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
         if (blockState.isAir()) {
            return false;
         } else {
            boolean flag;
            if (blockState.getHardness(Module.minecraftClient.world, blockPos) >= 0.0F) {
               flag = true;
            } else {
               flag = false;
            }

            return flag;
         }
      }
   }

   public FeetCity.FeetTarget findTarget() {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         PlayerEntity playerEntity = null;
         BlockPos blockPos = null;
         double d = Double.MAX_VALUE;

         for (PlayerEntity playerEntity2 : Module.minecraftClient.world.getPlayers()) {
            if (playerEntity2 != Module.minecraftClient.player && playerEntity2 != null && playerEntity2.isAlive() && !playerEntity2.isSpectator()) {
               Entity entity = playerEntity2;
               boolean flag = true;
               boolean flag2 = true;
               boolean flag3;
               if (entity instanceof LivingEntity livingEntity) {
                  if (entity == MinecraftClient.getInstance().player) {
                     flag3 = false;
                  } else {
                     boolean flag4;
                     label220: {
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
                              break label220;
                           }
                        }

                        flag4 = true;
                     }

                     if (!flag4) {
                        flag3 = false;
                     } else if (!(entity instanceof PlayerEntity)) {
                        flag3 = true;
                     } else {
                        label247: {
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
                                 break label247;
                              }
                           }

                           for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                              if (onlineUser.N().contains(entity.getUuid().toString())) {
                                 flag3 = false;
                                 break label247;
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
                                    label252: {
                                       if (AntiBot.checkLatestBot.getValue()) {
                                          if (AntiBot.latestBotList.contains(entity4)) {
                                             flag8 = false;
                                             break label252;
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
                                                break label252;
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
                  BlockPos feetBlock = this.getFeetBlock(playerEntity2);
                  if (feetBlock != null) {
                     double d2 = Module.minecraftClient.player.getPos().squaredDistanceTo(Vec3d.ofCenter(feetBlock));
                     double d3 = this.range.getValue().doubleValue();
                     if (!(d2 > d3 * d3) && (playerEntity == null || d2 < d)) {
                        playerEntity = playerEntity2;
                        blockPos = feetBlock;
                        d = d2;
                     }
                  }
               }
            }
         }

         return playerEntity != null && blockPos != null ? new FeetCity.FeetTarget(playerEntity, blockPos) : null;
      } else {
         return null;
      }
   }

   public void restoreSlot() {
      if (Module.minecraftClient.player != null) {
         if (this.previousSlot != -1) {
            Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
            this.previousSlot = -1;
         }
      }
   }

   public Direction getHitSide(BlockPos blockPos) {
      if (Module.minecraftClient.player == null) {
         return null;
      } else {
         if (Module.minecraftClient.player.raycast(5.0, Module.minecraftClient.getRenderTickCounter().getTickDelta(false), false) instanceof BlockHitResult blockHitResult
            && blockHitResult.getBlockPos().equals(blockPos)) {
            return blockHitResult.getSide();
         }

         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = Vec3d.ofCenter(blockPos);
         Vec3d vec3d2 = vec3d.subtract(eyePos);
         return Direction.getFacing(vec3d2.x, vec3d2.y, vec3d2.z).getOpposite();
      }
   }

   public void breakTargetBlock(BlockPos blockPos) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.interactionManager != null) {
         if (Module.minecraftClient.player != null) {
            BlockState blockState = Module.minecraftClient.world.getBlockState(blockPos);
            if (!blockState.isAir() && !(blockState.getHardness(Module.minecraftClient.world, blockPos) < 0.0F)) {
               this.switchToBestTool(blockState);
               Direction hitSide = this.getHitSide(blockPos);
               if (hitSide == null) {
                  this.blockBreaker.abortBreaking();
                  this.restoreSlot();
               } else {
                  float f = 0.0F;
                  BlockPos blockPos2 = blockPos;
                  Direction direction = hitSide;
                  Rotation rotation = RotationUtil.getRotationToPoint(
                     83660468427462L,
                     RotationUtil.client.player.getEyePos(),
                     new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.5, (double)blockPos2.getZ() + 0.5)
                        .add(Vec3d.of(direction.getVector()).multiply(0.5)),
                     false
                  );
                  if (rotation != null) {
                     Rotation rotation2 = rotation;
                     RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 1));
                  }

                  if (!this.blockBreaker.isBreakingAt(blockPos)) {
                     this.blockBreaker.startBreaking(blockPos, hitSide, this.extraDelayMs.getValue().longValue(), this::onBreakFinished);
                  }

                  if (this.swing.getValue() && Module.minecraftClient.player.handSwingProgress <= 0.0F) {
                     Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                  }
               }
            } else {
               this.blockBreaker.abortBreaking();
               this.restoreSlot();
            }
         }
      }
   }

   public BlockPos getFeetBlock(PlayerEntity playerEntity) {
      if (Module.minecraftClient.world == null) {
         return null;
      } else {
         BlockPos blockPos = BlockPos.ofFloored(playerEntity.getX(), playerEntity.getY() - 0.2, playerEntity.getZ());
         if (this.isBreakableBlock(blockPos)) {
            return blockPos;
         } else {
            BlockPos blockPos2 = blockPos.down();
            return this.isBreakableBlock(blockPos2) ? blockPos2 : null;
         }
      }
   }

   public static record FeetTarget(PlayerEntity playerEntity, BlockPos blockPos) {

      public BlockPos getBlockPos() {
         return this.blockPos;
      }

      public PlayerEntity getPlayer() {
         return this.playerEntity;
      }
   }
}
