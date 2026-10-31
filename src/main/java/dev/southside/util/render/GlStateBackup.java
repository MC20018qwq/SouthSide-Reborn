package dev.southside.util.render;

import lombok.Generated;

public class GlStateBackup {
   public int[] activeTexture = new int[1];
   public int[] currentProgram = new int[1];
   public int[] textureBinding = new int[1];
   public int[] samplerBinding = new int[1];
   public int[] arrayBufferBinding = new int[1];
   public int[] vertexArrayBinding = new int[1];
   public int[] polygonMode = new int[2];
   public int[] viewport = new int[4];
   public int[] scissorBox = new int[4];
   public int[] blendSrcRgb = new int[1];
   public int[] blendDstRgb = new int[1];
   public int[] blendSrcAlpha = new int[1];
   public int[] blendDstAlpha = new int[1];
   public int[] blendEquationRgb = new int[1];
   public int[] blendEquationAlpha = new int[1];
   public boolean blendEnabled;
   public boolean cullFaceEnabled;
   public boolean depthTestEnabled;
   public boolean stencilTestEnabled;
   public boolean scissorTestEnabled;
   public boolean sampleShadingEnabled;
   public boolean depthWriteEnabled;

   @Generated
   public void setBlendSrcAlpha(int[] ns) {
      this.blendSrcAlpha = ns;
   }

   @Generated
   public void setBlendSrcRgb(int[] ns) {
      this.blendSrcRgb = ns;
   }

   @Generated
   public int[] getBlendDstAlpha() {
      return this.blendDstAlpha;
   }

   @Generated
   public int[] getVertexArrayBinding() {
      return this.vertexArrayBinding;
   }

   @Generated
   public void setStencilTestEnabled(boolean flag) {
      this.stencilTestEnabled = flag;
   }

   @Generated
   public boolean isSampleShadingEnabled() {
      return this.sampleShadingEnabled;
   }

   @Generated
   public boolean isDepthTestEnabled() {
      return this.depthTestEnabled;
   }

   @Generated
   public int[] getTextureBinding() {
      return this.textureBinding;
   }

   @Generated
   public int[] getSamplerBinding() {
      return this.samplerBinding;
   }

   @Generated
   public void setScissorTestEnabled(boolean flag) {
      this.scissorTestEnabled = flag;
   }

   @Generated
   public int[] getBlendSrcRgb() {
      return this.blendSrcRgb;
   }

   @Generated
   public void setViewport(int[] ns) {
      this.viewport = ns;
   }

   @Generated
   public boolean isCullFaceEnabled() {
      return this.cullFaceEnabled;
   }

   @Generated
   public void setArrayBufferBinding(int[] ns) {
      this.arrayBufferBinding = ns;
   }

   @Generated
   public void setBlendEnabled(boolean flag) {
      this.blendEnabled = flag;
   }

   @Generated
   public void setCurrentProgram(int[] ns) {
      this.currentProgram = ns;
   }

   @Generated
   public int[] getScissorBox() {
      return this.scissorBox;
   }

   @Generated
   public int[] getPolygonMode() {
      return this.polygonMode;
   }

   @Generated
   public void setBlendDstRgb(int[] ns) {
      this.blendDstRgb = ns;
   }

   @Generated
   public void setBlendEquationAlpha(int[] ns) {
      this.blendEquationAlpha = ns;
   }

   @Generated
   public boolean isBlendEnabled() {
      return this.blendEnabled;
   }

   @Generated
   public int[] getBlendEquationRgb() {
      return this.blendEquationRgb;
   }

   @Generated
   public void setDepthTestEnabled(boolean flag) {
      this.depthTestEnabled = flag;
   }

   @Generated
   public void setBlendEquationRgb(int[] ns) {
      this.blendEquationRgb = ns;
   }

   @Generated
   public boolean isScissorTestEnabled() {
      return this.scissorTestEnabled;
   }

   @Generated
   public void setSampleShadingEnabled(boolean flag) {
      this.sampleShadingEnabled = flag;
   }

   @Generated
   public void setActiveTexture(int[] ns) {
      this.activeTexture = ns;
   }

   @Generated
   public int[] getBlendDstRgb() {
      return this.blendDstRgb;
   }

   @Generated
   public int[] getActiveTexture() {
      return this.activeTexture;
   }

   @Generated
   public int[] getCurrentProgram() {
      return this.currentProgram;
   }

   @Generated
   public void setDepthWriteEnabled(boolean flag) {
      this.depthWriteEnabled = flag;
   }

   @Generated
   public int[] getArrayBufferBinding() {
      return this.arrayBufferBinding;
   }

   @Generated
   public void setSamplerBinding(int[] ns) {
      this.samplerBinding = ns;
   }

   @Generated
   public int[] getViewport() {
      return this.viewport;
   }

   @Generated
   public boolean isDepthWriteEnabled() {
      return this.depthWriteEnabled;
   }

   @Generated
   public void setCullFaceEnabled(boolean flag) {
      this.cullFaceEnabled = flag;
   }

   @Generated
   public int[] getBlendSrcAlpha() {
      return this.blendSrcAlpha;
   }

   @Generated
   public boolean isStencilTestEnabled() {
      return this.stencilTestEnabled;
   }

   @Generated
   public int[] getBlendEquationAlpha() {
      return this.blendEquationAlpha;
   }

   @Generated
   public void setScissorBox(int[] ns) {
      this.scissorBox = ns;
   }

   @Generated
   public void setTextureBinding(int[] ns) {
      this.textureBinding = ns;
   }

   @Generated
   public void setBlendDstAlpha(int[] ns) {
      this.blendDstAlpha = ns;
   }

   @Generated
   public void setPolygonMode(int[] ns) {
      this.polygonMode = ns;
   }

   @Generated
   public void setVertexArrayBinding(int[] ns) {
      this.vertexArrayBinding = ns;
   }
}
