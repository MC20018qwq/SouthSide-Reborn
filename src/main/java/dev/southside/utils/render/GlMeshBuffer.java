package dev.southside.utils.render;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.render.GlProgram;
import dev.southside.render.ShaderRegistry;
import dev.southside.utils.MinecraftInstance;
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
   public IndexType indexType;
   public final VertexFormat vertexFormat;
   public final DrawMode drawMode;
   public GlProgram shader;
   public Matrix4f modelViewMatrix;
   public Framebuffer framebuffer;
   public Matrix4f projectionMatrix;
   public boolean skipUniformSetup;
   public FloatBuffer modelViewBuffer;
   public static FloatBuffer matrixUniformBuffer;
   public static FloatBuffer screenSizeBuffer;
   public static long screenSizeAddress;

   public void disableUniformSetup() {
      this.skipUniformSetup = true;
   }

   public GlMeshBuffer(VertexFormat vertexFormat, DrawMode drawMode) {
      this.vertexFormat = vertexFormat;
      this.drawMode = drawMode;
      this.vertexBufferId = GlStateManager._glGenBuffers();
      this.indexBufferId = GlStateManager._glGenBuffers();
      this.vaoId = GlStateManager._glGenVertexArrays();
      int previousIndexBufferId = GL45C.glGetInteger(34965);
      GlStateManager._glBindVertexArray(this.vaoId);
      GlStateManager._glBindBuffer(34962, this.vertexBufferId);
      GlStateManager._glBindBuffer(34963, this.indexBufferId);
      vertexFormat.setupState();
      GlStateManager._glBindBuffer(34962, 0);
      GlStateManager._glBindBuffer(34963, previousIndexBufferId);
      GlStateManager._glBindVertexArray(0);
   }

   @Generated
   public void setShader(GlProgram shader) {
      this.shader = shader;
   }

   @Generated
   public void setProjectionMatrix(Matrix4f projectionMatrix) {
      this.projectionMatrix = projectionMatrix;
   }

   public void draw(int indexCount) {
      if (this.shader != null) {
         int previousVaoId = GL45C.glGetInteger(34229);
         int previousIndexBufferId = GL45C.glGetInteger(34965);
         this.uploadVertexBuffer(this.vertexData);
         this.uploadIndexBuffer(this.indexData, previousIndexBufferId);
         this.shader.bind();
         if (!this.skipUniformSetup) {
            if (!this.shader.hasUniformBlocks()) {
               ShaderUniform projectionUniform = this.shader.getUniform("ProjMat");
               ShaderUniform selectedProjectionUniform;
               Matrix4f activeProjectionMatrix;
               if (this.projectionMatrix != null) {
                  activeProjectionMatrix = this.projectionMatrix;
                  selectedProjectionUniform = projectionUniform;
               } else {
                  activeProjectionMatrix = RenderSystem.getProjectionMatrix();
                  selectedProjectionUniform = projectionUniform;
               }

               selectedProjectionUniform.setMatrix4Buffer(activeProjectionMatrix);
               Camera camera = MinecraftInstance.client.gameRenderer.getCamera();
               Matrix4f modelViewMatrix = new Matrix4f().rotation(camera.getRotation().conjugate(new Quaternionf()));
               modelViewMatrix.mul(RenderSystem.getModelViewStack());
               this.shader.getUniform("ModelMat").setMatrix4Buffer(modelViewMatrix);
               this.shader
                  .getUniform("ScreenSize")
                  .queueFloat2((float)MinecraftInstance.client.getFramebuffer().textureWidth, (float)MinecraftInstance.client.getFramebuffer().textureHeight);
            } else {
               UniformBuffer matrixUniformBlock = ShaderRegistry.getOrCreateUniformBlock("matrix");
               matrixUniformBlock.bindBase();
               if (this.modelViewBuffer == null) {
                  this.modelViewBuffer = MemoryUtil.memAllocFloat(64);
               }

               Camera blockCamera = MinecraftInstance.client.gameRenderer.getCamera();
               Matrix4f blockModelViewMatrix = new Matrix4f().rotation(blockCamera.getRotation().conjugate(new Quaternionf()));
               blockModelViewMatrix.mul(RenderSystem.getModelViewStack());
               blockModelViewMatrix.get(this.modelViewBuffer);
               matrixUniformBlock.uploadSubData(64L, 64L, MemoryUtil.memAddress0(this.modelViewBuffer));
            }
         }

         this.shader.flushUniforms();
         GlStateManager._glBindVertexArray(this.vaoId);
         GlStateManager._glBindBuffer(34962, this.vertexBufferId);
         GlStateManager._glBindBuffer(34963, this.indexBufferId);
         BufferRenderer.resetCurrentVertexBuffer();
         GlStateManager._drawElements(this.drawMode.glMode, indexCount, 5125, 0L * (long)this.indexType.size);
         GlStateManager._glBindVertexArray(previousVaoId);
         GlStateManager._glBindBuffer(34963, previousIndexBufferId);
         GlStateManager._glBindBuffer(34962, 0);
         this.shader.restorePreviousProgram();
      }
   }

   public static void uploadMatrixUniforms(Matrix4f matrix) {
      UniformBuffer matrixUniformBlock = ShaderRegistry.getOrCreateUniformBlock("matrix");
      MinecraftInstance.client.getWindow();
      if (matrixUniformBuffer == null) {
         matrixUniformBuffer = MemoryUtil.memAllocFloat(64);
      }

      if (screenSizeBuffer == null) {
         screenSizeBuffer = MemoryUtil.memAllocFloat(8);
         screenSizeAddress = MemoryUtil.memAddress0(screenSizeBuffer);
      }

      matrix.get(matrixUniformBuffer);
      MemoryUtil.memPutFloat(screenSizeAddress, (float)MinecraftInstance.client.getFramebuffer().textureWidth);
      MemoryUtil.memPutFloat(screenSizeAddress + 4L, (float)MinecraftInstance.client.getFramebuffer().textureHeight);
      matrixUniformBlock.uploadSubData(0L, 64L, MemoryUtil.memAddress0(matrixUniformBuffer));
      matrixUniformBlock.uploadSubData(128L, 8L, screenSizeAddress);
   }

   public void setIndexData(ByteBuffer indexData, IndexType indexType) {
      this.indexData = indexData;
      this.indexType = indexType;
   }

   public void uploadIndexBuffer(ByteBuffer indexData, int previousIndexBufferId) {
      GlStateManager._glBindBuffer(34963, this.indexBufferId);
      GlStateManager._glBufferData(34963, indexData, 35048);
      GlStateManager._glBindBuffer(34963, previousIndexBufferId);
   }

   public GlProgram getShader() {
      return this.shader;
   }

   public void uploadVertexBuffer(ByteBuffer vertexData) {
      GlStateManager._glBindBuffer(34962, this.vertexBufferId);
      GlStateManager._glBufferData(34962, vertexData, 35048);
      GlStateManager._glBindBuffer(34962, 0);
   }

   public void setVertexData(ByteBuffer vertexData) {
      this.vertexData = vertexData;
   }

   @Generated
   public void setFramebuffer(Framebuffer framebuffer) {
      this.framebuffer = framebuffer;
   }

   public int getFramebufferId(Framebuffer framebuffer) {
      return framebuffer.fbo;
   }

   @Generated
   public void setModelViewMatrix(Matrix4f modelViewMatrix) {
      this.modelViewMatrix = modelViewMatrix;
   }
}
