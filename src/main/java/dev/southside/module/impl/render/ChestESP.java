package dev.southside.module.impl.render;

import dev.southside.Southside;
import dev.southside.data.OneColor;
import dev.southside.event.EventTarget;
import dev.southside.event.impl.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.setting.ColorSetting;
import dev.southside.setting.ModeSetting;
import dev.southside.setting.NumberSetting;
import dev.southside.util.render.MeshBuffers;
import dev.southside.util.world.LoadedBlockEntities;
import dev.southside.world.ChestTracker;
import java.awt.Color;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class ChestESP extends Module {
   public final ModeSetting mode = new ModeSetting("Mode", "Both", "Sides", "Lines", "Both");
   public final NumberSetting range = new NumberSetting("Range", 64.0, 30.0, 20288, 6821, 10986, 256.0, 1.0);
   public final ColorSetting unOpenedColorSides = new ColorSetting("UnOpened Color Sides", new OneColor(43, '\u0000', 248, 54, 45, 35638884458910L));
   public final ColorSetting openedColorSides = new ColorSetting("Opened Color Sides", new OneColor(248, '\u0000', 48, 34, 45, 35638884458910L));
   public final ColorSetting unOpenedColorLine = new ColorSetting("UnOpened Color Line", new OneColor(43, '\u0000', 248, 54, 90, 35638884458910L));
   public final ColorSetting openedColorLine = new ColorSetting("Opened Color Line", new OneColor(248, '\u0000', 48, 34, 90, 35638884458910L));
   public final ColorSetting selfStolenColorSides = new ColorSetting("Self Stolen Color Sides", new OneColor(210, '\u0000', 80, 100, 45, 35638884458910L));
   public final ColorSetting selfStolenColorLine = new ColorSetting("Self Stolen Color Line", new OneColor(210, '\u0000', 80, 100, 90, 35638884458910L));

   public Boolean isSidesModeOpenedLine() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Sides";
      ModeSetting modeSetting = mode;
      String str = "Sides";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   @EventTarget
   public void onRender3D(Render3DEvent render3DEvent) {
      if (Module.minecraftClient.world != null && Module.minecraftClient.player != null) {
         double d = this.range.getValue().doubleValue();
         double d2 = d * d;

         for (BlockEntity blockEntity : LoadedBlockEntities.all()) {
            if (blockEntity instanceof ChestBlockEntity) {
               double d3 = Module.minecraftClient
                  .player
                  .getPos()
                  .squaredDistanceTo((double)blockEntity.getPos().getX() + 0.5, (double)blockEntity.getPos().getY() + 0.5, (double)blockEntity.getPos().getZ() + 0.5);
               if (!(d3 > d2)) {
                  Box box;
                  boolean flag;
                  label57: {
                     box = new Box(blockEntity.getPos());
                     ModeSetting mode = this.mode;
                     (new Object[1])[0] = "Lines";
                     ModeSetting modeSetting = mode;
                     String str = "Lines";
                     if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                        mode = this.mode;
                        (new Object[1])[0] = "Both";
                        modeSetting = mode;
                        str = "Both";
                        if (!modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str)) {
                           flag = false;
                           break label57;
                        }
                     }

                     flag = true;
                  }

                  boolean flag2;
                  label52: {
                     ModeSetting mode2 = this.mode;
                     (new Object[1])[0] = "Sides";
                     ModeSetting modeSetting2 = mode2;
                     String str2 = "Sides";
                     if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                        mode2 = this.mode;
                        (new Object[1])[0] = "Both";
                        modeSetting2 = mode2;
                        str2 = "Both";
                        if (!modeSetting2.options[modeSetting2.getValue()].equalsIgnoreCase(str2)) {
                           flag2 = false;
                           break label52;
                        }
                     }

                     flag2 = true;
                  }

                  ChestTracker chestTracker = Southside.INSTANCE.getChestTracker();
                  BlockPos pos = blockEntity.getPos();
                  BlockPos blockPos = pos;
                  if (!chestTracker.chestPositions.contains(blockPos)) {
                     if (flag) {
                        Color color = this.unOpenedColorLine.getValue().toAwtColor();
                        double maxZ = box.maxZ;
                        double maxY = box.maxY;
                        double maxX = box.maxX;
                        double minZ = box.minZ;
                        double minY = box.minY;
                        double minX = box.minX;
                        int n = MeshBuffers.lineBatch.addVertex(minX, minY, minZ).color(color).vertex();
                        int n2 = MeshBuffers.lineBatch.addVertex(minX, minY, maxZ).color(color).vertex();
                        int n3 = MeshBuffers.lineBatch.addVertex(maxX, minY, minZ).color(color).vertex();
                        int n4 = MeshBuffers.lineBatch.addVertex(maxX, minY, maxZ).color(color).vertex();
                        int n5 = MeshBuffers.lineBatch.addVertex(minX, maxY, minZ).color(color).vertex();
                        int n6 = MeshBuffers.lineBatch.addVertex(minX, maxY, maxZ).color(color).vertex();
                        int n7 = MeshBuffers.lineBatch.addVertex(maxX, maxY, minZ).color(color).vertex();
                        int n8 = MeshBuffers.lineBatch.addVertex(maxX, maxY, maxZ).color(color).vertex();
                        MeshBuffers.lineBatch.addLine(n, n5);
                        MeshBuffers.lineBatch.addLine(n2, n6);
                        MeshBuffers.lineBatch.addLine(n3, n7);
                        MeshBuffers.lineBatch.addLine(n4, n8);
                        MeshBuffers.lineBatch.addLine(n, n2);
                        MeshBuffers.lineBatch.addLine(n3, n4);
                        MeshBuffers.lineBatch.addLine(n, n3);
                        MeshBuffers.lineBatch.addLine(n2, n4);
                        MeshBuffers.lineBatch.addLine(n5, n6);
                        MeshBuffers.lineBatch.addLine(n7, n8);
                        MeshBuffers.lineBatch.addLine(n5, n7);
                        MeshBuffers.lineBatch.addLine(n6, n8);
                     }

                     if (flag2) {
                        Color color2 = this.unOpenedColorSides.getValue().toAwtColor();
                        double maxZ2 = box.maxZ;
                        double maxY2 = box.maxY;
                        double maxX2 = box.maxX;
                        double minZ2 = box.minZ;
                        double minY2 = box.minY;
                        double minX2 = box.minX;
                        int n9 = MeshBuffers.quadBatch.addVertex(minX2, minY2, minZ2).color(color2).vertex();
                        int n10 = MeshBuffers.quadBatch.addVertex(minX2, minY2, maxZ2).color(color2).vertex();
                        int n11 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, minZ2).color(color2).vertex();
                        int n12 = MeshBuffers.quadBatch.addVertex(maxX2, minY2, maxZ2).color(color2).vertex();
                        int n13 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, minZ2).color(color2).vertex();
                        int n14 = MeshBuffers.quadBatch.addVertex(minX2, maxY2, maxZ2).color(color2).vertex();
                        int n15 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, minZ2).color(color2).vertex();
                        int n16 = MeshBuffers.quadBatch.addVertex(maxX2, maxY2, maxZ2).color(color2).vertex();
                        MeshBuffers.quadBatch.addQuad(n9, n10, n14, n13);
                        MeshBuffers.quadBatch.addQuad(n11, n15, n16, n12);
                        MeshBuffers.quadBatch.addQuad(n9, n13, n15, n11);
                        MeshBuffers.quadBatch.addQuad(n10, n12, n16, n14);
                        MeshBuffers.quadBatch.addQuad(n9, n11, n12, n10);
                        MeshBuffers.quadBatch.addQuad(n13, n14, n16, n15);
                     }
                  } else {
                     BlockPos pos2 = blockEntity.getPos();
                     blockPos = pos2;
                     if (chestTracker.openedChestHistory.contains(blockPos)) {
                        if (flag) {
                           Color color3 = this.selfStolenColorLine.getValue().toAwtColor();
                           double maxZ3 = box.maxZ;
                           double maxY3 = box.maxY;
                           double maxX3 = box.maxX;
                           double minZ3 = box.minZ;
                           double minY3 = box.minY;
                           double minX3 = box.minX;
                           int n17 = MeshBuffers.lineBatch.addVertex(minX3, minY3, minZ3).color(color3).vertex();
                           int n18 = MeshBuffers.lineBatch.addVertex(minX3, minY3, maxZ3).color(color3).vertex();
                           int n19 = MeshBuffers.lineBatch.addVertex(maxX3, minY3, minZ3).color(color3).vertex();
                           int n20 = MeshBuffers.lineBatch.addVertex(maxX3, minY3, maxZ3).color(color3).vertex();
                           int n21 = MeshBuffers.lineBatch.addVertex(minX3, maxY3, minZ3).color(color3).vertex();
                           int n22 = MeshBuffers.lineBatch.addVertex(minX3, maxY3, maxZ3).color(color3).vertex();
                           int n23 = MeshBuffers.lineBatch.addVertex(maxX3, maxY3, minZ3).color(color3).vertex();
                           int n24 = MeshBuffers.lineBatch.addVertex(maxX3, maxY3, maxZ3).color(color3).vertex();
                           MeshBuffers.lineBatch.addLine(n17, n21);
                           MeshBuffers.lineBatch.addLine(n18, n22);
                           MeshBuffers.lineBatch.addLine(n19, n23);
                           MeshBuffers.lineBatch.addLine(n20, n24);
                           MeshBuffers.lineBatch.addLine(n17, n18);
                           MeshBuffers.lineBatch.addLine(n19, n20);
                           MeshBuffers.lineBatch.addLine(n17, n19);
                           MeshBuffers.lineBatch.addLine(n18, n20);
                           MeshBuffers.lineBatch.addLine(n21, n22);
                           MeshBuffers.lineBatch.addLine(n23, n24);
                           MeshBuffers.lineBatch.addLine(n21, n23);
                           MeshBuffers.lineBatch.addLine(n22, n24);
                        }

                        if (flag2) {
                           Color color4 = this.selfStolenColorSides.getValue().toAwtColor();
                           double maxZ4 = box.maxZ;
                           double maxY4 = box.maxY;
                           double maxX4 = box.maxX;
                           double minZ4 = box.minZ;
                           double minY4 = box.minY;
                           double minX4 = box.minX;
                           int n25 = MeshBuffers.quadBatch.addVertex(minX4, minY4, minZ4).color(color4).vertex();
                           int n26 = MeshBuffers.quadBatch.addVertex(minX4, minY4, maxZ4).color(color4).vertex();
                           int n27 = MeshBuffers.quadBatch.addVertex(maxX4, minY4, minZ4).color(color4).vertex();
                           int n28 = MeshBuffers.quadBatch.addVertex(maxX4, minY4, maxZ4).color(color4).vertex();
                           int n29 = MeshBuffers.quadBatch.addVertex(minX4, maxY4, minZ4).color(color4).vertex();
                           int n30 = MeshBuffers.quadBatch.addVertex(minX4, maxY4, maxZ4).color(color4).vertex();
                           int n31 = MeshBuffers.quadBatch.addVertex(maxX4, maxY4, minZ4).color(color4).vertex();
                           int n32 = MeshBuffers.quadBatch.addVertex(maxX4, maxY4, maxZ4).color(color4).vertex();
                           MeshBuffers.quadBatch.addQuad(n25, n26, n30, n29);
                           MeshBuffers.quadBatch.addQuad(n27, n31, n32, n28);
                           MeshBuffers.quadBatch.addQuad(n25, n29, n31, n27);
                           MeshBuffers.quadBatch.addQuad(n26, n28, n32, n30);
                           MeshBuffers.quadBatch.addQuad(n25, n27, n28, n26);
                           MeshBuffers.quadBatch.addQuad(n29, n30, n32, n31);
                        }
                     } else {
                        if (flag) {
                           Color color5 = this.openedColorLine.getValue().toAwtColor();
                           double maxZ5 = box.maxZ;
                           double maxY5 = box.maxY;
                           double maxX5 = box.maxX;
                           double minZ5 = box.minZ;
                           double minY5 = box.minY;
                           double minX5 = box.minX;
                           int n33 = MeshBuffers.lineBatch.addVertex(minX5, minY5, minZ5).color(color5).vertex();
                           int n34 = MeshBuffers.lineBatch.addVertex(minX5, minY5, maxZ5).color(color5).vertex();
                           int n35 = MeshBuffers.lineBatch.addVertex(maxX5, minY5, minZ5).color(color5).vertex();
                           int n36 = MeshBuffers.lineBatch.addVertex(maxX5, minY5, maxZ5).color(color5).vertex();
                           int n37 = MeshBuffers.lineBatch.addVertex(minX5, maxY5, minZ5).color(color5).vertex();
                           int n38 = MeshBuffers.lineBatch.addVertex(minX5, maxY5, maxZ5).color(color5).vertex();
                           int n39 = MeshBuffers.lineBatch.addVertex(maxX5, maxY5, minZ5).color(color5).vertex();
                           int n40 = MeshBuffers.lineBatch.addVertex(maxX5, maxY5, maxZ5).color(color5).vertex();
                           MeshBuffers.lineBatch.addLine(n33, n37);
                           MeshBuffers.lineBatch.addLine(n34, n38);
                           MeshBuffers.lineBatch.addLine(n35, n39);
                           MeshBuffers.lineBatch.addLine(n36, n40);
                           MeshBuffers.lineBatch.addLine(n33, n34);
                           MeshBuffers.lineBatch.addLine(n35, n36);
                           MeshBuffers.lineBatch.addLine(n33, n35);
                           MeshBuffers.lineBatch.addLine(n34, n36);
                           MeshBuffers.lineBatch.addLine(n37, n38);
                           MeshBuffers.lineBatch.addLine(n39, n40);
                           MeshBuffers.lineBatch.addLine(n37, n39);
                           MeshBuffers.lineBatch.addLine(n38, n40);
                        }

                        if (flag2) {
                           Color color6 = this.openedColorSides.getValue().toAwtColor();
                           double maxZ6 = box.maxZ;
                           double maxY6 = box.maxY;
                           double maxX6 = box.maxX;
                           double minZ6 = box.minZ;
                           double minY6 = box.minY;
                           double minX6 = box.minX;
                           int n41 = MeshBuffers.quadBatch.addVertex(minX6, minY6, minZ6).color(color6).vertex();
                           int n42 = MeshBuffers.quadBatch.addVertex(minX6, minY6, maxZ6).color(color6).vertex();
                           int n43 = MeshBuffers.quadBatch.addVertex(maxX6, minY6, minZ6).color(color6).vertex();
                           int n44 = MeshBuffers.quadBatch.addVertex(maxX6, minY6, maxZ6).color(color6).vertex();
                           int n45 = MeshBuffers.quadBatch.addVertex(minX6, maxY6, minZ6).color(color6).vertex();
                           int n46 = MeshBuffers.quadBatch.addVertex(minX6, maxY6, maxZ6).color(color6).vertex();
                           int n47 = MeshBuffers.quadBatch.addVertex(maxX6, maxY6, minZ6).color(color6).vertex();
                           int n48 = MeshBuffers.quadBatch.addVertex(maxX6, maxY6, maxZ6).color(color6).vertex();
                           MeshBuffers.quadBatch.addQuad(n41, n42, n46, n45);
                           MeshBuffers.quadBatch.addQuad(n43, n47, n48, n44);
                           MeshBuffers.quadBatch.addQuad(n41, n45, n47, n43);
                           MeshBuffers.quadBatch.addQuad(n42, n44, n48, n46);
                           MeshBuffers.quadBatch.addQuad(n41, n43, n44, n42);
                           MeshBuffers.quadBatch.addQuad(n45, n46, n48, n47);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public ChestESP() {
      super(Category.Render, "ChestESP", "视奸附近的箱子");
   }

   public Boolean isSidesModeUnopenedLine() {
      ModeSetting mode = this.mode;
      (new Object[1])[0] = "Sides";
      ModeSetting modeSetting = mode;
      String str = "Sides";
      return modeSetting.options[modeSetting.getValue()].equalsIgnoreCase(str);
   }

   @Override
   public void runCallbackAndRebuildOptions() {
      super.runCallbackAndRebuildOptions();
      this.addOptionVisibilitySupplier(24850799458744L, this.unOpenedColorLine.getName(), this::isSidesModeUnopenedLine);
      this.addOptionVisibilitySupplier(24850799458744L, this.openedColorLine.getName(), this::isSidesModeOpenedLine);
   }
}
