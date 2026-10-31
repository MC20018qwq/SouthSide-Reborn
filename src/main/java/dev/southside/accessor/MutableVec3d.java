package dev.southside.accessor;

import net.minecraft.util.math.Vec3i;
import org.joml.Vector3d;

public interface MutableVec3d {
   void set(double d, double d2, double d3);

   void s();

   default void set(Vector3d vector3d) {
      this.set(vector3d.x, vector3d.y, vector3d.z);
   }

   void G();

   default void set(Vec3i vec3i) {
      this.set((double)vec3i.getX(), (double)vec3i.getY(), (double)vec3i.getZ());
   }
}
