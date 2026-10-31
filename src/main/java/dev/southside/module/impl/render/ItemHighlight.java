package dev.southside.module.impl.render;

import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.MeshBuffers;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

public class ItemHighlight extends Module {
   public final ModeSetting mode = new ModeSetting("Mode", "Both", "Sides", "Lines", "Both");
   public final ColorSetting colorSides = new ColorSetting("Color Sides", new OneColor(43, '\u0000', 248, 54, 45, 35638884458910L));
   public final ColorSetting colorLine = new ColorSetting("Color Line", new OneColor(43, '\u0000', 248, 54, 90, 35638884458910L));
   public final NumberSetting radius = new NumberSetting("Radius", 32, 8, 64, 1);

   public ItemHighlight() {
      super(Category.Render, "ItemHighlight");
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.player != null) {
         ItemStack mainHandStack = Module.minecraftClient.player.getMainHandStack();
         if (mainHandStack.getItem() instanceof BlockItem blockItem) {
            Block block = blockItem.getBlock();
            int blockX = Module.minecraftClient.player.getBlockX();
            int blockY = Module.minecraftClient.player.getBlockY();
            int blockZ = Module.minecraftClient.player.getBlockZ();
            int n = this.radius.getValue().intValue();

            for (int i = blockX - n; i <= blockX + n; i++) {
               for (int j = blockY - n; j <= blockY + n; j++) {
                  for (int k = blockZ - n; k <= blockZ + n; k++) {
                     BlockPos blockPos = new BlockPos(i, j, k);
                     if (Module.minecraftClient.world.getBlockState(blockPos).getBlock() == block) {
                        String currentValue = this.mode.getCurrentValue();
                        switch (currentValue) {
                           case "Sides":
                              Color color = this.colorSides.getValue().toAwtColor();
                              int x = blockPos.getX();
                              int z = blockPos.getZ();
                              int y = blockPos.getY();
                              int n2 = x;
                              double d = (double)n2;
                              double d2 = (double)y;
                              double d3 = (double)z;
                              double d4 = (double)(n2 + 1);
                              double d5 = (double)(y + 1);
                              double d6 = (double)(z + 1);
                              double d7 = d5;
                              double d8 = d4;
                              double d9 = d3;
                              double d10 = d2;
                              double d11 = d;
                              int n3 = MeshBuffers.quadBatch.addVertex(d11, d10, d9).color(color).vertex();
                              int n4 = MeshBuffers.quadBatch.addVertex(d11, d10, d6).color(color).vertex();
                              int n5 = MeshBuffers.quadBatch.addVertex(d8, d10, d9).color(color).vertex();
                              int n6 = MeshBuffers.quadBatch.addVertex(d8, d10, d6).color(color).vertex();
                              int n7 = MeshBuffers.quadBatch.addVertex(d11, d7, d9).color(color).vertex();
                              int n8 = MeshBuffers.quadBatch.addVertex(d11, d7, d6).color(color).vertex();
                              int n9 = MeshBuffers.quadBatch.addVertex(d8, d7, d9).color(color).vertex();
                              int n10 = MeshBuffers.quadBatch.addVertex(d8, d7, d6).color(color).vertex();
                              MeshBuffers.quadBatch.addQuad(n3, n4, n8, n7);
                              MeshBuffers.quadBatch.addQuad(n5, n9, n10, n6);
                              MeshBuffers.quadBatch.addQuad(n3, n7, n9, n5);
                              MeshBuffers.quadBatch.addQuad(n4, n6, n10, n8);
                              MeshBuffers.quadBatch.addQuad(n3, n5, n6, n4);
                              MeshBuffers.quadBatch.addQuad(n7, n8, n10, n9);
                              break;
                           case "Lines":
                              Color color2 = this.colorLine.getValue().toAwtColor();
                              int x2 = blockPos.getX();
                              int z2 = blockPos.getZ();
                              int y2 = blockPos.getY();
                              int n11 = x2;
                              double d12 = (double)n11;
                              double d13 = (double)y2;
                              double d14 = (double)z2;
                              double d15 = (double)(n11 + 1);
                              double d16 = (double)(y2 + 1);
                              double d17 = (double)(z2 + 1);
                              double d18 = d16;
                              double d19 = d15;
                              double d20 = d14;
                              double d21 = d13;
                              double d22 = d12;
                              int n12 = MeshBuffers.lineBatch.addVertex(d22, d21, d20).color(color2).vertex();
                              int n13 = MeshBuffers.lineBatch.addVertex(d22, d21, d17).color(color2).vertex();
                              int n14 = MeshBuffers.lineBatch.addVertex(d19, d21, d20).color(color2).vertex();
                              int n15 = MeshBuffers.lineBatch.addVertex(d19, d21, d17).color(color2).vertex();
                              int n16 = MeshBuffers.lineBatch.addVertex(d22, d18, d20).color(color2).vertex();
                              int n17 = MeshBuffers.lineBatch.addVertex(d22, d18, d17).color(color2).vertex();
                              int n18 = MeshBuffers.lineBatch.addVertex(d19, d18, d20).color(color2).vertex();
                              int n19 = MeshBuffers.lineBatch.addVertex(d19, d18, d17).color(color2).vertex();
                              MeshBuffers.lineBatch.addLine(n12, n16);
                              MeshBuffers.lineBatch.addLine(n13, n17);
                              MeshBuffers.lineBatch.addLine(n14, n18);
                              MeshBuffers.lineBatch.addLine(n15, n19);
                              MeshBuffers.lineBatch.addLine(n12, n13);
                              MeshBuffers.lineBatch.addLine(n14, n15);
                              MeshBuffers.lineBatch.addLine(n12, n14);
                              MeshBuffers.lineBatch.addLine(n13, n15);
                              MeshBuffers.lineBatch.addLine(n16, n17);
                              MeshBuffers.lineBatch.addLine(n18, n19);
                              MeshBuffers.lineBatch.addLine(n16, n18);
                              MeshBuffers.lineBatch.addLine(n17, n19);
                              break;
                           case "Both":
                           default:
                              Color color3 = this.colorSides.getValue().toAwtColor();
                              int x3 = blockPos.getX();
                              int z3 = blockPos.getZ();
                              int y3 = blockPos.getY();
                              int n20 = x3;
                              double d23 = (double)n20;
                              double d24 = (double)y3;
                              double d25 = (double)z3;
                              double d26 = (double)(n20 + 1);
                              double d27 = (double)(y3 + 1);
                              double d28 = (double)(z3 + 1);
                              double d29 = d27;
                              double d30 = d26;
                              double d31 = d25;
                              double d32 = d24;
                              double d33 = d23;
                              int n21 = MeshBuffers.quadBatch.addVertex(d33, d32, d31).color(color3).vertex();
                              int n22 = MeshBuffers.quadBatch.addVertex(d33, d32, d28).color(color3).vertex();
                              int n23 = MeshBuffers.quadBatch.addVertex(d30, d32, d31).color(color3).vertex();
                              int n24 = MeshBuffers.quadBatch.addVertex(d30, d32, d28).color(color3).vertex();
                              int n25 = MeshBuffers.quadBatch.addVertex(d33, d29, d31).color(color3).vertex();
                              int n26 = MeshBuffers.quadBatch.addVertex(d33, d29, d28).color(color3).vertex();
                              int n27 = MeshBuffers.quadBatch.addVertex(d30, d29, d31).color(color3).vertex();
                              int n28 = MeshBuffers.quadBatch.addVertex(d30, d29, d28).color(color3).vertex();
                              MeshBuffers.quadBatch.addQuad(n21, n22, n26, n25);
                              MeshBuffers.quadBatch.addQuad(n23, n27, n28, n24);
                              MeshBuffers.quadBatch.addQuad(n21, n25, n27, n23);
                              MeshBuffers.quadBatch.addQuad(n22, n24, n28, n26);
                              MeshBuffers.quadBatch.addQuad(n21, n23, n24, n22);
                              MeshBuffers.quadBatch.addQuad(n25, n26, n28, n27);
                              color3 = this.colorLine.getValue().toAwtColor();
                              x3 = blockPos.getX();
                              z3 = blockPos.getZ();
                              y3 = blockPos.getY();
                              n20 = x3;
                              double d34 = (double)n20;
                              d24 = (double)y3;
                              d25 = (double)z3;
                              d26 = (double)(n20 + 1);
                              d27 = (double)(y3 + 1);
                              d28 = (double)(z3 + 1);
                              d29 = d27;
                              d30 = d26;
                              d31 = d25;
                              d32 = d24;
                              d33 = d34;
                              n21 = MeshBuffers.lineBatch.addVertex(d33, d32, d31).color(color3).vertex();
                              n22 = MeshBuffers.lineBatch.addVertex(d33, d32, d28).color(color3).vertex();
                              n23 = MeshBuffers.lineBatch.addVertex(d30, d32, d31).color(color3).vertex();
                              n24 = MeshBuffers.lineBatch.addVertex(d30, d32, d28).color(color3).vertex();
                              n25 = MeshBuffers.lineBatch.addVertex(d33, d29, d31).color(color3).vertex();
                              n26 = MeshBuffers.lineBatch.addVertex(d33, d29, d28).color(color3).vertex();
                              n27 = MeshBuffers.lineBatch.addVertex(d30, d29, d31).color(color3).vertex();
                              n28 = MeshBuffers.lineBatch.addVertex(d30, d29, d28).color(color3).vertex();
                              MeshBuffers.lineBatch.addLine(n21, n25);
                              MeshBuffers.lineBatch.addLine(n22, n26);
                              MeshBuffers.lineBatch.addLine(n23, n27);
                              MeshBuffers.lineBatch.addLine(n24, n28);
                              MeshBuffers.lineBatch.addLine(n21, n22);
                              MeshBuffers.lineBatch.addLine(n23, n24);
                              MeshBuffers.lineBatch.addLine(n21, n23);
                              MeshBuffers.lineBatch.addLine(n22, n24);
                              MeshBuffers.lineBatch.addLine(n25, n26);
                              MeshBuffers.lineBatch.addLine(n27, n28);
                              MeshBuffers.lineBatch.addLine(n25, n27);
                              MeshBuffers.lineBatch.addLine(n26, n28);
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
