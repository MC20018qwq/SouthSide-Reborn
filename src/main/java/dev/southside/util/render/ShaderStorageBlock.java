package dev.southside.util.render;

import dev.southside.render.GlProgram;
import lombok.Generated;
import org.lwjgl.opengl.GL45C;

public class ShaderStorageBlock {
   public final GlProgram program;
   public final int blockIndex;

   @Generated
   public int getBlockIndex() {
      return this.blockIndex;
   }

   public void bindTo(int n) {
      GL45C.glShaderStorageBlockBinding(this.program.getUniform(), this.blockIndex, n);
   }

   public ShaderStorageBlock(GlProgram glProgram, int n) {
      this.program = glProgram;
      this.blockIndex = n;
   }

   @Generated
   public GlProgram getProgram() {
      return this.program;
   }

   public void noop() {
   }
}
