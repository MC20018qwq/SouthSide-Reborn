package dev.southside.utils.render;

import dev.southside.utils.MinecraftInstance;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public class WorldToScreen {
   public static final Vector3d cameraPosition = new Vector3d();
   public static final Vector3d negatedCameraPosition = new Vector3d();
   public static Matrix4f modelViewMatrix = new Matrix4f();
   public static Matrix4f projectionMatrix = new Matrix4f();
   public static Matrix4f positionMatrix = new Matrix4f();
   public static double scaleFactor;

   public static Vec3 worldToScreen(Vec3 worldPosition) {
      Camera camera = MinecraftInstance.client.getEntityRenderDispatcher().camera;
      int windowHeight = MinecraftInstance.client.getWindow().getScreenHeight();
      int[] viewport = new int[4];
      GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
      Vector3f projectedPosition = new Vector3f();
      double relativeX = worldPosition.x - camera.position().x;
      double relativeY = worldPosition.y - camera.position().y;
      double relativeZ = worldPosition.z - camera.position().z;
      Vector4f viewPosition = new Vector4f((float)relativeX, (float)relativeY, (float)relativeZ, 1.0F).mul(modelViewMatrix);
      Matrix4f combinedMatrix = new Matrix4f(positionMatrix);
      Matrix4f projectionCopy = new Matrix4f(projectionMatrix);
      combinedMatrix.mul(projectionCopy).project(viewPosition.x(), viewPosition.y(), viewPosition.z(), viewport, projectedPosition);
      return new Vec3((double)projectedPosition.x / scaleFactor, (double)((float)windowHeight - projectedPosition.y) / scaleFactor, (double)projectedPosition.z);
   }

   public static Vec2 getBoxScreenCenter(double x, double y, double z, double halfWidth, double height) {
      AABB box = new AABB(x - halfWidth, y, z - halfWidth, x + halfWidth, y + height, z + halfWidth);
      List<Vec3> corners = Arrays.asList(
         new Vec3(box.minX, box.minY, box.minZ),
         new Vec3(box.minX, box.maxY, box.minZ),
         new Vec3(box.maxX, box.minY, box.minZ),
         new Vec3(box.maxX, box.maxY, box.minZ),
         new Vec3(box.minX, box.minY, box.maxZ),
         new Vec3(box.minX, box.maxY, box.maxZ),
         new Vec3(box.maxX, box.minY, box.maxZ),
         new Vec3(box.maxX, box.maxY, box.maxZ)
      );
      Vector4d screenBounds = null;

      for (Vec3 corner : corners) {
         corner = worldToScreen(corner);
         if (corner.z >= 0.0 && corner.z < 1.0 && Double.isFinite(corner.x) && Double.isFinite(corner.y)) {
            if (screenBounds == null) {
               screenBounds = new Vector4d(corner.x, corner.y, corner.x, corner.y);
            }

            screenBounds = new Vector4d(Math.min(corner.x, screenBounds.x()), Math.min(corner.y, screenBounds.y()), Math.max(corner.x, screenBounds.z()), Math.max(corner.y, screenBounds.w()));
         }
      }

      return screenBounds == null ? null : new Vec2((float)(screenBounds.x() + (screenBounds.z() - screenBounds.x()) / 2.0), (float)(screenBounds.y() - 2.0));
   }

   public static void updateMatrices(Matrix4f modelView, Matrix4f projection, Matrix4f position) {
      modelViewMatrix.set(modelView);
      projectionMatrix.set(projection);
      positionMatrix.set(position);
      cameraPosition.set(MinecraftInstance.client.gameRenderer.getMainCamera().position().toVector3f());
      negatedCameraPosition.set(cameraPosition);
      negatedCameraPosition.negate();
      scaleFactor = MinecraftInstance.client.getWindow().getGuiScale();
   }
}
