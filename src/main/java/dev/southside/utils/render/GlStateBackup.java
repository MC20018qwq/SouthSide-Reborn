package dev.southside.utils.render;

import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL45;

final class GlStateBackup {
   private final int glVersion;
   private final int[] activeTexture = new int[1];
   private final int[] currentProgram = new int[1];
   private final int[] textureBinding = new int[1];
   private final int[] samplerBinding = new int[1];
   private final int[] arrayBufferBinding = new int[1];
   private final int[] vertexArrayBinding = new int[1];
   private final int[] polygonMode = new int[2];
   private final int[] viewport = new int[4];
   private final int[] scissorBox = new int[4];
   private final int[] blendSrcRgb = new int[1];
   private final int[] blendDstRgb = new int[1];
   private final int[] blendSrcAlpha = new int[1];
   private final int[] blendDstAlpha = new int[1];
   private final int[] blendEquationRgb = new int[1];
   private final int[] blendEquationAlpha = new int[1];
   private final boolean blendEnabled;
   private final boolean cullFaceEnabled;
   private final boolean depthTestEnabled;
   private final boolean stencilTestEnabled;
   private final boolean scissorTestEnabled;
   private final boolean primitiveRestartEnabled;
   private final boolean depthWriteEnabled;

   GlStateBackup(int glVersion) {
      this.glVersion = glVersion;
      GL45.glGetIntegerv(GL45.GL_ACTIVE_TEXTURE, this.activeTexture);
      GL45.glActiveTexture(GL45.GL_TEXTURE0);
      GL45.glGetIntegerv(GL45.GL_CURRENT_PROGRAM, this.currentProgram);
      GL45.glGetIntegerv(GL45.GL_TEXTURE_BINDING_2D, this.textureBinding);
      if (glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL45.glGetIntegerv(GL45.GL_SAMPLER_BINDING, this.samplerBinding);
      }

      GL45.glGetIntegerv(GL45.GL_ARRAY_BUFFER_BINDING, this.arrayBufferBinding);
      GL45.glGetIntegerv(GL45.GL_VERTEX_ARRAY_BINDING, this.vertexArrayBinding);
      if (glVersion >= 200) {
         GL45.glGetIntegerv(GL45.GL_POLYGON_MODE, this.polygonMode);
      }

      GL45.glGetIntegerv(GL45.GL_VIEWPORT, this.viewport);
      GL45.glGetIntegerv(GL45.GL_SCISSOR_BOX, this.scissorBox);
      GL45.glGetIntegerv(GL45.GL_BLEND_SRC_RGB, this.blendSrcRgb);
      GL45.glGetIntegerv(GL45.GL_BLEND_DST_RGB, this.blendDstRgb);
      GL45.glGetIntegerv(GL45.GL_BLEND_SRC_ALPHA, this.blendSrcAlpha);
      GL45.glGetIntegerv(GL45.GL_BLEND_DST_ALPHA, this.blendDstAlpha);
      GL45.glGetIntegerv(GL45.GL_BLEND_EQUATION_RGB, this.blendEquationRgb);
      GL45.glGetIntegerv(GL45.GL_BLEND_EQUATION_ALPHA, this.blendEquationAlpha);
      this.blendEnabled = GL45.glIsEnabled(GL45.GL_BLEND);
      this.cullFaceEnabled = GL45.glIsEnabled(GL45.GL_CULL_FACE);
      this.depthTestEnabled = GL45.glIsEnabled(GL45.GL_DEPTH_TEST);
      this.stencilTestEnabled = GL45.glIsEnabled(GL45.GL_STENCIL_TEST);
      this.scissorTestEnabled = GL45.glIsEnabled(GL45.GL_SCISSOR_TEST);
      this.primitiveRestartEnabled = glVersion >= 310 && GL45.glIsEnabled(GL45.GL_PRIMITIVE_RESTART);
      this.depthWriteEnabled = GL45.glGetBoolean(GL45.GL_DEPTH_WRITEMASK);
   }

   void restore() {
      GL45.glUseProgram(this.currentProgram[0]);
      GL45.glBindTexture(GL45.GL_TEXTURE_2D, this.textureBinding[0]);
      if (this.glVersion >= 330 || GL.getCapabilities().GL_ARB_sampler_objects) {
         GL45.glBindSampler(0, this.samplerBinding[0]);
      }

      GL45.glActiveTexture(this.activeTexture[0]);
      GL45.glBindVertexArray(this.vertexArrayBinding[0]);
      GL45.glBindBuffer(GL45.GL_ARRAY_BUFFER, this.arrayBufferBinding[0]);
      GL45.glBlendEquationSeparate(this.blendEquationRgb[0], this.blendEquationAlpha[0]);
      GL45.glBlendFuncSeparate(this.blendSrcRgb[0], this.blendDstRgb[0], this.blendSrcAlpha[0], this.blendDstAlpha[0]);
      setEnabled(GL45.GL_BLEND, this.blendEnabled);
      setEnabled(GL45.GL_CULL_FACE, this.cullFaceEnabled);
      setEnabled(GL45.GL_DEPTH_TEST, this.depthTestEnabled);
      setEnabled(GL45.GL_STENCIL_TEST, this.stencilTestEnabled);
      setEnabled(GL45.GL_SCISSOR_TEST, this.scissorTestEnabled);
      if (this.glVersion >= 310) {
         setEnabled(GL45.GL_PRIMITIVE_RESTART, this.primitiveRestartEnabled);
      }
      if (this.glVersion >= 200) {
         GL45.glPolygonMode(GL45.GL_FRONT_AND_BACK, this.polygonMode[0]);
      }

      GL45.glViewport(this.viewport[0], this.viewport[1], this.viewport[2], this.viewport[3]);
      GL45.glScissor(this.scissorBox[0], this.scissorBox[1], this.scissorBox[2], this.scissorBox[3]);
      GL45.glDepthMask(this.depthWriteEnabled);
   }

   private static void setEnabled(int capability, boolean enabled) {
      if (enabled) {
         GL45.glEnable(capability);
      } else {
         GL45.glDisable(capability);
      }
   }
}
