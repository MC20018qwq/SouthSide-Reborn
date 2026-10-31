package dev.southside.mixin;

import dev.southside.accessor.MutableVec3d;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

@Mixin({Vec3d.class})
public abstract class Vec3dMixin implements MutableVec3d {
   @Shadow
   @Final
   @Mutable
   public double x;
   @Shadow
   @Final
   @Mutable
   public double y;
   @Shadow
   @Final
   @Mutable
   public double z;

   @Override
   public void set(double d, double d2, double d3) {
      this.x = d;
      this.y = d2;
      this.z = d3;
   }
}
