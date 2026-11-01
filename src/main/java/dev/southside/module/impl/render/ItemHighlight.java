package dev.southside.module.impl.render;

import cc.polyfrost.oneconfig.config.core.OneColor;
import cc.polyfrost.oneconfig.config.options.impl.Dropdown;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import dev.southside.event.events.Render3DEvent;
import dev.southside.module.Category;
import dev.southside.module.Module;
import dev.southside.orbit.EventHandler;
import dev.southside.render.Render3D;
import java.awt.Color;
import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

public class ItemHighlight extends Module {
   public final Dropdown mode = new Dropdown("Mode", "Both", "Sides", "Lines", "Both");
   public final cc.polyfrost.oneconfig.config.options.impl.Color colorSides =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Color Sides", new OneColor(43, 248, 54, 45));
   public final cc.polyfrost.oneconfig.config.options.impl.Color colorLine =
      new cc.polyfrost.oneconfig.config.options.impl.Color("Color Line", new OneColor(43, 248, 54, 90));
   public final Slider radius = new Slider("Radius", 32, 8, 64, 1);

   public ItemHighlight() {
      super(Category.Render, "ItemHighlight");
   }

   @EventHandler
   public void onRender3D(Render3DEvent event) {
      if (mc.player == null || mc.world == null || !(mc.player.getMainHandStack().getItem() instanceof BlockItem heldItem)) {
         return;
      }
      Block heldBlock = heldItem.getBlock();
      BlockPos center = mc.player.getBlockPos();
      int searchRadius = radius.getValue().intValue();
      String selectedMode = mode.getMode();
      Color sides = "Lines".equals(selectedMode) ? null : colorSides.getValue().toJavaColor();
      Color lines = "Sides".equals(selectedMode) ? null : colorLine.getValue().toJavaColor();
      BlockPos.Mutable position = new BlockPos.Mutable();
      for (int x = center.getX() - searchRadius; x <= center.getX() + searchRadius; x++) {
         for (int y = center.getY() - searchRadius; y <= center.getY() + searchRadius; y++) {
            for (int z = center.getZ() - searchRadius; z <= center.getZ() + searchRadius; z++) {
               position.set(x, y, z);
               if (mc.world.getBlockState(position).getBlock() != heldBlock) {
                  continue;
               }
               Box bounds = new Box(position);
               if (sides != null) {
                  Render3D.boxSides(bounds, sides);
               }
               if (lines != null) {
                  Render3D.boxLines(bounds, lines);
               }
            }
         }
      }
   }
}
