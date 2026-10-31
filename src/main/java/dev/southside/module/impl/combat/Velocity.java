package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.config.Configurable;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.ItemUseEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.gui.render.Font;
import dev.southside.gui.render.FontRegistry;
import dev.southside.gui.render.NanoVGRenderer;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.ModuleManager;
import dev.southside.module.impl.client.Targets;
import dev.southside.module.impl.misc.AntiBot;
import dev.southside.module.impl.misc.AutoGApple;
import dev.southside.module.impl.misc.Teams;
import dev.southside.module.impl.movement.NoSlowTest;
import dev.southside.player.FakePlayerEntity;
import dev.southside.player.FriendManager;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.AttackCounter;
import dev.southside.util.ChatUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.RayBoxIntersection;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.MovementUtil;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import java.awt.Color;
import java.util.Objects;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Predicate;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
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
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.HandSwingC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import wtf.southside.OnlineUser;
import wtf.southside.UserUUIDList;

public class Velocity extends Module {
   public final BooleanSetting debug = new BooleanSetting("Debug", false);
   public final BooleanSetting debugFails = new BooleanSetting("Debug Fails", false);
   public final BooleanSetting delayHUD = new BooleanSetting("Delay HUD", false);
   public final BooleanSetting fireballCooldown = new BooleanSetting("Fireball Cooldown", true);
   public final BooleanSetting _19 = new BooleanSetting("1.9+", false);
   public final BooleanSetting testMode = new BooleanSetting("Test Mode", true);
   public final BooleanSetting delayTillGround = new BooleanSetting("Delay Till Ground", false);
   public final NumberSetting targetMotion = new NumberSetting("Target Motion", 0.15, 0.05, 20288, 6821, 10986, 0.5, 0.05);
   public final BooleanSetting multiTarget = new BooleanSetting("Multi Target", true);
   public final NumberSetting releaseDistance = new NumberSetting("Release Distance", 1.6, 0.1, 20288, 6821, 10986, 3.0, 0.1);
   public static boolean velocityHeld;
   public boolean syncCompleted;
   public int fireballCooldownTicks;
   public static int pendingAttackTicks;
   public Entity entity;
   public Vec3d vec3d = Vec3d.ZERO;
   public EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket = null;
   public static Configurable[] configurableArray = new Configurable[2];

   public static void renderDelayHud(NanoVGRenderer nanoVGRenderer, long l) {
      String str = "Delaying SPacket Ticks: " + 0;
      float textWidth = nanoVGRenderer.getTextWidth(l, str, 8.0F, FontRegistry.interRegular);
      float f = ((float)Module.minecraftClient.getWindow().getScaledWidth() - textWidth) / 2.0F;
      float f2 = (float)Module.minecraftClient.getWindow().getScaledHeight() / 2.0F + 50.0F;
      int rgb = Color.WHITE.getRGB();
      long l2 = 3853538482880L;
      Font interRegular = FontRegistry.interRegular;
      float f3 = 8.0F;
      int n = rgb;
      nanoVGRenderer.drawTextCenteredTop(l, str, f, f2, n, f3, interRegular);
   }

   public static Configurable[] getConfigurables() {
      return configurableArray;
   }

