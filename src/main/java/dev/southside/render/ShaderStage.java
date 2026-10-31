package dev.southside.render;

import lombok.Generated;
import org.lwjgl.opengl.GL45C;

public class ShaderStage {
   public final ShaderType type;
   public int glShaderId;
   public final String name;
   public final String source;

   @Generated
   public int attachProgram() {
      return this.glShaderId;
   }

   public void detachProgram(int n) {
      GL45C.glDetachShader(n, this.glShaderId);
   }

   public void delete() {
      if (this.glShaderId != 0) {
         GL45C.glDeleteShader(this.glShaderId);
         this.glShaderId = 0;
      }
   }

   @Generated
   public ShaderType getType() {
      return this.type;
   }

   @Generated
   public ShaderStage(ShaderType shaderType, int n, String str, String str2) {
      this.type = shaderType;
      this.glShaderId = n;
      this.name = str;
      this.source = str2;
   }

   public boolean isFragment() {
      boolean flag;
      if (this.type == ShaderType.FRAGMENT) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   public void attachProgram(int n) {
      GL45C.glAttachShader(n, this.glShaderId);
   }

   public boolean isVertex() {
      boolean flag;
      if (this.type == ShaderType.VERTEX) {
         flag = true;
      } else {
         flag = false;
      }

      return flag;
   }

   @Generated
   public String getSourceName() {
      return this.name;
   }

   @Generated
   public String detachProgram() {
      return this.source;
   }
}
