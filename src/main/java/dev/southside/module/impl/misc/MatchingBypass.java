package dev.southside.module.impl.misc;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.PlayerEntityTickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.util.ChatUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;

public class MatchingBypass extends Module {
   public int currentGameCount = -1;
   public int maxGameCount = -1;
   public long joinMessageTime = -1L;
   public boolean pendingBypass = false;

   public MatchingBypass() {
      super(Category.Misc, "MatchingBypass");
   }

   public boolean isOnGlassBlock() {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         BlockPos blockPos = Module.minecraftClient.player.getBlockPos();
         String str = Module.minecraftClient.world.getBlockState(blockPos.down()).getBlock().toString().toLowerCase();
         String str2 = Module.minecraftClient.world.getBlockState(blockPos.up()).getBlock().toString().toLowerCase();
         boolean flag;
         if (!str.contains("glass") && !str2.contains("glass")) {
            flag = false;
         } else {
            flag = true;
         }

         return flag;
      } else {
         return false;
      }
   }

   public void parseJoinCountMessage(String str) {
      if (str.contains("加入了游戏") && str.contains("/")) {
         String[] strs = str.split("\\(")[1].replace(")", "").split("/");
         this.currentGameCount = Integer.parseInt(strs[0].trim());
         this.maxGameCount = Integer.parseInt(strs[1].trim());
         this.joinMessageTime = System.currentTimeMillis();
         this.pendingBypass = true;
      }
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof ChatMessageS2CPacket chatMessageS2CPacket) {
         String str = chatMessageS2CPacket.body().content();
         this.parseJoinCountMessage(str);
      } else if (packetEvent.getPacket() instanceof GameMessageS2CPacket gameMessageS2CPacket) {
         String string = gameMessageS2CPacket.content().getString();
         this.parseJoinCountMessage(string);
      }
   }

   @EventTarget
   public void onPlayerEntityTick(PlayerEntityTickEvent playerEntityTickEvent) {
      if (this.pendingBypass && System.currentTimeMillis() - this.joinMessageTime >= 5000L) {
         if (Module.minecraftClient.player != null
            && Module.minecraftClient.player.networkHandler != null
            && this.isOnGlassBlock()
            && this.currentGameCount < this.maxGameCount
            && this.currentGameCount <= 7) {
            Module.minecraftClient.player.networkHandler.sendCommand("play swrsolo");
            Object[] objs = new Object[]{12982386259513L, "bypass", new Object[0]};
            String str = "bypass";
            Object[] objs2 = (Object[])objs[2];
            if (MinecraftClient.getInstance().inGameHud != null) {
               ChatHud chatHud = MinecraftClient.getInstance().inGameHud.getChatHud();
               MutableText mutableText = Text.empty().append(ChatUtil.chatPrefix);
               Object[] objs3 = new Object[]{str, 6303195427365L, objs2};
               MutableText mutableText2 = mutableText;
               ChatHud chatHud2 = chatHud;
               String str2 = "bypass";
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

               chatHud2.addMessage(mutableText2.append(Text.literal(str3)));
            }
         }

         this.pendingBypass = false;
         this.currentGameCount = -1;
         this.maxGameCount = -1;
      }
   }
}
