package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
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
import dev.southside.util.MinecraftInstance;
import dev.southside.util.math.Rotation;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.StreamSupport;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class AimAssist extends Module {
   public Entity entity;
   public Rotation lastRotation;
   public boolean rotationInitialized;
   public ModeSetting priority;
   public NumberSetting turnSpeed;
   public NumberSetting smoothFactor;
   public NumberSetting range;
   public NumberSetting FOV;
   public BooleanSetting targetCheck;
   public BooleanSetting teamCheck;
   public BooleanSetting onlyPlayers;
   public BooleanSetting fixRotation;
   public static long[] encryptedIntConstants;
   public static Integer[] decodedIntConstants;
   public static Map<Object, Object[]> cipherCache;

   public static boolean isLivingEntity(Entity entity) {
      return entity instanceof LivingEntity;
   }

   public float clamp(float f, float f2, float f3) {
      return Math.max(f2, Math.min(f3, f));
   }

   public static int decryptConstant(int encodedIndex, long decryptionKey) {
      int constantIndex = encodedIndex ^ (int)(decryptionKey & 32767L) ^ 26735;
      if (decodedIntConstants[constantIndex] == null) {
         byte[] keyBytes = new byte[]{
            (byte)((int)(decryptionKey >>> 56)),
            (byte)((int)(decryptionKey >>> 48)),
            (byte)((int)(decryptionKey >>> 40)),
            (byte)((int)(decryptionKey >>> 32)),
            (byte)((int)(decryptionKey >>> 24)),
            (byte)((int)(decryptionKey >>> 16)),
            (byte)((int)(decryptionKey >>> 8)),
            (byte)((int)decryptionKey)
         };
         long encryptedBlock = encryptedIntConstants[constantIndex];
         byte[] encryptedBytes = new byte[]{
            (byte)((int)(encryptedBlock >>> 56)),
            (byte)((int)(encryptedBlock >>> 48)),
            (byte)((int)(encryptedBlock >>> 40)),
            (byte)((int)(encryptedBlock >>> 32)),
            (byte)((int)(encryptedBlock >>> 24)),
            (byte)((int)(encryptedBlock >>> 16)),
            (byte)((int)(encryptedBlock >>> 8)),
            (byte)((int)encryptedBlock)
         };
         Long threadId = Thread.currentThread().threadId();
         Object[] cipherContext = cipherCache.get(threadId);

         byte[] decryptedBytes;
         try {
            if (cipherContext == null) {
               cipherContext = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(threadId, cipherContext);
            }

            DESKeySpec desKeySpec = new DESKeySpec(keyBytes);
            SecretKey secretKey = ((SecretKeyFactory)cipherContext[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)cipherContext[0];
            cipher.init(2, secretKey, (IvParameterSpec)cipherContext[2]);
            decryptedBytes = cipher.doFinal(encryptedBytes);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/am", exception);
         }

         int decodedValue = (decryptedBytes[4] & 255) << 24 | (decryptedBytes[5] & 255) << 16 | (decryptedBytes[6] & 255) << 8 | decryptedBytes[7] & 255;
         decodedIntConstants[constantIndex] = decodedValue;
      }

      return decodedIntConstants[constantIndex];
   }

   public double getRotationDifference(Entity entity) {
      if (Module.minecraftClient.player == null) {
         return Double.MAX_VALUE;
      } else {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = this.getAimPoint((LivingEntity)entity);
         double d = vec3d.x - eyePos.x;
         String marker = Rotation.getMarker();
         double d2 = vec3d.y - eyePos.y;
         double d3 = vec3d.z - eyePos.z;
         double d4 = Math.sqrt(d * d + d3 * d3);
         float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
         float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
         Rotation rotation = new Rotation(f, f2, vec3d, eyePos);
         Rotation rotation2;
         if (marker != null) {
            rotation2 = rotation;
         } else {
            Configurable.setGlobalFlag(false);
            rotation2 = rotation;
         }

         Rotation rotation3 = new Rotation(Module.minecraftClient.player.getYaw(), Module.minecraftClient.player.getPitch());
         Rotation rotation4 = rotation2;
         float pitch = rotation4.pitch;
         float yaw = rotation3.yaw;
         return (double)((float)Math.hypot((double)(((yaw - pitch) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(rotation3.pitch - rotation4.pitch)));
      }
   }

   public AimAssist(long l) {
      super(Category.Combat, "AimAssist", "Smooth aim assistance");
      l = 110676193309714L ^ l;
      this.rotationInitialized = false;
      this.priority = new ModeSetting("Priority", "Angle", "Angle", "Distance", "Health");
      this.turnSpeed = new NumberSetting("Turn Speed", 5, 1, decryptConstant(21153, 2867294321257523522L ^ l), 1);
      this.smoothFactor = new NumberSetting("Smooth Factor", 0.1, 0.01, 1, 0.01);
      this.range = new NumberSetting("Range", 4.5, 1, decryptConstant(5738, 3235792728690322827L ^ l), 0.1);
      this.FOV = new NumberSetting(
         "FOV",
         decryptConstant(9462, 4043109016906063634L ^ l),
         decryptConstant(22644, 1878734187418592148L ^ l),
         decryptConstant(3610, 2334764256384218616L ^ l),
         1
      );
      this.targetCheck = new BooleanSetting("Target Check", true);
      this.teamCheck = new BooleanSetting("Team Check", true);
      this.onlyPlayers = new BooleanSetting("Only Players", false);
      this.fixRotation = new BooleanSetting("Fix Rotation", true);
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (!this.rotationInitialized) {
            this.lastRotation = new Rotation(Module.minecraftClient.player.getYaw(), Module.minecraftClient.player.getPitch());
            this.rotationInitialized = true;
         }

         Entity entity;
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            List<Entity> entities = StreamSupport.stream(Module.minecraftClient.world.getEntities().spliterator(), false)
               .filter(AimAssist::isAttackableEntity)
               .filter(AimAssist::isNotLocalPlayer)
               .filter(this::isWithinRange)
               .filter(this::isValidTarget)
               .filter(this::isWithinFov)
               .toList();
            if (entities.isEmpty()) {
               entity = null;
            } else {
               String currentValue = this.priority.getCurrentValue();
               switch (currentValue) {
                  case "Distance":
                     entity = entities.stream().min(Comparator.comparing(AimAssist::getDistanceTo)).orElse(null);
                     break;
                  case "Health":
                     entity = entities.stream().filter(AimAssist::isLivingEntity).min(Comparator.comparing(AimAssist::getEntityHealth)).orElse(null);
                     break;
                  default:
                     entity = entities.stream().min(Comparator.comparing(this::getRotationDifference)).orElse(null);
               }
            }
         } else {
            entity = null;
         }

         this.entity = entity;
         if (this.entity != null && this.entity instanceof LivingEntity livingEntity) {
            Vec3d aimPoint = this.getAimPoint(livingEntity);
            Vec3d eyePos = Module.minecraftClient.player.getEyePos();
            double d = aimPoint.x - eyePos.x;
            String marker = Rotation.getMarker();
            double d2 = aimPoint.y - eyePos.y;
            double d3 = aimPoint.z - eyePos.z;
            double d4 = Math.sqrt(d * d + d3 * d3);
            float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
            float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
            Rotation rotation = new Rotation(f, f2, aimPoint, eyePos);
            Rotation rotation2;
            if (marker != null) {
               rotation2 = rotation;
            } else {
               Configurable.setGlobalFlag(false);
               rotation2 = rotation;
            }

            label64: {
               Rotation rotation3;
               label83: {
                  String marker2 = Rotation.getMarker();
                  float f3;
                  int n = (f3 = rotation2.pitch - 90.0F) == 0.0F ? 0 : (f3 < 0.0F ? -1 : 1);
                  int n2;
                  if (marker2 == null) {
                     n2 = n;
                  } else {
                     if (n > 0) {
                        rotation2.pitch = 90.0F;
                     }

                     if (marker2 == null) {
                        rotation3 = rotation2;
                        break label83;
                     }

                     float f4;
                     n2 = (f4 = rotation2.pitch - -90.0F) == 0.0F ? 0 : (f4 < 0.0F ? -1 : 1);
                  }

                  if (n2 >= 0) {
                     break label64;
                  }

                  rotation3 = rotation2;
               }

               rotation3.pitch = -90.0F;
            }

            Rotation rotation4 = this.applySmoothing(rotation2);
            if (this.fixRotation.getValue()) {
               float f5 = Module.minecraftClient.options.getMouseSensitivity().getValue().floatValue();
               float f6 = f5 * 0.6F + 0.2F;
               float f7 = f6 * f6 * f6 * 1.2F;
               rotation4.yaw = rotation4.yaw - rotation4.yaw % f7;
               rotation4.pitch = rotation4.pitch - rotation4.pitch % f7;
            }

            MinecraftInstance.client.player.setYaw(rotation4.yaw);
            MinecraftInstance.client.player.setPitch(rotation4.pitch);
            this.lastRotation = rotation4;
         } else {
            this.lastRotation = new Rotation(Module.minecraftClient.player.getYaw(), Module.minecraftClient.player.getPitch());
         }
      }
   }

   public static Float getEntityHealth(Entity entity) {
      return ((LivingEntity)entity).getHealth();
   }

   static {
      clinit$body();
   }

   public boolean isWithinFov(Entity entity) {
      if (Module.minecraftClient.player == null) {
         return false;
      } else {
         Vec3d eyePos = Module.minecraftClient.player.getEyePos();
         Vec3d vec3d = this.getAimPoint((LivingEntity)entity);
         double d = vec3d.x - eyePos.x;
         String marker = Rotation.getMarker();
         double d2 = vec3d.y - eyePos.y;
         double d3 = vec3d.z - eyePos.z;
         double d4 = Math.sqrt(d * d + d3 * d3);
         float f = (float)Math.toDegrees(Math.atan2(d3, d)) - 90.0F;
         float f2 = (float)(-Math.toDegrees(Math.atan2(d2, d4)));
         Rotation rotation = new Rotation(f, f2, vec3d, eyePos);
         Rotation rotation2;
         if (marker != null) {
            rotation2 = rotation;
         } else {
            Configurable.setGlobalFlag(false);
            rotation2 = rotation;
         }

         Rotation rotation3 = new Rotation(Module.minecraftClient.player.getYaw(), Module.minecraftClient.player.getPitch());
         Rotation rotation4 = rotation2;
         float pitch = rotation4.pitch;
         float yaw = rotation3.yaw;
         return (double)((float)Math.hypot((double)(((yaw - pitch) % 360.0F + 540.0F) % 360.0F - 180.0F), (double)(rotation3.pitch - rotation4.pitch)))
            <= (double)this.FOV.getValue().floatValue() / 2.0;
      }
   }

   public boolean isWithinRange(Entity entity) {
      return Module.minecraftClient.player.distanceTo(entity) <= this.range.getValue().floatValue();
   }

   public Rotation applySmoothing(Rotation rotation) {
      Rotation lastRotation = this.lastRotation;
      Rotation rotation2 = new Rotation(lastRotation.yaw, lastRotation.pitch, lastRotation.targetPosition, lastRotation.sourcePosition);
      float f = this.wrapAngleDifference(rotation2.yaw, rotation.yaw);
      float pitch = rotation.pitch - rotation2.pitch;
      float f2 = this.turnSpeed.getValue().floatValue();
      float f3 = this.smoothFactor.getValue().floatValue();
      f = this.clamp(f, -f2, f2);
      pitch = this.clamp(pitch, -f2, f2);
      float f4 = f * f3;
      float f5 = pitch * f3;
      float f6 = rotation2.yaw + f4;
      float f7 = this.clamp(rotation2.pitch + f5, -90.0F, 90.0F);
      return new Rotation(f6, f7);
   }

   public static boolean isAttackableEntity(Entity entity) {
      return entity instanceof LivingEntity;
   }

   @Override
   public void onEnable() {
      this.entity = null;
      this.rotationInitialized = false;
      if (Module.minecraftClient.player != null) {
         this.lastRotation = new Rotation(Module.minecraftClient.player.getYaw(), Module.minecraftClient.player.getPitch());
         this.rotationInitialized = true;
      }
   }

   public static Float getDistanceTo(Entity entity) {
      return Module.minecraftClient.player.distanceTo(entity);
   }

   public float wrapAngleDifference(float f, float f2) {
      float f3 = f2 - f;

      while (f3 > 180.0F) {
         f3 -= 360.0F;
      }

      while (f3 < -180.0F) {
         f3 += 360.0F;
      }

      return f3;
   }

   public static boolean isNotLocalPlayer(Entity entity) {
      return entity != Module.minecraftClient.player;
   }

   public Vec3d getAimPoint(LivingEntity livingEntity) {
      Vec3d vec3d = livingEntity.getPos().add(0.0, (double)livingEntity.getEyeHeight(livingEntity.getPose()) * 0.9, 0.0);
      Vec3d velocity = livingEntity.getVelocity();
      double d = Math.min(3.0, (double)Module.minecraftClient.player.distanceTo(livingEntity) / 10.0);
      return vec3d.add(velocity.multiply(d));
   }

   public boolean isValidTarget(Entity entity) {
      if (this.onlyPlayers.getValue() && !(entity instanceof PlayerEntity)) {
         return false;
      } else {
         boolean targetCheck = this.targetCheck.getValue();
         boolean teamCheck = this.teamCheck.getValue();
         boolean flag = targetCheck;
         boolean flag2;
         if (entity instanceof LivingEntity livingEntity) {
            if (entity == MinecraftClient.getInstance().player) {
               flag2 = false;
            } else {
               boolean flag3;
               label174: {
                  if (flag) {
                     boolean flag4;
                     if (entity != null && !(entity instanceof FakePlayerEntity)) {
                        Targets targets = Targets.targets;
                        if (entity instanceof PlayerEntity) {
                           flag4 = targets.players.getValue();
                        } else if (entity instanceof MobEntity && !(entity instanceof VillagerEntity) && !(entity instanceof AnimalEntity)) {
                           flag4 = targets.mobs.getValue();
                        } else if (entity instanceof VillagerEntity) {
                           flag4 = targets.villagers.getValue();
                        } else if (entity instanceof AnimalEntity) {
                           flag4 = targets.animals.getValue();
                        } else {
                           flag4 = false;
                        }
                     } else {
                        flag4 = false;
                     }

                     if (!flag4) {
                        flag3 = false;
                        break label174;
                     }
                  }

                  flag3 = true;
               }

               if (!flag3) {
                  flag2 = false;
               } else if (entity instanceof PlayerEntity) {
                  if (teamCheck) {
                     Entity entity4 = livingEntity;
                     boolean flag5;
                     if (!(entity4 instanceof PlayerEntity)) {
                        flag5 = false;
                     } else if (Module.minecraftClient.player == null) {
                        flag5 = false;
                     } else {
                        ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                        Class<Teams> clazz = Teams.class;
                        Class clazz2 = clazz;
                        Class clazz3 = clazz2;
                        if (!moduleManager.modules.stream().filter(var1x -> ModuleManager.hasExactClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()) {
                           flag5 = false;
                        } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                           int teamColorValue = entity4.getTeamColorValue();
                           int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                           boolean flag6 = teamColorValue == teamColorValue2;

                           flag5 = flag6;
                        } else {
                           String scoreboardTeamName = Teams.getScoreboardTeamName(entity4);
                           String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                           flag5 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                        }
                     }

                     if (flag5) {
                        flag2 = false;
                        return flag2;
                     }
                  }

                  Iterator<OnlineUser> onlineUserIterator = UserUUIDList.onlineUsers.iterator();

                  while (true) {
                     if (!onlineUserIterator.hasNext()) {
                        FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                        String string = livingEntity.getName().getString();
                        if (friendManager.friends.contains(string)) {
                           flag2 = false;
                        } else {
                           Entity entity5 = livingEntity;
                           ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                           Class<AntiBot> clazz4 = AntiBot.class;
                           Class clazz5 = clazz4;
                           Class clazz6 = clazz5;
                           boolean flag7;
                           if (!moduleManager3.modules.stream().filter(var1x -> ModuleManager.hasExactClass(clazz6, var1x)).findFirst().orElseThrow().isEnabled()) {
                              flag7 = false;
                           } else if (entity5 instanceof PlayerEntity playerEntity) {
                              if (playerEntity.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                                 flag7 = true;
                              } else {
                                 label192: {
                                    if (AntiBot.checkLatestBot.getValue()) {
                                       if (AntiBot.latestBotList.contains(entity5)) {
                                          flag7 = false;
                                          break label192;
                                       }

                                       boolean flag8 = true;

                                       for (ItemStack itemStack : playerEntity.getInventory().armor) {
                                          if (!itemStack.isEmpty()) {
                                             flag8 = false;
                                             break;
                                          }
                                       }

                                       boolean flag9 = playerEntity.getMainHandStack().isEmpty() && playerEntity.getOffHandStack().isEmpty();

                                       if (flag8 && flag9) {
                                          float f = Math.abs(MathHelper.wrapDegrees(playerEntity.getYaw()));
                                          boolean flag10 = (f <= 0.0F || Math.abs(f - 90.0F) <= 0.0F || Math.abs(f - 180.0F) <= 0.0F);

                                          if (flag10) {
                                             flag7 = true;
                                             break label192;
                                          }

                                          AntiBot.latestBotList.add(entity5);
                                       }
                                    }

                                    if (playerEntity.isAlive() && !playerEntity.isInvisible() && playerEntity.getHealth() != 0.0F) {
                                       flag7 = false;
                                    } else {
                                       flag7 = true;
                                    }
                                 }
                              }
                           } else {
                              flag7 = true;
                           }

                           boolean flag11 = !flag7;

                           flag2 = flag11;
                        }
                        break;
                     }

                     OnlineUser onlineUser = onlineUserIterator.next();
                     if (onlineUser.getUuids().contains(entity.getUuid().toString())) {
                        flag2 = false;
                        break;
                     }
                  }
               } else {
                  flag2 = true;
               }
            }
         } else {
            flag2 = false;
         }

         return flag2;
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      encryptedIntConstants = new long[]{-9133860377740517194L, 4574973029164279287L, -6434945241990140741L, 2090509380681800605L, 935233359211099169L};
      decodedIntConstants = new Integer[5];
   }
}
