package dev.southside.util;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.event.impl.SetWorldEvent;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.block.BedBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

public class OwnBedTracker {
   public static final OwnBedTracker instance = new OwnBedTracker();
   public static final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public static final int INT_VALUE = 20;
   public BlockPos blockPos = null;
   public static final long[] LONG_VALUE_ARRAY = new long[]{
      -616638322609615325L, 1150287369805667670L, 6064891324456600099L, -4583624321990335117L, -8797466427556618955L, -6363793268050240995L
   };
   public static final Integer[] INTEGER_ARRAY = new Integer[6];
   public static final Map<Object, Object[]> cipherCache = new HashMap<>(13);

   public boolean isTracking() {
      boolean flag;
      if (this.blockPos != null) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public BlockPos getBedPos() {
      return this.blockPos;
   }

   @EventTarget
   public void onSetWorld(SetWorldEvent setWorldEvent) {
      this.blockPos = null;
   }

   private OwnBedTracker() {
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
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
