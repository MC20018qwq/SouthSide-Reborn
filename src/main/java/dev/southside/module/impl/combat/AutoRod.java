package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.movement.StrafeFix;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.NumberSetting;
import dev.southside.util.Pair;
import dev.southside.util.TimerUtil;
import dev.southside.util.combat.TargetFilter;
import dev.southside.util.math.Rotation;
import dev.southside.util.player.RotationUtil;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.ThrownEntity;
import net.minecraft.item.FishingRodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.RaycastContext.FluidHandling;
import net.minecraft.world.RaycastContext.ShapeType;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class AutoRod extends Module {
   public final NumberSetting delay = new NumberSetting("Delay", 500, 100, 1000, 10);
   public final NumberSetting minRange = new NumberSetting("MinRange", 3.5, 3, 20288, 6821, 10986, 20, 0.1);
   public final NumberSetting maxRange = new NumberSetting("MaxRange", 12, 3, 20288, 6821, 10986, 20, 0.1);
   public final NumberSetting fov = new NumberSetting("Fov", 180.0F, 0.0F, 20288, 6821, 10986, 180.0F, 1.0F);
   public final NumberSetting predictTicks = new NumberSetting("Predict Ticks", 2, 0, 5, 1);
   public final NumberSetting keepTime = new NumberSetting("KeepTime", 500, 100, 2000, 10);
   public static final double DOUBLE_VALUE = 1.5;
   public static final double DOUBLE_VALUE2 = 0.03;
   public Rotation targetRotation;
   public final TimerUtil rodTimer = new TimerUtil();
   public boolean rodThrown;
   public long rodRecastTime;
   public int previousSlot = -1;
   public Hand rodHand;
   public LivingEntity livingEntity;
   public int rodState = 0;
   public Map<ThrownEntity, Long> thrownEntityTimes = new HashMap<>();

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof PlayerInteractEntityC2SPacket) {
         this.rodState = 0;
         this.targetRotation = null;
      } else if (packetEvent.getPacket() instanceof PlayerInteractItemC2SPacket) {
         PlayerInteractItemC2SPacket packet = (PlayerInteractItemC2SPacket)packetEvent.getPacket();
         ItemStack itemStack;
         if (packet.getHand() == Hand.MAIN_HAND) {
            itemStack = Module.minecraftClient.player.getMainHandStack();
         } else {
            itemStack = Module.minecraftClient.player.getOffHandStack();
         }

         if (itemStack.getItem() instanceof FishingRodItem) {
            return;
         }

         this.rodState = 0;
         this.targetRotation = null;
      } else if (packetEvent.getPacket() instanceof PlayerActionC2SPacket && ((PlayerActionC2SPacket)packetEvent.getPacket()).getAction() == Action.START_DESTROY_BLOCK) {
         this.rodState = 0;
         this.targetRotation = null;
      }
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      this.linkMinMax(this.minRange, this.maxRange);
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
         if (Module.minecraftClient.currentScreen == null) {
            if (!Module.minecraftClient.player.isUsingItem()) {
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<Scaffold> clazz = Scaffold.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               if (!((Scaffold)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow()).isEnabled()) {
                  long l = System.currentTimeMillis();
                  if (this.rodThrown) {
                     if (this.livingEntity != null
                        && Module.minecraftClient.player.getPos().distanceTo(this.livingEntity.getPos()) < (double)this.minRange.getValue().floatValue()) {
                        Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, this.rodHand);
                        if (this.previousSlot != -1) {
                           Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
                           this.previousSlot = -1;
                        }

                        this.rodThrown = false;
                        this.rodState = 0;
                        this.targetRotation = null;
                        this.rodHand = null;
                        this.livingEntity = null;
                     } else if (l >= this.rodRecastTime) {
                        Module.minecraftClient.interactionManager.interactItem(Module.minecraftClient.player, this.rodHand);
                        if (this.previousSlot != -1) {
                           Module.minecraftClient.player.getInventory().selectedSlot = this.previousSlot;
                           this.previousSlot = -1;
                        }

                        this.rodThrown = false;
                        this.rodState = 0;
                        this.targetRotation = null;
                        this.rodHand = null;
                        this.livingEntity = null;
                     }
                  } else {
                     Map<ThrownEntity, Long> ongMap = new HashMap<>();

                     for (Entity entity : Module.minecraftClient.world.getEntities()) {
                        if (entity instanceof ThrownEntity) {
                           ThrownEntity thrownEntity = (ThrownEntity)entity;
                           if (this.thrownEntityTimes.containsKey(thrownEntity)) {
                              ongMap.put(thrownEntity, this.thrownEntityTimes.get(thrownEntity));
                           }

                           ongMap.put(thrownEntity, System.currentTimeMillis());
                        }
                     }

                     this.thrownEntityTimes = ongMap;
                     if (this.rodState == 1) {
                        int n;
                        if (Module.minecraftClient.player == null) {
                           n = -1;
                        } else {
                           ItemStack offHandStack = Module.minecraftClient.player.getOffHandStack();
                           if (!offHandStack.isEmpty() && offHandStack.getItem() instanceof FishingRodItem) {
                              n = -2;
                           } else {
                              int n2 = 0;

                              while (true) {
                                 if (n2 >= 9) {
                                    n = -1;
                                    break;
                                 }

                                 ItemStack stack = Module.minecraftClient.player.getInventory().getStack(n2);
                                 if (!stack.isEmpty() && stack.getItem() instanceof FishingRodItem) {
                                    n = n2;
                                    break;
                                 }

                                 n2++;
                              }
                           }
                        }

                        if (n == -1) {
                           this.rodState = 0;
                           return;
                        }

                        Hand hand;
                        if (n != -2) {
                           hand = Hand.MAIN_HAND;
                        } else {
                           hand = Hand.OFF_HAND;
                        }

                        this.rodHand = hand;
                        if (n != -2) {
                           this.previousSlot = Module.minecraftClient.player.getInventory().selectedSlot;
                           Module.minecraftClient.player.getInventory().selectedSlot = n;
                        }

                        ClientPlayerInteractionManager clientPlayerInteractionManager;
                        ClientPlayerEntity clientPlayerEntity;
                        Hand hand2;
                        if (n != -2) {
                           ClientPlayerEntity player = Module.minecraftClient.player;
                           ClientPlayerInteractionManager interactionManager = Module.minecraftClient.interactionManager;
                           hand2 = Hand.MAIN_HAND;
                           clientPlayerEntity = player;
                           clientPlayerInteractionManager = interactionManager;
                        } else {
                           hand2 = Hand.OFF_HAND;
                           clientPlayerEntity = Module.minecraftClient.player;
                           clientPlayerInteractionManager = Module.minecraftClient.interactionManager;
                        }

                        clientPlayerInteractionManager.interactItem(clientPlayerEntity, hand2);
                        this.rodThrown = true;
                        this.rodState = 0;
                        this.targetRotation = null;
                     } else {
                        if (!this.rodTimer.hasPassed((long)this.delay.getValue().intValue())) {
                           return;
                        }

                        List<Entity> targetListVar;
                        if (KillAura.entity != null) {
                           targetListVar = KillAura.targetList;
                        } else {
                           float f = this.minRange.getValue().floatValue();
                           long l2 = 125241177621432L;
                           float f2 = this.maxRange.getValue().floatValue();
                           float f3 = f;
                           float f4 = f3;
                           float f5 = f2;
                           Iterable<Entity> entities = MinecraftClient.getInstance().world.getEntities();
                           ArrayList<Entity> entities2 = new ArrayList<>();

                           for (Entity entity2 : entities) {
                              Entity entity3 = entity2;
                              boolean flag2 = true;
                              boolean flag3 = true;
                              boolean flag4;
                              if (entity3 instanceof LivingEntity livingEntity) {
                                 if (entity3 == MinecraftClient.getInstance().player) {
                                    flag4 = false;
                                 } else {
                                    boolean flag5;
                                    label376: {
                                       if (flag2) {
                                          Entity entity4 = entity3;
                                          boolean flag6;
                                          if (entity4 != null && !(entity4 instanceof FakePlayerEntity)) {
                                             Targets targets = Targets.targets;
                                             if (entity4 instanceof PlayerEntity) {
                                                flag6 = targets.players.getValue();
                                             } else if (entity4 instanceof MobEntity && !(entity4 instanceof VillagerEntity) && !(entity4 instanceof AnimalEntity)) {
                                                flag6 = targets.mobs.getValue();
                                             } else if (entity4 instanceof VillagerEntity) {
                                                flag6 = targets.villagers.getValue();
                                             } else if (entity4 instanceof AnimalEntity) {
                                                flag6 = targets.animals.getValue();
                                             } else {
                                                flag6 = false;
                                             }
                                          } else {
                                             flag6 = false;
                                          }

                                          if (!flag6) {
                                             flag5 = false;
                                             break label376;
                                          }
                                       }

                                       flag5 = true;
                                    }

                                    if (!flag5) {
                                       flag4 = false;
                                    } else if (!(entity3 instanceof PlayerEntity)) {
                                       flag4 = true;
                                    } else {
                                       label426: {
                                          if (flag3) {
                                             Entity entity5 = livingEntity;
                                             boolean flag7;
                                             if (!(entity5 instanceof PlayerEntity)) {
                                                flag7 = false;
                                             } else if (Module.minecraftClient.player == null) {
                                                flag7 = false;
                                             } else {
                                                moduleManager = Southside.INSTANCE.getModuleManager();
                                                Class<Teams> clazz3 = Teams.class;
                                                ModuleManager moduleManager3 = moduleManager;
                                                Class clazz4 = clazz3;
                                                Class clazz5 = clazz4;
                                                if (!moduleManager3.modules
                                                   .stream()
                                                   .filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x))
                                                   .findFirst()
                                                   .orElseThrow()
                                                   .isEnabled()) {
                                                   flag7 = false;
                                                } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                                                   int teamColorValue = entity5.getTeamColorValue();
                                                   int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                                                   boolean flag8;
                                                   if (teamColorValue == teamColorValue2) {
                                                      flag8 = true;
                                                   } else {
                                                      flag8 = false;
                                                   }

                                                   flag7 = flag8;
                                                } else {
                                                   String scoreboardTeamName = Teams.getScoreboardTeamName(entity5);
                                                   String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                                                   flag7 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                                                }
                                             }

                                             if (flag7) {
                                                flag4 = false;
                                                break label426;
                                             }
                                          }

                                          for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                                             if (onlineUser.N().contains(entity3.getUuid().toString())) {
                                                flag4 = false;
                                                break label426;
                                             }
                                          }

                                          FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                                          String string = livingEntity.getName().getString();
                                          FriendManager friendManager2 = friendManager;
                                          String str = string;
                                          if (friendManager2.friends.contains(str)) {
                                             flag4 = false;
                                          } else {
                                             Entity entity6 = livingEntity;
                                             moduleManager = Southside.INSTANCE.getModuleManager();
                                             Class<AntiBot> clazz6 = AntiBot.class;
                                             ModuleManager moduleManager4 = moduleManager;
                                             Class clazz7 = clazz6;
                                             Class clazz8 = clazz7;
                                             boolean flag9;
                                             if (!moduleManager4.modules
                                                .stream()
                                                .filter(var1x -> ModuleManager.isInstanceOfClass(clazz8, var1x))
                                                .findFirst()
                                                .orElseThrow()
                                                .isEnabled()) {
                                                flag9 = false;
                                             } else if (entity6 instanceof PlayerEntity playerEntity) {
                                                if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                                                   flag9 = true;
                                                } else {
                                                   label434: {
                                                      if (AntiBot.checkLatestBot.getValue()) {
                                                         if (AntiBot.latestBotList.contains(entity6)) {
                                                            flag9 = false;
                                                            break label434;
                                                         }

                                                         boolean flag10 = true;

                                                         for (ItemStack itemStack : playerEntity.getInventory().armor) {
                                                            if (!itemStack.isEmpty()) {
                                                               flag10 = false;
                                                               break;
                                                            }
                                                         }

                                                         boolean flag11;
                                                         if (playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty()) {
                                                            flag11 = true;
                                                         } else {
                                                            flag11 = false;
                                                         }

                                                         if (flag10 && flag11) {
                                                            float f6 = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                                                            boolean flag12;
                                                            if (!(f6 <= 0.0F)
                                                               && !(Math.abs(f6 - 90.0F) <= 0.0F)
                                                               && !(Math.abs(f6 - 180.0F) <= 0.0F)) {
                                                               flag12 = false;
                                                            } else {
                                                               flag12 = true;
                                                            }

                                                            if (flag12) {
                                                               flag9 = true;
                                                               break label434;
                                                            }

                                                            AntiBot.latestBotList.add(entity6);
                                                         }
                                                      }

                                                      if (playerEntity.isAlive() && !playerEntity.isInvisible() && playerEntity.getHealth() != 0.0F) {
                                                         flag9 = false;
                                                      } else {
                                                         flag9 = true;
                                                      }
                                                   }
                                                }
                                             } else {
                                                flag9 = true;
                                             }

                                             boolean flag13;
                                             if (!flag9) {
                                                flag13 = true;
                                             } else {
                                                flag13 = false;
                                             }

                                             flag4 = flag13;
                                          }
                                       }
                                    }
                                 }
                              } else {
                                 flag4 = false;
                              }

                              if (flag4
                                 && entity2.distanceTo(MinecraftClient.getInstance().player) >= f4
                                 && entity2.distanceTo(MinecraftClient.getInstance().player) <= f5) {
                                 entities2.add(entity2);
                              }
                           }

                           entities2.sort(TargetFilter::distanceComparator);
                           targetListVar = entities2;
                        }

                        List<Entity> entities3 = targetListVar.stream().filter(this::isWithinFov).toList();
                        if (entities3.isEmpty()) {
                           return;
                        }

                        int n3;
                        if (Module.minecraftClient.player == null) {
                           n3 = -1;
                        } else {
                           ItemStack offHandStack2 = Module.minecraftClient.player.getOffHandStack();
                           if (!offHandStack2.isEmpty() && offHandStack2.getItem() instanceof FishingRodItem) {
                              n3 = -2;
                           } else {
                              int n4 = 0;

                              while (true) {
                                 if (n4 >= 9) {
                                    n3 = -1;
                                    break;
                                 }

                                 ItemStack stack2 = Module.minecraftClient.player.getInventory().getStack(n4);
                                 if (!stack2.isEmpty() && stack2.getItem() instanceof FishingRodItem) {
                                    n3 = n4;
                                    break;
                                 }

                                 n4++;
                              }
                           }
                        }

                        if (n3 == -1) {
                           return;
                        }

                        LivingEntity livingEntity2 = (LivingEntity)entities3.get(0);
                        if (!(livingEntity2 instanceof PlayerEntity)) {
                           return;
                        }

                        this.rodTimer.reset();
                        double d = this.keepTime.getValue().doubleValue() / 50.0;
                        this.rodRecastTime = l + (long)this.keepTime.getValue().intValue();
                        this.livingEntity = livingEntity2;
                        Entity entity7 = livingEntity2;
                        Vec3d vec3d;
                        if (Module.minecraftClient.world == null) {
                           vec3d = null;
                        } else {
                           Vec3d vec3d2 = entity7.getPos().subtract(entity7.prevX, entity7.prevY, entity7.prevZ);
                           double d2 = entity7.getX() + vec3d2.x * d;
                           double d3 = entity7.getY() + vec3d2.y * d;
                           double d4 = entity7.getZ() + vec3d2.z * d;
                           vec3d = new Vec3d(d2, d3 + (double)entity7.getStandingEyeHeight(), d4);
                        }

                        Vec3d vec3d3 = vec3d;
                        if (vec3d3 == null) {
                           return;
                        }

                        Vec3d vec3d4 = vec3d3;
                        boolean flag14;
                        if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
                           new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getEyeY(), Module.minecraftClient.player.getZ());
                           List list = this.traceThrowPath(vec3d4, d);
                           int n5 = 0;

                           while (true) {
                              if (n5 >= list.size() - 1) {
                                 flag14 = false;
                                 break;
                              }

                              Vec3d vec3d5 = (Vec3d)list.get(n5);
                              Vec3d vec3d6 = (Vec3d)list.get(n5 + 1);
                              BlockHitResult blockHitResult = Module.minecraftClient
                                 .world
                                 .raycast(new RaycastContext(vec3d5, vec3d6, ShapeType.COLLIDER, FluidHandling.NONE, Module.minecraftClient.player));
                              if (blockHitResult.getType() == Type.BLOCK) {
                                 BlockPos blockPos = blockHitResult.getBlockPos();
                                 if (!Module.minecraftClient.world.getBlockState(blockPos).isAir()
                                    && !Module.minecraftClient.world.getBlockState(blockPos).getCollisionShape(Module.minecraftClient.world, blockPos).isEmpty()) {
                                    flag14 = true;
                                    break;
                                 }
                              }

                              n5++;
                           }
                        } else {
                           flag14 = true;
                        }

                        if (flag14) {
                           return;
                        }

                        Vec3d vec3d7 = vec3d3;
                        MinecraftClient minecraftClient = MinecraftClient.getInstance();
                        ClientPlayerEntity player2 = minecraftClient.player;
                        Rotation rotation;
                        if (player2 == null) {
                           rotation = new Rotation(0.0F, 0.0F);
                        } else {
                           Vec3d vec3d8 = new Vec3d(player2.getX(), player2.getEyeY(), player2.getZ());
                           Vec3d vec3d9 = vec3d8;
                           Vec3d vec3d10 = vec3d7;
                           Vec3d vec3d11 = vec3d10.subtract(vec3d9);
                           double d5 = MathHelper.hypot(vec3d11.x, vec3d11.z);
                           float f7 = (float)(MathHelper.atan2(vec3d11.z, vec3d11.x) * (180.0 / Math.PI)) - 90.0F;
                           float f8 = (float)(-(MathHelper.atan2(vec3d11.y, d5) * (180.0 / Math.PI)));
                           rotation = new Rotation(f7, f8);
                        }

                        this.targetRotation = rotation;
                        long l3 = 77685064545388L;
                        Rotation targetRotation = this.targetRotation;
                        Rotation rotation2 = targetRotation;
                        Rotation rotation3 = rotation2;
                        RotationUtil.rotationCandidates.add(new Pair<>(rotation3, 0));
                        moduleManager = Southside.INSTANCE.getModuleManager();
                        Class<StrafeFix> clazz9 = StrafeFix.class;
                        ModuleManager moduleManager5 = moduleManager;
                        Class clazz10 = clazz9;
                        RotationUtil.ddr$3 = ((StrafeFix)moduleManager5.modules
                              .stream()
                              .filter(var1x -> ModuleManager.isInstanceOfClass(clazz10, var1x))
                              .findFirst()
                              .orElseThrow())
                           .resolveMoveFixMode();
                        this.rodState = 1;
                     }
                  }
               }
            }
         }
      }
   }

   public AutoRod() {
      super(Category.Combat, "AutoRod", "Automatically uses fishing rods");
   }

   public boolean isWithinFov(Entity entity) {
      float f = this.fov.getValue().floatValue();
      Entity entity2 = entity;
      float f2;
      if (Math.abs(RotationUtil.getRotationToEntityCenter(entity2)[0] - RotationUtil.client.player.getYaw()) % 360.0F > 180.0F) {
         f2 = 360.0F - Math.abs(RotationUtil.getRotationToEntityCenter(entity2)[0] - RotationUtil.client.player.getYaw()) % 360.0F;
      } else {
         f2 = Math.abs(RotationUtil.getRotationToEntityCenter(entity2)[0] - RotationUtil.client.player.getYaw()) % 360.0F;
      }

      boolean flag;
      if (f2 <= f) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Override
   public void onEnable$k() {
      this.rodTimer.reset();
      this.targetRotation = null;
      this.rodHand = null;
      this.livingEntity = null;
      this.rodState = 0;
      this.rodThrown = false;
      this.thrownEntityTimes.clear();
   }

   public double getPredictScale(Entity entity) {
      Vec3d pos = entity.getPos();
      Vec3d pos2 = Module.minecraftClient.player.getPos();
      double d = pos.distanceTo(pos2);
      return Math.max(d / 8.0, 1.0);
   }

   public List traceThrowPath(Vec3d vec3d, double d) {
      if (Module.minecraftClient.player == null) {
         return List.of();
      } else {
         ArrayList arrayList = new ArrayList();
         Vec3d vec3d2 = new Vec3d(Module.minecraftClient.player.getX(), Module.minecraftClient.player.getEyeY(), Module.minecraftClient.player.getZ());
         Vec3d vec3d3 = vec3d.subtract(vec3d2).normalize();
         Vec3d vec3d4 = vec3d3.multiply(1.5);
         Vec3d vec3d5 = vec3d2;
         Vec3d vec3d6 = vec3d4;
         arrayList.add(vec3d2);
         int n = (int)Math.ceil(d);

         for (int i = 0; i < n; i++) {
            vec3d5 = vec3d5.add(vec3d6);
            vec3d6 = vec3d6.add(0.0, -0.03, 0.0);
            arrayList.add(vec3d5);
         }

         return arrayList;
      }
   }
}
