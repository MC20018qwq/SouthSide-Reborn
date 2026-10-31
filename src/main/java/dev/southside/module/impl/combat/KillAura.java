package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PlayerTickEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.module.impl.player.AutoTool;
import dev.southside.module.impl.render.OldHitting;
import dev.southside.module.impl.world.Scaffold;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.AttackCounter;
import dev.southside.util.Pair;
import dev.southside.util.RandomUtil;
import dev.southside.util.Stopwatch;
import dev.southside.util.TimerUtil;
import dev.southside.util.math.RayBoxIntersection;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.AimRotationUtil;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.render.ColorUtil;
import dev.southside.util.render.EntityEffectRenderer;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.render.ScissorBatcher;
import dev.southside.util.world.BlockRaycastUtil;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class KillAura extends Module {
   public static KillAura killAura;
   public NumberSetting range = new NumberSetting("Range", 3.0, 3.0, 20288, 6821, 10986, 8.0, 0.01);
   public NumberSetting discoverOffset = new NumberSetting("Discover Offset", 1.0, 1.0, 20288, 6821, 10986, 3.0, 0.01);
   public NumberSetting minCPS = new NumberSetting("Min CPS", 8, 0, 20, 1);
   public NumberSetting maxCPS = new NumberSetting("Max CPS", 10, 0, 20, 1);
   public ModeSetting targetMode = new ModeSetting("Target Mode", "Switch", "Switch", "Single", "Multi");
   public NumberSetting switchDelay = new NumberSetting("Switch delay", 500.0, 0.0, 20288, 6821, 10986, 1000.0, 10.0);
   public ModeSetting rotationMode = new ModeSetting("Rotation Mode", "Normal", "Normal", "Legit", "Better", "Smart", "None");
   public ModeSetting sortedBy = new ModeSetting("Sorted by", "Closest Distance", "Closest Distance", "Lowest Armor", "Lowest Health");
   public BooleanSetting fixRotation = new BooleanSetting("Fix Rotation", true);
   public BooleanSetting attackCooldown = new BooleanSetting("Attack Cooldown", false);
   public BooleanSetting checkAutoFishRod = new BooleanSetting("Check Auto FishRod", true);
   public BooleanSetting rayCast = new BooleanSetting("RayCast", true);
   public BooleanSetting rotationOnlyRayCast = new BooleanSetting("Rotation Only RayCast", true);
   public BooleanSetting noise = new BooleanSetting("Noise", false);
   public static final BooleanSetting booleanSetting = new BooleanSetting("Keep Sprint", false);
   public final BooleanSetting autoDisable = new BooleanSetting("Auto Disable", false);
   public ModeSetting markMode = new ModeSetting("Mark Mode", "NurikZapen", "NurikZapen", "ThunderHack2", "Box", "None");
   public BooleanSetting blockingAnimation = new BooleanSetting("Blocking Animation", true);
   public final BooleanSetting healthColor = new BooleanSetting("Health Color", false);
   public final ColorSetting sideColor = new ColorSetting("Side Color", true, new OneColor(255, '\u0000', 10, 10, 70, 35638884458910L));
   public final ColorSetting lineColor = new ColorSetting("Line Color", true, new OneColor(255, '\u0000', 10, 10, 150, 35638884458910L));
   public static List<Entity> targetList = new ArrayList<>();
   public static Map<Entity, Rotation> targetRotationMap = new HashMap<>();
   public final Stopwatch switchStopwatch = new Stopwatch();
   public static final TimerUtil attackTimer = new TimerUtil();
   public static Rotation currentRotation = new Rotation(0.0F, 0.0F);
   public boolean attackReady = false;
   public boolean hasTarget = false;
   public boolean keepSprint = true;
   public static boolean wasSprinting = false;
   public double currentCps;
   public static Entity entity;
   public int targetIndex = 0;

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.switchDelay.getName(), this::shouldRayCastTarget);
      this.addOptionVisibilitySupplier(24850799458744L, this.blockingAnimation.getName(), KillAura::isOldHittingDisabled);
      this.addOptionVisibilitySupplier(24850799458744L, this.healthColor.getName(), this::shouldUseHealthColor);
      this.addOptionVisibilitySupplier(24850799458744L, this.sideColor.getName(), this::shouldUseCustomMark);
      this.addOptionVisibilitySupplier(24850799458744L, this.lineColor.getName(), this::shouldUseCustomMark2);
      this.addOptionVisibilitySupplier(24850799458744L, this.noise.getName(), this::shouldUseCustomRotation);
      this.linkMinMax(this.minCPS, this.maxCPS);
   }

   @EventTarget(
      priority = -200
   )
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         boolean flag2;
         if (Module.minecraftClient.player == null
            || !Module.minecraftClient.player.getMainHandStack().isOf(Items.END_CRYSTAL)
               && !Module.minecraftClient.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
            flag2 = false;
         } else {
            flag2 = true;
         }

         if (!flag2) {
            if (entity != null && entity.isAlive() && Module.minecraftClient.player.canSee(entity)) {
               if (this.rayCast.getValue() && !this.canAttackThroughRaycast(entity)) {
                  ModeSetting targetMode = this.targetMode;
                  (new Object[1])[0] = "Multi";
                  ModeSetting modeSetting = targetMode;
                  String str = "Multi";
                  if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                     return;
                  }
               }

               if (!Module.minecraftClient.player.isUsingItem()) {
                  ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<KBController> clazz = KBController.class;
                  ModuleManager moduleManager2 = moduleManager;
                  Class clazz2 = clazz;
                  KBController kbController = (KBController)moduleManager2.modules
                     .stream()
                     .filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x))
                     .findFirst()
                     .orElseThrow();
                  if (kbController.hasActiveRotation()) {
                     return;
                  }

                  if (this.attackReady) {
                     if (Module.minecraftClient.player != null && !Module.minecraftClient.player.isUsingItem()) {
                        boolean flag3;
                        if (Module.minecraftClient.player == null
                           || !Module.minecraftClient.player.getMainHandStack().isOf(Items.END_CRYSTAL)
                              && !Module.minecraftClient.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
                           flag3 = false;
                        } else {
                           flag3 = true;
                        }

                        label98:
                        if (!flag3 && Module.minecraftClient.player.getMainHandStack().getItem() != Items.ENDER_PEARL) {
                           if (this.checkAutoFishRod.getValue()) {
                              moduleManager = Southside.INSTANCE.getModuleManager();
                              Class<AutoRod> clazz3 = AutoRod.class;
                              ModuleManager moduleManager3 = moduleManager;
                              Class clazz4 = clazz3;
                              if (((AutoRod)moduleManager3.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow()).rodThrown
                                 )
                               {
                                 break label98;
                              }
                           }

                           label127:
                           if ((!this.attackCooldown.getValue() || !(Module.minecraftClient.player.getAttackCooldownProgress(0.0F) < 1.0F))
                              && entity != null
                              && entity.isAlive()) {
                              moduleManager = Southside.INSTANCE.getModuleManager();
                              Class<AutoTool> clazz5 = AutoTool.class;
                              ModuleManager moduleManager4 = moduleManager;
                              Class clazz6 = clazz5;
                              AutoTool autoTool = (AutoTool)moduleManager4.modules
                                 .stream()
                                 .filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x))
                                 .findFirst()
                                 .orElseThrow();
                              if (autoTool.isEnabled()) {
                                 autoTool.switchAutoWeapon();
                              }

                              if (attackTimer.hasPassed((long)(1000.0 / this.currentCps))) {
                                 double d = (double)this.minCPS.getValue().intValue();
                                 double d2 = (double)this.maxCPS.getValue().intValue();
                                 double d3 = d;
                                 double d4;
                                 if (d3 != d2 && !(d2 - d3 <= 0.0)) {
                                    d4 = d3 + (d2 - d3) * RandomUtil.random.nextDouble();
                                 } else {
                                    d4 = d3;
                                 }

                                 Double doubleValue = d4;
                                 this.currentCps = doubleValue;
                                 ModeSetting targetMode2 = this.targetMode;
                                 (new Object[1])[0] = "Multi";
                                 ModeSetting modeSetting2 = targetMode2;
                                 String str2 = "Multi";
                                 if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2) && !targetRotationMap.isEmpty()) {
                                    targetRotationMap.forEach(this::attackWithRotation);
                                    attackTimer.reset();
                                    break label127;
                                 }

                                 if (booleanSetting.getValue()
                                    && !this.keepSprint
                                    && Module.minecraftClient.player.isSprinting()
                                    && Velocity.pendingAttackTicks <= 0
                                    && !Velocity.velocityHeld
                                    && (!Module.minecraftClient.player.isOnGround() || !Module.minecraftClient.options.jumpKey.isPressed())) {
                                    MovementUtil.client.player.setSprinting(false);
                                    MovementUtil.client.options.sprintKey.setPressed(false);
                                    break label127;
                                 }

                                 this.attackEntity(entity);
                                 attackTimer.reset();
                                 wasSprinting = Module.minecraftClient.player.lastSprinting;
                              }

                              ModeSetting modeSetting3 = Criticals.modeSetting;
                              (new Object[1])[0] = "Packet";
                              ModeSetting modeSetting4 = modeSetting3;
                              String str3 = "Packet";
                              if (modeSetting4.options[modeSetting4.getValue()].equalsIgnoreCase(str3)
                                 && Velocity.pendingAttackTicks <= 0
                                 && Module.minecraftClient.player.getVelocity().y < 0.0) {
                                 moduleManager = Southside.INSTANCE.getModuleManager();
                                 Class<Criticals> clazz7 = Criticals.class;
                                 moduleManager4 = moduleManager;
                                 Class clazz8 = clazz7;
                                 Class clazz9 = clazz8;
                                 if (moduleManager4.modules
                                       .stream()
                                       .filter(var1x -> ModuleManager.isInstanceOfClass(clazz9, var1x))
                                       .findFirst()
                                       .orElseThrow()
                                       .isEnabled()
                                    && !Module.minecraftClient.player.isOnGround()) {
                                    MovementUtil.client.player.setSprinting(false);
                                    MovementUtil.client.options.sprintKey.setPressed(false);
                                 }
                              }
                           }
                        }
                     }

                     this.attackReady = false;
                  }

                  return;
               }
            }
         }
      }
   }

   @EventTarget(
      priority = -100
   )
   public void onUpdate(UpdateEvent updateEvent) {
      EntityEffectRenderer.updateAnimation();
      boolean flag;
      if (entity == null) {
         flag = false;
      } else {
         flag = true;
      }

      this.hasTarget = flag;
      boolean flag2;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag2 = false;
      } else {
         flag2 = true;
      }

      if (!flag2) {
         boolean flag3;
         if (Module.minecraftClient.player == null
            || !Module.minecraftClient.player.getMainHandStack().isOf(Items.END_CRYSTAL)
               && !Module.minecraftClient.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
            flag3 = false;
         } else {
            flag3 = true;
         }

         if (flag3) {
            entity = null;
            this.keepSprint = true;
            targetRotationMap.clear();
            this.attackReady = false;
         } else {
            this.findTargets();
            if (!targetList.isEmpty()) {
               this.updateCurrentTarget();
               if (entity != null && entity.isAlive() && Module.minecraftClient.player.canSee(entity)) {
                  if (entity != null && Module.minecraftClient.player != null) {
                     Rotation rotation = null;
                     ModeSetting targetMode = this.targetMode;
                     (new Object[1])[0] = "Multi";
                     ModeSetting modeSetting = targetMode;
                     String str = "Multi";
                     if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                        if (!targetRotationMap.isEmpty()) {
                           Rotation rotation2 = targetRotationMap.get(entity);
                           currentRotation = rotation2;
                           int keyIndex = this.getKeyIndex();
                           Rotation rotation3 = rotation2;
                           RotationUtil.rotationCandidates.add(new Pair<>(rotation3, keyIndex));
                        }
                     } else {
                        label255: {
                           String currentValue = this.rotationMode.getCurrentValue();
                           switch (currentValue) {
                              case "Normal":
                                 rotation = RotationUtil.getRotationToPoint(
                                    83660468427462L,
                                    Module.minecraftClient.player.getEyePos(),
                                    RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), entity.getBoundingBox()),
                                    this.noise.getValue()
                                 );
                                 break;
                              case "Legit":
                                 rotation = RotationUtil.getRotationToEntityInRange(entity, this.range.getValue().doubleValue(), 0.0, 1.0F, 0.0F);
                                 break;
                              case "Better":
                                 Entity entity2 = entity;
                                 double d = this.range.getValue().doubleValue();
                                 Entity entity3 = entity2;
                                 Entity entity4 = entity3;
                                 rotation = RotationUtil.findVisibleRotationToEntity(RotationUtil.client.player, entity4, d);
                                 break;
                              case "Smart":
                                 rotation = AimRotationUtil.toRotation(
                                    AimRotationUtil.findBestRotation(
                                       Module.minecraftClient.player, entity, Module.minecraftClient.getRenderTickCounter().getTickDelta(false)
                                    )
                                 );
                           }

                           if (this.fixRotation.getValue() && rotation != null) {
                              float f = Module.minecraftClient.options.getMouseSensitivity().getValue().floatValue();
                              float f2 = f * 0.6F + 0.2F;
                              float f3 = f2 * f2 * f2 * 1.2F;
                              rotation.yaw = rotation.yaw - rotation.yaw % f3;
                              rotation.pitch = rotation.pitch - rotation.pitch % f3;
                           }

                           currentRotation = rotation;
                           if (this.rotationOnlyRayCast.getValue() && rotation != null) {
                              float yaw = rotation.yaw;
                              long l = 12426720327019L;
                              float pitch = rotation.pitch;
                              double d2 = (double)this.range.getValue().floatValue();
                              Entity entity5 = entity;
                              double d3 = d2;
                              float f4 = pitch;
                              float f5 = yaw;
                              Entity entity6 = entity5;
                              Box boundingBox = entity6.getBoundingBox();
                              long l2 = 77434506859937L;
                              Box box = boundingBox;
                              Box box2 = box;
                              boolean flag4;
                              if (box2 == null) {
                                 flag4 = false;
                              } else {
                                 Vec3d eyePos = BlockRaycastUtil.eyePos;
                                 ClientWorld clientWorld = MinecraftClient.getInstance().world;
                                 Vec3d vec3d = Vec3d.fromPolar(f4, f5).normalize();
                                 if (vec3d.lengthSquared() < 1.0E-12) {
                                    flag4 = false;
                                 } else {
                                    double d4 = BlockRaycastUtil.rayIntersectsBox(eyePos, vec3d, box2);
                                    if (Double.isFinite(d4) && !(d4 < 0.0) && !(d4 > d3)) {
                                       ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
                                       World world = clientWorld;
                                       Vec3d vec3d2 = eyePos;
                                       Vec3d vec3d3 = vec3d;
                                       double d5 = d4;
                                       Entity entity7 = player;
                                       int n = MathHelper.floor(vec3d2.x);
                                       int n2 = MathHelper.floor(vec3d2.y);
                                       int n3 = MathHelper.floor(vec3d2.z);
                                       byte b;
                                       if (vec3d3.x > 0.0) {
                                          b = 1;
                                       } else if (vec3d3.x < 0.0) {
                                          b = -1;
                                       } else {
                                          b = 0;
                                       }

                                       byte b2 = b;
                                       byte b3;
                                       if (vec3d3.y > 0.0) {
                                          b3 = 1;
                                       } else if (vec3d3.y < 0.0) {
                                          b3 = -1;
                                       } else {
                                          b3 = 0;
                                       }

                                       byte b4 = b3;
                                       byte b5;
                                       if (vec3d3.z > 0.0) {
                                          b5 = 1;
                                       } else if (vec3d3.z < 0.0) {
                                          b5 = -1;
                                       } else {
                                          b5 = 0;
                                       }

                                       byte b6 = b5;
                                       double d6 = vec3d3.x;
                                       double d7 = vec3d2.x;
                                       double d8;
                                       if (b == 0) {
                                          d8 = Double.POSITIVE_INFINITY;
                                       } else {
                                          double d9;
                                          if (b > 0) {
                                             d9 = (double)(n + 1);
                                          } else {
                                             d9 = (double)n;
                                          }

                                          d8 = (d9 - d7) / d6;
                                       }

                                       double d10 = d8;
                                       double d11 = vec3d3.y;
                                       double d12 = vec3d2.y;
                                       double d13;
                                       if (b3 == 0) {
                                          d13 = Double.POSITIVE_INFINITY;
                                       } else {
                                          double d14;
                                          if (b3 > 0) {
                                             d14 = (double)(n2 + 1);
                                          } else {
                                             d14 = (double)n2;
                                          }

                                          d13 = (d14 - d12) / d11;
                                       }

                                       double d15 = d13;
                                       double d16 = vec3d3.z;
                                       double d17 = vec3d2.z;
                                       double d18;
                                       if (b5 == 0) {
                                          d18 = Double.POSITIVE_INFINITY;
                                       } else {
                                          double d19;
                                          if (b5 > 0) {
                                             d19 = (double)(n3 + 1);
                                          } else {
                                             d19 = (double)n3;
                                          }

                                          d18 = (d19 - d17) / d16;
                                       }

                                       double d20 = d18;
                                       double d21;
                                       if (b != 0) {
                                          d21 = 1.0 / Math.abs(vec3d3.x);
                                       } else {
                                          d21 = Double.POSITIVE_INFINITY;
                                       }

                                       double d22 = d21;
                                       double d23;
                                       if (b3 != 0) {
                                          d23 = 1.0 / Math.abs(vec3d3.y);
                                       } else {
                                          d23 = Double.POSITIVE_INFINITY;
                                       }

                                       double d24 = d23;
                                       double d25;
                                       if (b5 != 0) {
                                          d25 = 1.0 / Math.abs(vec3d3.z);
                                       } else {
                                          d25 = Double.POSITIVE_INFINITY;
                                       }

                                       double d26 = d25;
                                       double d27 = Math.min(d4, d3);
                                       boolean flag5;
                                       if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d4, entity7)) {
                                          flag5 = true;
                                       } else {
                                          label268: {
                                             while (true) {
                                                if (d10 < d15) {
                                                   if (d10 < d20) {
                                                      if (d10 > d27) {
                                                         break;
                                                      }

                                                      n += b2;
                                                      if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d5, entity7)) {
                                                         flag5 = true;
                                                         break label268;
                                                      }

                                                      d10 += d22;
                                                   } else {
                                                      if (d20 > d27) {
                                                         break;
                                                      }

                                                      n3 += b6;
                                                      if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d5, entity7)) {
                                                         flag5 = true;
                                                         break label268;
                                                      }

                                                      d20 += d26;
                                                   }
                                                } else if (d15 < d20) {
                                                   if (d15 > d27) {
                                                      break;
                                                   }

                                                   n2 += b4;
                                                   if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d5, entity7)) {
                                                      flag5 = true;
                                                      break label268;
                                                   }

                                                   d15 += d24;
                                                } else {
                                                   if (d20 > d27) {
                                                      break;
                                                   }

                                                   n3 += b6;
                                                   if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d5, entity7)) {
                                                      flag5 = true;
                                                      break label268;
                                                   }

                                                   d20 += d26;
                                                }
                                             }

                                             flag5 = false;
                                          }
                                       }

                                       if (flag5) {
                                          flag4 = false;
                                       } else {
                                          flag4 = true;
                                       }
                                    } else {
                                       flag4 = false;
                                    }
                                 }
                              }

                              if (!flag4) {
                                 break label255;
                              }
                           }

                           int keyIndex2 = this.getKeyIndex();
                           Rotation rotation4 = rotation;
                           RotationUtil.rotationCandidates.add(new Pair<>(rotation4, keyIndex2));
                        }
                     }
                  }

                  this.attackReady = true;
               }
            }
         }
      }
   }

   @Override
   public void onEnable$k() {
      this.hasTarget = false;
      this.attackReady = false;
      targetList.clear();
      this.switchStopwatch.reset();
      entity = null;
      this.keepSprint = true;
      targetRotationMap.clear();
      this.targetIndex = 0;
      double d = (double)this.minCPS.getValue().intValue();
      double d2 = (double)this.maxCPS.getValue().intValue();
      double d3 = d;
      double d4;
      if (d3 != d2 && !(d2 - d3 <= 0.0)) {
         d4 = d3 + (d2 - d3) * RandomUtil.random.nextDouble();
      } else {
         d4 = d3;
      }

      Double doubleValue = d4;
      this.currentCps = doubleValue;
      super.onEnable$k();
   }

   public Boolean shouldRayCastTarget() {
      boolean flag;
      if (!this.targetMode.getCurrentValue().equals("Switch")) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean shouldUseHealthColor() {
      ModeSetting markMode = this.markMode;
      (new Object[1])[0] = "Box";
      ModeSetting modeSetting = markMode;
      String str = "Box";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static Boolean isOldHittingDisabled() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<OldHitting> clazz = OldHitting.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      boolean flag;
      if (!((OldHitting)moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz2, var1)).findFirst().orElseThrow()).isEnabled()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void findTargets() {
      targetList.clear();
      if (!this.isScaffoldOrNoSlowActive()) {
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
                  label301: {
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
                           break label301;
                        }
                     }

                     flag4 = true;
                  }

                  if (!flag4) {
                     flag3 = false;
                  } else if (!(entity3 instanceof PlayerEntity)) {
                     flag3 = true;
                  } else {
                     label383: {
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
                              break label383;
                           }
                        }

                        for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                           if (onlineUser.N().contains(entity3.getUuid().toString())) {
                              flag3 = false;
                              break label383;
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
                                 label395: {
                                    if (AntiBot.checkLatestBot.getValue()) {
                                       if (AntiBot.latestBotList.contains(entity6)) {
                                          flag8 = false;
                                          break label395;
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
                                             break label395;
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
                  <= this.range.getValue().doubleValue() + this.discoverOffset.getValue().doubleValue()) {
               targetList.add(entity2);
               ModeSetting targetMode = this.targetMode;
               (new Object[1])[0] = "Multi";
               ModeSetting modeSetting = targetMode;
               String str2 = "Multi";
               if (modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str2)) {
                  Rotation rotation = AimRotationUtil.toRotation(
                     AimRotationUtil.findBestRotation(Module.minecraftClient.player, entity2, Module.minecraftClient.getRenderTickCounter().getTickDelta(false))
                  );
                  float yaw = rotation.yaw;
                  long l = 12426720327019L;
                  float pitch = rotation.pitch;
                  double d = this.range.getValue().doubleValue();
                  float f2 = pitch;
                  float f3 = yaw;
                  Entity entity7 = entity2;
                  Box boundingBox = entity7.getBoundingBox();
                  long l2 = 77434506859937L;
                  Box box = boundingBox;
                  Box box2 = box;
                  boolean flag13;
                  if (box2 == null) {
                     flag13 = false;
                  } else {
                     Vec3d eyePos = BlockRaycastUtil.eyePos;
                     ClientWorld clientWorld = MinecraftClient.getInstance().world;
                     Vec3d vec3d = Vec3d.fromPolar(f2, f3).normalize();
                     if (vec3d.lengthSquared() < 1.0E-12) {
                        flag13 = false;
                     } else {
                        double d2 = BlockRaycastUtil.rayIntersectsBox(eyePos, vec3d, box2);
                        if (Double.isFinite(d2) && !(d2 < 0.0) && !(d2 > d)) {
                           ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
                           World world = clientWorld;
                           Vec3d vec3d2 = eyePos;
                           Vec3d vec3d3 = vec3d;
                           double d3 = d2;
                           Entity entity8 = player;
                           int n = MathHelper.floor(vec3d2.x);
                           int n2 = MathHelper.floor(vec3d2.y);
                           int n3 = MathHelper.floor(vec3d2.z);
                           byte b;
                           if (vec3d3.x > 0.0) {
                              b = 1;
                           } else if (vec3d3.x < 0.0) {
                              b = -1;
                           } else {
                              b = 0;
                           }

                           byte b2 = b;
                           byte b3;
                           if (vec3d3.y > 0.0) {
                              b3 = 1;
                           } else if (vec3d3.y < 0.0) {
                              b3 = -1;
                           } else {
                              b3 = 0;
                           }

                           byte b4 = b3;
                           byte b5;
                           if (vec3d3.z > 0.0) {
                              b5 = 1;
                           } else if (vec3d3.z < 0.0) {
                              b5 = -1;
                           } else {
                              b5 = 0;
                           }

                           byte b6 = b5;
                           double d4 = vec3d3.x;
                           double d5 = vec3d2.x;
                           double d6;
                           if (b == 0) {
                              d6 = Double.POSITIVE_INFINITY;
                           } else {
                              double d7;
                              if (b > 0) {
                                 d7 = (double)(n + 1);
                              } else {
                                 d7 = (double)n;
                              }

                              d6 = (d7 - d5) / d4;
                           }

                           double d8 = d6;
                           double d9 = vec3d3.y;
                           double d10 = vec3d2.y;
                           double d11;
                           if (b3 == 0) {
                              d11 = Double.POSITIVE_INFINITY;
                           } else {
                              double d12;
                              if (b3 > 0) {
                                 d12 = (double)(n2 + 1);
                              } else {
                                 d12 = (double)n2;
                              }

                              d11 = (d12 - d10) / d9;
                           }

                           double d13 = d11;
                           double d14 = vec3d3.z;
                           double d15 = vec3d2.z;
                           double d16;
                           if (b5 == 0) {
                              d16 = Double.POSITIVE_INFINITY;
                           } else {
                              double d17;
                              if (b5 > 0) {
                                 d17 = (double)(n3 + 1);
                              } else {
                                 d17 = (double)n3;
                              }

                              d16 = (d17 - d15) / d14;
                           }

                           double d18 = d16;
                           double d19;
                           if (b != 0) {
                              d19 = 1.0 / Math.abs(vec3d3.x);
                           } else {
                              d19 = Double.POSITIVE_INFINITY;
                           }

                           double d20 = d19;
                           double d21;
                           if (b3 != 0) {
                              d21 = 1.0 / Math.abs(vec3d3.y);
                           } else {
                              d21 = Double.POSITIVE_INFINITY;
                           }

                           double d22 = d21;
                           double d23;
                           if (b5 != 0) {
                              d23 = 1.0 / Math.abs(vec3d3.z);
                           } else {
                              d23 = Double.POSITIVE_INFINITY;
                           }

                           double d24 = d23;
                           double d25 = Math.min(d2, d);
                           boolean flag14;
                           if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d2, entity8)) {
                              flag14 = true;
                           } else {
                              label387: {
                                 while (true) {
                                    if (d8 < d13) {
                                       if (d8 < d18) {
                                          if (d8 > d25) {
                                             break;
                                          }

                                          n += b2;
                                          if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity8)) {
                                             flag14 = true;
                                             break label387;
                                          }

                                          d8 += d20;
                                       } else {
                                          if (d18 > d25) {
                                             break;
                                          }

                                          n3 += b6;
                                          if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity8)) {
                                             flag14 = true;
                                             break label387;
                                          }

                                          d18 += d24;
                                       }
                                    } else if (d13 < d18) {
                                       if (d13 > d25) {
                                          break;
                                       }

                                       n2 += b4;
                                       if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity8)) {
                                          flag14 = true;
                                          break label387;
                                       }

                                       d13 += d22;
                                    } else {
                                       if (d18 > d25) {
                                          break;
                                       }

                                       n3 += b6;
                                       if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity8)) {
                                          flag14 = true;
                                          break label387;
                                       }

                                       d18 += d24;
                                    }
                                 }

                                 flag14 = false;
                              }
                           }

                           if (flag14) {
                              flag13 = false;
                           } else {
                              flag13 = true;
                           }
                        } else {
                           flag13 = false;
                        }
                     }
                  }

                  if (flag13) {
                     targetRotationMap.put(entity2, rotation);
                  }
               } else if (!targetRotationMap.isEmpty()) {
                  targetRotationMap.clear();
               }
            }
         }
      }

      if (targetList.isEmpty()) {
         entity = null;
         this.keepSprint = true;
         targetRotationMap.clear();
      } else {
         targetList.sort(Comparator.comparingDouble(this::getSortValue));
      }
   }

   public Boolean shouldUseCustomRotation() {
      ModeSetting rotationMode = this.rotationMode;
      (new Object[1])[0] = "Normal";
      ModeSetting modeSetting = rotationMode;
      String str = "Normal";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public Boolean shouldUseCustomMark() {
      ModeSetting markMode = this.markMode;
      (new Object[1])[0] = "Box";
      ModeSetting modeSetting = markMode;
      String str = "Box";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public boolean canAttackThroughRaycast(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         long l = 12426720327019L;
         Float floatValue = (RotationUtil.client.player == null && RotationUtil.currentRotation != null
               ? RotationUtil.currentRotation
               : (
                  RotationUtil.client.player == null && RotationUtil.currentRotation == null
                     ? new Rotation(0.0F, 0.0F)
                     : (
                        RotationUtil.currentRotation == null
                           ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                           : RotationUtil.currentRotation
                     )
               ))
            .yaw;
         Rotation rotation = RotationUtil.client.player == null && RotationUtil.currentRotation != null
            ? RotationUtil.currentRotation
            : (
               RotationUtil.client.player == null && RotationUtil.currentRotation == null
                  ? new Rotation(0.0F, 0.0F)
                  : (
                     RotationUtil.currentRotation == null
                        ? new Rotation(RotationUtil.client.player.getYaw(), RotationUtil.client.player.getPitch())
                        : RotationUtil.currentRotation
                  )
            );
         float f = floatValue;
         float pitch = rotation.pitch;
         double d = this.range.asDouble();
         float f2 = pitch;
         float f3 = f;
         Entity entity2 = entity;
         Box boundingBox = entity2.getBoundingBox();
         long l2 = 77434506859937L;
         Box box = boundingBox;
         Box box2 = box;
         boolean flag;
         if (box2 == null) {
            flag = false;
         } else {
            Vec3d eyePos = BlockRaycastUtil.eyePos;
            ClientWorld clientWorld = MinecraftClient.getInstance().world;
            Vec3d vec3d = Vec3d.fromPolar(f2, f3).normalize();
            if (vec3d.lengthSquared() < 1.0E-12) {
               flag = false;
            } else {
               double d2 = BlockRaycastUtil.rayIntersectsBox(eyePos, vec3d, box2);
               if (Double.isFinite(d2) && !(d2 < 0.0) && !(d2 > d)) {
                  ClientPlayerEntity player = BlockRaycastUtil.minecraftClient.player;
                  World world = clientWorld;
                  Vec3d vec3d2 = eyePos;
                  Vec3d vec3d3 = vec3d;
                  double d3 = d2;
                  Entity entity3 = player;
                  int n = MathHelper.floor(vec3d2.x);
                  int n2 = MathHelper.floor(vec3d2.y);
                  int n3 = MathHelper.floor(vec3d2.z);
                  byte b;
                  if (vec3d3.x > 0.0) {
                     b = 1;
                  } else if (vec3d3.x < 0.0) {
                     b = -1;
                  } else {
                     b = 0;
                  }

                  byte b2 = b;
                  byte b3;
                  if (vec3d3.y > 0.0) {
                     b3 = 1;
                  } else if (vec3d3.y < 0.0) {
                     b3 = -1;
                  } else {
                     b3 = 0;
                  }

                  byte b4 = b3;
                  byte b5;
                  if (vec3d3.z > 0.0) {
                     b5 = 1;
                  } else if (vec3d3.z < 0.0) {
                     b5 = -1;
                  } else {
                     b5 = 0;
                  }

                  byte b6 = b5;
                  double d4 = vec3d3.x;
                  double d5 = vec3d2.x;
                  double d6;
                  if (b == 0) {
                     d6 = Double.POSITIVE_INFINITY;
                  } else {
                     double d7;
                     if (b > 0) {
                        d7 = (double)(n + 1);
                     } else {
                        d7 = (double)n;
                     }

                     d6 = (d7 - d5) / d4;
                  }

                  double d8 = d6;
                  double d9 = vec3d3.y;
                  double d10 = vec3d2.y;
                  double d11;
                  if (b3 == 0) {
                     d11 = Double.POSITIVE_INFINITY;
                  } else {
                     double d12;
                     if (b3 > 0) {
                        d12 = (double)(n2 + 1);
                     } else {
                        d12 = (double)n2;
                     }

                     d11 = (d12 - d10) / d9;
                  }

                  double d13 = d11;
                  double d14 = vec3d3.z;
                  double d15 = vec3d2.z;
                  double d16;
                  if (b5 == 0) {
                     d16 = Double.POSITIVE_INFINITY;
                  } else {
                     double d17;
                     if (b5 > 0) {
                        d17 = (double)(n3 + 1);
                     } else {
                        d17 = (double)n3;
                     }

                     d16 = (d17 - d15) / d14;
                  }

                  double d18 = d16;
                  double d19;
                  if (b != 0) {
                     d19 = 1.0 / Math.abs(vec3d3.x);
                  } else {
                     d19 = Double.POSITIVE_INFINITY;
                  }

                  double d20 = d19;
                  double d21;
                  if (b3 != 0) {
                     d21 = 1.0 / Math.abs(vec3d3.y);
                  } else {
                     d21 = Double.POSITIVE_INFINITY;
                  }

                  double d22 = d21;
                  double d23;
                  if (b5 != 0) {
                     d23 = 1.0 / Math.abs(vec3d3.z);
                  } else {
                     d23 = Double.POSITIVE_INFINITY;
                  }

                  double d24 = d23;
                  double d25 = Math.min(d2, d);
                  boolean flag2;
                  if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d2, entity3)) {
                     flag2 = true;
                  } else {
                     label210: {
                        while (true) {
                           if (d8 < d13) {
                              if (d8 < d18) {
                                 if (d8 > d25) {
                                    break;
                                 }

                                 n += b2;
                                 if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                    flag2 = true;
                                    break label210;
                                 }

                                 d8 += d20;
                              } else {
                                 if (d18 > d25) {
                                    break;
                                 }

                                 n3 += b6;
                                 if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                    flag2 = true;
                                    break label210;
                                 }

                                 d18 += d24;
                              }
                           } else if (d13 < d18) {
                              if (d13 > d25) {
                                 break;
                              }

                              n2 += b4;
                              if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                 flag2 = true;
                                 break label210;
                              }

                              d13 += d22;
                           } else {
                              if (d18 > d25) {
                                 break;
                              }

                              n3 += b6;
                              if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                 flag2 = true;
                                 break label210;
                              }

                              d18 += d24;
                           }
                        }

                        flag2 = false;
                     }
                  }

                  if (flag2) {
                     flag = false;
                  } else {
                     flag = true;
                  }
               } else {
                  flag = false;
               }
            }
         }

         boolean flag3;
         if (flag && Module.minecraftClient.currentScreen == null) {
            flag3 = true;
         } else {
            flag3 = false;
         }

         return flag3;
      }
   }

   public void attackEntity(Entity entity) {
      AttackCounter instance = AttackCounter.instance;
      boolean flag;
      if (instance.getAttackCount() >= 20) {
         flag = true;
      } else {
         flag = false;
      }

      if (!flag) {
         Module.minecraftClient.interactionManager.attackEntity(Module.minecraftClient.player, entity);
         Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
         AttackCounter.instance.recordAttack();
      }

      this.keepSprint = false;
   }

   public void attackWithRotation(Entity entity, Rotation rotation) {
      PacketDispatcher.switchRotationAndUseItem(rotation);
      this.attackEntity(entity);
   }

   public KillAura() {
      super(Category.Combat, "KillAura", "Automatically attacks entities", 82);
      killAura = this;
   }

   @Override
   public int getKeyIndex() {
      return 1;
   }

   @EventTarget
   public void onPlayerTick(PlayerTickEvent playerTickEvent) {
      this.setInfoText(this.targetMode.getCurrentValue());
   }

   public boolean isScaffoldOrNoSlowActive() {
      ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
      Class<Scaffold> clazz = Scaffold.class;
      ModuleManager moduleManager2 = moduleManager;
      Class clazz2 = clazz;
      Class clazz3 = clazz2;
      boolean flag;
      if (!moduleManager2.modules.stream().filter(var1 -> ModuleManager.isInstanceOfClass(clazz3, var1)).findFirst().orElseThrow().isEnabled() && !NoSlowTest.holding) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public Boolean shouldUseCustomMark2() {
      ModeSetting markMode = this.markMode;
      (new Object[1])[0] = "Box";
      ModeSetting modeSetting = markMode;
      String str = "Box";
      boolean flag;
      if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public static boolean isBlockingAnimationActive() {
      boolean flag;
      if (killAura.isEnabled() && killAura.hasTarget && killAura.blockingAnimation.getValue()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         boolean flag;
         if (Module.minecraftClient.player == null
            || !Module.minecraftClient.player.getMainHandStack().isOf(Items.END_CRYSTAL)
               && !Module.minecraftClient.player.getOffHandStack().isOf(Items.END_CRYSTAL)) {
            flag = false;
         } else {
            flag = true;
         }

         if (flag) {
            entity = null;
            this.keepSprint = true;
            targetRotationMap.clear();
            this.attackReady = false;
         }

         if (this.autoDisable.getValue() && Module.minecraftClient.world != null) {
            if (!Module.minecraftClient.player.isAlive()) {
               this.setEnabledSilently(false);
               return;
            }

            if (Module.minecraftClient.player.age <= 1) {
               this.setEnabledSilently(false);
            }
         }
      }
   }

   public double getSortValue(Entity entity) {
      if (Module.minecraftClient.player == null) {
         return Double.MAX_VALUE;
      } else if (entity instanceof LivingEntity livingEntity) {
         String currentValue = this.sortedBy.getCurrentValue();

         return switch (currentValue) {
            case "Lowest Health" -> (double)livingEntity.getHealth();
            case "Lowest Armor" -> (double)livingEntity.getArmor();
            case "Closest Distance" -> (double)Module.minecraftClient.player.distanceTo(entity);
            default -> (double)Module.minecraftClient.player.distanceTo(entity);
         };
      } else {
         return Double.MAX_VALUE;
      }
   }

   @Override
   public void onDisable() {
      this.hasTarget = false;
      entity = null;
      this.keepSprint = true;
      targetRotationMap.clear();
      targetList.clear();
      this.targetIndex = 0;
   }

   public void updateCurrentTarget() {
      if (!targetList.isEmpty()) {
         if (this.targetIndex >= targetList.size()) {
            this.targetIndex = 0;
         }

         if (RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), targetList.get(this.targetIndex).getBoundingBox())
               .distanceTo(Module.minecraftClient.player.getEyePos())
            <= this.range.getValue().doubleValue()) {
            entity = targetList.get(this.targetIndex);
         } else {
            entity = targetList.getFirst();
         }

         if (targetList.size() > 1
            && this.targetMode.getCurrentValue().equals("Switch")
            && this.switchStopwatch.hasElapsed(this.switchDelay.getValue().doubleValue())) {
            this.targetIndex++;
            this.switchStopwatch.reset();
         }

         if (targetList.size() > 1 && this.targetMode.getCurrentValue().equals("Single")) {
            if (RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), entity.getBoundingBox())
                  .distanceTo(Module.minecraftClient.player.getEyePos())
               > this.range.getValue().doubleValue() + this.discoverOffset.getValue().doubleValue()) {
               this.targetIndex++;
            } else if (!entity.isAlive()) {
               this.targetIndex++;
            }
         }
      }
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (entity != null) {
         float health = ((LivingEntity)entity).getHealth();
         float f = 20.0F;
         float f2 = health;
         float f3 = f2 * (20.0F / f);
         float[] fs = new float[]{0.0F, 0.3F, 0.7F, 1.0F};
         Color[] colors = new Color[]{Color.RED, Color.RED, Color.YELLOW, Color.GREEN};
         float f4 = MathHelper.clamp(f3 / 20.0F, 0.0F, 1.0F);
         if (fs.length != colors.length) {
            throw new IllegalArgumentException("Fractions and colours must have equal number of elements");
         }

         int[] ns = ColorUtil.findGradientSegment(fs, f4);
         float[] fs2 = new float[]{fs[ns[0]], fs[ns[1]]};
         Color color = colors[ns[0]];
         Color color2 = colors[ns[1]];
         float f5 = fs2[1] - fs2[0];
         float f6 = f4 - fs2[0];
         float f7 = f6 / f5;
         Color color3 = ColorUtil.blend(color, color2, 1.0F - f7);
         Color color4 = color3.brighter();
         double prevX = entity.getX() - entity.prevX;
         double prevY = entity.getY() - entity.prevY;
         double prevZ = entity.getZ() - entity.prevZ;
         float tickDelta = render3DEvent.tickDelta;
         String currentValue = this.markMode.getCurrentValue();
         switch (currentValue) {
            case "None":
            case "ThunderHack":
            case "CelkaPasta":
            default:
               break;
            case "NurikZapen":
               ScissorBatcher.end();
               EntityEffectRenderer.renderCaptureMarker(entity);
               ScissorBatcher.begin(render3DEvent.getMatrixStack());
               break;
            case "ThunderHack2":
               ScissorBatcher.end();
               EntityEffectRenderer.renderFireflySwirl(14, 8, 1.8F, 3.0F, entity);
               ScissorBatcher.begin(render3DEvent.getMatrixStack());
               break;
            case "Box":
               Box box = entity.getBoundingBox()
                  .expand(0.1, 0.2, 0.1)
                  .offset(-prevX + prevX * (double)tickDelta, -prevY + prevY * (double)tickDelta, -prevZ + prevZ * (double)tickDelta);
               Color color5 = this.healthColor.getValue()
                  ? new Color(color4.getRed(), color4.getGreen(), color4.getBlue(), 50)
                  : this.sideColor.getValue().toAwtColor();
               Color color6 = this.healthColor.getValue()
                  ? new Color(color4.getRed(), color4.getGreen(), color4.getBlue(), 90)
                  : this.lineColor.getValue().toAwtColor();
               double maxZ = box.maxZ;
               double maxY = box.maxY;
               double maxX = box.maxX;
               double minZ = box.minZ;
               double minY = box.minY;
               double minX = box.minX;
               int n = MeshBuffers.quadBatch.addVertex(minX, minY, minZ).color(color5).vertex();
               int n2 = MeshBuffers.quadBatch.addVertex(minX, minY, maxZ).color(color5).vertex();
               int n3 = MeshBuffers.quadBatch.addVertex(maxX, minY, minZ).color(color5).vertex();
               int n4 = MeshBuffers.quadBatch.addVertex(maxX, minY, maxZ).color(color5).vertex();
               int n5 = MeshBuffers.quadBatch.addVertex(minX, maxY, minZ).color(color5).vertex();
               int n6 = MeshBuffers.quadBatch.addVertex(minX, maxY, maxZ).color(color5).vertex();
               int n7 = MeshBuffers.quadBatch.addVertex(maxX, maxY, minZ).color(color5).vertex();
               int n8 = MeshBuffers.quadBatch.addVertex(maxX, maxY, maxZ).color(color5).vertex();
               MeshBuffers.quadBatch.addQuad(n, n2, n6, n5);
               MeshBuffers.quadBatch.addQuad(n3, n7, n8, n4);
               MeshBuffers.quadBatch.addQuad(n, n5, n7, n3);
               MeshBuffers.quadBatch.addQuad(n2, n4, n8, n6);
               MeshBuffers.quadBatch.addQuad(n, n3, n4, n2);
               MeshBuffers.quadBatch.addQuad(n5, n6, n8, n7);
               maxZ = box.maxZ;
               maxY = box.maxY;
               maxX = box.maxX;
               minZ = box.minZ;
               minY = box.minY;
               minX = box.minX;
               n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color6).vertex();
               n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color6).vertex();
               n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color6).vertex();
               n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color6).vertex();
               n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color6).vertex();
               n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color6).vertex();
               n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color6).vertex();
               n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color6).vertex();
               MeshBuffers.lineBatch.addLine(n, n5);
               MeshBuffers.lineBatch.addLine(n2, n6);
               MeshBuffers.lineBatch.addLine(n3, n7);
               MeshBuffers.lineBatch.addLine(n4, n8);
               MeshBuffers.lineBatch.addLine(n, n2);
               MeshBuffers.lineBatch.addLine(n3, n4);
               MeshBuffers.lineBatch.addLine(n, n3);
               MeshBuffers.lineBatch.addLine(n2, n4);
               MeshBuffers.lineBatch.addLine(n5, n6);
               MeshBuffers.lineBatch.addLine(n7, n8);
               MeshBuffers.lineBatch.addLine(n5, n7);
               MeshBuffers.lineBatch.addLine(n6, n8);
         }
      }
   }
}
