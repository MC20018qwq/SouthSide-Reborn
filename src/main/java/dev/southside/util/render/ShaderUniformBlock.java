package dev.southside.util.render;

import dev.southside.render.GlProgram;
import lombok.Generated;
import org.lwjgl.opengl.GL45C;

public class ShaderUniformBlock {
   public final GlProgram program;
   public final int blockIndex;

   @Generated
   public int getBlockIndex() {
      return this.blockIndex;
   }

   @Generated
   public GlProgram getProgram() {
      return this.program;
   }

   public ShaderUniformBlock(GlProgram glProgram, String str) {
      this.program = glProgram;
      this.blockIndex = GL45C.glGetUniformBlockIndex(glProgram.getUniform(), str);
   }

   public void noop() {
   }

   public void bind() {
      GL45C.glUniformBlockBinding(this.program.getUniform(), this.blockIndex, 0);
   }
}
