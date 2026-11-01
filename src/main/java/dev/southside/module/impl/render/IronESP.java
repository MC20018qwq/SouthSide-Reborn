package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import cc.polyfrost.oneconfig.config.options.impl.Switch;
import dev.southside.event.events.Render2DEvent;
import dev.southside.event.events.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.render.Render3D;
import dev.southside.utils.render.WorldToScreen;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public class IronESP extends Module {
   private static final Set<Block> IRON_BLOCKS =
      Set.of(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.RAW_IRON_BLOCK, Blocks.IRON_BLOCK);

   public final Slider range = new Slider("Range", 32, 16, 64, 1);
   public final Switch boxLines = new Switch("Box Lines", true);
   public final Switch boxSides = new Switch("Box Sides", true);
   public final Switch tag = new Switch("Tag", true);
   public final cc.polyfrost.oneconfig.config.options.impl.Color lineColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Line Color", new OneColor(255, 255, 255, 200));
   public final cc.polyfrost.oneconfig.config.options.impl.Color sideColor =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Side Color", new OneColor(255, 255, 255, 50));

   private final List<OreLabel> labels = new ArrayList<>();

   public IronESP() {
      super(Category.Render, "IronESP", "铁矿石透视");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.world == null || mc.player == null) {
         return;
      }
      labels.clear();
      int renderRange = range.getValue().intValue();
      int squaredRange = renderRange * renderRange;
      Vec3d playerPosition = mc.player.getPos();
      ChunkPos playerChunk = mc.player.getChunkPos();
      int chunkRadius = (renderRange >> 4) + 1;
      Color lines = boxLines.getValue() ? lineColor.getValue().toJavaColor() : null;
      Color sides = boxSides.getValue() ? sideColor.getValue().toJavaColor() : null;
      for (int chunkX = playerChunk.x - chunkRadius; chunkX <= playerChunk.x + chunkRadius; chunkX++) {
         for (int chunkZ = playerChunk.z - chunkRadius; chunkZ <= playerChunk.z + chunkRadius; chunkZ++) {
            if (!mc.world.getChunkManager().isChunkLoaded(chunkX, chunkZ)) {
               continue;
            }
            WorldChunk chunk = mc.world.getChunk(chunkX, chunkZ);
            ChunkSection[] sections = chunk.getSectionArray();
            for (int sectionIndex = 0; sectionIndex < sections.length; sectionIndex++) {
               ChunkSection section = sections[sectionIndex];
               if (!section.isEmpty()) {
                  scanSection(section, chunkX << 4, chunk.getBottomY() + (sectionIndex << 4),
                     chunkZ << 4, playerPosition, squaredRange, lines, sides);
               }
            }
         }
      }
   }

   private void scanSection(ChunkSection section, int startX, int startY, int startZ,
                            Vec3d playerPosition, int squaredRange, Color lines, Color sides) {
      for (int localX = 0; localX < 16; localX++) {
         for (int localY = 0; localY < 16; localY++) {
            for (int localZ = 0; localZ < 16; localZ++) {
               Block block = section.getBlockState(localX, localY, localZ).getBlock();
               if (!IRON_BLOCKS.contains(block)) {
                  continue;
               }
               int x = startX + localX;
               int y = startY + localY;
               int z = startZ + localZ;
               double offsetX = x + 0.5 - playerPosition.x;
               double offsetY = y + 0.5 - playerPosition.y;
               double offsetZ = z + 0.5 - playerPosition.z;
               if (offsetX * offsetX + offsetY * offsetY + offsetZ * offsetZ > squaredRange) {
                  continue;
               }
               BlockPos position = new BlockPos(x, y, z);
               Box bounds = new Box(position);
               if (lines != null) {
                  Render3D.boxLines(bounds, lines);
               }
               if (sides != null) {
                  Render3D.boxSides(bounds, sides);
               }
               if (tag.getValue()) {
                  labels.add(new OreLabel(position, getBlockDisplayName(block)));
               }
            }
         }
      }
   }

   private static String getBlockDisplayName(Block block) {
      if (block == Blocks.DEEPSLATE_IRON_ORE) {
         return "深层铁矿";
      }
      if (block == Blocks.RAW_IRON_BLOCK) {
         return "粗铁块";
      }
      return block == Blocks.IRON_BLOCK ? "铁块" : "铁矿";
   }

   @EventHandler
   public void onRender2D(Render2DEvent event) {
      if (mc.world == null || mc.player == null || !tag.getValue()) {
         return;
      }
      DrawContext context = event.getDrawContext();
      for (OreLabel label : labels) {
         Vec3d position = label.position.toCenterPos().add(0.0, 0.5, 0.0);
         Vec2f screenPosition = WorldToScreen.getBoxScreenCenter(position.x, position.y, position.z, 0.0, 0.0);
         if (screenPosition == null) {
            continue;
         }
         int width = mc.textRenderer.getWidth(label.text);
         MatrixStack matrices = context.getMatrices();
         matrices.push();
         try {
            matrices.translate(screenPosition.x, screenPosition.y, 0.0F);
            matrices.scale(0.8F, 0.8F, 1.0F);
            context.fill(-width / 2 - 3, -12, width / 2 + 3, 3, 0x66000000);
            context.drawText(mc.textRenderer, Text.literal(label.text), -width / 2, -9, -1, true);
         } finally {
            matrices.pop();
         }
      }
   }

   private record OreLabel(BlockPos position, String text) {
   }
}
