package dev.southside.utils;

import dev.southside.event.Stage;
import dev.southside.orbit.EventHandler;
import dev.southside.event.events.TickEvent;
import dev.southside.event.events.SetWorldEvent;
import net.minecraft.block.BedBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

public class OwnBedTracker {
   public static final OwnBedTracker instance = new OwnBedTracker();
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final int INT_VALUE = 20;
   public BlockPos blockPos = null;

   public boolean isTracking() {
      return this.blockPos != null;
   }

   public BlockPos getBedPos() {
      return this.blockPos;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.blockPos = null;
   }

   private OwnBedTracker() {
   }

   @EventHandler
   public void onClientTickPost(TickEvent clientTickPostEvent) {
      if (clientTickPostEvent.getState() == Stage.PRE) {
         if (minecraftClient.player != null && minecraftClient.world != null) {
            if (this.blockPos == null) {
               boolean flag = false;

               for (int i = 0; i < 9; i++) {
                  if (minecraftClient.player.getInventory().getStack(i).getItem() == Items.WOODEN_SWORD) {
                     flag = true;
                     break;
                  }
               }

               if (flag) {
                  BlockPos blockPos = minecraftClient.player.getBlockPos();

                  for (int j = -20; j <= 20; j++) {
                     for (int k = -20; k <= 20; k++) {
                        for (int l = -20; l <= 20; l++) {
                           BlockPos blockPos2 = blockPos.add(j, k, l);
                           if (minecraftClient.world.getBlockState(blockPos2).getBlock() instanceof BedBlock) {
                              this.blockPos = blockPos2;
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
