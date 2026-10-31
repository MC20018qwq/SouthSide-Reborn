package dev.southside.module.impl.render;

import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.NumberSetting;
import dev.southside.util.ContainerSlotMapper;
import dev.southside.util.render.WorldToScreen;
import dev.southside.util.world.BlockEntityIterator;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class BedShow extends Module {
   public static final int INT_VALUE = 3;
   public static final int INT_VALUE2 = 16;
   public static final int INT_VALUE3 = 2;
   public static final int INT_VALUE4 = 4;
   public static final int INT_VALUE5 = 4;
   public static final int INT_VALUE6 = 12;
   public final NumberSetting searchRadius = new NumberSetting("Search Radius", 18.0F, 6.0F, 20288, 6821, 10986, 48.0F, 1.0F);
   public final NumberSetting scale = new NumberSetting("Scale", 1.0F, 0.5F, 20288, 6821, 10986, 2.5F, 0.05F);
   public final NumberSetting backgroundAlpha = new NumberSetting("Background Alpha", 0.2F, 0.0F, 20288, 6821, 10986, 1.0F, 0.05F);

   public void drawItemGrid(DrawContext drawContext, Vec2f vec2f, List list) {
      if (!list.isEmpty()) {
         int n = (int)Math.ceil((double)list.size() / 4.0);
         int n2 = Math.min(4, list.size());
         int n3 = n2 * 16 + Math.max(0, n2 - 1) * 2 + 8;
         int n4 = n * 16 + Math.max(0, n - 1) * 2 + 8;
         int n5 = -n3 / 2;
         int n6 = -(n4 + 2);
         int n7 = n5 + n3;
         int n8 = n6 + n4;
         MatrixStack matrices = drawContext.getMatrices();
         matrices.push();
         matrices.translate(vec2f.x, vec2f.y, 0.0F);
         float f = this.scale.getValue().floatValue();
         matrices.scale(f, f, 1.0F);
         float f2 = this.backgroundAlpha.getValue().floatValue();
         f2 = Math.max(0.0F, Math.min(1.0F, f2));
         int n9 = ((int)(f2 * 255.0F) & 0xFF) << 24;
         drawContext.fill(n5, n6, n7, n8, n9);

         for (int i = 0; i < list.size(); i++) {
            ItemStack itemStack = (ItemStack)list.get(i);
            if (!itemStack.isEmpty()) {
               int n10 = i / 4;
               int n11 = i % 4;
               int n12 = n5 + 4 + n11 * 18;
               int n13 = n6 + 4 + n10 * 18;
               ItemStack itemStack2 = itemStack.copy();
               itemStack2.setCount(1);
               drawContext.drawItem(itemStack2, n12, n13);
               if (Module.minecraftClient.textRenderer != null) {
                  drawContext.drawStackOverlay(Module.minecraftClient.textRenderer, itemStack2, n12, n13);
               }
            }
         }

         matrices.pop();
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         BedShow bedShow = this;
         ArrayList<BedShow.BedItemEntry> bedItemEntries = new ArrayList<>();
         ClientPlayerEntity player = Module.minecraftClient.player;
         ArrayList<BedShow.BedItemEntry> bedItemEntries2;
         if (player != null && Module.minecraftClient.world != null) {
            double d = this.searchRadius.getValue().doubleValue() + 3.0;
            double d2 = d * d;
            BlockEntityIterator blockEntityIterator = new BlockEntityIterator();

            while (blockEntityIterator.hasNext()) {
               BlockEntity blockEntity = blockEntityIterator.next();
               if (blockEntity instanceof BedBlockEntity) {
                  BedBlockEntity bedBlockEntity = (BedBlockEntity)blockEntity;
                  BlockPos pos = bedBlockEntity.getPos();
                  if (!(player.squaredDistanceTo((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) > d2)) {
                     BlockState blockState = Module.minecraftClient.world.getBlockState(pos);
                     Block block = blockState.getBlock();
                     if (block instanceof BedBlock && blockState.get(BedBlock.PART) == BedPart.HEAD) {
                        BedShow.BedItemEntry bedItemEntry = bedShow.scanBedDefenseBlocks(pos, blockState);
                        if (!bedItemEntry.getItems().isEmpty()) {
                           bedItemEntries.add(bedItemEntry);
                        }
                     }
                  }
               }
            }

            bedItemEntries2 = bedItemEntries;
         } else {
            bedItemEntries2 = bedItemEntries;
         }

         if (!bedItemEntries2.isEmpty()) {
            DrawContext drawContext = gameRendererRenderEvent.getDrawContext();

            for (BedShow.BedItemEntry bedItemEntry2 : bedItemEntries2) {
               Vec3d position = bedItemEntry2.getPosition();
               double d3 = position.x;
               double d4 = position.y;
               double d5 = position.z;
               Vec2f boxScreenCenter = WorldToScreen.getBoxScreenCenter(d3, d4, d5, 0.0, 0.0);
               if (boxScreenCenter != null) {
                  this.drawItemGrid(drawContext, boxScreenCenter, bedItemEntry2.getItems());
               }
            }
         }
      }
   }

   public BedShow.BedItemEntry scanBedDefenseBlocks(BlockPos blockPos, BlockState blockState) {
      if (Module.minecraftClient.world == null) {
         return new BedShow.BedItemEntry(Vec3d.ofCenter(blockPos), List.of());
      } else {
         Direction direction = blockState.get(BedBlock.FACING);
         BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
         LinkedHashSet<BlockPos> blockPoses2 = new LinkedHashSet<>();
         blockPoses2.add(blockPos.toImmutable());
         blockPoses2.add(blockPos2.toImmutable());
         LinkedHashSet<BlockPos> blockPoses = new LinkedHashSet<>();

         for (BlockPos blockPos3 : blockPoses2) {
            BlockPos blockPosIterator = blockPos3.up();
            if (!blockPoses2.contains(blockPosIterator)) {
               blockPoses.add(blockPosIterator.toImmutable());
            }

            for (int i = -3; i <= 3; i++) {
               for (int j = -3; j <= 3; j++) {
                  if ((i != 0 || j != 0) && Math.max(Math.abs(i), Math.abs(j)) <= 3) {
                     BlockPos blockPos4 = blockPos3.add(i, 0, j);
                     if (!blockPoses2.contains(blockPos4)) {
                        blockPoses.add(blockPos4.toImmutable());
                     }
                  }
               }
            }
         }

         ArrayList arrayList = new ArrayList();
         LinkedHashSet linkedHashSet = new LinkedHashSet();

         for (BlockPos blockPos5 : blockPoses) {
            BlockState blockState2 = Module.minecraftClient.world.getBlockState(blockPos5);
            if (!blockState2.isAir() && ContainerSlotMapper.isFullCubeBlock(blockState2.getBlock())) {
               Item item = blockState2.getBlock().asItem();
               if (item != Items.AIR && linkedHashSet.add(item)) {
                  arrayList.add(new ItemStack(item));
                  if (arrayList.size() >= 12) {
                     break;
                  }
               }
            }
         }

         Vec3d vec3d = Vec3d.ofCenter(blockPos).add(0.0, 0.75, 0.0);
         return new BedShow.BedItemEntry(vec3d, arrayList);
      }
   }

   public BedShow() {
      super(Category.Render, "BedShow", "显示床防御所用方块");
   }

   public static record BedItemEntry(Vec3d position, List<ItemStack> items) {

      public Vec3d getPosition() {
         return this.position;
      }

      public List<ItemStack> getItems() {
         return this.items;
      }
   }
}
