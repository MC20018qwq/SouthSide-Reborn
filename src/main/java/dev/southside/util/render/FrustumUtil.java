package dev.southside.util.render;

import dev.southside.mixin.WorldRendererAccessor;
import dev.southside.util.MinecraftInstance;
import lombok.Generated;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class FrustumUtil {
   public static Frustum getFrustum() {
      return ((WorldRendererAccessor)MinecraftInstance.client.worldRenderer).getFrustum();
   }

   @Generated
   private FrustumUtil() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static boolean isEntityVisible(Entity entity) {
      Vec3d pos = MinecraftInstance.client.cameraEntity.getPos();
      boolean flag;
      if (!isBoxVisible(entity.getBoundingBox()) && !entity.shouldRender(pos.x, pos.y, pos.z)) {
         flag = false;
      } else {
         flag = true;
      }

      return flag;
   }

   public static boolean isBoxVisible(Box box) {
      Camera camera = MinecraftInstance.client.gameRenderer.getCamera();
      Frustum frustum = getFrustum();
      frustum.setPosition(camera.getPos().x, camera.getPos().y, camera.getPos().z);
      return frustum.isVisible(box);
   }

   public static Vec3d getCameraRelativePosition(float f, float f2, float f3, float f4, float f5, float f6) {
      float tickDelta = MinecraftInstance.client.getRenderTickCounter().getTickDelta(false);
      double x = (double)(f + (f4 - f) * tickDelta) - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getX();
      double y = (double)(f2 + (f5 - f2) * tickDelta) - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getY();
      double z = (double)(f3 + (f6 - f3) * tickDelta) - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getZ();
      return new Vec3d(x, y, z);
   }
}
