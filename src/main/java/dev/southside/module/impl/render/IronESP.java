package dev.southside.module.impl.render;

import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.GameRendererRenderEvent;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.BooleanSetting;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.render.WorldToScreen;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.font.TextRenderer;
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
   public final NumberSetting range = new NumberSetting("Range", 32, 16, 64, 1);
   public final BooleanSetting boxLines = new BooleanSetting("Box Lines", true);
   public final BooleanSetting boxSides = new BooleanSetting("Box Sides", true);
   public final BooleanSetting tag = new BooleanSetting("Tag", true);
   public final ColorSetting lineColor = new ColorSetting("Line Color", new OneColor(255, '\u0000', 255, 255, 200, 35638884458910L));
   public final ColorSetting sideColor = new ColorSetting("Side Color", new OneColor(255, '\u0000', 255, 255, 50, 35638884458910L));
   public static final Set<Block> IRON_BLOCKS = Set.of(Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.RAW_IRON_BLOCK, Blocks.IRON_BLOCK);
   public final List<BlockPos> ironOrePositions = new ArrayList<>();
   public final List<String> ironOreLabels = new ArrayList<>();

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         this.ironOrePositions.clear();
         this.ironOreLabels.clear();
         int n = this.range.getValue().intValue();
         int n2 = n * n;
         Vec3d pos = Module.minecraftClient.player.getPos();
         ChunkPos chunkPos = Module.minecraftClient.player.getChunkPos();
         int n3 = (n >> 4) + 1;

         for (int i = chunkPos.x - n3; i <= chunkPos.x + n3; i++) {
            for (int j = chunkPos.z - n3; j <= chunkPos.z + n3; j++) {
               if (Module.minecraftClient.world.getChunkManager().isChunkLoaded(i, j)) {
                  WorldChunk chunk = Module.minecraftClient.world.getChunk(i, j);
                  ChunkSection[] sectionArray = chunk.getSectionArray();

                  for (int k = 0; k < sectionArray.length; k++) {
                     ChunkSection chunkSection = sectionArray[k];
                     if (!chunkSection.isEmpty()) {
                        int n4 = chunk.getBottomY() + (k << 4);

                        for (int l = 0; l < 16; l++) {
                           for (int m = 0; m < 16; m++) {
                              for (int index = 0; index < 16; index++) {
                                 BlockState blockState = chunkSection.getBlockState(l, m, index);
                                 Block block = blockState.getBlock();
                                 if (IRON_BLOCKS.contains(block)) {
                                    int n5 = (i << 4) + l;
                                    int n6 = n4 + m;
                                    int n7 = (j << 4) + index;
                                    double d = (double)n5 + 0.5 - pos.x;
                                    double d2 = (double)n6 + 0.5 - pos.y;
                                    double d3 = (double)n7 + 0.5 - pos.z;
                                    if (!(d * d + d2 * d2 + d3 * d3 > (double)n2)) {
                                       BlockPos blockPos = new BlockPos(n5, n6, n7);
                                       Box box = new Box(blockPos);
                                       if (this.boxLines.getValue()) {
                                          Color color = this.lineColor.getValue().toAwtColor();
                                          double maxZ = box.maxZ;
                                          double maxY = box.maxY;
                                          double maxX = box.maxX;
                                          double minZ = box.minZ;
                                          double minY = box.minY;
                                          double minX = box.minX;
                                          int n8 = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color).vertex();
                                          int n9 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color).vertex();
                                          int n10 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color).vertex();
                                          int n11 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
                                          int n12 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color).vertex();
                                          int n13 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
                                          int n14 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
                                          int n15 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
                                          MeshBuffers.lineBatch.addLine(n8, n12);
                                          MeshBuffers.lineBatch.addLine(n9, n13);
                                          MeshBuffers.lineBatch.addLine(n10, n14);
                                          MeshBuffers.lineBatch.addLine(n11, n15);
                                          MeshBuffers.lineBatch.addLine(n8, n9);
                                          MeshBuffers.lineBatch.addLine(n10, n11);
                                          MeshBuffers.lineBatch.addLine(n8, n10);
                                          MeshBuffers.lineBatch.addLine(n9, n11);
                                          MeshBuffers.lineBatch.addLine(n12, n13);
                                          MeshBuffers.lineBatch.addLine(n14, n15);
                                          MeshBuffers.lineBatch.addLine(n12, n14);
                                          MeshBuffers.lineBatch.addLine(n13, n15);
                                       }

                                       if (this.boxSides.getValue()) {
                                          Color color2 = this.sideColor.getValue().toAwtColor();
                                          double maxZ2 = box.maxZ;
                                          double maxY2 = box.maxY;
                                          double maxX2 = box.maxX;
                                          double minZ2 = box.minZ;
                                          double minY2 = box.minY;
                                          double minX2 = box.minX;
                                          int n16 = MeshBuffers.quadBatch.addVertex(minX2, minY2, minZ2).color(color2).vertex();
                                          int n17 = MeshBuffers.quadBatch.addVertex(minX2, minY2, maxZ2).color(color2).vertex();
                                          int n18 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, minZ2).color(color2).vertex();
                                          int n19 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, maxZ2).color(color2).vertex();
                                          int n20 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, minZ2).color(color2).vertex();
                                          int n21 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, maxZ2).color(color2).vertex();
                                          int n22 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, minZ2).color(color2).vertex();
                                          int n23 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, maxZ2).color(color2).vertex();
                                          MeshBuffers.quadBatch.addQuad(n16, n17, n21, n20);
                                          MeshBuffers.quadBatch.addQuad(n18, n22, n23, n19);
                                          MeshBuffers.quadBatch.addQuad(n16, n20, n22, n18);
                                          MeshBuffers.quadBatch.addQuad(n17, n19, n23, n21);
                                          MeshBuffers.quadBatch.addQuad(n16, n18, n19, n17);
                                          MeshBuffers.quadBatch.addQuad(n20, n21, n23, n22);
                                       }

                                       if (this.tag.getValue()) {
                                          this.ironOrePositions.add(blockPos);
                                          this.ironOreLabels.add(this.getBlockDisplayName(block));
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
         }
      }
   }

   public IronESP() {
      super(Category.Render, "IronESP", "铁矿石透视");
   }

   public String getBlockDisplayName(Block block) {
      if (block == Blocks.IRON_ORE) {
         return "铁矿";
      } else if (block == Blocks.DEEPSLATE_IRON_ORE) {
         return "深层铁矿";
      } else if (block == Blocks.RAW_IRON_BLOCK) {
         return "粗铁块";
      } else {
         return block == Blocks.IRON_BLOCK ? "铁块" : "铁矿";
      }
   }

   @EventTarget
   public void onGameRendererRender(GameRendererRenderEvent gameRendererRenderEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null && this.tag.getValue()) {
         DrawContext drawContext = gameRendererRenderEvent.getDrawContext();
         TextRenderer textRenderer = Module.minecraftClient.textRenderer;

         for (int i = 0; i < this.ironOrePositions.size(); i++) {
            BlockPos blockPos = this.ironOrePositions.get(i);
            String str = this.ironOreLabels.get(i);
            Vec3d vec3d = blockPos.toCenterPos().add(0.0, 0.5, 0.0);
            double d = vec3d.x;
            double d2 = vec3d.y;
            double d3 = vec3d.z;
            Vec2f boxScreenCenter = WorldToScreen.getBoxScreenCenter(d, d2, d3, 0.0, 0.0);
            if (boxScreenCenter != null) {
               int width = textRenderer.getWidth(str);
               float f = 0.8F;
               MatrixStack matrices = drawContext.getMatrices();
               matrices.push();
               matrices.translate(boxScreenCenter.x, boxScreenCenter.y, 0.0F);
               matrices.scale(f, f, 1.0F);
               int n = -width / 2 - 3;
               int n2 = width / 2 + 3;
               drawContext.fill(n, -12, n2, 3, 1711276032);
               drawContext.drawText(textRenderer, Text.literal(str), -width / 2, -9, -1, true);
               matrices.pop();
            }
         }
      }
   }
}
