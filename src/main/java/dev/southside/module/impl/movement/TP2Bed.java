package dev.southside.module.impl.movement;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ChatUtil;
import dev.southside.util.misc.TimerSpeed;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.network.PacketWrapper;
import dev.southside.util.world.BlockEntityIterator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESKeySpec;
import javax.crypto.spec.IvParameterSpec;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.TeleportConfirmC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket.PositionAndOnGround;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class TP2Bed extends Module {
   public final NumberSetting searchRadius;
   public final BooleanSetting autoDisable;
   public final BooleanSetting debug;
   public final LinkedBlockingQueue<Packet<?>> linkedBlockingQueue;
   public boolean spectating;
   public boolean teleported;
   public int graceTicks;
   public double targetX;
   public double targetY;
   public double targetZ;
   public static long[] LONG_VALUE_ARRAY;
   public static Integer[] INTEGER_ARRAY;
   public static Map<Object, Object[]> cipherCache;

   @Override
   public void onDisable() {
      this.flushQueuedPackets();
      this.aiw$p();
   }

   public BlockPos resolveBedHead(BlockPos blockPos, BlockState blockState) {
      Direction direction = blockState.get(BedBlock.FACING);
      BedPart bedPart = blockState.get(BedBlock.PART);
      BlockPos blockPos2;
      if (bedPart == BedPart.HEAD) {
         blockPos2 = blockPos.toImmutable();
      } else {
         blockPos2 = blockPos.offset(direction).toImmutable();
      }

      return blockPos2;
   }

   public BlockPos findNearestBed() {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         Vec3d pos = Module.minecraftClient.player.getPos();
         double d = Math.pow(this.searchRadius.getValue().doubleValue(), 2.0);
         BlockPos blockPos = null;
         double d2 = Double.MAX_VALUE;
         BlockEntityIterator blockEntityIterator = new BlockEntityIterator();

         while (blockEntityIterator.hasNext()) {
            BlockEntity blockEntity = blockEntityIterator.next();
            if (blockEntity instanceof BedBlockEntity) {
               BlockState blockState = Module.minecraftClient.world.getBlockState(blockEntity.getPos());
               if (blockState.getBlock() instanceof BedBlock) {
                  BlockPos blockPos2 = this.resolveBedHead(blockEntity.getPos(), blockState);
                  if (blockPos2 != null) {
                     double d3 = pos.squaredDistanceTo(Vec3d.ofCenter(blockPos2));
                     if (d3 < d && d3 < d2) {
                        d2 = d3;
                        blockPos = blockPos2;
                     }
                  }
               }
            }
         }

         return blockPos;
      } else {
         return null;
      }
   }

   public void flushQueuedPackets() {
      NoSlowTest.getRotationContext();

      while (!this.linkedBlockingQueue.isEmpty()) {
         Packet packet = this.linkedBlockingQueue.poll();
         if (packet != null) {
            long l = 85993646605273L;
            if (!OutboundPacketQueue.queuePacket(packet)) {
               l = 115328172255629L;
               PacketDispatcher.sendOrQueuePacket(packet);
            }
         }
      }
   }

   static {
      clinit$body();
   }

   public void aiw$p() {
      this.spectating = false;
      this.teleported = false;
      this.graceTicks = 0;
   }

   public TP2Bed(long l) {
      super(Category.Movement, "TP2Bed", "旁观结束后TP到最近的床");
      l = 104474519601421L ^ l;
      this.searchRadius = new NumberSetting(
         "Search Radius",
         decodeInt(19795, 3235189602834406002L ^ l),
         decodeInt(12727, 7283105886649001617L ^ l),
         decodeInt(32572, 6025269678361569305L ^ l),
         1
      );
      this.autoDisable = new BooleanSetting("Auto Disable", true);
      this.debug = new BooleanSetting("Debug", false);
      this.linkedBlockingQueue = new LinkedBlockingQueue<>();
      this.spectating = false;
      this.teleported = false;
      this.graceTicks = 0;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.linkedBlockingQueue.clear();
      this.aiw$p();
   }

   public void disableModule() {
      this.setEnabledSilently(false);
   }

   public void teleportToBed() {
      if (!this.teleported) {
         BlockPos nearestBed = this.findNearestBed();
         if (nearestBed == null) {
            Object[] objs = new Object[]{83476882149184L, "§c[TP2Bed] 未找到床", new Object[0]};
            String str = "§c[TP2Bed] 未找到床";
            Object[] objs2 = (Object[])objs[2];
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
               Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
               MutableText mutableText2 = mutableText;
               ChatHud chatHud2 = chatHud;
               String str2 = "§c[TP2Bed] 未找到床";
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

            this.spectating = false;
         } else {
            this.targetX = (double)nearestBed.getX() + 0.5;
            this.targetY = (double)nearestBed.getY() + 1.0;
            this.targetZ = (double)nearestBed.getZ() + 0.5;
            PositionAndOnGround positionAndOnGround = new PositionAndOnGround(this.targetX, this.targetY, this.targetZ, true, false);
            if (PacketDispatcher.client.getNetworkHandler() != null) {
               PacketDispatcher.client.getNetworkHandler().getConnection().send(positionAndOnGround, null);
               Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(positionAndOnGround));
            }

            Module.minecraftClient.player.setPosition(this.targetX, this.targetY, this.targetZ);
            Module.minecraftClient.player.setVelocity(0.0, 0.0, 0.0);
            this.teleported = true;
            this.graceTicks = 5;
            int x = nearestBed.getX();
            int n = nearestBed.getY() + 1;
            int z = nearestBed.getZ();
            int n2 = n;
            int n3 = x;
            String str8 = "§a[TP2Bed] 已传送到床 (" + n3 + ", " + n2 + ", " + z + ")";
            long l = 68720743407206L;
            Object[] objs5 = new Object[0];
            String str9 = str8;
            String str10 = str9;
            Object[] objs6 = objs5;
            String str11 = str10;
            Object[] objs7 = objs6;
            TimerSpeed.getMarker();
            if (str11 != null && MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
               ChatHud chatHud4 = chatHud3;
               String str12 = str11;
               Object[] objs8 = objs7;
               String str13 = str12;

               for (Object obj2 : objs8) {
                  String str14;
                  String str15;
                  String str16;
                  if (obj2 != null) {
                     String str17 = "\\{}";
                     str16 = obj2.toString();
                     str15 = str17;
                     str14 = str13;
                  } else {
                     str16 = "null";
                     str15 = "\\{}";
                     str14 = str13;
                  }

                  str13 = str14.replaceFirst(str15, str16);
               }

               chatHud4.addMessage(mutableText3.append(Text.literal(str13)));
            }
         }
      }
   }

   public static int decodeInt(int n, long l) {
      int n2 = n ^ (int)(l & 32767L) ^ 15289;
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
            throw new RuntimeException("dev/southside/Mm", exception);
         }

         int n3 = (bs3[4] & 255) << 24 | (bs3[5] & 255) << 16 | (bs3[6] & 255) << 8 | bs3[7] & 255;
         INTEGER_ARRAY[n2] = n3;
      }

      return INTEGER_ARRAY[n2];
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (Module.minecraftClient.player != null && Module.minecraftClient.world != null) {
         if (packetEvent.getDirection() == PacketDirection.RECEIVE) {
            if (Module.minecraftClient.player.age >= 20) {
               Packet packet = packetEvent.getPacket();
               if (packet instanceof PlayerPositionLookS2CPacket playerPositionLookS2CPacket) {
                  if (this.teleported && this.graceTicks > 0) {
                     packetEvent.setCancelled(true);
                     TeleportConfirmC2SPacket teleportConfirmC2SPacket = new TeleportConfirmC2SPacket(playerPositionLookS2CPacket.teleportId());
                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(teleportConfirmC2SPacket, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(teleportConfirmC2SPacket));
                     }

                     PositionAndOnGround positionAndOnGround = new PositionAndOnGround(this.targetX, this.targetY, this.targetZ, true, false);
                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(positionAndOnGround, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(positionAndOnGround));
                     }

                     Module.minecraftClient.player.setPosition(this.targetX, this.targetY, this.targetZ);
                     Module.minecraftClient.player.setVelocity(0.0, 0.0, 0.0);
                     if (this.debug.getValue()) {
                        Object[] objs = new Object[]{68720743407206L, "§7[TP2Bed] Grace中拦截Position包", new Object[0]};
                        String str = "§7[TP2Bed] Grace中拦截Position包";
                        Object[] objs2 = (Object[])objs[2];
                        Object[] objs3 = new Object[]{12982386259513L, str, objs2};
                        String str2 = "§7[TP2Bed] Grace中拦截Position包";
                        Object[] objs4 = (Object[])objs3[2];
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
                           MutableText mutableText2 = mutableText;
                           ChatHud chatHud2 = chatHud;
                           String str3 = "§7[TP2Bed] Grace中拦截Position包";
                           Object[] objs6 = (Object[])objs5[2];
                           String str4 = str3;

                           for (Object obj : objs6) {
                              String str5;
                              String str6;
                              String str7;
                              if (obj != null) {
                                 String str8 = "\\{}";
                                 str7 = obj.toString();
                                 str6 = str8;
                                 str5 = str4;
                              } else {
                                 str7 = "null";
                                 str6 = "\\{}";
                                 str5 = str4;
                              }

                              str4 = str5.replaceFirst(str6, str7);
                           }

                           chatHud2.addMessage(mutableText2.append(Text.literal(str4)));
                        }
                     }

                     return;
                  }

                  if (this.spectating && !this.teleported) {
                     packetEvent.setCancelled(true);
                     TeleportConfirmC2SPacket teleportConfirmC2SPacket2 = new TeleportConfirmC2SPacket(playerPositionLookS2CPacket.teleportId());
                     if (PacketDispatcher.client.getNetworkHandler() != null) {
                        PacketDispatcher.client.getNetworkHandler().getConnection().send(teleportConfirmC2SPacket2, null);
                        Southside.INSTANCE.getEventBus().getFromArray(new PacketWrapper(teleportConfirmC2SPacket2));
                     }

                     this.teleportToBed();
                     return;
                  }
               }

               if (!packetEvent.isCancelled()) {
                  if (packet instanceof GameStateChangeS2CPacket gameStateChangeS2CPacket && gameStateChangeS2CPacket.getReason() == GameStateChangeS2CPacket.GAME_MODE_CHANGED) {
                     int n = (int)gameStateChangeS2CPacket.getValue();
                     if (n == 3) {
                        this.spectating = true;
                        this.teleported = false;
                        this.graceTicks = 0;
                        if (this.debug.getValue()) {
                           Object[] objs7 = new Object[]{68720743407206L, "§7[TP2Bed] 进入旁观", new Object[0]};
                           String str9 = "§7[TP2Bed] 进入旁观";
                           Object[] objs8 = (Object[])objs7[2];
                           Object[] objs9 = new Object[]{12982386259513L, str9, objs8};
                           String str10 = "§7[TP2Bed] 进入旁观";
                           Object[] objs10 = (Object[])objs9[2];
                           if (MinecraftClient.getInstance().inGameHud != null) {
                              ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
                              MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
                              Object[] objs11 = new Object[]{str10, 6303195427365L, objs10};
                              MutableText mutableText4 = mutableText3;
                              ChatHud chatHud4 = chatHud3;
                              String str11 = "§7[TP2Bed] 进入旁观";
                              Object[] objs12 = (Object[])objs11[2];
                              String str12 = str11;

                              for (Object obj2 : objs12) {
                                 String str13;
                                 String str14;
                                 String str15;
                                 if (obj2 != null) {
                                    String str16 = "\\{}";
                                    str15 = obj2.toString();
                                    str14 = str16;
                                    str13 = str12;
                                 } else {
                                    str15 = "null";
                                    str14 = "\\{}";
                                    str13 = str12;
                                 }

                                 str12 = str13.replaceFirst(str14, str15);
                              }

                              chatHud4.addMessage(mutableText4.append(Text.literal(str12)));
                           }
                        }
                     } else if (this.spectating && !this.teleported) {
                        if (this.debug.getValue()) {
                           Object[] objs13 = new Object[]{68720743407206L, "§a[TP2Bed] 退出旁观，立即传送", new Object[0]};
                           String str17 = "§a[TP2Bed] 退出旁观，立即传送";
                           Object[] objs14 = (Object[])objs13[2];
                           Object[] objs15 = new Object[]{12982386259513L, str17, objs14};
                           String str18 = "§a[TP2Bed] 退出旁观，立即传送";
                           Object[] objs16 = (Object[])objs15[2];
                           if (MinecraftClient.getInstance().inGameHud != null) {
                              ChatHud chatHud5 = MinecraftClient.getInstance().inGameHud.getChatHud();
                              MutableText mutableText5 = Text.empty().append(ChatUtil.chatPrefix);
                              Object[] objs17 = new Object[]{str18, 6303195427365L, objs16};
                              MutableText mutableText6 = mutableText5;
                              ChatHud chatHud6 = chatHud5;
                              String str19 = "§a[TP2Bed] 退出旁观，立即传送";
                              Object[] objs18 = (Object[])objs17[2];
                              String str20 = str19;

                              for (Object obj3 : objs18) {
                                 String str21;
                                 String str22;
                                 String str23;
                                 if (obj3 != null) {
                                    String str24 = "\\{}";
                                    str23 = obj3.toString();
                                    str22 = str24;
                                    str21 = str20;
                                 } else {
                                    str23 = "null";
                                    str22 = "\\{}";
                                    str21 = str20;
                                 }

                                 str20 = str21.replaceFirst(str22, str23);
                              }

                              chatHud6.addMessage(mutableText6.append(Text.literal(str20)));
                           }
                        }

                        this.teleportToBed();
                     }
                  }

                  if (packet instanceof PlayerAbilitiesS2CPacket playerAbilitiesS2CPacket && playerAbilitiesS2CPacket.isFlying() && !this.spectating) {
                     this.spectating = true;
                     this.teleported = false;
                     this.graceTicks = 0;
                     if (this.debug.getValue()) {
                        Object[] objs19 = new Object[]{68720743407206L, "§7[TP2Bed] 进入旁观 (Abilities)", new Object[0]};
                        String str25 = "§7[TP2Bed] 进入旁观 (Abilities)";
                        Object[] objs20 = (Object[])objs19[2];
                        Object[] objs21 = new Object[]{12982386259513L, str25, objs20};
                        String str26 = "§7[TP2Bed] 进入旁观 (Abilities)";
                        Object[] objs22 = (Object[])objs21[2];
                        if (MinecraftClient.getInstance().inGameHud != null) {
                           ChatHud chatHud7 = MinecraftClient.getInstance().inGameHud.getChatHud();
                           MutableText mutableText7 = Text.empty().append(ChatUtil.chatPrefix);
                           Object[] objs23 = new Object[]{str26, 6303195427365L, objs22};
                           MutableText mutableText8 = mutableText7;
                           ChatHud chatHud8 = chatHud7;
                           String str27 = "§7[TP2Bed] 进入旁观 (Abilities)";
                           Object[] objs24 = (Object[])objs23[2];
                           String str28 = str27;

                           for (Object obj4 : objs24) {
                              String str29;
                              String str30;
                              String str31;
                              if (obj4 != null) {
                                 String str32 = "\\{}";
                                 str31 = obj4.toString();
                                 str30 = str32;
                                 str29 = str28;
                              } else {
                                 str31 = "null";
                                 str30 = "\\{}";
                                 str29 = str28;
                              }

                              str28 = str29.replaceFirst(str30, str31);
                           }

                           chatHud8.addMessage(mutableText8.append(Text.literal(str28)));
                        }

                        Module.minecraftClient.player.setPosition(this.targetX, this.targetY, this.targetZ);
                        Module.minecraftClient.player.setVelocity(0.0, 0.0, 0.0);
                     }
                  }
               }
            }
         }
      }
   }

   @EventTarget
   public void onUpdate(UpdateEvent updateEvent) {
      if (Module.minecraftClient.player != null) {
         if (this.graceTicks > 0) {
            this.graceTicks--;
            Module.minecraftClient.player.setPosition(this.targetX, this.targetY, this.targetZ);
            Module.minecraftClient.player.setVelocity(0.0, 0.0, 0.0);
            if (this.graceTicks == 0) {
               this.spectating = false;
               this.teleported = false;
               if (this.debug.getValue()) {
                  Object[] objs = new Object[]{68720743407206L, "§7[TP2Bed] Grace结束", new Object[0]};
                  String str = "§7[TP2Bed] Grace结束";
                  Object[] objs2 = (Object[])objs[2];
                  Object[] objs3 = new Object[]{12982386259513L, str, objs2};
                  String str2 = "§7[TP2Bed] Grace结束";
                  Object[] objs4 = (Object[])objs3[2];
                  if (MinecraftClient.getInstance().inGameHud != null) {
                     ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                     MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                     Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
                     MutableText mutableText2 = mutableText;
                     ChatHud chatHud2 = chatHud;
                     String str3 = "§7[TP2Bed] Grace结束";
                     Object[] objs6 = (Object[])objs5[2];
                     String str4 = str3;

                     for (Object obj : objs6) {
                        String str5;
                        String str6;
                        String str7;
                        if (obj != null) {
                           String str8 = "\\{}";
                           str7 = obj.toString();
                           str6 = str8;
                           str5 = str4;
                        } else {
                           str7 = "null";
                           str6 = "\\{}";
                           str5 = str4;
                        }

                        str4 = str5.replaceFirst(str6, str7);
                     }

                     chatHud2.addMessage(mutableText2.append(Text.literal(str4)));
                  }
               }

               if (this.autoDisable.getValue()) {
                  Module.minecraftClient.execute(this::disableModule);
               }
            }
         }
      }
   }

   @Override
   public void onEnable$k() {
      this.aiw$p();
      if (Module.minecraftClient.player != null && Module.minecraftClient.player.getAbilities().flying) {
         this.spectating = true;
      }

      super.onEnable$k();
   }

   private static void clinit$body() {
      cipherCache = new HashMap<>(13);
      LONG_VALUE_ARRAY = new long[]{6405386508157047449L, -6749084217223077840L, -5690570585588898306L, 8905477564253129595L, 876139946074824821L};
      INTEGER_ARRAY = new Integer[5];
   }
}
