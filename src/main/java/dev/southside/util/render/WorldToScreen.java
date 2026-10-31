package dev.southside.util.render;

import dev.southside.util.MinecraftInstance;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.render.Camera;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

public class WorldToScreen {
   public static final Vector4f vector4f = new Vector4f();
   public static final Vector4f scratchVec4B = new Vector4f();
   public static final Vector4f scratchVec4C = new Vector4f();
   public static final Vector3d vector3d = new Vector3d();
   public static final Vector3d negatedCameraPos = new Vector3d();
   public static Matrix4f modelViewMatrix = new Matrix4f();
   public static Matrix4f projectionMatrix = new Matrix4f();
   public static Matrix4f positionMatrix = new Matrix4f();
   public static double scaleFactor;

   public static Vec3d worldToScreen(Vec3d vec3d) {
      Camera camera = MinecraftInstance.client.getEntityRenderDispatcher().camera;
      int height = MinecraftInstance.client.getWindow().getHeight();
      int[] ns = new int[4];
      GL11.glGetIntegerv(2978, ns);
      Vector3f vector3f = new Vector3f();
      double d = vec3d.x - camera.getPos().x;
      double d2 = vec3d.y - camera.getPos().y;
      double d3 = vec3d.z - camera.getPos().z;
      Vector4f vector4f = new Vector4f((float)d, (float)d2, (float)d3, 1.0F).mul(modelViewMatrix);
      Matrix4f matrix4f = new Matrix4f(positionMatrix);
      Matrix4f matrix4f2 = new Matrix4f(projectionMatrix);
      matrix4f.mul(matrix4f2).project(vector4f.x(), vector4f.y(), vector4f.z(), ns, vector3f);
      return new Vec3d((double)vector3f.x / scaleFactor, (double)((float)height - vector3f.y) / scaleFactor, (double)vector3f.z);
   }

   public static Vec2f getBoxScreenCenter(double d, double d2, double d3, double d4, double d5) {
      Box box = new Box(d - d4, d2, d3 - d4, d + d4, d2 + d5, d3 + d4);
      List<Vec3d> vec3ds = Arrays.asList(
         new Vec3d(box.minX, box.minY, box.minZ),
         new Vec3d(box.minX, box.maxY, box.minZ),
         new Vec3d(box.maxX, box.minY, box.minZ),
         new Vec3d(box.maxX, box.maxY, box.minZ),
         new Vec3d(box.minX, box.minY, box.maxZ),
         new Vec3d(box.minX, box.maxY, box.maxZ),
         new Vec3d(box.maxX, box.minY, box.maxZ),
         new Vec3d(box.maxX, box.maxY, box.maxZ)
      );
      Vector4d vector4d = null;

      for (Vec3d vec3d : vec3ds) {
         vec3d = worldToScreen(vec3d);
         if (vec3d.z >= 0.0 && vec3d.z < 1.0) {
            if (vector4d == null) {
               vector4d = new Vector4d(vec3d.x, vec3d.y, vec3d.z, 0.0);
            }

            vector4d = new Vector4d(Math.min(vec3d.x, vector4d.x()), Math.min(vec3d.y, vector4d.y()), Math.max(vec3d.x, vector4d.z()), Math.max(vec3d.y, vector4d.w()));
         }
      }

      return vector4d == null ? null : new Vec2f((float)(vector4d.x() + (vector4d.z() - vector4d.x()) / 2.0), (float)(vector4d.y() - 2.0));
   }

   public static void updateMatrices(Matrix4f matrix4f, Matrix4f matrix4f2, Matrix4f matrix4f3) {
      modelViewMatrix.set(matrix4f);
      projectionMatrix.set(matrix4f2);
      positionMatrix.set(matrix4f3);
      vector3d.set(MinecraftInstance.client.gameRenderer.getCamera().getPos().toVector3f());
      negatedCameraPos.set(vector3d);
      negatedCameraPos.negate();
      scaleFactor = MinecraftInstance.client.getWindow().getScaleFactor();
   }
}
