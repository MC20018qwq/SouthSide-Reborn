package dev.southside.util.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.southside.render.GlProgram;
import dev.southside.util.MinecraftInstance;
import java.awt.Color;
import java.nio.ByteBuffer;
import lombok.Generated;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormat.DrawMode;
import net.minecraft.client.render.VertexFormat.IndexType;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4fStack;
import org.lwjgl.system.MemoryUtil;

public class MeshBuilder {
   public final GlMeshBuffer glRenderer;
   public MatrixStack matrixStack;
   public final VertexFormat vertexFormat;
   public final DrawMode vertexFormatDrawMode;
   public final int vertexSize;
   public final int firstVertexCount;
   public ByteBuffer vertexData;
   public long vertexDataAddress;
   public long vertexWritePointer;
   public ByteBuffer indexData;
   public long indexDataAddress;
   public int vertexCount;
   public int indexCount;
   public boolean building;
   public boolean worldSpace;

   public int vertex() {
      this.ensureCapacity(1, 0);
      return this.vertexCount++;
   }

   public MeshBuilder color(int n) {
      return this.color(new Color(n));
   }

   public void flush() {
      Matrix4fStack modelViewStack = RenderSystem.getModelViewStack();
      modelViewStack.pushMatrix();
      if (this.matrixStack != null) {
         modelViewStack.mul(this.matrixStack.peek().getPositionMatrix());
      }

      if (this.worldSpace) {
         Vec3d pos = MinecraftInstance.client.gameRenderer.getCamera().getPos();
         modelViewStack.translate(0.0F, (float)(-pos.y), 0.0F);
      }

      this.glRenderer.draw(this.indexCount);
      modelViewStack.popMatrix();
   }

   public void ensureTriangleCapacity() {
      this.ensureCapacity(3, 3);
   }

   public void addQuad(int n, int n2, int n3, int n4) {
      this.ensureQuadCapacity();
      long l = this.indexDataAddress + (long)this.indexCount * 4L;
      MemoryUtil.memPutInt(l, n);
      MemoryUtil.memPutInt(l + 4L, n2);
      MemoryUtil.memPutInt(l + 8L, n3);
      MemoryUtil.memPutInt(l + 12L, n3);
      MemoryUtil.memPutInt(l + 16L, n4);
      MemoryUtil.memPutInt(l + 20L, n);
      this.indexCount += 6;
   }

   public void ensureLineCapacity() {
      this.ensureCapacity(2, 2);
   }

   public GlProgram getShader() {
      return this.glRenderer.getShader();
   }

   public void ensureCapacity(int n, int n2) {
      if ((this.vertexCount + n) * this.vertexSize >= this.vertexData.capacity()) {
         int vertexDataSize = this.getVertexDataSize();
         int n3 = this.vertexData.capacity() * 2;
         ByteBuffer byteBuffer = MemoryUtil.memAlloc(n3);
         MemoryUtil.memCopy(MemoryUtil.memAddress0(this.vertexData), MemoryUtil.memAddress0(byteBuffer), (long)vertexDataSize);
         this.vertexData = byteBuffer;
         this.vertexDataAddress = MemoryUtil.memAddress0(this.vertexData);
         this.vertexWritePointer = this.vertexDataAddress + (long)vertexDataSize;
      }

      if ((this.indexCount + n2) * 4 >= this.indexData.capacity()) {
         int n4 = this.indexData.capacity() * 2;
         ByteBuffer byteBuffer2 = MemoryUtil.memAlloc(n4);
         MemoryUtil.memCopy(MemoryUtil.memAddress0(this.indexData), MemoryUtil.memAddress0(byteBuffer2), (long)this.indexCount * 4L);
         MemoryUtil.memFree(this.indexData);
         this.indexData = byteBuffer2;
         this.indexDataAddress = MemoryUtil.memAddress0(this.indexData);
      }
   }

   public MeshBuilder addVertex(double d, double d2, double d3) {
      return this.addVertex((float)d, (float)d2, (float)d3);
   }

   public MeshBuilder(GlProgram glProgram, VertexFormat vertexFormat, DrawMode drawMode) {
      this.glRenderer = new GlMeshBuffer(vertexFormat, drawMode);
      this.glRenderer.setShader(glProgram);
      this.vertexFormat = vertexFormat;
      this.vertexFormatDrawMode = drawMode;
      this.indexData = MemoryUtil.memAlloc(2048);
      this.indexDataAddress = MemoryUtil.memAddress0(this.indexData);
      this.vertexData = MemoryUtil.memAlloc(1024);
      this.vertexWritePointer = this.vertexDataAddress = MemoryUtil.memAddress0(this.vertexData);
      this.vertexSize = vertexFormat.getVertexSizeByte();
      this.firstVertexCount = drawMode.firstVertexCount;
   }

   public void enableWorldSpace() {
      this.worldSpace = true;
   }

   public void disableWorldSpace() {
      this.worldSpace = false;
   }

