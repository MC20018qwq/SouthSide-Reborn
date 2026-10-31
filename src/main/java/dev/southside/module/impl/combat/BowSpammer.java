package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.data.InventorySlot;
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
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.InventoryUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.StreamSupport;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BowItem;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class BowSpammer extends Module {
   public final NumberSetting minRange = new NumberSetting("Min Range", 10, 1, 20288, 6821, 10986, 100, 0.1F);
   public final NumberSetting maxRange = new NumberSetting("Max Range", 50, 1, 20288, 6821, 10986, 100, 0.1F);
   public final BooleanSetting predictMovement = new BooleanSetting("Predict Movement", true);
   public final NumberSetting fieldOfView = new NumberSetting("Fov", 360, 80422696680799L, 10, 360);
   public final ModeSetting priority = new ModeSetting("Priority", "Distance", "Distance", "Health");
   public BowSpammer.BowSpamState state = BowSpammer.BowSpamState.IDLE;
   public BowSpammer.RangedWeaponType weaponType = BowSpammer.RangedWeaponType.NONE;
   public LivingEntity livingEntity = null;
   public int aimTicks = 0;
   public int previousSlot = -1;
   public static boolean active = false;
   public static final int INT_VALUE = 3;

   public LivingEntity findTarget() {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         double d = this.minRange.getValue().doubleValue();
         double d2 = this.maxRange.getValue().doubleValue();
         return StreamSupport.<Entity>stream(Module.minecraftClient.world.getEntities().spliterator(), false)
            .filter(BowSpammer::isLivingEntity)
            .map(BowSpammer::asLivingEntity)
            .filter(BowSpammer::isValidTarget)
            .filter(var4 -> isWithinRange(d, d2, var4))
            .filter(Module.minecraftClient.player::canSee)
            .filter(this::isInFov)
            .sorted((Comparator<LivingEntity>)this.getTargetComparator())
            .findFirst()
            .orElse(null);
      } else {
         return null;
      }
   }

   @EventTarget(
      priority = -200
   )
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.state == BowSpammer.BowSpamState.FIRING && this.weaponType == BowSpammer.RangedWeaponType.CROSSBOW) {
            ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
            if (mainHandStack.getItem() instanceof CrossbowItem && CrossbowItem.isCharged(mainHandStack)) {
               Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, Hand.MAIN_HAND);
               if (this.previousSlot != -1) {
                  Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
                  this.previousSlot = -1;
               }

               this.aimTicks = 0;
               this.state = BowSpammer.BowSpamState.IDLE;
               active = false;
               this.setInfoText("Fired");
            }
         }
      }
   }

   public void onDrawingTick() {
      ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
      if (!this.isRangedWeapon(mainHandStack)) {
         this.resetState();
      } else if (Module.minecraftClient.player.isUsingItem() || this.aimTicks <= 1) {
         this.livingEntity = this.findTarget();
         if (this.livingEntity == null) {
            Module.minecraftClient.options.useKey.setPressed(false);
            this.resetState();
         } else {
            this.aimTicks++;
            if (this.weaponType == BowSpammer.RangedWeaponType.BOW) {
               if (Module.minecraftClient.player.getItemUseTime() >= 20) {
                  this.state = BowSpammer.BowSpamState.AIMING;
                  this.aimTicks = 0;
                  this.setInfoText("Aiming");
               } else {
                  this.setInfoText("Bow " + Module.minecraftClient.player.getItemUseTime() + "/20");
               }
            } else if (CrossbowItem.isCharged(mainHandStack)) {
               Module.minecraftClient.options.useKey.setPressed(false);
               this.state = BowSpammer.BowSpamState.AIMING;
               this.aimTicks = 0;
               this.setInfoText("Aiming");
            } else {
               this.setInfoText("Loading...");
            }
         }
      } else if (this.weaponType == BowSpammer.RangedWeaponType.CROSSBOW && CrossbowItem.isCharged(mainHandStack)) {
         Module.minecraftClient.options.useKey.setPressed(false);
         this.state = BowSpammer.BowSpamState.AIMING;
         this.aimTicks = 0;
         this.setInfoText("Aiming");
      } else {
         this.resetState();
      }
   }

   public Comparator getTargetComparator() {
      ModeSetting priority = this.priority;
      (new Object[1])[0] = "Health";
      ModeSetting modeSetting = priority;
      String str = "Health";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)
         ? Comparator.comparingDouble(LivingEntity::getHealth)
         : Comparator.comparingDouble(BowSpammer::getDistanceToTarget);
   }

   public void onSwappingTick() {
      ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
      if (!this.isRangedWeapon(mainHandStack)) {
         this.resetState();
      } else {
         this.livingEntity = this.findTarget();
         if (this.livingEntity == null) {
            this.resetState();
         } else {
            this.state = BowSpammer.BowSpamState.DRAWING;
            this.aimTicks = 0;
            Module.minecraftClient.options.useKey.setPressed(true);
            this.setInfoText("Drawing");
         }
      }
   }

   @Override
   public void onEnable$k() {
      this.state = BowSpammer.BowSpamState.IDLE;
      this.weaponType = BowSpammer.RangedWeaponType.NONE;
      this.livingEntity = null;
      this.aimTicks = 0;
      this.previousSlot = -1;
      active = false;
   }

   public void onAimingTick() {
      ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
      if (this.weaponType == BowSpammer.RangedWeaponType.BOW) {
         if (!(mainHandStack.getItem() instanceof BowItem) || !Module.minecraftClient.player.isUsingItem()) {
            this.resetState();
            return;
         }
      } else if (!(mainHandStack.getItem() instanceof CrossbowItem) || !CrossbowItem.isCharged(mainHandStack)) {
         this.resetState();
         return;
      }

      this.livingEntity = this.findTarget();
      if (this.livingEntity == null) {
         if (this.weaponType == BowSpammer.RangedWeaponType.BOW) {
            Module.minecraftClient.options.useKey.setPressed(false);
         }

         this.resetState();
      } else {
         this.aimTicks++;
         if (this.aimTicks >= 3) {
            this.state = BowSpammer.BowSpamState.FIRING;
            this.setInfoText("Firing");
         } else {
            this.setInfoText("Aim " + this.aimTicks + "/3");
         }
      }
   }

   public boolean isRangedWeapon(ItemStack itemStack) {
      if (itemStack != null && !itemStack.isEmpty()) {
         boolean flag;
         if (!(itemStack.getItem() instanceof BowItem) && !(itemStack.getItem() instanceof CrossbowItem)) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      } else {
         return false;
      }
   }

   public static boolean isWithinRange(double d, double d2, LivingEntity livingEntity) {
      double d3 = (double)Module.minecraftClient.player.distanceTo(livingEntity);
      boolean flag;
      if (d3 >= d && d3 <= d2) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.linkMinMax(this.minRange, this.maxRange);
   }

   @Override
   public void onDisable() {
      if (Module.minecraftClient.player != null) {
         if (this.state == BowSpammer.BowSpamState.DRAWING) {
            Module.minecraftClient.options.useKey.setPressed(false);
         }

         if (this.previousSlot != -1) {
            Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
            this.previousSlot = -1;
         }
      }

      this.state = BowSpammer.BowSpamState.IDLE;
      this.weaponType = BowSpammer.RangedWeaponType.NONE;
      this.livingEntity = null;
      this.aimTicks = 0;
      active = false;
   }

   public int findBestWeaponSlot() {
      if (Module.minecraftClient.player == null) {
         return -1;
      } else {
         int n = -1;
         double d = -1.0;
         int n2 = -1;
         double d2 = -1.0;
         int n3 = -1;
         double d3 = -1.0;

         for (int i = 0; i <= 8; i++) {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(i);
            if (!stack.isEmpty()) {
               if (stack.getItem() instanceof BowItem) {
                  double bowScore = InventoryUtil.getBowScore(stack);
                  if (bowScore > d || n == -1) {
                     d = bowScore;
                     n = i;
                  }
               } else if (stack.getItem() instanceof CrossbowItem) {
                  double crossbowScore = InventoryUtil.getCrossbowScore(stack);
                  if (CrossbowItem.isCharged(stack)) {
                     if (crossbowScore > d3 || n3 == -1) {
                        d3 = crossbowScore;
                        n3 = i;
                     }
                  } else if (crossbowScore > d2 || n2 == -1) {
                     d2 = crossbowScore;
                     n2 = i;
                  }
               }
            }
         }

         if (n3 != -1) {
            return n3;
         } else {
            return n != -1 ? n : n2;
         }
      }
   }

   public Rotation calculateBowRotation(LivingEntity livingEntity) {
      Vec3d vec3d = new Vec3d(livingEntity.getLerpTargetX(), livingEntity.getLerpTargetY(), livingEntity.getLerpTargetZ());
      double d = (double)Module.minecraftClient.player.distanceTo(livingEntity);
      double d2 = vec3d.x;
      double d3 = vec3d.z;
      if (this.predictMovement.getValue()) {
         Vec3d vec3d2 = new Vec3d(livingEntity.getX() - livingEntity.lastRenderX, livingEntity.getY() - livingEntity.lastRenderY, livingEntity.getZ() - livingEntity.lastRenderZ);
         d2 += vec3d2.x * d * 0.8;
         d3 += vec3d2.z * d * 0.8;
      }

      double x = d2 - Module.minecraftClient.player.getX();
      double z = d3 - Module.minecraftClient.player.getZ();
      double d4 = vec3d.y
         + 1.0
         - (Module.minecraftClient.player.getY() + (double)Module.minecraftClient.player.getEyeHeight(Module.minecraftClient.player.getPose()));
      double d5 = Math.sqrt(x * x + z * z);
      float f = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)d5;
      float f3 = (float)d4;
      float f4 = 1.0F;
      float f5 = f3;
      float f6 = f2;
      float f7 = 0.006F;
      float f8 = f4 * f4 * f4 * f4 - f7 * (f7 * f6 * f6 + 2.0F * f5 * f4 * f4);
      float f9 = -((float)Math.toDegrees(Math.atan(((double)(f4 * f4) - Math.sqrt((double)f8)) / (double)(f7 * f6))));
      if (Float.isNaN(f9)) {
         f9 = (float)(-Math.atan2(d4, d5) * 180.0 / Math.PI);
      }

      return new Rotation(f, f9);
   }

   public void resetState() {
      Module.minecraftClient.options.useKey.setPressed(false);
      if (this.previousSlot != -1 && Module.minecraftClient.player != null) {
         Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
         this.previousSlot = -1;
      }

      this.state = BowSpammer.BowSpamState.IDLE;
      this.weaponType = BowSpammer.RangedWeaponType.NONE;
      this.livingEntity = null;
      this.aimTicks = 0;
      active = false;
   }

   public static double getDistanceToTarget(LivingEntity livingEntity) {
      return (double)livingEntity.distanceTo(Module.minecraftClient.player);
   }

   public boolean hasArrows() {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         InventorySlot inventorySlot = InventoryUtil.findInventorySlot(Items.ARROW, Items.TIPPED_ARROW, Items.SPECTRAL_ARROW);
         return inventorySlot.isValid();
      }
   }

   public static boolean isLivingEntity(Entity entity) {
      return entity instanceof LivingEntity;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         boolean flag;
         if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
            flag = false;
         } else {
            flag = true;
         }

         if (!flag) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<NoSlowTest> clazz = NoSlowTest.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            Class clazz3 = clazz2;
            if (!moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
               if (this.state != BowSpammer.BowSpamState.IDLE) {
                  this.resetState();
               }

               this.setInfoText("NoSlow OFF");
            } else if (!this.hasArrows()) {
               if (this.state != BowSpammer.BowSpamState.IDLE) {
                  this.resetState();
               }

               this.setInfoText("No Arrows");
            } else {
               switch (this.state) {
                  case IDLE:
                     this.onIdleTick();
                     break;
                  case SWAPPING:
                     this.onSwappingTick();
                     break;
                  case DRAWING:
                     this.onDrawingTick();
                     break;
                  case AIMING:
                     this.onAimingTick();
                     break;
                  case FIRING:
                     this.onFiringTick();
               }

               boolean flag2;
               if (this.state != BowSpammer.BowSpamState.IDLE) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               active = flag2;
            }
         }
      }
   }

   @EventTarget(
      priority = -100
   )
   public void onUpdate(UpdateEvent updateEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (this.state == BowSpammer.BowSpamState.AIMING || this.state == BowSpammer.BowSpamState.FIRING) {
            if (this.livingEntity != null && this.livingEntity.isAlive()) {
               Rotation rotation = this.calculateBowRotation(this.livingEntity);
               if (rotation != null) {
                  Rotation rotation2 = rotation;
                  RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 2));
               }
            }
         }
      }
   }

   public void onIdleTick() {
      this.livingEntity = this.findTarget();
      if (this.livingEntity == null) {
         this.setInfoText("No Target");
      } else {
         int bestWeaponSlot = this.findBestWeaponSlot();
         if (bestWeaponSlot == -1) {
            this.setInfoText("No Weapon");
         } else {
            ItemStack stack = Module.minecraftClient.player.getInventory().getStack(bestWeaponSlot);
            if (stack.getItem() instanceof BowItem) {
               this.weaponType = BowSpammer.RangedWeaponType.BOW;
            } else {
               if (!(stack.getItem() instanceof CrossbowItem)) {
                  this.setInfoText("No Weapon");
                  return;
               }

               this.weaponType = BowSpammer.RangedWeaponType.CROSSBOW;
               if (CrossbowItem.isCharged(stack)) {
                  if (Module.minecraftClient.player.getInventory().selectedSlot != bestWeaponSlot) {
                     this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                     Module.minecraftClient.player.getInventory().selectedSlot = bestWeaponSlot;
                  }

                  this.state = BowSpammer.BowSpamState.AIMING;
                  this.aimTicks = 0;
                  this.setInfoText("Aiming");
                  return;
               }
            }

            if (Module.minecraftClient.player.getInventory().selectedSlot == bestWeaponSlot) {
               this.state = BowSpammer.BowSpamState.DRAWING;
               this.aimTicks = 0;
               Module.minecraftClient.options.useKey.setPressed(true);
               this.setInfoText("Drawing");
            } else {
               this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
               Module.minecraftClient.player.getInventory().selectedSlot = bestWeaponSlot;
               this.state = BowSpammer.BowSpamState.SWAPPING;
               this.setInfoText("Swapping");
            }
         }
      }
   }

   public void onFiringTick() {
      if (this.weaponType == BowSpammer.RangedWeaponType.BOW) {
         Module.minecraftClient.interactionManager.stopUsingItem(Module.minecraftClient.player);
         Module.minecraftClient.options.useKey.setPressed(false);
         if (this.previousSlot != -1) {
            Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
            this.previousSlot = -1;
         }

         this.aimTicks = 0;
         this.state = BowSpammer.BowSpamState.IDLE;
         this.setInfoText("Fired");
      }
   }

   public static boolean isValidTarget(LivingEntity livingEntity) {
      Entity entity = livingEntity;
      boolean flag = true;
      boolean flag2 = true;
      boolean flag3;
      if (entity instanceof LivingEntity livingEntity2) {
         if (entity == MinecraftClient.getInstance().player) {
            flag3 = false;
         } else {
            boolean flag4;
            label169: {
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
                     break label169;
                  }
               }

               flag4 = true;
            }

            if (!flag4) {
               flag3 = false;
            } else if (entity instanceof PlayerEntity) {
               if (flag2) {
                  Entity entity3 = livingEntity2;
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
                     if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled()) {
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
                     return flag3;
                  }
               }

               Iterator<OnlineUser> onlineUserIterator = UserUUIDList.copyOnWriteArraySet.iterator();

               while (true) {
                  if (!onlineUserIterator.hasNext()) {
                     FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                     String string = livingEntity2.getName().getString();
                     FriendManager friendManager2 = friendManager;
                     String str = string;
                     if (friendManager2.friends.contains(str)) {
                        flag3 = false;
                     } else {
                        Entity entity4 = livingEntity2;
                        ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                        Class<AntiBot> clazz4 = AntiBot.class;
                        ModuleManager moduleManager4 = moduleManager3;
                        Class clazz5 = clazz4;
                        Class clazz6 = clazz5;
                        boolean flag8;
                        if (!moduleManager4.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz6, var1)).findFirst().orElseThrow().isEnabled()) {
                           flag8 = false;
                        } else if (entity4 instanceof PlayerEntity playerEntity) {
                           if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                              flag8 = true;
                           } else {
                              label184: {
                                 if (AntiBot.checkLatestBot.getValue()) {
                                    if (AntiBot.latestBotList.contains(entity4)) {
                                       flag8 = false;
                                       break label184;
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
                                          break label184;
                                       }

                                       AntiBot.latestBotList.add(entity4);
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
                     break;
                  }

                  OnlineUser onlineUser = onlineUserIterator.next();
                  if (onlineUser.N().contains(entity.getUuid().toString())) {
                     flag3 = false;
                     break;
                  }
               }
            } else {
               flag3 = true;
            }
         }
      } else {
         flag3 = false;
      }

      return flag3;
   }

   public boolean isInFov(LivingEntity livingEntity) {
      float f = this.fieldOfView.getValue().floatValue();
      Entity entity = livingEntity;
      float f2;
      if (Math.abs(RotationUtil.getRotationToEntityCenter(entity)[0] - RotationUtil.client.player.getYaw()) % 360.0F > 180.0F) {
         f2 = 360.0F - Math.abs(RotationUtil.getRotationToEntityCenter(entity)[0] - RotationUtil.client.player.getYaw()) % 360.0F;
      } else {
         f2 = Math.abs(RotationUtil.getRotationToEntityCenter(entity)[0] - RotationUtil.client.player.getYaw()) % 360.0F;
      }

      boolean flag;
      if (f2 <= f) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static LivingEntity asLivingEntity(Entity entity) {
      return (LivingEntity)entity;
   }

   public BowSpammer() {
      super(Category.Combat, "BowSpammer", "Rapidly draws and fires bow/crossbow at targets");
   }

   public static enum BowSpamState {
      IDLE,
      SWAPPING,
      DRAWING,
      AIMING,
      FIRING;

      static {
         values();
      }
   }

   public static enum RangedWeaponType {
      NONE,
      BOW,
      CROSSBOW;

      static {
         values();
      }
   }
}
