package dev.southside.utils;

import dev.southside.event.Stage;
import dev.southside.event.events.SetWorldEvent;
import dev.southside.event.events.TickEvent;
import dev.southside.orbit.EventHandler;
import net.minecraft.block.BedBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

public final class OwnBedTracker {
   public static final OwnBedTracker INSTANCE = new OwnBedTracker();
   private static final MinecraftClient CLIENT = MinecraftClient.getInstance();
   private static final int SEARCH_RADIUS = 20;
   private BlockPos bedPosition;

   private OwnBedTracker() {
   }

   public boolean isTracking() {
      return bedPosition != null;
   }

   public BlockPos getBedPos() {
      return bedPosition;
   }

   @EventHandler
   public void onSetWorld(SetWorldEvent event) {
      bedPosition = null;
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() != Stage.PRE || CLIENT.player == null || CLIENT.world == null || bedPosition != null) {
         return;
      }
      if (!hasStartingSword()) {
         return;
      }

      BlockPos origin = CLIENT.player.getBlockPos();
      for (int offsetX = -SEARCH_RADIUS; offsetX <= SEARCH_RADIUS; offsetX++) {
         for (int offsetY = -SEARCH_RADIUS; offsetY <= SEARCH_RADIUS; offsetY++) {
            for (int offsetZ = -SEARCH_RADIUS; offsetZ <= SEARCH_RADIUS; offsetZ++) {
               BlockPos candidate = origin.add(offsetX, offsetY, offsetZ);
               if (CLIENT.world.getBlockState(candidate).getBlock() instanceof BedBlock) {
                  bedPosition = candidate;
                  return;
               }
            }
         }
      }
   }

   private boolean hasStartingSword() {
      for (int slot = 0; slot < 9; slot++) {
         if (CLIENT.player.getInventory().getStack(slot).getItem() == Items.WOODEN_SWORD) {
            return true;
         }
      }
      return false;
   }
}
