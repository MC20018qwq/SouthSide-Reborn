package dev.southside.utils.render;

import org.lwjgl.opengl.GL45C;

public class UniformBuffer implements AutoCloseable {
   public int bufferId;

   public void bindBase() {
      GL45C.glBindBufferBase(35345, 0, this.getId());
   }

   public void uploadSubData(long offset, long size, long dataAddress) {
      if (this.supportsDirectStateAccess()) {
         GL45C.nglNamedBufferSubData(this.getId(), offset, size, dataAddress);
      } else {
         GL45C.glBindBuffer(35345, this.getId());
         GL45C.nglBufferSubData(35345, offset, size, dataAddress);
      }
   }

   public void bindRange(int bindingIndex, long offset, long size) {
      GL45C.glBindBufferRange(35345, bindingIndex, this.getId(), offset, size);
   }

   public void allocateStorage(long size) {
      if (this.supportsDirectStateAccess()) {
         GL45C.glNamedBufferData(this.getId(), size, 35048);
      } else {
         GL45C.glBindBuffer(35345, this.getId());
         GL45C.nglBufferData(35345, size, 0L, 35048);
      }
   }

   @Override
   public void close() {
      if (this.bufferId != 0) {
         GL45C.glDeleteBuffers(this.bufferId);
      }

      this.bufferId = 0;
   }

   public boolean supportsDirectStateAccess() {
      return false;
   }

   public final int getId() {
      if (this.bufferId == 0) {
         int newBufferId = !this.supportsDirectStateAccess() ? GL45C.glGenBuffers() : GL45C.glCreateBuffers();

         this.bufferId = newBufferId;
      }

      return this.bufferId;
   }
}
