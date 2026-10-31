package dev.southside.render;

import dev.southside.util.render.ShaderStorageBlock;
import dev.southside.util.render.ShaderUniform;
import dev.southside.util.render.ShaderUniformBlock;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import lombok.Generated;
import org.lwjgl.opengl.GL45C;

public class GlProgram {
   public static int currentProgramId;
   public int previousProgram;
   public int programId;
   public final Map<Integer, ShaderStorageBlock> shaderStorageBlocks = new Object2ObjectOpenHashMap<>();
   public final Map<String, ShaderUniformBlock> uniformBlocks = new Object2ObjectOpenHashMap<>();
   public final Map<String, ShaderUniform> uniforms = new Object2ObjectOpenHashMap<>();

   public void bind() {
      currentProgramId = GL45C.glGetInteger(35725);
      this.previousProgram = currentProgramId;
      if (currentProgramId != this.programId) {
         GL45C.glUseProgram(this.programId);
         currentProgramId = this.programId;
      }
   }

   public ShaderUniform getUniform(String str) {
      return this.uniforms.computeIfAbsent(str, var2 -> this.getUniform(str, var2));
   }

   public void getUniformBlock(String str) {
      ShaderUniformBlock shaderUniformBlock = this.uniformBlocks.computeIfAbsent(str, var2x -> this.createUniformBlock(str, var2x));
      shaderUniformBlock.bind();
   }

   public void delete() {
      GL45C.glDeleteProgram(this.programId);
      this.programId = 0;
   }

   public GlProgram(int n) {
      this.programId = n;
      GL45C.glBindFragDataLocation(n, 0, "fragColor");
   }

   public ShaderUniformBlock createUniformBlock(String str, String str2) {
      return new ShaderUniformBlock(this, str);
   }

   public void getUniform(int n, int n2) {
      ShaderStorageBlock shaderStorageBlock = this.shaderStorageBlocks.computeIfAbsent(n, var2x -> this.getUniform(n, var2x));
      shaderStorageBlock.bindTo(n2);
   }

   public ShaderUniform getUniform(String str, String str2) {
      return new ShaderUniform(this, str);
   }

   public void flushUniforms() {
      for (ShaderUniform shaderUniform : this.uniforms.values()) {
         shaderUniform.flushPending();
      }

      for (ShaderUniformBlock shaderUniformBlock : this.uniformBlocks.values()) {
         shaderUniformBlock.noop();
      }
   }

   @Generated
   public int getUniform() {
      return this.programId;
   }

   public void restorePreviousProgram() {
      GL45C.glUseProgram(this.previousProgram);
      currentProgramId = this.previousProgram;
   }

   public boolean hasUniformBlocks() {
      boolean flag;
      if (!this.uniformBlocks.isEmpty()) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public ShaderStorageBlock getUniform(int n, Integer integer) {
      return new ShaderStorageBlock(this, n);
   }
}
