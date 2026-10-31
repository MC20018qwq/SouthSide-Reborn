package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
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
import dev.southside.util.math.MathUtil;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.player.MovementUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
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
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.MathHelper;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class TimerRangeB extends Module {
   public final NumberSetting range;
   public final NumberSetting positiveTimer;
   public final NumberSetting positiveTicks;
   public final NumberSetting negativeTimer;
   public final NumberSetting negativeTicks;
   public final BooleanSetting confirmKnockback;
   public int positiveTicksLeft;
   public int negativeTicksCount;
   public boolean knockbackIgnored;
   public boolean timerBoosted;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   public boolean shouldPauseTimer() {
      boolean flag;
      if (this.positiveTicksLeft < 1
         && !Module.minecraftClient.player.isSpectator()
         && !Module.minecraftClient.player.isDead()
         && !Module.minecraftClient.player.isInLava()
         && !Module.minecraftClient.player.isInFluid()
         && !Module.minecraftClient.player.isHoldingOntoLadder()
         && !Module.minecraftClient.player.isRiding()) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   static {
      clinit$body();
   }

   public TimerRangeB(long l) {
      super(Category.Combat, "TimerRangeB", "Adaptive timer based on enemy distance");
      int n = (int)((50384968163322L ^ l ^ 62495743526812L) >>> 32);
      int n2 = (int)((50384968163322L ^ l ^ 62495743526812L) << 32 >>> 48);
      int n3 = (int)((50384968163322L ^ l ^ 62495743526812L) << 48 >>> 48);
      l = 50384968163322L ^ l;
      this.range = new NumberSetting("Range", 3.5, 1.0, n, n2, n3, 6.0, 0.02);
      this.positiveTimer = new NumberSetting("PositiveTimer", 1.5, 0.1, n, n2, n3, 20.0, 0.05);
      this.positiveTicks = new NumberSetting(
         "PositiveTicks", decryptInt(19550, 5954663364024464779L ^ l), 1, decryptInt(22148, 3815122936876101459L ^ l), 1
      );
      this.negativeTimer = new NumberSetting("NegativeTimer", 0.4, 0.05, n, n2, n3, 5.0, 0.05);
      this.negativeTicks = new NumberSetting(
         "NegativeTicks", decryptInt(5252, 3348682341594410320L ^ l), 1, decryptInt(21622, 1771885074098023840L ^ l), 1
      );
      this.confirmKnockback = new BooleanSetting("ConfirmKnockback", true);
      this.positiveTicksLeft = 0;
      this.negativeTicksCount = 0;
      this.knockbackIgnored = false;
      this.timerBoosted = false;
   }

   @Override
   public void onDisable() {
      this.resetTimerSpeed();
      this.positiveTicksLeft = 0;
      this.negativeTicksCount = 0;
      this.knockbackIgnored = false;
      this.timerBoosted = false;
   }

   public PlayerEntity findTarget() {
      PlayerEntity playerEntity = null;
      double d = Double.MAX_VALUE;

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
                  label191: {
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
                           break label191;
                        }
                     }

                     flag4 = true;
                  }

                  if (!flag4) {
                     flag3 = false;
                  } else if (!(entity instanceof PlayerEntity)) {
                     flag3 = true;
                  } else {
                     label208: {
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
                              break label208;
                           }
                        }

                        for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                           if (onlineUser.N().contains(entity.getUuid().toString())) {
                              flag3 = false;
                              break label208;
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
                                 label212: {
                                    if (AntiBot.checkLatestBot.getValue()) {
                                       if (AntiBot.latestBotList.contains(entity4)) {
                                          flag8 = false;
                                          break label212;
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
                                             break label212;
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
                  playerEntity = playerEntity2;
                  d = d2;
               }
            }
         }
      }

      return playerEntity;
   }

   public static int decryptInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 21664;
      if (INTEGER_ARRAY[n2] == null) {
         byte[] bs = new byte[]{
            (byte)((int)(l >>> 56)),
            (byte)((int)(l >>> 48)),
            (byte)((int)(l >>> 40)),
            (byte)((int)(l >>> 32)),
            (byte)((int)(l >>> 24)),
            (byte)((int)(l >>> 16)),
            (byte)((int)(l >>> 8)),
            (byte)((int)l)
         };
         long l2 = LONG_VALUE_ARRAY[n2];
         byte[] bs2 = new byte[]{
            (byte)((int)(l2 >>> 56)),
            (byte)((int)(l2 >>> 48)),
            (byte)((int)(l2 >>> 40)),
            (byte)((int)(l2 >>> 32)),
            (byte)((int)(l2 >>> 24)),
            (byte)((int)(l2 >>> 16)),
            (byte)((int)(l2 >>> 8)),
            (byte)((int)l2)
         };
         Long longValue = Thread.currentThread().threadId();
         Object[] objs = cipherCache.get(longValue);

         byte[] bs3;
         try {
            if (objs == null) {
               objs = new Object[]{Cipher.getInstance("DES/CBC/NoPadding"), SecretKeyFactory.getInstance("DES"), new IvParameterSpec(new byte[8])};
               cipherCache.put(longValue, objs);
            }

            DESKeySpec desKeySpec = new DESKeySpec(bs);
            SecretKey secretKey = ((SecretKeyFactory)objs[1]).generateSecret(desKeySpec);
            Cipher cipher = (Cipher)objs[0];
            cipher.init(2, secretKey, (IvParameterSpec)objs[2]);
            bs3 = cipher.doFinal(bs2);
         } catch (Exception exception) {
            throw new RuntimeException("dev/southside/Mq", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   public double getPredictedMotionDistance() {
      double d = Module.minecraftClient.player.getX() + (Module.minecraftClient.player.getX() - Module.minecraftClient.player.lastX) * 2.0;
      double d2 = Module.minecraftClient.player.getZ() + (Module.minecraftClient.player.getZ() - Module.minecraftClient.player.lastZ) * 2.0;
      float f = (float)(d - Module.minecraftClient.player.getX());
      float f2 = (float)(Module.minecraftClient.player.getY() - Module.minecraftClient.player.getY());
      float f3 = (float)(d2 - Module.minecraftClient.player.getZ());
      float f4 = f * f + f2 * f2 + f3 * f3;
      return (double)((float)Math.sqrt((double)f4));
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() != EventPhase.POST) {
         if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
            double d = 0.5;
            double d2 = 0.5;
            double d3 = d2 + (d - d2) * MathUtil.secureRandom.nextDouble();
            double d4 = 0.9;
            double d5 = 0.9;
            double d6 = d5 + (d4 - d5) * MathUtil.secureRandom.nextDouble();
            if (this.positiveTicksLeft <= 0) {
               this.resetTimerSpeed();
            } else {
               double d7 = (double)((float)this.positiveTicksLeft / this.positiveTicks.getValue().floatValue());
               float f;
               if (d7 < d3) {
                  f = this.positiveTimer.getValue().floatValue();
               } else if (d7 < d6) {
                  f = this.negativeTimer.getValue().floatValue();
               } else {
                  f = 1.0F;
               }

               float f2;
               if (f >= 0.0F) {
                  f2 = f;
               } else {
                  f2 = 1.0F + this.positiveTicks.getValue().floatValue() - (float)this.positiveTicksLeft;
               }

               float f3 = Math.max(f2, 0.0F);
               TimerSpeed.setSpeed(f3);
               this.positiveTicksLeft--;
            }
         }
      }
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.resetTimerSpeed();
      this.negativeTicksCount = 0;
      this.positiveTicksLeft = 0;
      this.knockbackIgnored = false;
      this.timerBoosted = false;
   }

   @Override
   public void onEnable$k() {
      this.resetTimerSpeed();
      this.negativeTicksCount = 0;
      this.positiveTicksLeft = 0;
      this.knockbackIgnored = false;
      this.timerBoosted = false;
   }

   public void resetTimerSpeed() {
      TimerSpeed.setSpeed(1.0F);
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         boolean flag;
         if (MovementUtil.client.player == null) {
            flag = false;
         } else if (MovementUtil.client.player.sidewaysSpeed == 0.0F && MovementUtil.client.player.forwardSpeed == 0.0F) {
            flag = false;
         } else {
            flag = true;
         }

         if (flag
            && !this.shouldPauseTimer()
            && ((double)Module.minecraftClient.renderTickCounter.tickTime > 50.0 || (double)Module.minecraftClient.renderTickCounter.tickTime < 50.0)
            && packetEvent.getDirection() == PacketDirection.RECEIVE
            && packetEvent.getPacket() instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
            && Module.minecraftClient.player.getId() == entityVelocityUpdateS2CPacket.getEntityId()
            && entityVelocityUpdateS2CPacket.getVelocityY() > 0.0
            && (entityVelocityUpdateS2CPacket.getVelocityX() != 0.0 || entityVelocityUpdateS2CPacket.getVelocityZ() != 0.0)) {
            this.timerBoosted = false;
            this.resetTimerSpeed();
         }

         if (packetEvent.isSend() && packetEvent.getPacket() instanceof PlayerInteractEntityC2SPacket playerInteractEntityC2SPacket) {
            if (playerInteractEntityC2SPacket.type != PlayerInteractEntityC2SPacket.ATTACK && this.positiveTicksLeft >= 1) {
               this.resetTimerSpeed();
               return;
            }

            this.knockbackIgnored = true;
            double d = (double)Module.minecraftClient.player.distanceTo(Module.minecraftClient.world.getEntityById(playerInteractEntityC2SPacket.entityId));
            this.negativeTicksCount++;
            boolean flag2;
            if (this.negativeTicksCount >= this.negativeTicks.getValue().intValue() && d > (double)this.range.getValue().floatValue()) {
               flag2 = true;
            } else {
               flag2 = false;
            }

            if (flag2 && this.knockbackIgnored) {
               this.knockbackIgnored = false;
               this.positiveTicksLeft = this.positiveTicks.getValue().intValue();
               this.timerBoosted = true;
               this.negativeTicksCount = 0;
            } else {
               this.resetTimerSpeed();
            }
         }
      }
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{-5997052311393087884L, -4111466825158488903L, 1800812856670466115L, 6203898246660141971L};
      INTEGER_ARRAY = new Integer[4];
   }
}
