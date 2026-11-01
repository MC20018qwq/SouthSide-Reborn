package dev.southside.render;

import dev.southside.utils.render.ShaderStorageBlock;
import dev.southside.utils.render.ShaderUniform;
import dev.southside.utils.render.ShaderUniformBlock;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import lombok.Generated;
import org.lwjgl.opengl.GL45C;

public class GlProgram {
   public static int currentProgramId;
   public int previousProgramId;
   public int programId;
   public final Map<Integer, ShaderStorageBlock> shaderStorageBlocks = new Object2ObjectOpenHashMap<>();
   public final Map<String, ShaderUniformBlock> uniformBlocks = new Object2ObjectOpenHashMap<>();
   public final Map<String, ShaderUniform> uniforms = new Object2ObjectOpenHashMap<>();

   public void bind() {
      currentProgramId = GL45C.glGetInteger(35725);
      this.previousProgramId = currentProgramId;
      if (currentProgramId != this.programId) {
         GL45C.glUseProgram(this.programId);
         currentProgramId = this.programId;
      }
   }

   public ShaderUniform getUniform(String name) {
      return this.uniforms.computeIfAbsent(name, cacheKey -> this.createUniform(name, cacheKey));
   }

   public void bindUniformBlock(String name) {
      ShaderUniformBlock block = this.uniformBlocks.computeIfAbsent(name, cacheKey -> this.createUniformBlock(name, cacheKey));
      block.bind();
   }

   public void delete() {
      GL45C.glDeleteProgram(this.programId);
      this.programId = 0;
   }

   public GlProgram(int programId) {
      this.programId = programId;
      GL45C.glBindFragDataLocation(programId, 0, "fragColor");
   }

   public ShaderUniformBlock createUniformBlock(String name, String ignoredCacheKey) {
      return new ShaderUniformBlock(this, name);
   }

   public void bindStorageBlock(int blockIndex, int bindingIndex) {
      ShaderStorageBlock block = this.shaderStorageBlocks.computeIfAbsent(blockIndex, cacheKey -> this.createStorageBlock(blockIndex, cacheKey));
      block.bindTo(bindingIndex);
   }

   public ShaderUniform createUniform(String name, String ignoredCacheKey) {
      return new ShaderUniform(this, name);
   }

   public void flushUniforms() {
      for (ShaderUniform uniform : this.uniforms.values()) {
         uniform.flushPending();
      }

      for (ShaderUniformBlock block : this.uniformBlocks.values()) {
         block.noop();
      }
   }

   @Generated
   public int getProgramId() {
      return this.programId;
   }

   public void restorePreviousProgram() {
      GL45C.glUseProgram(this.previousProgramId);
      currentProgramId = this.previousProgramId;
   }

   public boolean hasUniformBlocks() {
      return !this.uniformBlocks.isEmpty();
   }

   public ShaderStorageBlock createStorageBlock(int blockIndex, Integer ignoredCacheKey) {
      return new ShaderStorageBlock(this, blockIndex);
   }
}
