package dev.southside.util.render;

import dev.southside.render.GlProgram;
import java.awt.Color;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import lombok.Generated;
import org.joml.Matrix3fc;
import org.joml.Matrix4fc;
import org.joml.Vector2dc;
import org.joml.Vector2fc;
import org.joml.Vector2ic;
import org.joml.Vector3dc;
import org.joml.Vector3fc;
import org.joml.Vector3ic;
import org.joml.Vector4dc;
import org.joml.Vector4fc;
import org.joml.Vector4ic;
import org.lwjgl.opengl.GL45C;
import org.lwjgl.system.MemoryUtil;

public class ShaderUniform {
   public final GlProgram program;
   public final String name;
   public final int location;
   public Runnable runnable;
   public final FloatBuffer matrix3Buffer = MemoryUtil.memAllocFloat(9);
   public final FloatBuffer matrix4Buffer = MemoryUtil.memAllocFloat(16);

   public void setFloat(float f) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1f(this.program.getUniform(), this.location, f);
      } else {
         this.program.bind();
         GL45C.glUniform1f(this.location, f);
      }
   }

   public void setUniform3v(float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3fv(this.program.getUniform(), this.location, fs);
      } else {
         this.program.bind();
         GL45C.glUniform3fv(this.location, fs);
      }
   }

   public void queueInt2v(int[] ns) {
      this.runnable = () -> this.setUniform2v(ns);
   }

   @Generated
   public GlProgram getProgram() {
      return this.program;
   }

   public void setUniformMatrix2(boolean flag, float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2fv(this.program.getUniform(), this.location, flag, fs);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2fv(this.location, flag, fs);
      }
   }

   public void queueMatrix3fvArray(float[] fs, boolean flag) {
      this.runnable = () -> this.setMatrix3fvArray(flag, fs);
   }

   public void setUniform2v(double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2dv(this.program.getUniform(), this.location, ds);
      } else {
         this.program.bind();
         GL45C.glUniform2dv(this.location, ds);
      }
   }

   public void queueDouble3v(double[] ds) {
      this.runnable = () -> this.setUniform3v(ds);
   }

   public void setVector3i(Vector3ic vector3ic) {
      this.queueInt3(vector3ic.x(), vector3ic.y(), vector3ic.z());
   }

   @Generated
   public int getLocation() {
      return this.location;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   public void setVector4f(Vector4fc vector4fc) {
      this.queueFloat4(vector4fc.x(), vector4fc.y(), vector4fc.z(), vector4fc.w());
   }

   public void queueInt4v(int[] ns) {
      this.runnable = () -> this.setUniform4v(ns);
   }

   public void setDouble(double d) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1d(this.program.getUniform(), this.location, d);
      } else {
         this.program.bind();
         GL45C.glUniform1d(this.location, d);
      }
   }

   public void queueInt2(int n, int n2) {
      this.runnable = () -> this.setInt2(n, n2);
   }

   public void setUniformMatrix2(boolean flag, double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2dv(this.program.getUniform(), this.location, flag, ds);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2dv(this.location, flag, ds);
      }
   }

   public void setColor(Color color) {
      this.queueFloat4((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F);
   }

   public void setMatrix3Transposed(Matrix3fc matrix3fc) {
      matrix3fc.getTransposed(this.matrix3Buffer);
      this.queueMatrix3fvBuffer(this.matrix3Buffer, true);
   }

   public void setVector4d(Vector4dc vector4dc) {
      this.queueDouble4(vector4dc.x(), vector4dc.y(), vector4dc.z(), vector4dc.w());
   }

   public void setFloat3(float f, float f2, float f3) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3f(this.program.getUniform(), this.location, f, f2, f3);
      } else {
         this.program.bind();
         GL45C.glUniform3f(this.location, f, f2, f3);
      }
   }

   public void setVector2d(Vector2dc vector2dc) {
      this.queueDouble2(vector2dc.x(), vector2dc.y());
   }

   @Generated
   public FloatBuffer getMatrix3Buffer() {
      return this.matrix3Buffer;
   }

   public void queueMatrix4dvBuffer(DoubleBuffer doubleBuffer, boolean flag) {
      this.runnable = () -> this.setUniformMatrix2(flag, doubleBuffer);
   }

   public void setUniform3v(int[] ns) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3iv(this.program.getUniform(), this.location, ns);
      } else {
         this.program.bind();
         GL45C.glUniform3iv(this.location, ns);
      }
   }

   public ShaderUniform(GlProgram glProgram, String str) {
      this.program = glProgram;
      this.name = str;
      this.location = GL45C.glGetUniformLocation(glProgram.getUniform(), str);
   }

   public void setMatrix3dvArray(boolean flag, double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3dv(this.program.getUniform(), this.location, flag, ds);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3dv(this.location, flag, ds);
      }
   }

   public void setMatrix4dvArray(boolean flag, double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4dv(this.program.getUniform(), this.location, flag, ds);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4dv(this.location, flag, ds);
      }
   }

   public void setUniformMatrix2(DoubleBuffer doubleBuffer, boolean flag) {
      this.runnable = () -> this.setMatrix4dvBuffer(flag, doubleBuffer);
   }

   public void setMatrix4Buffer(Matrix4fc matrix4fc) {
      matrix4fc.get(this.matrix4Buffer);
      this.setUniformMatrix2(this.matrix4Buffer, false);
   }

   public void setUniform1v(float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1fv(this.program.getUniform(), this.location, fs);
      } else {
         this.program.bind();
         GL45C.glUniform1fv(this.location, fs);
      }
   }

   public void queueFloat4(float f, float f2, float f3, float f4) {
      this.runnable = () -> this.setFloat4(f, f2, f3, f4);
   }

   public void queueDouble2(double d, double d2) {
      this.runnable = () -> this.setDouble2(d, d2);
   }

   public void queueMatrix4dvArray(double[] ds, boolean flag) {
      this.runnable = () -> this.setUniformMatrix2(flag, ds);
   }

   public void setUniform3v(double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3dv(this.program.getUniform(), this.location, ds);
      } else {
         this.program.bind();
         GL45C.glUniform3dv(this.location, ds);
      }
   }

   public void queueDouble(double d) {
      this.runnable = () -> this.setDouble(d);
   }

   @Generated
   public Runnable getPendingSetter() {
      return this.runnable;
   }

   public void setVector2i(Vector2ic vector2ic) {
      this.queueInt2(vector2ic.x(), vector2ic.y());
   }

   public void setMatrix3dvBuffer(boolean flag, DoubleBuffer doubleBuffer) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3dv(this.program.getUniform(), this.location, flag, doubleBuffer);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3dv(this.location, flag, doubleBuffer);
      }
   }

   public void queueFloat(float f) {
      this.runnable = () -> this.setFloat(f);
   }

   public void queueMatrix4fvBuffer(FloatBuffer floatBuffer, boolean flag) {
      this.runnable = () -> this.setUniformMatrix2(flag, floatBuffer);
   }

   public void setDouble2(double d, double d2) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2d(this.program.getUniform(), this.location, d, d2);
      } else {
         this.program.bind();
         GL45C.glUniform2d(this.location, d, d2);
      }
   }

   public void queueInt(int n) {
      this.runnable = () -> this.setInt(n);
   }

   public void setMatrix4fvBuffer(boolean flag, FloatBuffer floatBuffer) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4fv(this.program.getUniform(), this.location, flag, floatBuffer);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4fv(this.location, flag, floatBuffer);
      }
   }

   public void queueDouble4(double d, double d2, double d3, double d4) {
      this.runnable = () -> this.setDouble4(d, d2, d3, d4);
   }

   public void queueInt3(int n, int n2, int n3) {
      this.runnable = () -> this.setInt3(n, n2, n3);
   }

   public void queueInt4(int n, int n2, int n3, int n4) {
      this.runnable = () -> this.setInt4(n, n2, n3, n4);
   }

   public void setDouble3(double d, double d2, double d3) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3d(this.program.getUniform(), this.location, d, d2, d3);
      } else {
         this.program.bind();
         GL45C.glUniform3d(this.location, d, d2, d3);
      }
   }

   public void setMatrix3Buffer(Matrix3fc matrix3fc) {
      matrix3fc.get(this.matrix3Buffer);
      this.queueMatrix3fvBuffer(this.matrix3Buffer, false);
   }

   public void setUniform2v(float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2fv(this.program.getUniform(), this.location, fs);
      } else {
         this.program.bind();
         GL45C.glUniform2fv(this.location, fs);
      }
   }

   public boolean useProgramUniforms() {
      return false;
   }

   public void setUniformMatrix2(boolean flag, DoubleBuffer doubleBuffer) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2dv(this.program.getUniform(), this.location, flag, doubleBuffer);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2dv(this.location, flag, doubleBuffer);
      }
   }

   public void setUniformMatrix2(FloatBuffer floatBuffer, boolean flag) {
      this.runnable = () -> this.setMatrix4fvBuffer(flag, floatBuffer);
   }

   public void queueMatrix3fvBuffer(FloatBuffer floatBuffer, boolean flag) {
      this.runnable = () -> this.setMatrix3fvBuffer(flag, floatBuffer);
   }

   public void setVector4i(Vector4ic vector4ic) {
      this.queueInt4(vector4ic.x(), vector4ic.y(), vector4ic.z(), vector4ic.w());
   }

   public void setInt(int n) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1i(this.program.getUniform(), this.location, n);
      } else {
         this.program.bind();
         GL45C.glUniform1i(this.location, n);
      }
   }

   public void setMatrix3fvBuffer(boolean flag, FloatBuffer floatBuffer) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3fv(this.program.getUniform(), this.location, flag, floatBuffer);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3fv(this.location, flag, floatBuffer);
      }
   }

   public void queueFloat1v(float[] fs) {
      this.runnable = () -> this.setUniform1v(fs);
   }

   public void queueFloat3(float f, float f2, float f3) {
      this.runnable = () -> this.setFloat3(f, f2, f3);
   }

   public void queueInt1v(int[] ns) {
      this.runnable = () -> this.setUniform1v(ns);
   }

   public void setInt2(int n, int n2) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2i(this.program.getUniform(), this.location, n, n2);
      } else {
         this.program.bind();
         GL45C.glUniform2i(this.location, n, n2);
      }
   }

   public void setUniform1v(int[] ns) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1iv(this.program.getUniform(), this.location, ns);
      } else {
         this.program.bind();
         GL45C.glUniform1iv(this.location, ns);
      }
   }

   public void setUniform4v(int[] ns) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4iv(this.program.getUniform(), this.location, ns);
      } else {
         this.program.bind();
         GL45C.glUniform4iv(this.location, ns);
      }
   }

   public void queueFloat2v(float[] fs) {
      this.runnable = () -> this.setUniform2v(fs);
   }

   @Generated
   public FloatBuffer getMatrix4Buffer() {
      return this.matrix4Buffer;
   }

   public void queueFloat1vMatrix(float[] fs, boolean flag) {
      this.runnable = () -> this.setUniformMatrix2(flag, fs);
   }

   public void setUniformMatrix2(double[] ds, boolean flag) {
      this.runnable = () -> this.setMatrix4dvArray(flag, ds);
   }

   public void setUniformMatrix2(float[] fs, boolean flag) {
      this.runnable = () -> this.setMatrix4fvArray(flag, fs);
   }

   public void queueFloat2(float f, float f2) {
      this.runnable = () -> this.setFloat2(f, f2);
   }

   public void setUniform1v(double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1dv(this.program.getUniform(), this.location, ds);
      } else {
         this.program.bind();
         GL45C.glUniform1dv(this.location, ds);
      }
   }

   public void queueMatrix3dvBuffer(DoubleBuffer doubleBuffer, boolean flag) {
      this.runnable = () -> this.setMatrix3dvBuffer(flag, doubleBuffer);
   }

   public void setDouble4(double d, double d2, double d3, double d4) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4d(this.program.getUniform(), this.location, d, d2, d3, d4);
      } else {
         this.program.bind();
         GL45C.glUniform4d(this.location, d, d2, d3, d4);
      }
   }

   public void queueDouble2v(double[] ds) {
      this.runnable = () -> this.setUniform2v(ds);
   }

   public void setMatrix3fvArray(boolean flag, float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3fv(this.program.getUniform(), this.location, flag, fs);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3fv(this.location, flag, fs);
      }
   }

   public void queueInt3v(int[] ns) {
      this.runnable = () -> this.setUniform3v(ns);
   }

   public void setFloat4(float f, float f2, float f3, float f4) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4f(this.program.getUniform(), this.location, f, f2, f3, f4);
      } else {
         this.program.bind();
         GL45C.glUniform4f(this.location, f, f2, f3, f4);
      }
   }

   public void setMatrix4dvBuffer(boolean flag, DoubleBuffer doubleBuffer) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4dv(this.program.getUniform(), this.location, flag, doubleBuffer);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4dv(this.location, flag, doubleBuffer);
      }
   }

   public void setUniform4v(double[] ds) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4dv(this.program.getUniform(), this.location, ds);
      } else {
         this.program.bind();
         GL45C.glUniform4dv(this.location, ds);
      }
   }

   public void setUniform2v(int[] ns) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2iv(this.program.getUniform(), this.location, ns);
      } else {
         this.program.bind();
         GL45C.glUniform2iv(this.location, ns);
      }
   }

   public void flushPending() {
      if (this.runnable != null) {
         this.runnable.run();
         this.runnable = null;
      }
   }

   public void setMatrix4fvArray(boolean flag, float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4fv(this.program.getUniform(), this.location, flag, fs);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4fv(this.location, flag, fs);
      }
   }

   public void setVector2f(Vector2fc vector2fc) {
      this.queueFloat2(vector2fc.x(), vector2fc.y());
   }

   public void setUniform4v(float[] fs) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4fv(this.program.getUniform(), this.location, fs);
      } else {
         this.program.bind();
         GL45C.glUniform4fv(this.location, fs);
      }
   }

   public void setVector3f(Vector3fc vector3fc) {
      this.queueFloat3(vector3fc.x(), vector3fc.y(), vector3fc.z());
   }

   public void queueDouble3(double d, double d2, double d3) {
      this.runnable = () -> this.setDouble3(d, d2, d3);
   }

   public void setFloat2(float f, float f2) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2f(this.program.getUniform(), this.location, f, f2);
      } else {
         this.program.bind();
         GL45C.glUniform2f(this.location, f, f2);
      }
   }

   public void setMatrix4dvArrayDv(double[] ds, boolean flag) {
      this.runnable = () -> this.setMatrix3dvArray(flag, ds);
   }

   public void setInt3(int n, int n2, int n3) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3i(this.program.getUniform(), this.location, n, n2, n3);
      } else {
         this.program.bind();
         GL45C.glUniform3i(this.location, n, n2, n3);
      }
   }

   public void setInt4(int n, int n2, int n3, int n4) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4i(this.program.getUniform(), this.location, n, n2, n3, n4);
      } else {
         this.program.bind();
         GL45C.glUniform4i(this.location, n, n2, n3, n4);
      }
   }

   public void queueFloat4v(float[] fs) {
      this.runnable = () -> this.setUniform4v(fs);
   }

   public void queueDouble4v(double[] ds) {
      this.runnable = () -> this.setUniform4v(ds);
   }

   public void setUniformMatrix2(boolean flag, FloatBuffer floatBuffer) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2fv(this.program.getUniform(), this.location, flag, floatBuffer);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2fv(this.location, flag, floatBuffer);
      }
   }

   public void queueDouble1v(double[] ds) {
      this.runnable = () -> this.setUniform1v(ds);
   }

   public void setVector3d(Vector3dc vector3dc) {
      this.queueDouble3(vector3dc.x(), vector3dc.y(), vector3dc.z());
   }

   public void queueFloat3v(float[] fs) {
      this.runnable = () -> this.setUniform3v(fs);
   }

   public void setMatrix4Transposed(Matrix4fc matrix4fc) {
      matrix4fc.getTransposed(this.matrix4Buffer);
      this.setUniformMatrix2(this.matrix4Buffer, true);
   }
}
