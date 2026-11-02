package dev.southside.mixininterfaces;

import net.minecraft.util.math.Vec3d;

public interface PositionAccess {
   Vec3d getInterpolatedPosition();

   void setInterpolatedPosition(Vec3d position);

   Vec3d getTargetPosition();

   void setTargetPosition(Vec3d position);

   int getInterpolationTicks();

   void setInterpolationTicks(int ticks);
}
