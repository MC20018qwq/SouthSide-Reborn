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
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;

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
      if (mc.player == null || mc.level == null || !(mc.player.getMainHandItem().getItem() instanceof BlockItem heldItem)) {
         return;
      }
      Block heldBlock = heldItem.getBlock();
      BlockPos center = mc.player.blockPosition();
      int searchRadius = radius.getValue().intValue();
      String selectedMode = mode.getMode();
      Color sides = "Lines".equals(selectedMode) ? null : colorSides.getValue().toJavaColor();
      Color lines = "Sides".equals(selectedMode) ? null : colorLine.getValue().toJavaColor();
      BlockPos.MutableBlockPos position = new BlockPos.MutableBlockPos();
      for (int x = center.getX() - searchRadius; x <= center.getX() + searchRadius; x++) {
         for (int y = center.getY() - searchRadius; y <= center.getY() + searchRadius; y++) {
            for (int z = center.getZ() - searchRadius; z <= center.getZ() + searchRadius; z++) {
               position.set(x, y, z);
               if (mc.level.getBlockState(position).getBlock() != heldBlock) {
                  continue;
               }
               AABB bounds = new AABB(position);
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
