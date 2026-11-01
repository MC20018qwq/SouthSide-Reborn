package dev.southside.module.impl.player;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.Stage;
import dev.southside.event.events.TickEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AntiWeb extends Module {
   public final Slider recycleTick = new Slider("Recycle Tick", 10, 5, 20, 1);

   private BlockPos waterPlacement;
   private int recycleTicks;

   public AntiWeb() {
      super(Category.Player, "AntiWeb", "Anti Webs");
   }

   @Override
   public void onDisable() {
      super.onDisable();
      waterPlacement = null;
      recycleTicks = 0;
   }

   @EventHandler
   public void onTick(TickEvent event) {
      if (event.getState() != Stage.PRE || mc.player == null || mc.world == null) {
         return;
      }
      BlockPos playerPosition = mc.player.getBlockPos();
      if (waterPlacement == null && mc.world.getBlockState(playerPosition).isOf(Blocks.COBWEB)) {
         placeWater(playerPosition);
      } else if (waterPlacement != null) {
         recycleTicks++;
         if (recycleTicks >= recycleTick.getValue().intValue() || !hasNearbyCobweb(mc.world, waterPlacement)) {
            collectWater();
         }
      }
   }

   private void placeWater(BlockPos cobwebPosition) {
      int bucketSlot = findHotbarSlot(Items.WATER_BUCKET);
      if (bucketSlot == -1) {
         return;
      }
      BlockPos placement = findPlacement(mc.world, cobwebPosition);
      if (placement != null && useBucketLookingDown(bucketSlot)) {
         waterPlacement = placement;
         recycleTicks = 0;
      }
   }

   private void collectWater() {
      int bucketSlot = findHotbarSlot(Items.BUCKET);
      if (bucketSlot != -1 && useBucketLookingDown(bucketSlot)) {
         waterPlacement = null;
         recycleTicks = 0;
      }
   }

   private boolean useBucketLookingDown(int slot) {
      if (mc.player == null || mc.interactionManager == null) {
         return false;
      }
      int previousSlot = mc.player.getInventory().selectedSlot;
      float previousPitch = mc.player.getPitch();
      try {
         mc.player.getInventory().selectedSlot = slot;
         mc.player.setPitch(90.0F);
         mc.doItemUse();
         return true;
      } finally {
         mc.player.setPitch(previousPitch);
         mc.player.getInventory().selectedSlot = previousSlot;
      }
   }

   private int findHotbarSlot(Item item) {
      for (int slot = 0; slot < 9; slot++) {
         if (mc.player.getInventory().getStack(slot).getItem() == item) {
            return slot;
         }
      }
      return -1;
   }

   private static BlockPos findPlacement(World world, BlockPos cobwebPosition) {
      BlockPos[] candidates = {
         cobwebPosition.up(), cobwebPosition.north(), cobwebPosition.south(), cobwebPosition.east(), cobwebPosition.west(),
         cobwebPosition.up().north(), cobwebPosition.up().south(), cobwebPosition.up().east(), cobwebPosition.up().west()
      };
      for (BlockPos candidate : candidates) {
         if (world.getBlockState(candidate).isAir() && !world.getBlockState(candidate.down()).isAir()) {
            return candidate;
         }
      }
      return null;
   }

   private static boolean hasNearbyCobweb(World world, BlockPos center) {
      BlockPos.Mutable position = new BlockPos.Mutable();
      for (int x = -1; x <= 1; x++) {
         for (int y = -1; y <= 1; y++) {
            for (int z = -1; z <= 1; z++) {
               position.set(center.getX() + x, center.getY() + y, center.getZ() + z);
               if (world.getBlockState(position).isOf(Blocks.COBWEB)) {
                  return true;
               }
            }
         }
      }
      return false;
   }
}
