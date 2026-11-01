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
   public boolean primitiveRestartEnabled;
   public boolean depthWriteEnabled;

   @Generated
   public void setBlendSrcAlpha(int[] blendSrcAlpha) {
      this.blendSrcAlpha = blendSrcAlpha;
   }

   @Generated
   public void setBlendSrcRgb(int[] blendSrcRgb) {
      this.blendSrcRgb = blendSrcRgb;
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
   public void setStencilTestEnabled(boolean stencilTestEnabled) {
      this.stencilTestEnabled = stencilTestEnabled;
   }

   @Generated
   public boolean isPrimitiveRestartEnabled() {
      return this.primitiveRestartEnabled;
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
   public void setScissorTestEnabled(boolean scissorTestEnabled) {
      this.scissorTestEnabled = scissorTestEnabled;
   }

   @Generated
   public int[] getBlendSrcRgb() {
      return this.blendSrcRgb;
   }

   @Generated
   public void setViewport(int[] viewport) {
      this.viewport = viewport;
   }

   @Generated
   public boolean isCullFaceEnabled() {
      return this.cullFaceEnabled;
   }

   @Generated
   public void setArrayBufferBinding(int[] arrayBufferBinding) {
      this.arrayBufferBinding = arrayBufferBinding;
   }

   @Generated
   public void setBlendEnabled(boolean blendEnabled) {
      this.blendEnabled = blendEnabled;
   }

   @Generated
   public void setCurrentProgram(int[] currentProgram) {
      this.currentProgram = currentProgram;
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
   public void setBlendDstRgb(int[] blendDstRgb) {
      this.blendDstRgb = blendDstRgb;
   }

   @Generated
   public void setBlendEquationAlpha(int[] blendEquationAlpha) {
      this.blendEquationAlpha = blendEquationAlpha;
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
   public void setDepthTestEnabled(boolean depthTestEnabled) {
      this.depthTestEnabled = depthTestEnabled;
   }

   @Generated
   public void setBlendEquationRgb(int[] blendEquationRgb) {
      this.blendEquationRgb = blendEquationRgb;
   }

   @Generated
   public boolean isScissorTestEnabled() {
      return this.scissorTestEnabled;
   }

   @Generated
   public void setPrimitiveRestartEnabled(boolean primitiveRestartEnabled) {
      this.primitiveRestartEnabled = primitiveRestartEnabled;
   }

   @Generated
   public void setActiveTexture(int[] activeTexture) {
      this.activeTexture = activeTexture;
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
   public void setDepthWriteEnabled(boolean depthWriteEnabled) {
      this.depthWriteEnabled = depthWriteEnabled;
   }

   @Generated
   public int[] getArrayBufferBinding() {
      return this.arrayBufferBinding;
   }

   @Generated
   public void setSamplerBinding(int[] samplerBinding) {
      this.samplerBinding = samplerBinding;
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
   public void setCullFaceEnabled(boolean cullFaceEnabled) {
      this.cullFaceEnabled = cullFaceEnabled;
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
   public void setScissorBox(int[] scissorBox) {
      this.scissorBox = scissorBox;
   }

   @Generated
   public void setTextureBinding(int[] textureBinding) {
      this.textureBinding = textureBinding;
   }

   @Generated
   public void setBlendDstAlpha(int[] blendDstAlpha) {
      this.blendDstAlpha = blendDstAlpha;
   }

   @Generated
   public void setPolygonMode(int[] polygonMode) {
      this.polygonMode = polygonMode;
   }

   @Generated
   public void setVertexArrayBinding(int[] vertexArrayBinding) {
      this.vertexArrayBinding = vertexArrayBinding;
   }
}
