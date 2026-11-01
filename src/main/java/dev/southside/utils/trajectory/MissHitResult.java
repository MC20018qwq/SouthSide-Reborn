package dev.southside.utils.trajectory;

import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.Vec3d;

public class MissHitResult extends HitResult {
   protected MissHitResult(Vec3d vec3d) {
      super(vec3d);
   }

   @Override
   public Type getType() {
      return Type.MISS;
   }
}
