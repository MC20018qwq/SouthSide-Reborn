package dev.southside.world;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.PacketEvent;
import dev.southside.event.impl.SetWorldEvent;
import dev.southside.util.KeyedLogger;
import dev.southside.util.MinecraftInstance;
import java.util.LinkedHashSet;
import java.util.Queue;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import lombok.Generated;
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.network.packet.c2s.play.PlayerInteractBlockC2SPacket;
import net.minecraft.network.packet.s2c.play.BlockEventS2CPacket;
import net.minecraft.util.math.BlockPos;

public class ChestTracker implements MinecraftInstance, KeyedLogger {
   public Queue pendingOpenChests = new LinkedBlockingQueue();
   public Queue<BlockPos> openedChests = new LinkedBlockingQueue<>();
   public Set openedChestHistory = new LinkedHashSet();
   public Set chestPositions = new LinkedHashSet();

   public void markChestEvent(BlockPos blockPos) {
      if (this.pendingOpenChests.remove(blockPos)) {
         this.openedChests.offer(blockPos);
      } else if (!this.openedChests.contains(blockPos)) {
         this.chestPositions.add(blockPos);
      }
   }

   public BlockPos getFrontChestPos() {
      Screen currentScreen = client.currentScreen;
      return currentScreen instanceof GenericContainerScreen && !this.openedChests.isEmpty() ? this.openedChests.peek() : null;
   }

   @Generated
   public Set getChestPositions() {
      return this.chestPositions;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.pendingOpenChests.clear();
      this.openedChestHistory.clear();
      this.chestPositions.clear();
      this.openedChests.clear();
   }

   public void flushOpenedChests() {
      while (!this.openedChests.isEmpty()) {
         BlockPos blockPos = this.openedChests.poll();
         if (blockPos != null) {
            this.openedChestHistory.add(blockPos);
            BlockPos blockPos2 = blockPos;
            if (this.openedChests.remove(blockPos2)) {
               this.openedChestHistory.add(blockPos2);
            }

            this.chestPositions.add(blockPos2);
         }
      }
   }

   @Generated
   public Queue getPendingOpenChests() {
      return this.pendingOpenChests;
   }

   @Generated
   public Queue<BlockPos> getOpenedChests() {
      return this.openedChests;
   }

   @Generated
   public Set getOpenedChestHistory() {
      return this.openedChestHistory;
   }

   @EventTarget
   public void onPacket(PacketEvent packetEvent) {
      if (packetEvent.getPacket() instanceof BlockEventS2CPacket blockEventS2CPacket) {
         if (client.world != null) {
            BlockState blockState = client.world.getBlockState(blockEventS2CPacket.getPos());
            if (blockState.getBlock() instanceof ChestBlock && blockEventS2CPacket.getType() == 1 && blockEventS2CPacket.getData() == 1) {
               this.markChestEvent(blockEventS2CPacket.getPos());
            }
         }
      } else if (packetEvent.getPacket() instanceof PlayerInteractBlockC2SPacket playerInteractBlockC2SPacket) {
         BlockPos blockPos = playerInteractBlockC2SPacket.getBlockHitResult().getBlockPos();
         if (client.world != null) {
            BlockState blockState2 = client.world.getBlockState(blockPos);
            if (blockState2.getBlock() instanceof ChestBlock) {
               BlockPos blockPos2 = blockPos;
               if (!this.openedChests.contains(blockPos2) && !this.pendingOpenChests.contains(blockPos2)) {
                  this.pendingOpenChests.offer(blockPos2);
               }
            }
         }
      }
   }
}
