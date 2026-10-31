package dev.southside.module.impl.player;

import dev.southside.event.EventPhase;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.ClientTickPostEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class AntiWeb extends Module {
   public final MinecraftClient minecraftClient = MinecraftClient.getInstance();
   public BlockPos blockPos = null;
   public int waitTicks = 0;
   public NumberSetting recycleTick = new NumberSetting("Recycle Tick", 10, 5, 20, 1);

   public int findWaterBucketSlot(PlayerEntity playerEntity) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = playerEntity.getInventory().getStack(i);
         if (stack.getItem() == Items.WATER_BUCKET) {
            return i;
         }
      }

      return -1;
   }

   public void placeWaterAndRestore() {
      if (this.minecraftClient.player != null && this.minecraftClient.interactionManager != null && this.blockPos != null) {
         int n = this.findBucketSlot(this.minecraftClient.player);
         if (n != -1) {
            int n2 = this.minecraftClient.player.getInventory().selectedSlot;
            this.minecraftClient.player.getInventory().selectedSlot = n;
            float pitch = this.minecraftClient.player.getPitch();
            this.minecraftClient.player.setPitch(90.0F);
            this.minecraftClient.doItemUse();
            this.minecraftClient.player.setPitch(pitch);
            this.minecraftClient.player.getInventory().selectedSlot = n2;
            this.blockPos = null;
            this.waitTicks = 0;
         }
      }
   }

   public boolean useItemLookingDown() {
      if (this.minecraftClient.player != null && this.minecraftClient.interactionManager != null) {
         float pitch = this.minecraftClient.player.getPitch();
         this.minecraftClient.player.setPitch(90.0F);
         this.minecraftClient.doItemUse();
         this.minecraftClient.player.setPitch(pitch);
         return true;
      } else {
         return false;
      }
   }

   @EventTarget
   public void onClientTickPost(ClientTickPostEvent clientTickPostEvent) {
      if (clientTickPostEvent.getPhase() == EventPhase.PRE) {
         if (this.minecraftClient.player == null || this.minecraftClient.world == null) {
            return;
         }

         ClientPlayerEntity player = this.minecraftClient.player;
         ClientWorld world = this.minecraftClient.world;
         BlockPos blockPos = player.getBlockPos();
         boolean flag;
         if (world.getBlockState(blockPos).getBlock() == Blocks.COBWEB) {
            flag = true;
         } else {
            flag = false;
         }

         if (flag && this.blockPos == null) {
            this.startWaterPlacement(player, world, blockPos);
         } else if (this.blockPos != null) {
            this.tickWaterPlacement(world);
         }
      }
   }

   public void startWaterPlacement(PlayerEntity playerEntity, World world, BlockPos blockPos) {
      StealerB.getObfuscatedState();
      int n = this.findWaterBucketSlot(playerEntity);
      if (n != -1) {
         BlockPos blockPos2 = null;
         if (world.getBlockState(blockPos).getBlock() == Blocks.COBWEB) {
            blockPos2 = blockPos;
         }

         if (blockPos2 != null) {
            BlockPos blockPos3 = this.findPlacementPos(world, blockPos2);
            if (blockPos3 != null) {
               int n2 = playerEntity.getInventory().selectedSlot;
               playerEntity.getInventory().selectedSlot = n;
               if (this.useItemLookingDown()) {
                  this.blockPos = blockPos3;
                  this.waitTicks = 0;
               }

               playerEntity.getInventory().selectedSlot = n2;
            }
         }
      }
   }

   public int findBucketSlot(PlayerEntity playerEntity) {
      for (int i = 0; i < 9; i++) {
         ItemStack stack = playerEntity.getInventory().getStack(i);
         if (stack.getItem() == Items.BUCKET) {
            return i;
         }
      }

      return -1;
   }

   public BlockPos findPlacementPos(World world, BlockPos blockPos) {
      BlockPos[] blockPoses = new BlockPos[]{
         blockPos.up(), blockPos.north(), blockPos.south(), blockPos.east(), blockPos.west(), blockPos.up().north(), blockPos.up().south(), blockPos.up().east(), blockPos.up().west()
      };

      for (BlockPos blockPos2 : blockPoses) {
         if (world.getBlockState(blockPos2).isAir() && this.isPlaceableSpot(world, blockPos2)) {
            return blockPos2;
         }
      }

      return null;
   }

   public AntiWeb() {
      super(Category.Player, "AntiWeb", "Anti Webs");
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.blockPos = null;
      this.waitTicks = 0;
   }

   public boolean isPlaceableSpot(World world, BlockPos blockPos) {
      boolean flag;
      if (world.getBlockState(blockPos).isAir() && !world.getBlockState(blockPos.down()).isAir()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void tickWaterPlacement(World world) {
      this.waitTicks++;
      boolean flag;
      if (this.waitTicks >= this.recycleTick.getValue().intValue()) {
         flag = true;
      } else {
         flag = false;
      }

      if (flag || !this.hasCobwebNearby(world, this.blockPos)) {
         this.placeWaterAndRestore();
      }
   }

   public boolean hasCobwebNearby(World world, BlockPos blockPos) {
      for (int i = -1; i <= 1; i++) {
         for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
               BlockPos blockPos2 = blockPos.add(i, j, k);
               if (world.getBlockState(blockPos2).getBlock() == Blocks.COBWEB) {
                  return true;
               }
            }
         }
      }

      return false;
   }
}
