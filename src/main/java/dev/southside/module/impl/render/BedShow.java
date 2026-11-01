package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.events.Render2DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.utils.player.SlotUtils;
import dev.southside.utils.render.WorldToScreen;
import dev.southside.utils.world.BlockEntityIterator;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BedBlockEntity;
import net.minecraft.block.enums.BedPart;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public class BedShow extends Module {
   private static final int DEFENSE_RADIUS = 3;
   private static final int MAX_ITEMS = 12;
   private static final int GRID_COLUMNS = 4;
   private static final int ITEM_SIZE = 16;
   private static final int ITEM_SPACING = 2;
   private static final int PADDING = 4;
   public final Slider searchRadius = new Slider("Search Radius", 18.0F, 6.0F, 48.0F, 1.0F);
   public final Slider scale = new Slider("Scale", 1.0F, 0.5F, 2.5F, 0.05F);
   public final Slider backgroundAlpha = new Slider("Background Alpha", 0.2F, 0.0F, 1.0F, 0.05F);

   public BedShow() {
      super(Category.Render, "BedShow", "显示床防御所用方块");
   }

   @EventHandler
   public void onRender(Render2DEvent event) {
      if (mc.world == null || mc.player == null) {
         return;
      }
      double radius = searchRadius.getValue().doubleValue() + DEFENSE_RADIUS;
      BlockEntityIterator blocks = new BlockEntityIterator();
      while (blocks.hasNext()) {
         if (!(blocks.next() instanceof BedBlockEntity bed)) {
            continue;
         }
         BlockPos head = bed.getPos();
         if (mc.player.squaredDistanceTo(Vec3d.ofCenter(head)) > radius * radius) {
            continue;
         }
         BlockState state = mc.world.getBlockState(head);
         if (!(state.getBlock() instanceof BedBlock) || state.get(BedBlock.PART) != BedPart.HEAD) {
            continue;
         }
         List<ItemStack> items = scanDefenseBlocks(head, state);
         if (items.isEmpty()) {
            continue;
         }
         Vec3d position = Vec3d.ofCenter(head).add(0.0, 0.75, 0.0);
         Vec2f screen = WorldToScreen.getBoxScreenCenter(position.x, position.y, position.z, 0.0, 0.0);
         if (screen != null) {
            drawItemGrid(event.getDrawContext(), screen, items);
         }
      }
   }

   private List<ItemStack> scanDefenseBlocks(BlockPos head, BlockState state) {
      BlockPos foot = head.offset(state.get(BedBlock.FACING).getOpposite());
      Set<BlockPos> bedParts = new LinkedHashSet<>(List.of(head, foot));
      Set<BlockPos> defense = new LinkedHashSet<>();
      for (BlockPos part : bedParts) {
         defense.add(part.up());
         for (int x = -DEFENSE_RADIUS; x <= DEFENSE_RADIUS; x++) {
            for (int z = -DEFENSE_RADIUS; z <= DEFENSE_RADIUS; z++) {
               BlockPos position = part.add(x, 0, z);
               if (!bedParts.contains(position)) {
                  defense.add(position);
               }
            }
         }
      }
      List<ItemStack> items = new ArrayList<>();
      Set<Item> seenItems = new LinkedHashSet<>();
      for (BlockPos position : defense) {
         BlockState block = mc.world.getBlockState(position);
         if (block.isAir() || !SlotUtils.isFullCubeBlock(block.getBlock())) {
            continue;
         }
         Item item = block.getBlock().asItem();
         if (item != Items.AIR && seenItems.add(item)) {
            items.add(new ItemStack(item));
            if (items.size() == MAX_ITEMS) {
               break;
            }
         }
      }
      return items;
   }

   private void drawItemGrid(DrawContext context, Vec2f position, List<ItemStack> items) {
      int rows = (items.size() + GRID_COLUMNS - 1) / GRID_COLUMNS;
      int columns = Math.min(GRID_COLUMNS, items.size());
      int width = columns * ITEM_SIZE + (columns - 1) * ITEM_SPACING + PADDING * 2;
      int height = rows * ITEM_SIZE + (rows - 1) * ITEM_SPACING + PADDING * 2;
      int left = -width / 2;
      int top = -(height + 2);
      MatrixStack matrices = context.getMatrices();
      matrices.push();
      try {
         matrices.translate(position.x, position.y, 0.0F);
         float itemScale = scale.getValue().floatValue();
         matrices.scale(itemScale, itemScale, 1.0F);
         int alpha = (int)(MathHelper.clamp(backgroundAlpha.getValue().floatValue(), 0.0F, 1.0F) * 255.0F);
         context.fill(left, top, left + width, top + height, alpha << 24);
         for (int index = 0; index < items.size(); index++) {
            ItemStack item = items.get(index).copy();
            if (item.isEmpty()) {
               continue;
            }
            item.setCount(1);
            int x = left + PADDING + index % GRID_COLUMNS * (ITEM_SIZE + ITEM_SPACING);
            int y = top + PADDING + index / GRID_COLUMNS * (ITEM_SIZE + ITEM_SPACING);
            context.drawItem(item, x, y);
            if (mc.textRenderer != null) {
               context.drawStackOverlay(mc.textRenderer, item, x, y);
            }
         }
      } finally {
         matrices.pop();
      }
   }
}
