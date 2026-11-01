package dev.southside.utils.player;

import net.minecraft.util.math.Vec3d;

public interface PositionAccess {
   void setPosition(Vec3d vec3d);

   void setTicks(int n);

   Vec3d getPosition();

   void setPrevPosition(Vec3d vec3d);

   Vec3d getPrevPosition();

   int getTicks();
}
