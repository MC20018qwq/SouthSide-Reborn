package dev.southside.utils.render;

import org.lwjgl.opengl.GL45C;

public class ShaderStorageBuffer implements AutoCloseable {
   public int bufferId;

   public void uploadSubData(long offset, long size, long dataAddress) {
      if (this.supportsDirectStateAccess()) {
         GL45C.nglNamedBufferSubData(this.getId(), offset, size, dataAddress);
      } else {
         GL45C.glBindBuffer(37074, this.getId());
         GL45C.nglBufferSubData(37074, offset, size, dataAddress);
      }
   }

   public void bindRange(int bindingIndex, long offset, long size) {
      GL45C.glBindBufferRange(37074, bindingIndex, this.getId(), offset, size);
   }

   public void allocate(long size) {
      if (this.supportsDirectStateAccess()) {
         GL45C.glNamedBufferData(this.getId(), size, 35048);
      } else {
         GL45C.glBindBuffer(37074, this.getId());
         GL45C.nglBufferData(37074, size, 0L, 35048);
      }
   }

   public void bindBase(int bindingIndex) {
      GL45C.glBindBufferBase(37074, bindingIndex, this.getId());
   }

   @Override
   public void close() {
      if (this.bufferId != 0) {
         GL45C.glDeleteBuffers(this.bufferId);
      }

      this.bufferId = 0;
   }

   public final int getId() {
      if (this.bufferId == 0) {
         int newBufferId = !this.supportsDirectStateAccess() ? GL45C.glGenBuffers() : GL45C.glCreateBuffers();

         this.bufferId = newBufferId;
      }

      return this.bufferId;
   }

   public boolean supportsDirectStateAccess() {
      return false;
   }
}
