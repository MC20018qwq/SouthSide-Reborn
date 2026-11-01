package dev.southside.utils.render;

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

   public ShaderUniformBlock(GlProgram program, String name) {
      this.program = program;
      this.blockIndex = GL45C.glGetUniformBlockIndex(program.getProgramId(), name);
   }

   public void noop() {
   }

   public void bind() {
      GL45C.glUniformBlockBinding(this.program.getProgramId(), this.blockIndex, 0);
   }
}
