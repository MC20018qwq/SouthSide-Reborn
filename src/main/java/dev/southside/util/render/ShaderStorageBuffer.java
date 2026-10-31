package dev.southside.util.render;

import org.lwjgl.opengl.GL45C;

public class ShaderStorageBuffer implements AutoCloseable {
   public int bufferId;

   public void uploadSubData(long l, long l2, long l3) {
      if (this.supportsDirectStateAccess()) {
         GL45C.nglNamedBufferSubData(this.getId(), l, l2, l3);
      } else {
         GL45C.glBindBuffer(37074, this.getId());
         GL45C.nglBufferSubData(37074, l, l2, l3);
      }
   }

   public void bindRange(int n, long l, long l2) {
      GL45C.glBindBufferRange(37074, n, this.getId(), l, l2);
   }

   public void allocate(long l) {
      if (this.supportsDirectStateAccess()) {
         GL45C.glNamedBufferData(this.getId(), l, 35048);
      } else {
         GL45C.glBindBuffer(37074, this.getId());
         GL45C.nglBufferData(37074, l, 0L, 35048);
      }
   }

   public void bindBase(int n) {
      GL45C.glBindBufferBase(37074, n, this.getId());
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
         int n;
         if (!this.supportsDirectStateAccess()) {
            n = GL45C.glGenBuffers();
         } else {
            n = GL45C.glCreateBuffers();
         }

         this.bufferId = n;
      }

      return this.bufferId;
   }

   public boolean supportsDirectStateAccess() {
      return false;
   }
}
