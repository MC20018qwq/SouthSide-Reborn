package dev.southside.module.impl.misc;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.module.impl.combat.KillAura;
import dev.southside.module.impl.player.InvManager;
import dev.southside.util.ChatUtil;
import dev.southside.util.math.Rotation;
import dev.southside.util.network.OutboundPacketQueue;
import dev.southside.util.network.PacketDispatcher;
import dev.southside.util.player.RotationUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.item.Items;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractItemC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerActionC2SPacket.Action;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class AutoGApple extends Module {
   public static boolean appleUsed = false;
   public boolean awaitingAppleSwap = false;
   public boolean pendingOffhandSwap = false;

   @Override
   public void onDisable() {
      appleUsed = false;
      this.awaitingAppleSwap = false;
      this.pendingOffhandSwap = false;
   }

   @Override
   public void onEnable$k() {
      this.pendingOffhandSwap = true;
      appleUsed = false;
      this.awaitingAppleSwap = false;
   }

   public static Packet createUseItemPacket(int n) {
      Hand hand = Hand.OFF_HAND;
      Integer integer = n;
      Hand hand2 = hand;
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
      hand = hand2;
      int n2 = integer;
      Float yaw = rotation.getYaw();
      Integer integer2 = n2;
      Hand hand3 = hand;
      Rotation rotation2 = RotationUtil.client.player == null && RotationUtil.currentRotation != null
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
      return new PlayerInteractItemC2SPacket(hand3, integer2, yaw, rotation2.getPitch());
   }

   public AutoGApple() {
      super(Category.Misc, "AutoGApple", "Retard");
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase().equals(EventPhase.PRE) && Module.minecraftClient.player != null && Module.minecraftClient.interactionManager != null) {
         if (this.pendingOffhandSwap) {
            this.pendingOffhandSwap = false;
            PacketDispatcher.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN));
            Object[] objs = new Object[]{68720743407206L, "1swap", new Object[0]};
            String str = "1swap";
            Object[] objs2 = (Object[])objs[2];
            Object[] objs3 = new Object[]{12982386259513L, str, objs2};
            String str2 = "1swap";
            Object[] objs4 = (Object[])objs3[2];
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
               Object[] objs5 = new Object[]{str2, 6303195427365L, objs4};
               MutableText mutableText2 = mutableText;
               ChatHud chatHud2 = chatHud;
               String str3 = "1swap";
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

            this.awaitingAppleSwap = true;
         }

         if (this.awaitingAppleSwap && Module.minecraftClient.player.getMainHandStack().getItem().equals(Items.GOLDEN_APPLE)) {
            this.awaitingAppleSwap = false;
            OutboundPacketQueue.startHolding();
            PacketDispatcher.sendPacket(new PlayerActionC2SPacket(Action.SWAP_ITEM_WITH_OFFHAND, new BlockPos(0, 0, 0), Direction.DOWN));
            Object[] objs7 = new Object[]{68720743407206L, "2swap", new Object[0]};
            String str9 = "2swap";
            Object[] objs8 = (Object[])objs7[2];
            Object[] objs9 = new Object[]{12982386259513L, str9, objs8};
            String str10 = "2swap";
            Object[] objs10 = (Object[])objs9[2];
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud3 = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText3 = Text.empty().append(ChatUtil.chatPrefix);
               Object[] objs11 = new Object[]{str10, 6303195427365L, objs10};
               MutableText mutableText4 = mutableText3;
               ChatHud chatHud4 = chatHud3;
               String str11 = "2swap";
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

            appleUsed = true;
            PacketDispatcher.sendSequencedPacket(AutoGApple::createUseItemPacket);
            KillAura.attackTimer.reset();
         }

         if (appleUsed) {
            InvManager.clickDelay.reset();
         }
      }
   }
}
