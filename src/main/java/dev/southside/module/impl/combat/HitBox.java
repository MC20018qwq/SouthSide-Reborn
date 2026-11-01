package dev.southside.module.impl.combat;

import dev.southside.module.Category;
import dev.southside.module.Module;
import cc.polyfrost.oneconfig.config.options.impl.Slider;
import net.minecraft.util.math.Box;

public class HitBox extends Module {
   public Slider horizontalExpansion = new Slider("XZExpand", 1.0, 0.0, 5.0, 0.01);
   public Slider verticalExpansion = new Slider("YExpand", 0.0, 0.0, 5.0, 0.01);

   public HitBox() {
      super(Category.Combat, "HitBox", "HitBox");
   }

   public Box expandBoundingBox(Box bounds) {
      double horizontal = (double)(this.horizontalExpansion.getValue().floatValue() / 2.0F);
      double vertical = (double)(this.verticalExpansion.getValue().floatValue() / 2.0F);
      return new Box(
         bounds.minX - horizontal, bounds.minY - vertical, bounds.minZ - horizontal,
         bounds.maxX + horizontal, bounds.maxY + vertical, bounds.maxZ + horizontal
      );
   }
}
