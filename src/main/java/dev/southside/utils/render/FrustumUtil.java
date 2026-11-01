package dev.southside.utils.render;

import dev.southside.mixin.WorldRendererAccessor;
import dev.southside.utils.MinecraftInstance;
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
      Vec3d cameraPosition = MinecraftInstance.client.cameraEntity.getPos();
      return (isBoxVisible(entity.getBoundingBox()) || entity.shouldRender(cameraPosition.x, cameraPosition.y, cameraPosition.z));
   }

   public static boolean isBoxVisible(Box box) {
      Camera camera = MinecraftInstance.client.gameRenderer.getCamera();
      Frustum frustum = getFrustum();
      frustum.setPosition(camera.getPos().x, camera.getPos().y, camera.getPos().z);
      return frustum.isVisible(box);
   }

   public static Vec3d getCameraRelativePosition(float startX, float startY, float startZ, float endX, float endY, float endZ) {
      float tickDelta = MinecraftInstance.client.getRenderTickCounter().getTickDelta(false);
      double relativeX = (double)(startX + (endX - startX) * tickDelta) - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getX();
      double relativeY = (double)(startY + (endY - startY) * tickDelta) - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getY();
      double relativeZ = (double)(startZ + (endZ - startZ) * tickDelta) - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getZ();
      return new Vec3d(relativeX, relativeY, relativeZ);
   }
}
