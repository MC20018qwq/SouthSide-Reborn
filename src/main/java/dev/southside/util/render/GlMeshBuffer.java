package dev.southside.util.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.render.GlProgram;
import dev.southside.render.ShaderRegistry;
import dev.southside.util.MinecraftInstance;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import lombok.Generated;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormat.IndexType;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL45C;
import org.lwjgl.system.MemoryUtil;

public class GlMeshBuffer {
   public final int vertexBufferId;
   public final int indexBufferId;
   public final int vaoId;
   public ByteBuffer vertexData;
   public ByteBuffer indexData;
   public IndexType vertexFormatIndexType;
   public final VertexFormat vertexFormat;
   public final DrawMode vertexFormatDrawMode;
   public GlProgram shader;
   public Matrix4f matrix4f;
   public Framebuffer framebuffer;
   public Matrix4f projectionMatrix;
   public boolean skipUniformSetup;
   public FloatBuffer floatBuffer;
   public static FloatBuffer matrixUniformBuffer;
   public static FloatBuffer screenSizeBuffer;
   public static long screenSizeAddress;

   public void disableUniformSetup() {
      this.skipUniformSetup = true;
   }

   public GlMeshBuffer(VertexFormat vertexFormat, DrawMode drawMode) {
      this.vertexFormat = vertexFormat;
      this.vertexFormatDrawMode = drawMode;
      this.vertexBufferId = GlStateManager._glGenBuffers();
      this.indexBufferId = GlStateManager._glGenBuffers();
      this.vaoId = GlStateManager._glGenVertexArrays();
      int n = GL45C.glGetInteger(34965);
      GlStateManager._glBindVertexArray(this.vaoId);
      GlStateManager._glBindBuffer(34962, this.vertexBufferId);
      GlStateManager._glBindBuffer(34963, this.indexBufferId);
      vertexFormat.setupState();
      GlStateManager._glBindBuffer(34962, 0);
      GlStateManager._glBindBuffer(34963, n);
      GlStateManager._glBindVertexArray(0);
   }

   @Generated
   public void setShader(GlProgram glProgram) {
      this.shader = glProgram;
   }

   @Generated
   public void setProjectionMatrix(Matrix4f matrix4f) {
      this.projectionMatrix = matrix4f;
   }

   public void draw(int n) {
      if (this.shader != null) {
         int n2 = GL45C.glGetInteger(34229);
         int n3 = GL45C.glGetInteger(34965);
         this.uploadVertexBuffer(this.vertexData);
         this.uploadIndexBuffer(this.indexData, n3);
         this.shader.bind();
         if (!this.skipUniformSetup) {
            if (!this.shader.hasUniformBlocks()) {
               ShaderUniform uniform = this.shader.getUniform("ProjMat");
               ShaderUniform shaderUniform;
               Matrix4f matrix4f;
               if (this.projectionMatrix != null) {
                  ShaderUniform shaderUniform2 = uniform;
                  matrix4f = this.projectionMatrix;
                  shaderUniform = shaderUniform2;
               } else {
                  matrix4f = RenderSystem.getProjectionMatrix();
                  shaderUniform = uniform;
               }

               shaderUniform.setMatrix4Buffer(matrix4f);
               Camera camera = MinecraftInstance.client.gameRenderer.getCamera();
               Matrix4f matrix4f2 = new Matrix4f().rotation(camera.getRotation().conjugate(new Quaternionf()));
               matrix4f2.mul(RenderSystem.getModelViewStack());
               this.shader.getUniform("ModelMat").setMatrix4Buffer(matrix4f2);
               this.shader
                  .getUniform("ScreenSize")
                  .queueFloat2((float)MinecraftInstance.client.getFramebuffer().textureWidth, (float)MinecraftInstance.client.getFramebuffer().textureHeight);
            } else {
               UniformBuffer orCreateUniformBlock = ShaderRegistry.getOrCreateUniformBlock("matrix");
               orCreateUniformBlock.bindBase();
               if (this.floatBuffer == null) {
                  this.floatBuffer = MemoryUtil.memAllocFloat(64);
               }

               Camera camera2 = MinecraftInstance.client.gameRenderer.getCamera();
               Matrix4f matrix4f3 = new Matrix4f().rotation(camera2.getRotation().conjugate(new Quaternionf()));
               matrix4f3.mul(RenderSystem.getModelViewStack());
               matrix4f3.get(this.floatBuffer);
               orCreateUniformBlock.uploadSubData(64L, 64L, MemoryUtil.memAddress0(this.floatBuffer));
            }
         }

         this.shader.flushUniforms();
         GlStateManager._glBindVertexArray(this.vaoId);
         GlStateManager._glBindBuffer(34962, this.vertexBufferId);
         GlStateManager._glBindBuffer(34963, this.indexBufferId);
         BufferRenderer.resetCurrentVertexBuffer();
         GlStateManager._drawElements(this.vertexFormatDrawMode.glMode, n, 5125, 0L * (long)this.vertexFormatIndexType.size);
         GlStateManager._glBindVertexArray(n2);
         GlStateManager._glBindBuffer(34963, n3);
         GlStateManager._glBindBuffer(34962, 0);
         this.shader.restorePreviousProgram();
      }
   }

   public static void uploadMatrixUniforms(Matrix4f matrix4f) {
      UniformBuffer orCreateUniformBlock = ShaderRegistry.getOrCreateUniformBlock("matrix");
      MinecraftInstance.client.getWindow();
      if (matrixUniformBuffer == null) {
         matrixUniformBuffer = MemoryUtil.memAllocFloat(64);
      }

      if (screenSizeBuffer == null) {
         screenSizeBuffer = MemoryUtil.memAllocFloat(8);
         screenSizeAddress = MemoryUtil.memAddress0(screenSizeBuffer);
      }

      matrix4f.get(matrixUniformBuffer);
      MemoryUtil.memPutFloat(screenSizeAddress, (float)MinecraftInstance.client.getFramebuffer().textureWidth);
      MemoryUtil.memPutFloat(screenSizeAddress + 4L, (float)MinecraftInstance.client.getFramebuffer().textureHeight);
      orCreateUniformBlock.uploadSubData(0L, 64L, MemoryUtil.memAddress0(matrixUniformBuffer));
      orCreateUniformBlock.uploadSubData(128L, 8L, screenSizeAddress);
   }

   public void setIndexData(ByteBuffer byteBuffer, IndexType indexType) {
      this.indexData = byteBuffer;
      this.vertexFormatIndexType = indexType;
   }

   public void uploadIndexBuffer(ByteBuffer byteBuffer, int n) {
      GlStateManager._glBindBuffer(34963, this.indexBufferId);
      GlStateManager._glBufferData(34963, byteBuffer, 35048);
      GlStateManager._glBindBuffer(34963, n);
   }

   public GlProgram getShader() {
      return this.shader;
   }

   public void uploadVertexBuffer(ByteBuffer byteBuffer) {
      GlStateManager._glBindBuffer(34962, this.vertexBufferId);
      GlStateManager._glBufferData(34962, byteBuffer, 35048);
      GlStateManager._glBindBuffer(34962, 0);
   }

   public void setVertexData(ByteBuffer byteBuffer) {
      this.vertexData = byteBuffer;
   }

   @Generated
   public void setFramebuffer(Framebuffer framebuffer) {
      this.framebuffer = framebuffer;
   }

   public int getFramebufferId(Framebuffer framebuffer) {
      return framebuffer.fbo;
   }

   @Generated
   public void setModelViewMatrix(Matrix4f matrix4f) {
      this.matrix4f = matrix4f;
   }
}