   @EventTarget
   @SneakyThrows
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.fireballCooldownTicks <= 0) {
         if (velocityHeld && OutboundPacketQueue.holding) {
            boolean flag;
            if (Module.minecraftClient.player == null) {
               flag = false;
            } else if (Module.minecraftClient.player.isUsingItem()) {
               flag = false;
            } else if (!Module.minecraftClient.player.isSprinting() || !Module.minecraftClient.player.isOnGround() && this.delayTillGround.getValue()) {
               flag = false;
            } else {
               flag = true;
            }

            if (flag) {
               Entity entity;
               label470:
               if (KillAura.entity != null) {
                  ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
                  Class<KillAura> clazz = KillAura.class;
                  ModuleManager moduleManager2 = moduleManager;
                  Class clazz2 = clazz;
                  if (!((KillAura)moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz2, var1x)).findFirst().orElseThrow())
                     .canAttackThroughRaycast(KillAura.entity)) {
                     Vec3d eyePos = BlockRaycastUtil.eyePos;
                     Vec3d vec3d = RayBoxIntersection.clampToBox(BlockRaycastUtil.eyePos, KillAura.entity.getBoundingBox());
                     Vec3d vec3d2 = eyePos;
                     Vec3d vec3d3 = vec3d2;
                     Vec3d vec3d4 = vec3d;
                     Vec3d vec3d5 = vec3d4.subtract(vec3d3);
                     double d = MathHelper.hypot(vec3d5.x, vec3d5.z);
                     float f = (float)(MathHelper.atan2(vec3d5.z, vec3d5.x) * (180.0 / Math.PI)) - 90.0F;
                     float f2 = (float)(-(MathHelper.atan2(vec3d5.y, d) * (180.0 / Math.PI)));
                     Rotation rotation = new Rotation(f, f2);
                     if (!this.canSeeThroughRaycast(rotation, KillAura.entity)) {
                        entity = null;
                        break label470;
                     }

                     RotationUtil.currentRotation = new Rotation(rotation.yaw, rotation.pitch, rotation.vec3d, rotation.vec3d2);
                  }

                  entity = KillAura.entity;
               } else {
                  entity = null;
               }

               if (entity != null
                  && RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), KillAura.entity.getBoundingBox())
                        .distanceTo(Module.minecraftClient.player.getEyePos())
                     <= this.releaseDistance.getValue().doubleValue()) {
                  if (this.testMode.getValue()) {
                     Predicate<Packet> packets = this::isHeldVelocityPacket;
                     Predicate predicate = packets;
                     boolean flag2 = false;
                     if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                        OutboundPacketQueue.releaseAll();
                     } else {
                        boolean flag3 = false;

                        while (true) {
                           LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
                           Packet packet;
                           synchronized (packetQueue) {
                              Object obj = OutboundPacketQueue.packetQueue.poll();
                              if (obj instanceof Packet packet2) {
                                 packet = packet2;
                              } else {
                                 if (obj instanceof Runnable runnable) {
                                    runnable.run();
                                    continue;
                                 }

                                 packet = null;
                              }

                              if (packet == null) {
                                 OutboundPacketQueue.flushRequested = 0;
                                 break;
                              }
                           }

                           if (packet instanceof KeepAliveC2SPacket) {
                              OutboundPacketQueue.flushRequested = -1;
                              if (flag3) {
                                 break;
                              }
                           } else {
                              if (flag2) {
                                 PacketEvent packetEvent = new PacketEvent(
                                    PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection()
                                 );
                                 Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                                 if (packetEvent.isCancelled()) {
                                    continue;
                                 }
                              }

                              FreecamBridge.onPacketReceived(packet);

                              try {
                                 packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                              } catch (Exception exception) {
                                 exception.printStackTrace();
                              }

                              if (predicate.test(packet)) {
                                 flag3 = true;
                              }
                           }
                        }
                     }
                  } else {
                     boolean flag4 = false;
                     long l = 109996422474422L;
                     boolean flag5 = false;

                     try {
                        if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                           OutboundPacketQueue.releaseAll();
                        } else {
                           while (true) {
                              LinkedBlockingQueue packetQueue2 = OutboundPacketQueue.packetQueue;
                              Packet packet3;
                              synchronized (packetQueue2) {
                                 Object obj2 = OutboundPacketQueue.packetQueue.poll();
                                 if (obj2 instanceof Packet packet4) {
                                    packet3 = packet4;
                                 } else {
                                    if (obj2 instanceof Runnable runnable2) {
                                       runnable2.run();
                                       continue;
                                    }

                                    packet3 = null;
                                 }

                                 if (packet3 == null) {
                                    OutboundPacketQueue.holding = false;
                                    OutboundPacketQueue.flushRequested = 0;
                                    break;
                                 }
                              }

                              if (!(packet3 instanceof KeepAliveC2SPacket)) {
                                 if (flag5) {
                                    PacketEvent packetEvent2 = new PacketEvent(
                                       PacketDirection.RECEIVE, packet3, OutboundPacketQueue.client.getNetworkHandler().getConnection()
                                    );
                                    Southside.INSTANCE.getEventBus().postCancellable(packetEvent2);
                                    if (packetEvent2.isCancelled()) {
                                       continue;
                                    }
                                 }

                                 FreecamBridge.onPacketReceived(packet3);

                                 try {
                                    packet3.apply(OutboundPacketQueue.client.getNetworkHandler());
                                 } catch (Exception exception2) {
                                    exception2.printStackTrace();
                                 }
                              }
                           }
                        }
                     } catch (Exception exception3) {
                     }
                  }

                  velocityHeld = false;
                  this.entityVelocityUpdateS2CPacket = null;
                  double d2 = new Vec3d(Module.minecraftClient.player.getVelocity().getX(), 0.0, Module.minecraftClient.player.getVelocity().getZ())
                     .length();
                  Velocity velocity = this;
                  double d3 = d2;
                  int n;
                  if (d2 < this.targetMotion.getValue().doubleValue()) {
                     n = -1;
                  } else {
                     int n2 = 0;

                     while (true) {
                        if (n2 >= 8) {
                           n = 8;
                           break;
                        }

                        d3 *= 0.6;
                        if (d3 < velocity.targetMotion.getValue().doubleValue()) {
                           n = n2;
                           break;
                        }

                        n2++;
                     }
                  }

                  pendingAttackTicks = n + 1;
                  if (this.debug.getValue()) {
                     String str = "Sync, ticks used: " + 0 + " calculated attacks: " + pendingAttackTicks + ".";
                     long l2 = 68720743407206L;
                     Object[] objs = new Object[0];
                     String str2 = str;
                     String str3 = str2;
                     Object[] objs2 = objs;
                     String str4 = str3;
                     Object[] objs3 = objs2;
                     TimerSpeed.getMarker();
                     if (str4 != null && MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                        ChatHud chatHud2 = chatHud;
                        String str5 = str4;
                        Object[] objs4 = objs3;
                        String str6 = str5;

                        for (Object obj3 : objs4) {
                           String str7;
                           String str8;
                           String str9;
                           if (obj3 != null) {
                              String str10 = "\\{}";
                              str9 = obj3.toString();
                              str8 = str10;
                              str7 = str6;
                           } else {
                              str9 = "null";
                              str8 = "\\{}";
                              str7 = str6;
                           }

                           str6 = str7.replaceFirst(str8, str9);
                        }

                        chatHud2.addMessage(mutableText.append(Text.literal(str6)));
                     }
                  }
               }
            }
         }

         if (pendingAttackTicks > 0) {
            pendingAttackTicks--;
            if (this._19.getValue()) {
               if (Module.minecraftClient.player.getAttackCooldownProgress(0.0F) < 1.0F) {
                  pendingAttackTicks = 1;
               } else {
                  PacketDispatcher.sendPacket(PlayerInteractEntityC2SPacket.attack(this.entity, false));
                  PacketDispatcher.sendPacket(new HandSwingC2SPacket(Hand.MAIN_HAND));
                  Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().multiply(0.6, 1.0, 0.6));
                  AttackCounter.instance.recordAttack();
                  KillAura.attackTimer.reset();
                  if (this.debug.getValue()) {
                     Object[] objs5 = new Object[]{68720743407206L, "1.9+ Reduced!", new Object[0]};
                     String str11 = "1.9+ Reduced!";
                     Object[] objs6 = (Object[])objs5[2];
                     Object[] objs7 = new Object[]{12982386259513L, str11, objs6};
                     String str12 = "1.9+ Reduced!";
                     Object[] objs8 = (Object[])objs7[2];
                     TimerSpeed.getMarker();
                     if (MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText2 = Text.empty().append(ChatUtil.chatPrefix);
                        Object[] objs9 = new Object[]{str12, 6303195427365L, objs8};
                        MutableText mutableText3 = mutableText2;
                        ChatHud chatHud4 = chatHud3;
                        String str13 = "1.9+ Reduced!";
                        Object[] objs10 = (Object[])objs9[2];
                        String str14 = str13;

                        for (Object obj4 : objs10) {
                           String str15;
                           String str16;
                           String str17;
                           if (obj4 != null) {
                              String str18 = "\\{}";
                              str17 = obj4.toString();
                              str16 = str18;
                              str15 = str14;
                           } else {
                              str17 = "null";
                              str16 = "\\{}";
                              str15 = str14;
                           }

                           str14 = str15.replaceFirst(str16, str17);
                        }

                        chatHud4.addMessage(mutableText3.append(Text.literal(str14)));
                     }
                  }

                  this.entity = null;
               }
            } else {
               new Object[]{null, 1}[0] = 128493432501044L;
               if (pendingAttackTicks == 0 && this.testMode.getValue() && !velocityHeld) {
                  if (this.debug.getValue()) {
                     Object[] objs11 = new Object[]{68720743407206L, "Hit complete.", new Object[0]};
                     String str19 = "Hit complete.";
                     Object[] objs12 = (Object[])objs11[2];
                     Object[] objs13 = new Object[]{12982386259513L, str19, objs12};
                     String str20 = "Hit complete.";
                     Object[] objs14 = (Object[])objs13[2];
                     TimerSpeed.getMarker();
                     if (MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText4 = Text.empty().append(ChatUtil.chatPrefix);
                        Object[] objs15 = new Object[]{str20, 6303195427365L, objs14};
                        MutableText mutableText5 = mutableText4;
                        ChatHud chatHud6 = chatHud5;
                        String str21 = "Hit complete.";
                        Object[] objs16 = (Object[])objs15[2];
                        String str22 = str21;

                        for (Object obj5 : objs16) {
                           String str23;
                           String str24;
                           String str25;
                           if (obj5 != null) {
                              String str26 = "\\{}";
                              str25 = obj5.toString();
                              str24 = str26;
                              str23 = str22;
                           } else {
                              str25 = "null";
                              str24 = "\\{}";
                              str23 = str22;
                           }

                           str22 = str23.replaceFirst(str24, str25);
                        }

                        chatHud6.addMessage(mutableText5.append(Text.literal(str22)));
                     }
                  }

                  boolean flag6 = false;
                  long l3 = 109996422474422L;
                  boolean flag7 = false;

                  try {
                     if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                        OutboundPacketQueue.releaseAll();
                     } else {
                        while (true) {
                           LinkedBlockingQueue packetQueue3 = OutboundPacketQueue.packetQueue;
                           Packet packet5;
                           synchronized (packetQueue3) {
                              Object obj6 = OutboundPacketQueue.packetQueue.poll();
                              if (obj6 instanceof Packet packet6) {
                                 packet5 = packet6;
                              } else {
                                 if (obj6 instanceof Runnable runnable3) {
                                    runnable3.run();
                                    continue;
                                 }

                                 packet5 = null;
                              }

                              if (packet5 == null) {
                                 OutboundPacketQueue.holding = false;
                                 OutboundPacketQueue.flushRequested = 0;
                                 break;
                              }
                           }

                           if (!(packet5 instanceof KeepAliveC2SPacket)) {
                              if (flag7) {
                                 PacketEvent packetEvent3 = new PacketEvent(
                                    PacketDirection.RECEIVE, packet5, OutboundPacketQueue.client.getNetworkHandler().getConnection()
                                 );
                                 Southside.INSTANCE.getEventBus().postCancellable(packetEvent3);
                                 if (packetEvent3.isCancelled()) {
                                    continue;
                                 }
                              }

                              FreecamBridge.onPacketReceived(packet5);

                              try {
                                 packet5.apply(OutboundPacketQueue.client.getNetworkHandler());
                              } catch (Exception exception4) {
                                 exception4.printStackTrace();
                              }
                           }
                        }
                     }
                  } catch (Exception exception5) {
                  }
               }

               if (this.entity == null) {
                  Entity entity2;
                  label332:
                  if (KillAura.entity != null) {
                     ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                     Class<KillAura> clazz3 = KillAura.class;
                     ModuleManager moduleManager4 = moduleManager3;
                     Class clazz4 = clazz3;
                     if (!((KillAura)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz4, var1x)).findFirst().orElseThrow())
                        .canAttackThroughRaycast(KillAura.entity)) {
                        Vec3d eyePos2 = BlockRaycastUtil.eyePos;
                        Vec3d vec3d6 = RayBoxIntersection.clampToBox(BlockRaycastUtil.eyePos, KillAura.entity.getBoundingBox());
                        Vec3d vec3d7 = eyePos2;
                        Vec3d vec3d8 = vec3d7;
                        Vec3d vec3d9 = vec3d6;
                        Vec3d vec3d10 = vec3d9.subtract(vec3d8);
                        double d4 = MathHelper.hypot(vec3d10.x, vec3d10.z);
                        float f3 = (float)(MathHelper.atan2(vec3d10.z, vec3d10.x) * (180.0 / Math.PI)) - 90.0F;
                        float f4 = (float)(-(MathHelper.atan2(vec3d10.y, d4) * (180.0 / Math.PI)));
                        Rotation rotation2 = new Rotation(f3, f4);
                        if (!this.canSeeThroughRaycast(rotation2, KillAura.entity)) {
                           entity2 = null;
                           break label332;
                        }

                        RotationUtil.currentRotation = new Rotation(rotation2.yaw, rotation2.pitch, rotation2.vec3d, rotation2.vec3d2);
                     }

                     entity2 = KillAura.entity;
                  } else {
                     entity2 = null;
                  }

                  this.entity = entity2;
               }

               if (this.entity != null) {
                  if (Module.minecraftClient.player.isSprinting()) {
                     PacketDispatcher.sendPacket(PlayerInteractEntityC2SPacket.attack(this.entity, Module.minecraftClient.player.isSneaking()));
                     Module.minecraftClient.player.setVelocity(Module.minecraftClient.player.getVelocity().multiply(0.6, 1.0, 0.6));
                     Module.minecraftClient.player.swingHand(Hand.MAIN_HAND);
                     AttackCounter.instance.recordAttack();
                     KillAura.attackTimer.reset();
                     KillAura.wasSprinting = Module.minecraftClient.player.lastSprinting;
                     if (this.debug.getValue()) {
                        Object[] objs17 = new Object[]{68720743407206L, "Reduce.", new Object[0]};
                        String str27 = "Reduce.";
                        Object[] objs18 = (Object[])objs17[2];
                        Object[] objs19 = new Object[]{12982386259513L, str27, objs18};
                        String str28 = "Reduce.";
                        Object[] objs20 = (Object[])objs19[2];
                        TimerSpeed.getMarker();
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText6 = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs21 = new Object[]{str28, 6303195427365L, objs20};
                           MutableText mutableText7 = mutableText6;
                           ChatHud chatHud8 = chatHud7;
                           String str29 = "Reduce.";
                           Object[] objs22 = (Object[])objs21[2];
                           String str30 = str29;

                           for (Object obj7 : objs22) {
                              String str31;
                              String str32;
                              String str33;
                              if (obj7 != null) {
                                 String str34 = "\\{}";
                                 str33 = obj7.toString();
                                 str32 = str34;
                                 str31 = str30;
                              } else {
                                 str33 = "null";
                                 str32 = "\\{}";
                                 str31 = str30;
                              }

                              str30 = str31.replaceFirst(str32, str33);
                           }

                           chatHud8.addMessage(mutableText7.append(Text.literal(str30)));
                        }
                     }
                  } else if (this.debugFails.getValue()) {
                     Object[] objs23 = new Object[]{110596345490130L, "not sprinting.", new Object[0]};
                     String str35 = "not sprinting.";
                     Object[] objs24 = (Object[])objs23[2];
                     TimerSpeed.getMarker();
                     if (MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud9 = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText8 = Text.empty().append(ChatUtil.chatPrefix);
                        Object[] objs25 = new Object[]{str35, 6303195427365L, objs24};
                        MutableText mutableText9 = mutableText8;
                        ChatHud chatHud10 = chatHud9;
                        String str36 = "not sprinting.";
                        Object[] objs26 = (Object[])objs25[2];
                        String str37 = str36;

                        for (Object obj8 : objs26) {
                           String str38;
                           String str39;
                           String str40;
                           if (obj8 != null) {
                              String str41 = "\\{}";
                              str40 = obj8.toString();
                              str39 = str41;
                              str38 = str37;
                           } else {
                              str40 = "null";
                              str39 = "\\{}";
                              str38 = str37;
                           }

                           str37 = str38.replaceFirst(str39, str40);
                        }

                        chatHud10.addMessage(mutableText9.append(Text.literal(str37).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                     }
                  }

                  this.entity = null;
               } else if (this.debugFails.getValue()) {
                  String str42 = "raytrace failed. dist: "
                     + RayBoxIntersection.clampToBox(BlockRaycastUtil.eyePos, KillAura.entity.getBoundingBox()).distanceTo(BlockRaycastUtil.eyePos);
                  long l4 = 110596345490130L;
                  Object[] objs27 = new Object[0];
                  String str43 = str42;
                  String str44 = str43;
                  Object[] objs28 = objs27;
                  TimerSpeed.getMarker();
                  if (str44 != null && MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud11 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText10 = Text.empty().append(ChatUtil.chatPrefix);
                     ChatHud chatHud12 = chatHud11;
                     String str45 = str44;
                     Object[] objs29 = objs28;
                     String str46 = str45;

                     for (Object obj9 : objs29) {
                        String str47;
                        String str48;
                        String str49;
                        if (obj9 != null) {
                           String str50 = "\\{}";
                           str49 = obj9.toString();
                           str48 = str50;
                           str47 = str46;
                        } else {
                           str49 = "null";
                           str48 = "\\{}";
                           str47 = str46;
                        }

                        str46 = str47.replaceFirst(str48, str49);
                     }

                     chatHud12.addMessage(mutableText10.append(Text.literal(str46).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                  }
               }

               this.syncCompleted = true;
            }
         }
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (this.delayHUD.getValue() && velocityHeld && OutboundPacketQueue.holding) {
         NanoVGRenderer instance = NanoVGRenderer.instance;
         instance.beginFrame(74081765030516L, true, var1x -> renderDelayHud(instance, var1x));
      }
   }

   public boolean canSeeThroughRaycast(Rotation rotation, Entity entity) {
      if (rotation != null && entity != null) {
         long l = 12426720327019L;
         double d = 3.0;
         float pitch = rotation.pitch;
         float yaw = rotation.yaw;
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
            Vec3d vec3d = Vec3d.fromPolar(pitch, yaw).normalize();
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
                     label171: {
                        while (true) {
                           if (d8 < d13) {
                              if (d8 < d18) {
                                 if (d8 > d25) {
                                    break;
                                 }

                                 n += b2;
                                 if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                    flag2 = true;
                                    break label171;
                                 }

                                 d8 += d20;
                              } else {
                                 if (d18 > d25) {
                                    break;
                                 }

                                 n3 += b6;
                                 if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                    flag2 = true;
                                    break label171;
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
                                 break label171;
                              }

                              d13 += d22;
                           } else {
                              if (d18 > d25) {
                                 break;
                              }

                              n3 += b6;
                              if (BlockRaycastUtil.canSeeBlock(world, vec3d2, vec3d3, new BlockPos(n, n2, n3), d3, entity3)) {
                                 flag2 = true;
                                 break label171;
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

         if (flag) {
            return true;
         }
      }

      return false;
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (Module.minecraftClient.currentScreen == null && (velocityHeld && OutboundPacketQueue.holding || pendingAttackTicks > 0)) {
         keyboardInputTickEvent.setModified(true);
         keyboardInputTickEvent.setForward(true);
         keyboardInputTickEvent.setRight(false);
         keyboardInputTickEvent.setLeft(false);
         keyboardInputTickEvent.setBackward(false);
         keyboardInputTickEvent.setSprint(true);
      }

      if (pendingAttackTicks > 0) {
         this.syncCompleted = false;
         keyboardInputTickEvent.setJump(false);
      }

      if (velocityHeld && OutboundPacketQueue.holding) {
         ModeSetting modeSetting = Criticals.modeSetting;
         (new Object[1])[0] = "Packet";
         ModeSetting modeSetting2 = modeSetting;
         String str = "Packet";
         if (modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str) && pendingAttackTicks <= 0 && MovementUtil.groundTicks <= 1) {
            ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
            Class<Criticals> clazz = Criticals.class;
            ModuleManager moduleManager2 = moduleManager;
            Class clazz2 = clazz;
            Class clazz3 = clazz2;
            if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()
               && KillAura.entity != null) {
               ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
               Class<KillAura> clazz4 = KillAura.class;
               ModuleManager moduleManager4 = moduleManager3;
               Class clazz5 = clazz4;
               if (((KillAura)moduleManager4.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz5, var1x)).findFirst().orElseThrow())
                  .canAttackThroughRaycast(KillAura.entity)) {
                  keyboardInputTickEvent.setJump(false);
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.saveSingleConfig();
   }

   @SneakyThrows
   @Override
   public void saveSingleConfig() {
      if (velocityHeld) {
         this.entity = null;
         if (!NoSlowTest.holding) {
            boolean flag = false;

            try {
               if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                  OutboundPacketQueue.releaseAll();
               } else {
                  while (true) {
                     LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
                     Packet packet;
                     synchronized (packetQueue) {
                        Object obj = OutboundPacketQueue.packetQueue.poll();
                        if (obj instanceof Packet packet2) {
                           packet = packet2;
                        } else {
                           if (obj instanceof Runnable runnable) {
                              runnable.run();
                              continue;
                           }

                           packet = null;
                        }

                        if (packet == null) {
                           OutboundPacketQueue.holding = false;
                           OutboundPacketQueue.flushRequested = 0;
                           break;
                        }
                     }

                     if (!(packet instanceof KeepAliveC2SPacket)) {
                        if (flag) {
                           PacketEvent packetEvent = new PacketEvent(PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection());
                           Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                           if (packetEvent.isCancelled()) {
                              continue;
                           }
                        }

                        FreecamBridge.onPacketReceived(packet);

                        try {
                           packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                        } catch (Exception exception) {
                           exception.printStackTrace();
                        }
                     }
                  }
               }
            } catch (Exception exception2) {
            }
         }

         velocityHeld = false;
         pendingAttackTicks = 0;
         this.syncCompleted = false;
         this.entityVelocityUpdateS2CPacket = null;
      }
   }

   @Override
   public void onEnable$k() {
      this.saveSingleConfig();
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
   }

   public Velocity() {
      super(Category.Combat, "Velocity", "Reduce KnockBack");
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.entity = null;
      this.fireballCooldownTicks = 0;
      velocityHeld = false;
      pendingAttackTicks = 0;
      this.syncCompleted = false;
      this.entityVelocityUpdateS2CPacket = null;
   }

   public boolean isHeldVelocityPacket(Packet packet) {
      return packet.equals(this.entityVelocityUpdateS2CPacket);
   }

   @EventTarget(
      priority = -200
   )
   public void onItemUse(ItemUseEvent itemUseEvent) {
      if (this.fireballCooldown.getValue()
         && !itemUseEvent.isCancelled()
         && Module.minecraftClient.player != null
         && (
            Module.minecraftClient.player.getOffHandStack().getItem().equals(Items.FIRE_CHARGE)
               || Module.minecraftClient.player.getMainHandStack().getItem().equals(Items.FIRE_CHARGE)
         )) {
         this.fireballCooldownTicks = 10;
      }
   }

   @EventTarget(
      priority = -200
   )
   @SneakyThrows
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player == null) {
         this.saveSingleConfig();
      } else if (this.fireballCooldownTicks > 0) {
         this.fireballCooldownTicks--;
         this.saveSingleConfig();
      } else {
         if (velocityHeld) {
            if (OutboundPacketQueue.holding) {
               if (KillAura.entity == null) {
                  this.saveSingleConfig();
                  if (this.debug.getValue()) {
                     Object[] objs = new Object[]{110596345490130L, "Reset, reason: aura no target.", new Object[0]};
                     String str = "Reset, reason: aura no target.";
                     Object[] objs2 = (Object[])objs[2];
                     TimerSpeed.getMarker();
                     if (MinecraftClient.getInstance().inGameHud != null) {
                        ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                        MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                        Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
                        MutableText mutableText2 = mutableText;
                        ChatHud chatHud2 = chatHud;
                        String str2 = "Reset, reason: aura no target.";
                        Object[] objs4 = (Object[])objs3[2];
                        String str3 = str2;

                        for (Object obj : objs4) {
                           String str4;
                           String str5;
                           String str6;
                           if (obj != null) {
                              String str7 = "\\{}";
                              str6 = obj.toString();
                              str5 = str7;
                              str4 = str3;
                           } else {
                              str6 = "null";
                              str5 = "\\{}";
                              str4 = str3;
                           }

                           str3 = str4.replaceFirst(str5, str6);
                        }

                        chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                     }
                  }

                  return;
               }

               boolean flag;
               if (Module.minecraftClient.player == null) {
                  flag = false;
               } else if (Module.minecraftClient.player.isUsingItem()) {
                  flag = false;
               } else if (!Module.minecraftClient.player.isSprinting() || !Module.minecraftClient.player.isOnGround() && this.delayTillGround.getValue()) {
                  flag = false;
               } else {
                  flag = true;
               }

               if (flag || this.multiTarget.getValue() && KillAura.targetList.size() > 1) {
                  boolean flag2;
                  label625: {
                     Velocity velocity = this;
                     if (KillAura.entity != null) {
                        for (Entity entity : Module.minecraftClient.world.getEntities()) {
                           if (entity instanceof PlayerEntity) {
                              PlayerEntity playerEntity = (PlayerEntity)entity;
                              Box box = entity.dimensions.getBoxAt(playerEntity.getPos());
                              Entity entity2 = entity;
                              boolean flag3 = true;
                              boolean flag4 = true;
                              boolean flag5;
                              if (entity2 instanceof LivingEntity livingEntity) {
                                 if (entity2 == MinecraftClient.getInstance().player) {
                                    flag5 = false;
                                 } else {
                                    boolean flag6;
                                    label566: {
                                       if (flag3) {
                                          Entity entity3 = entity2;
                                          boolean flag7;
                                          if (entity3 != null && !(entity3 instanceof FakePlayerEntity)) {
                                             Targets targets = Targets.targets;
                                             if (entity3 instanceof PlayerEntity) {
                                                flag7 = targets.players.getValue();
                                             } else if (entity3 instanceof MobEntity && !(entity3 instanceof VillagerEntity) && !(entity3 instanceof AnimalEntity)) {
                                                flag7 = targets.mobs.getValue();
                                             } else if (entity3 instanceof VillagerEntity) {
                                                flag7 = targets.villagers.getValue();
                                             } else if (entity3 instanceof AnimalEntity) {
                                                flag7 = targets.animals.getValue();
                                             } else {
                                                flag7 = false;
                                             }
                                          } else {
                                             flag7 = false;
                                          }

                                          if (!flag7) {
                                             flag6 = false;
                                             break label566;
                                          }
                                       }

                                       flag6 = true;
                                    }

                                    if (!flag6) {
                                       flag5 = false;
                                    } else if (!(entity2 instanceof PlayerEntity)) {
                                       flag5 = true;
                                    } else {
                                       label696: {
                                          if (flag4) {
                                             Entity entity4 = livingEntity;
                                             boolean flag8;
                                             if (!(entity4 instanceof PlayerEntity)) {
                                                flag8 = false;
                                             } else if (Module.minecraftClient.player == null) {
                                                flag8 = false;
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
                                                   flag8 = false;
                                                } else if (Teams.getColorMode() == Teams.TeamColorMode.COLOR) {
                                                   int teamColorValue = entity4.getTeamColorValue();
                                                   int teamColorValue2 = Module.minecraftClient.player.getTeamColorValue();
                                                   boolean flag9;
                                                   if (teamColorValue == teamColorValue2) {
                                                      flag9 = true;
                                                   } else {
                                                      flag9 = false;
                                                   }

                                                   flag8 = flag9;
                                                } else {
                                                   String scoreboardTeamName = Teams.getScoreboardTeamName(entity4);
                                                   String scoreboardTeamName2 = Teams.getScoreboardTeamName(Module.minecraftClient.player);
                                                   flag8 = Objects.equals(scoreboardTeamName, scoreboardTeamName2);
                                                }
                                             }

                                             if (flag8) {
                                                flag5 = false;
                                                break label696;
                                             }
                                          }

                                          for (OnlineUser onlineUser : UserUUIDList.copyOnWriteArraySet) {
                                             if (onlineUser.N().contains(entity2.getUuid().toString())) {
                                                flag5 = false;
                                                break label696;
                                             }
                                          }

                                          FriendManager friendManager = Southside.INSTANCE.getFriendManager();
                                          String string = livingEntity.getName().getString();
                                          FriendManager friendManager2 = friendManager;
                                          String str8 = string;
                                          if (friendManager2.friends.contains(str8)) {
                                             flag5 = false;
                                          } else {
                                             Entity entity5 = livingEntity;
                                             ModuleManager moduleManager3 = Southside.INSTANCE.getModuleManager();
                                             Class<AntiBot> clazz4 = AntiBot.class;
                                             ModuleManager moduleManager4 = moduleManager3;
                                             Class clazz5 = clazz4;
                                             Class clazz6 = clazz5;
                                             boolean flag10;
                                             if (!moduleManager4.modules
                                                .stream()
                                                .filter(var1x -> ModuleManager.isInstanceOfClass(clazz6, var1x))
                                                .findFirst()
                                                .orElseThrow()
                                                .isEnabled()) {
                                                flag10 = false;
                                             } else if (entity5 instanceof PlayerEntity playerEntity2) {
                                                if (playerEntity2.getGameProfile().getName().isEmpty() && AntiBot.booleanSetting.getValue()) {
                                                   flag10 = true;
                                                } else {
                                                   label716: {
                                                      if (AntiBot.checkLatestBot.getValue()) {
                                                         if (AntiBot.latestBotList.contains(entity5)) {
                                                            flag10 = false;
                                                            break label716;
                                                         }

                                                         boolean flag11 = true;

                                                         for (ItemStack itemStack : playerEntity2.getInventory().armor) {
                                                            if (!itemStack.isEmpty()) {
                                                               flag11 = false;
                                                               break;
                                                            }
                                                         }

                                                         boolean flag12;
                                                         if (playerEntity2.getMainHandStack().isEmpty() && playerEntity2.getOffHandStack().isEmpty()) {
                                                            flag12 = true;
                                                         } else {
                                                            flag12 = false;
                                                         }

                                                         if (flag11 && flag12) {
                                                            float f = Math.abs(MathHelper.wrapDegrees(playerEntity2.getYaw()));
                                                            boolean flag13;
                                                            if (!(f <= 0.0F)
                                                               && !(Math.abs(f - 90.0F) <= 0.0F)
                                                               && !(Math.abs(f - 180.0F) <= 0.0F)) {
                                                               flag13 = false;
                                                            } else {
                                                               flag13 = true;
                                                            }

                                                            if (flag13) {
                                                               flag10 = true;
                                                               break label716;
                                                            }

                                                            AntiBot.latestBotList.add(entity5);
                                                         }
                                                      }

                                                      if (playerEntity2.isAlive() && !playerEntity2.isInvisible() && playerEntity2.getHealth() != 0.0F) {
                                                         flag10 = false;
                                                      } else {
                                                         flag10 = true;
                                                      }
                                                   }
                                                }
                                             } else {
                                                flag10 = true;
                                             }

                                             boolean flag14;
                                             if (!flag10) {
                                                flag14 = true;
                                             } else {
                                                flag14 = false;
                                             }

                                             flag5 = flag14;
                                          }
                                       }
                                    }
                                 }
                              } else {
                                 flag5 = false;
                              }

                              if (flag5
                                 && RayBoxIntersection.clampToBox(Module.minecraftClient.player.getEyePos(), box)
                                       .distanceTo(Module.minecraftClient.player.getEyePos())
                                    <= velocity.releaseDistance.getValue().doubleValue()) {
                                 Vec3d vec3d = RayBoxIntersection.clampToBox(BlockRaycastUtil.eyePos, box);
                                 Vec3d vec3d2 = vec3d;
                                 MinecraftClient minecraftClient = MinecraftClient.getInstance();
                                 ClientPlayerEntity player = minecraftClient.player;
                                 Rotation rotation;
                                 if (player == null) {
                                    rotation = new Rotation(0.0F, 0.0F);
                                 } else {
                                    Vec3d vec3d3 = new Vec3d(player.getX(), player.getEyeY(), player.getZ());
                                    Vec3d vec3d4 = vec3d3;
                                    Vec3d vec3d5 = vec3d2;
                                    Vec3d vec3d6 = vec3d5.subtract(vec3d4);
                                    double d = MathHelper.hypot(vec3d6.x, vec3d6.z);
                                    float f2 = (float)(MathHelper.atan2(vec3d6.z, vec3d6.x) * (180.0 / Math.PI)) - 90.0F;
                                    float f3 = (float)(-(MathHelper.atan2(vec3d6.y, d) * (180.0 / Math.PI)));
                                    rotation = new Rotation(f2, f3);
                                 }

                                 double d2 = 3.0;
                                 float pitch = rotation.pitch;
                                 float yaw = rotation.yaw;
                                 Box box2 = box;
                                 BlockRaycastUtil.getAnchorMarker();
                                 boolean flag15;
                                 if (box2 == null) {
                                    flag15 = false;
                                 } else {
                                    Vec3d eyePos = BlockRaycastUtil.eyePos;
                                    ClientWorld clientWorld = MinecraftClient.getInstance().world;
                                    Vec3d vec3d7 = Vec3d.fromPolar(pitch, yaw).normalize();
                                    if (vec3d7.lengthSquared() < 1.0E-12) {
                                       flag15 = false;
                                    } else {
                                       double d3 = BlockRaycastUtil.rayIntersectsBox(eyePos, vec3d7, box2);
                                       if (Double.isFinite(d3) && !(d3 < 0.0) && !(d3 > d2)) {
                                          ClientPlayerEntity player2 = BlockRaycastUtil.minecraftClient.player;
                                          World world = clientWorld;
                                          Vec3d vec3d8 = eyePos;
                                          Vec3d vec3d9 = vec3d7;
                                          double d4 = d3;
                                          Entity entity6 = player2;
                                          BlockRaycastUtil.getAnchorMarker();
                                          int n = MathHelper.floor(vec3d8.x);
                                          int n2 = MathHelper.floor(vec3d8.y);
                                          int n3 = MathHelper.floor(vec3d8.z);
                                          byte b;
                                          if (vec3d9.x > 0.0) {
                                             b = 1;
                                          } else if (vec3d9.x < 0.0) {
                                             b = -1;
                                          } else {
                                             b = 0;
                                          }

                                          byte b2 = b;
                                          byte b3;
                                          if (vec3d9.y > 0.0) {
                                             b3 = 1;
                                          } else if (vec3d9.y < 0.0) {
                                             b3 = -1;
                                          } else {
                                             b3 = 0;
                                          }

                                          byte b4 = b3;
                                          byte b5;
                                          if (vec3d9.z > 0.0) {
                                             b5 = 1;
                                          } else if (vec3d9.z < 0.0) {
                                             b5 = -1;
                                          } else {
                                             b5 = 0;
                                          }

                                          byte b6 = b5;
                                          double d5 = vec3d9.x;
                                          double d6 = vec3d8.x;
                                          double d7;
                                          if (b == 0) {
                                             d7 = Double.POSITIVE_INFINITY;
                                          } else {
                                             double d8;
                                             if (b > 0) {
                                                d8 = (double)(n + 1);
                                             } else {
                                                d8 = (double)n;
                                             }

                                             d7 = (d8 - d6) / d5;
                                          }

                                          double d9 = d7;
                                          double d10 = vec3d9.y;
                                          double d11 = vec3d8.y;
                                          double d12;
                                          if (b3 == 0) {
                                             d12 = Double.POSITIVE_INFINITY;
                                          } else {
                                             double d13;
                                             if (b3 > 0) {
                                                d13 = (double)(n2 + 1);
                                             } else {
                                                d13 = (double)n2;
                                             }

                                             d12 = (d13 - d11) / d10;
                                          }

                                          double d14 = d12;
                                          double d15 = vec3d9.z;
                                          double d16 = vec3d8.z;
                                          double d17;
                                          if (b5 == 0) {
                                             d17 = Double.POSITIVE_INFINITY;
                                          } else {
                                             double d18;
                                             if (b5 > 0) {
                                                d18 = (double)(n3 + 1);
                                             } else {
                                                d18 = (double)n3;
                                             }

                                             d17 = (d18 - d16) / d15;
                                          }

                                          double d19 = d17;
                                          double d20;
                                          if (b != 0) {
                                             d20 = 1.0 / Math.abs(vec3d9.x);
                                          } else {
                                             d20 = Double.POSITIVE_INFINITY;
                                          }

                                          double d21 = d20;
                                          double d22;
                                          if (b3 != 0) {
                                             d22 = 1.0 / Math.abs(vec3d9.y);
                                          } else {
                                             d22 = Double.POSITIVE_INFINITY;
                                          }

                                          double d23 = d22;
                                          double d24;
                                          if (b5 != 0) {
                                             d24 = 1.0 / Math.abs(vec3d9.z);
                                          } else {
                                             d24 = Double.POSITIVE_INFINITY;
                                          }

                                          double d25 = d24;
                                          double d26 = Math.min(d3, d2);
                                          boolean flag16;
                                          if (BlockRaycastUtil.canSeeBlock(world, vec3d8, vec3d9, new BlockPos(n, n2, n3), d3, entity6)) {
                                             flag16 = true;
                                          } else {
                                             label700: {
                                                while (true) {
                                                   if (d9 < d14) {
                                                      if (d9 < d19) {
                                                         if (d9 > d26) {
                                                            break;
                                                         }

                                                         n += b2;
                                                         if (BlockRaycastUtil.canSeeBlock(
                                                            world, vec3d8, vec3d9, new BlockPos(n, n2, n3), d4, entity6
                                                         )) {
                                                            flag16 = true;
                                                            break label700;
                                                         }

                                                         d9 += d21;
                                                      } else {
                                                         if (d19 > d26) {
                                                            break;
                                                         }

                                                         n3 += b6;
                                                         if (BlockRaycastUtil.canSeeBlock(
                                                            world, vec3d8, vec3d9, new BlockPos(n, n2, n3), d4, entity6
                                                         )) {
                                                            flag16 = true;
                                                            break label700;
                                                         }

                                                         d19 += d25;
                                                      }
                                                   } else if (d14 < d19) {
                                                      if (d14 > d26) {
                                                         break;
                                                      }

                                                      n2 += b4;
                                                      if (BlockRaycastUtil.canSeeBlock(world, vec3d8, vec3d9, new BlockPos(n, n2, n3), d4, entity6)
                                                         )
                                                       {
                                                         flag16 = true;
                                                         break label700;
                                                      }

                                                      d14 += d23;
                                                   } else {
                                                      if (d19 > d26) {
                                                         break;
                                                      }

                                                      n3 += b6;
                                                      if (BlockRaycastUtil.canSeeBlock(world, vec3d8, vec3d9, new BlockPos(n, n2, n3), d4, entity6)
                                                         )
                                                       {
                                                         flag16 = true;
                                                         break label700;
                                                      }

                                                      d19 += d25;
                                                   }
                                                }

                                                flag16 = false;
                                             }
                                          }

                                          if (flag16) {
                                             flag15 = false;
                                          } else {
                                             flag15 = true;
                                          }
                                       } else {
                                          flag15 = false;
                                       }
                                    }
                                 }

                                 if (flag15) {
                                    KillAura.targetList.add(entity);
                                    KillAura.entity = entity;
                                    Rotation rotation2 = rotation;
                                    RotationUtil.rotationCandidates.add(new Pair<>(rotation2, 2));
                                    flag2 = true;
                                    break label625;
                                 }
                              }
                           }
                        }
                     }

                     flag2 = false;
                  }

                  if (flag2) {
                     if (this.testMode.getValue()) {
                        Predicate<Packet> packets = Objects::isNull;
                        Predicate predicate = packets;
                        boolean flag17 = false;
                        if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                           OutboundPacketQueue.releaseAll();
                        } else {
                           boolean flag18 = false;

                           while (true) {
                              LinkedBlockingQueue packetQueue = OutboundPacketQueue.packetQueue;
                              Packet packet;
                              synchronized (packetQueue) {
                                 Object obj2 = OutboundPacketQueue.packetQueue.poll();
                                 if (obj2 instanceof Packet packet2) {
                                    packet = packet2;
                                 } else {
                                    if (obj2 instanceof Runnable runnable) {
                                       runnable.run();
                                       continue;
                                    }

                                    packet = null;
                                 }

                                 if (packet == null) {
                                    OutboundPacketQueue.flushRequested = 0;
                                    break;
                                 }
                              }

                              if (packet instanceof KeepAliveC2SPacket) {
                                 OutboundPacketQueue.flushRequested = -1;
                                 if (flag18) {
                                    break;
                                 }
                              } else {
                                 if (flag17) {
                                    PacketEvent packetEvent = new PacketEvent(
                                       PacketDirection.RECEIVE, packet, OutboundPacketQueue.client.getNetworkHandler().getConnection()
                                    );
                                    Southside.INSTANCE.getEventBus().postCancellable(packetEvent);
                                    if (packetEvent.isCancelled()) {
                                       continue;
                                    }
                                 }

                                 FreecamBridge.onPacketReceived(packet);

                                 try {
                                    packet.apply(OutboundPacketQueue.client.getNetworkHandler());
                                 } catch (Exception exception) {
                                    exception.printStackTrace();
                                 }

                                 if (predicate.test(packet)) {
                                    flag18 = true;
                                 }
                              }
                           }
                        }
                     } else {
                        boolean flag19 = false;
                        long l = 109996422474422L;
                        boolean flag20 = false;

                        try {
                           if (OutboundPacketQueue.client.getNetworkHandler() == null) {
                              OutboundPacketQueue.releaseAll();
                           } else {
                              while (true) {
                                 LinkedBlockingQueue packetQueue2 = OutboundPacketQueue.packetQueue;
                                 Packet packet3;
                                 synchronized (packetQueue2) {
                                    Object obj3 = OutboundPacketQueue.packetQueue.poll();
                                    if (obj3 instanceof Packet packet4) {
                                       packet3 = packet4;
                                    } else {
                                       if (obj3 instanceof Runnable runnable2) {
                                          runnable2.run();
                                          continue;
                                       }

                                       packet3 = null;
                                    }

                                    if (packet3 == null) {
                                       OutboundPacketQueue.holding = false;
                                       OutboundPacketQueue.flushRequested = 0;
                                       break;
                                    }
                                 }

                                 if (!(packet3 instanceof KeepAliveC2SPacket)) {
                                    if (flag20) {
                                       PacketEvent packetEvent2 = new PacketEvent(
                                          PacketDirection.RECEIVE, packet3, OutboundPacketQueue.client.getNetworkHandler().getConnection()
                                       );
                                       Southside.INSTANCE.getEventBus().postCancellable(packetEvent2);
                                       if (packetEvent2.isCancelled()) {
                                          continue;
                                       }
                                    }

                                    FreecamBridge.onPacketReceived(packet3);

                                    try {
                                       packet3.apply(OutboundPacketQueue.client.getNetworkHandler());
                                    } catch (Exception exception2) {
                                       exception2.printStackTrace();
                                    }
                                 }
                              }
                           }
                        } catch (Exception exception3) {
                        }
                     }

                     velocityHeld = false;
                     this.entityVelocityUpdateS2CPacket = null;
                     double d27 = new Vec3d(Module.minecraftClient.player.getVelocity().getX(), 0.0, Module.minecraftClient.player.getVelocity().getZ())
                        .length();
                     Velocity velocity2 = this;
                     double d28 = d27;
                     int n4;
                     if (d27 < this.targetMotion.getValue().doubleValue()) {
                        n4 = -1;
                     } else {
                        int n5 = 0;

                        while (true) {
                           if (n5 >= 8) {
                              n4 = 8;
                              break;
                           }

                           d28 *= 0.6;
                           if (d28 < velocity2.targetMotion.getValue().doubleValue()) {
                              n4 = n5;
                              break;
                           }

                           n5++;
                        }
                     }

                     pendingAttackTicks = n4 + 1;
                     if (this.debug.getValue()) {
                        String str9 = "Sync, ticks used: " + 0 + " calculated attacks: " + pendingAttackTicks + ".";
                        long l2 = 68720743407206L;
                        Object[] objs5 = new Object[0];
                        String str10 = str9;
                        String str11 = str10;
                        Object[] objs6 = objs5;
                        String str12 = str11;
                        Object[] objs7 = objs6;
                        TimerSpeed.getMarker();
                        if (str12 != null && MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                           ChatHud chatHud4 = chatHud3;
                           String str13 = str12;
                           Object[] objs8 = objs7;
                           String str14 = str13;

                           for (Object obj4 : objs8) {
                              String str15;
                              String str16;
                              String str17;
                              if (obj4 != null) {
                                 String str18 = "\\{}";
                                 str17 = obj4.toString();
                                 str16 = str18;
                                 str15 = str14;
                              } else {
                                 str17 = "null";
                                 str16 = "\\{}";
                                 str15 = str14;
                              }

                              str14 = str15.replaceFirst(str16, str17);
                           }

                           chatHud4.addMessage(mutableText3.append(Text.literal(str14)));
                        }
                     }
                  }
               }
            } else {
               this.saveSingleConfig();
               if (this.debug.getValue()) {
                  Object[] objs9 = new Object[]{110596345490130L, "Reset, reason: not desyncing.", new Object[0]};
                  String str19 = "Reset, reason: not desyncing.";
                  Object[] objs10 = (Object[])objs9[2];
                  TimerSpeed.getMarker();
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText4 = Text.empty().append(ChatUtil.chatPrefix);
                     Object[] objs11 = new Object[]{str19, 6303195427365L, objs10};
                     MutableText mutableText5 = mutableText4;
                     ChatHud chatHud6 = chatHud5;
                     String str20 = "Reset, reason: not desyncing.";
                     Object[] objs12 = (Object[])objs11[2];
                     String str21 = str20;

                     for (Object obj5 : objs12) {
                        String str22;
                        String str23;
                        String str24;
                        if (obj5 != null) {
                           String str25 = "\\{}";
                           str24 = obj5.toString();
                           str23 = str25;
                           str22 = str21;
                        } else {
                           str24 = "null";
                           str23 = "\\{}";
                           str22 = str21;
                        }

                        str21 = str22.replaceFirst(str23, str24);
                     }

                     chatHud6.addMessage(mutableText5.append(Text.literal(str21).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                  }
               }
            }
         }

         if (velocityHeld && pendingAttackTicks > 0) {
            Module.minecraftClient.options.sprintKey.setPressed(true);
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      boolean flag;
      if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
         flag = false;
      } else {
         flag = true;
      }

      if (!flag) {
         if (!packetEvent.getDirection().equals(PacketDirection.SEND)) {
            Packet packet = packetEvent.getPacket();
            if (packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
               && entityVelocityUpdateS2CPacket.getEntityId() == Module.minecraftClient.player.getId()
               && this.fireballCooldownTicks <= 0) {
               EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket2 = entityVelocityUpdateS2CPacket;
               ModuleManager moduleManager = Southside.INSTANCE.getModuleManager();
               Class<KillAura> clazz = KillAura.class;
               ModuleManager moduleManager2 = moduleManager;
               Class clazz2 = clazz;
               Class clazz3 = clazz2;
               boolean flag2;
               if (moduleManager2.modules.stream().filter(var1x -> ModuleManager.isInstanceOfClass(clazz3, var1x)).findFirst().orElseThrow().isEnabled()
                  && !AutoGApple.appleUsed
                  && new Vec3d(entityVelocityUpdateS2CPacket2.getVelocityX(), 0.0, entityVelocityUpdateS2CPacket2.getVelocityZ()).length() >= this.targetMotion.asDouble()) {
                  flag2 = true;
               } else {
                  flag2 = false;
               }

               if (flag2 && !NoSlowTest.holding) {
                  velocityHeld = true;
                  this.entityVelocityUpdateS2CPacket = entityVelocityUpdateS2CPacket;
                  this.vec3d = new Vec3d(entityVelocityUpdateS2CPacket.getVelocityX(), entityVelocityUpdateS2CPacket.getVelocityY(), entityVelocityUpdateS2CPacket.getVelocityZ());
                  if (!OutboundPacketQueue.holding) {
                     OutboundPacketQueue.startHolding();
                  }
               }
            }

            if (packet instanceof PlayerPositionLookS2CPacket && velocityHeld) {
               if (this.debug.getValue()) {
                  Object[] objs = new Object[]{83476882149184L, "Flag Detected", new Object[0]};
                  String str = "Flag Detected";
                  Object[] objs2 = (Object[])objs[2];
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                     Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
                     MutableText mutableText2 = mutableText;
                     ChatHud chatHud2 = chatHud;
                     String str2 = "Flag Detected";
                     Object[] objs4 = (Object[])objs3[2];
                     String str3 = str2;

                     for (Object obj : objs4) {
                        String str4;
                        String str5;
                        String str6;
                        if (obj != null) {
                           String str7 = "\\{}";
                           str6 = obj.toString();
                           str5 = str7;
                           str4 = str3;
                        } else {
                           str6 = "null";
                           str5 = "\\{}";
                           str4 = str3;
                        }

                        str3 = str4.replaceFirst(str5, str6);
                     }

                     chatHud2.addMessage(mutableText2.append(Text.literal(str3).setStyle(Style.EMPTY.withColor(Formatting.RED))));
                  }
               }

               this.fireballCooldownTicks = 2;
            }
         }
      }
   }
}