   public MeshBuilder(GlMeshBuffer glMeshBuffer) {
      this.glRenderer = glMeshBuffer;
      this.vertexFormat = glMeshBuffer.vertexFormat;
      this.vertexFormatDrawMode = glMeshBuffer.vertexFormatDrawMode;
      this.indexData = MemoryUtil.memAlloc(2048);
      this.indexDataAddress = MemoryUtil.memAddress0(this.indexData);
      this.vertexData = MemoryUtil.memAlloc(1024);
      this.vertexWritePointer = this.vertexDataAddress = MemoryUtil.memAddress0(this.vertexData);
      this.vertexSize = this.vertexFormat.getVertexSizeByte();
      this.firstVertexCount = this.vertexFormatDrawMode.firstVertexCount;
   }

   public void addLine(int n, int n2) {
      this.ensureLineCapacity();
      long l = this.indexDataAddress + (long)this.indexCount * 4L;
      MemoryUtil.memPutInt(l, n);
      MemoryUtil.memPutInt(l + 4L, n2);
      this.indexCount += 2;
   }

   @Generated
   public int getVertexCount() {
      return this.vertexCount;
   }

   public void begin() {
      if (this.building) {
         throw new IllegalStateException("Mesh.begin() called while already building.");
      } else {
         this.building = true;
         this.vertexWritePointer = this.vertexDataAddress;
         this.vertexCount = 0;
         this.indexCount = 0;
      }
   }

   public MeshBuilder setMatrixStack(MatrixStack matrixStack) {
      this.matrixStack = matrixStack;
      return this;
   }

   @Generated
   public int getIndexCount() {
      return this.indexCount;
   }

   public int getVertexDataSize() {
      return (int)(this.vertexWritePointer - this.vertexDataAddress);
   }

   public MeshBuilder addVertex(float f, float f2) {
      return this.addVertex(f, f2, 0.0F);
   }

   public MeshBuilder color(float f, float f2, float f3, float f4) {
      return this.color((int)f * 255, (int)f2 * 255, (int)f3 * 255, (int)f4 * 255);
   }

   public void end() {
      if (!this.building) {
         throw new IllegalStateException("Mesh.end() called while not building.");
      } else {
         this.building = false;
         this.glRenderer.setIndexData(this.getIndexBuffer(), IndexType.INT);
         this.glRenderer.setVertexData(this.getVertexBuffer());
      }
   }

   public MeshBuilder color(Color color2) {
      return this.color(color2.getRed(), color2.getGreen(), color2.getBlue(), color2.getAlpha());
   }

   public MeshBuilder addVertex(double d, double d2) {
      return this.addVertex(d, d2, 0.0);
   }

   @Generated
   public boolean isBuilding() {
      return this.building;
   }

   public ByteBuffer getIndexBuffer() {
      this.indexData.limit(this.indexCount * 4);
      return this.indexData;
   }

   public ByteBuffer getVertexBuffer() {
      this.vertexData.limit(this.getVertexDataSize());
      return this.vertexData;
   }

   public void ensureQuadCapacity() {
      this.ensureCapacity(4, 6);
   }

   public MeshBuilder color(int n, int n2, int n3, int n4) {
      long vertexWritePointer = this.vertexWritePointer;
      MemoryUtil.memPutByte(vertexWritePointer, (byte)n);
      MemoryUtil.memPutByte(vertexWritePointer + 1L, (byte)n2);
      MemoryUtil.memPutByte(vertexWritePointer + 2L, (byte)n3);
      MemoryUtil.memPutByte(vertexWritePointer + 3L, (byte)n4);
      this.vertexWritePointer += 4L;
      return this;
   }

   public MeshBuilder addVertex(float f, float f2, float f3) {
      long vertexWritePointer = this.vertexWritePointer;
      if (this.worldSpace) {
         float f4 = (float)((double)f - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getX());
         float f5 = (float)((double)f3 - MinecraftInstance.client.getEntityRenderDispatcher().camera.getPos().getZ());
         MemoryUtil.memPutFloat(vertexWritePointer, f4);
         MemoryUtil.memPutFloat(vertexWritePointer + 4L, f2);
         MemoryUtil.memPutFloat(vertexWritePointer + 8L, f5);
      } else {
         MemoryUtil.memPutFloat(vertexWritePointer, f);
         MemoryUtil.memPutFloat(vertexWritePointer + 4L, f2);
         MemoryUtil.memPutFloat(vertexWritePointer + 8L, f3);
      }

      this.vertexWritePointer += 12L;
      return this;
   }

   public void draw() {
      this.end();
      GlStateManagerUtil.disableDepth();
      GlStateManagerUtil.enableBlend();
      GlStateManagerUtil.disableCull();
      this.flush();
   }

   public void addTriangle(int n, int n2, int n3) {
      this.ensureTriangleCapacity();
      long l = this.indexDataAddress + (long)this.indexCount * 4L;
      MemoryUtil.memPutInt(l, n);
      MemoryUtil.memPutInt(l + 4L, n2);
      MemoryUtil.memPutInt(l + 8L, n3);
      this.indexCount += 3;
   }
}
