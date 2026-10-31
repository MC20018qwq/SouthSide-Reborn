package dev.southside.module.impl.combat;

import dev.southside.Southside;
import dev.southside.event.EventTarget;
import dev.southside.event.PacketDirection;
import dev.southside.event.impl.ClientTickInvokeEvent;
import dev.southside.event.impl.KeyboardInputTickEvent;
import dev.southside.event.impl.MotionEvent;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.UpdateEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.misc.AutoGApple;
import dev.southside.util.ChatUtil;
import dev.southside.util.Pair;
import dev.southside.util.math.Rotation;
import dev.southside.util.misc.FreecamBridge;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.player.RotationUtil;
import dev.southside.util.world.BlockRaycastUtil;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.function.Predicate;
import lombok.SneakyThrows;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public class GrimFull extends Module {
   public boolean kbPending = false;
   public boolean positionFound = false;
   public boolean flushPackets = false;

   public boolean isSignificantKnockback(EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket) {
      boolean flag;
      if (!AutoGApple.appleUsed && new Vec3d(entityVelocityUpdateS2CPacket.getVelocityX(), 0.0, entityVelocityUpdateS2CPacket.getVelocityZ()).length() >= 0.15) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public GrimFull() {
      super(Category.Combat, "GrimFull");
   }

   @EventTarget
   public void onMotion(MotionEvent motionEvent) {
   }

   public boolean isBlockAbovePlayer(BlockPos blockPos) {
      if (blockPos == null) {
         return false;
      } else {
         Box box = new Box(blockPos.up());
         return box.intersects(Module.minecraftClient.player.getBoundingBox());
      }
   }

   public static boolean isVelocityPacket(Packet packet) {
      return packet instanceof EntityVelocityUpdateS2CPacket;
   }

   @EventTarget
   public void onKeyboardInputTick(KeyboardInputTickEvent keyboardInputTickEvent) {
      if (this.kbPending && FreecamBridge.velocityHeld) {
         keyboardInputTickEvent.setSneak(true);
      }
   }

   @EventTarget
   public void onClientTickInvoke(ClientTickInvokeEvent clientTickInvokeEvent) {
      if (this.kbPending && this.positionFound) {
         Object[] objs = new Object[]{68720743407206L, "send", new Object[0]};
         String str = "send";
         Object[] objs2 = (Object[])objs[2];
         Object[] objs3 = new Object[]{12982386259513L, str, objs2};
         String str2 = "send";
         Object[] objs4 = (Object[])objs3[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
            MutableText mutableText2 = mutableText;
            ChatHud chatHud2 = chatHud;
            String str3 = "send";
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

         this.positionFound = false;
         float yaw = Module.minecraftClient.player.getYaw();
         float f = 90.0F;
         float f2 = yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f2, f, BlockRaycastUtil::isReplaceableBlock);
         Module.minecraftClient.interactionManager.interactBlock(Module.minecraftClient.player, Hand.MAIN_HAND, blockHitResult);
      }
   }

   @EventTarget
   @SneakyThrows
   public void onUpdate(UpdateEvent updateEvent) {
      if (this.flushPackets) {
         Predicate<Packet> packets = GrimFull::isVelocityPacket;
         Predicate predicate = packets;
         boolean flag = false;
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

               if (packet instanceof KeepAliveC2SPacket) {
                  OutboundPacketQueue.flushRequested = -1;
               } else if (!predicate.test(packet)) {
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
      }

      if (this.kbPending) {
         float yaw = Module.minecraftClient.player.getYaw();
         float f = 90.0F;
         float f2 = yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f2, f, BlockRaycastUtil::isReplaceableBlock);
         if (blockHitResult != null && this.isBlockAbovePlayer(blockHitResult.getBlockPos()) && Module.minecraftClient.player.isOnGround()) {
            if (!this.positionFound) {
               Object[] objs = new Object[]{68720743407206L, "found", new Object[0]};
               String str = "found";
               Object[] objs2 = (Object[])objs[2];
               Object[] objs3 = new Object[]{12982386259513L, str, objs2};
               String str2 = "found";
               Object[] objs4 = (Object[])objs3[2];
               if (MinecraftClient.getInstance().inGameHud != null) {
                  ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
                  MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
                  Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
                  MutableText mutableText2 = mutableText;
                  ChatHud chatHud2 = chatHud;
                  String str3 = "found";
                  Object[] objs6 = (Object[])objs5[2];
                  String str4 = str3;

                  for (Object obj2 : objs6) {
                     String str5;
                     String str6;
                     String str7;
                     if (obj2 != null) {
                        String str8 = "\\{}";
                        str7 = obj2.toString();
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

               this.positionFound = true;
               Rotation rotation = new Rotation(Module.minecraftClient.player.getYaw(), 90.0F);
               Rotation rotation2 = rotation;
               RotationUtil.rotationCandidates.add(new Pair<>(rotation2, Integer.MAX_VALUE));
            }

            boolean flag2;
            if (MinecraftClient.getInstance() != null && MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().world != null) {
               flag2 = false;
            } else {
               flag2 = true;
            }

            if (!flag2
               && FreecamBridge.minecraftClient.player.getVelocity() != null
               && !FreecamBridge.externalOverride
               && FreecamBridge.minecraftClient.player != null
               && !FreecamBridge.velocityHeld) {
               FreecamBridge.velocityHeld = true;
               FreecamBridge.cameraOffset = FreecamBridge.minecraftClient.player.getVelocity();
               FreecamBridge.savedFallDistance = FreecamBridge.minecraftClient.player.fallDistance;
            }
         }
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      Packet packet = packetEvent.getPacket();
      if (!packetEvent.isCancelled()
         && packet instanceof EntityVelocityUpdateS2CPacket entityVelocityUpdateS2CPacket
         && entityVelocityUpdateS2CPacket.getEntityId() == Module.minecraftClient.player.getId()
         && this.isSignificantKnockback(entityVelocityUpdateS2CPacket)) {
         float yaw = Module.minecraftClient.player.getYaw();
         float f = 90.0F;
         float f2 = yaw;
         BlockHitResult blockHitResult = BlockRaycastUtil.raycast(f2, f, BlockRaycastUtil::isReplaceableBlock);
         if (this.isBlockAbovePlayer(blockHitResult.getBlockPos())) {
            this.kbPending = true;
            Object[] objs = new Object[]{68720743407206L, "kb", new Object[0]};
            String str = "kb";
            Object[] objs2 = (Object[])objs[2];
            Object[] objs3 = new Object[]{12982386259513L, str, objs2};
            String str2 = "kb";
            Object[] objs4 = (Object[])objs3[2];
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
               Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
               MutableText mutableText2 = mutableText;
               ChatHud chatHud2 = chatHud;
               String str3 = "kb";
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
      }

      if (packet instanceof BlockUpdateS2CPacket blockUpdateS2CPacket
         && blockUpdateS2CPacket.getPos() != null
         && Module.minecraftClient.player.isOnGround()
         && this.isBlockAbovePlayer(blockUpdateS2CPacket.getPos())) {
         Object[] objs7 = new Object[]{68720743407206L, "received", new Object[0]};
         String str9 = "received";
         Object[] objs8 = (Object[])objs7[2];
         Object[] objs9 = new Object[]{12982386259513L, str9, objs8};
         String str10 = "received";
         Object[] objs10 = (Object[])objs9[2];
         if (MinecraftClient.getInstance().inGameHud != null) {
            ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
            MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
            Object[] objs11 = new Object[]{str10, 6303195427365L, objs10};
            MutableText mutableText4 = mutableText3;
            ChatHud chatHud4 = chatHud3;
            String str11 = "received";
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

         this.flushPackets = true;
         this.kbPending = false;
      }
   }
}
