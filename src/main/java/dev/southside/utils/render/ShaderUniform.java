package dev.southside.utils.render;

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
   public Runnable pendingSetter;
   public final FloatBuffer matrix3Buffer = MemoryUtil.memAllocFloat(9);
   public final FloatBuffer matrix4Buffer = MemoryUtil.memAllocFloat(16);

   public void setFloat(float value) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1f(this.program.getProgramId(), this.location, value);
      } else {
         this.program.bind();
         GL45C.glUniform1f(this.location, value);
      }
   }

   public void setUniform3v(float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3fv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform3fv(this.location, values);
      }
   }

   public void queueInt2v(int[] values) {
      this.pendingSetter = () -> this.setUniform2v(values);
   }

   @Generated
   public GlProgram getProgram() {
      return this.program;
   }

   public void setMatrix2fvArray(boolean transpose, float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2fv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2fv(this.location, transpose, values);
      }
   }

   public void queueMatrix3fvArray(float[] values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix3fvArray(transpose, values);
   }

   public void setUniform2v(double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2dv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform2dv(this.location, values);
      }
   }

   public void queueDouble3v(double[] values) {
      this.pendingSetter = () -> this.setUniform3v(values);
   }

   public void setVector3i(Vector3ic vector) {
      this.queueInt3(vector.x(), vector.y(), vector.z());
   }

   @Generated
   public int getLocation() {
      return this.location;
   }

   @Generated
   public String getName() {
      return this.name;
   }

   public void setVector4f(Vector4fc vector) {
      this.queueFloat4(vector.x(), vector.y(), vector.z(), vector.w());
   }

   public void queueInt4v(int[] values) {
      this.pendingSetter = () -> this.setUniform4v(values);
   }

   public void setDouble(double value) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1d(this.program.getProgramId(), this.location, value);
      } else {
         this.program.bind();
         GL45C.glUniform1d(this.location, value);
      }
   }

   public void queueInt2(int x, int y) {
      this.pendingSetter = () -> this.setInt2(x, y);
   }

   public void setMatrix2dvArray(boolean transpose, double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2dv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2dv(this.location, transpose, values);
      }
   }

   public void setColor(Color color) {
      this.queueFloat4((float)color.getRed() / 255.0F, (float)color.getGreen() / 255.0F, (float)color.getBlue() / 255.0F, (float)color.getAlpha() / 255.0F);
   }

   public void setMatrix3Transposed(Matrix3fc matrix) {
      matrix.getTransposed(this.matrix3Buffer);
      this.queueMatrix3fvBuffer(this.matrix3Buffer, true);
   }

   public void setVector4d(Vector4dc vector) {
      this.queueDouble4(vector.x(), vector.y(), vector.z(), vector.w());
   }

   public void setFloat3(float x, float y, float z) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3f(this.program.getProgramId(), this.location, x, y, z);
      } else {
         this.program.bind();
         GL45C.glUniform3f(this.location, x, y, z);
      }
   }

   public void setVector2d(Vector2dc vector) {
      this.queueDouble2(vector.x(), vector.y());
   }

   @Generated
   public FloatBuffer getMatrix3Buffer() {
      return this.matrix3Buffer;
   }

   public void queueMatrix2dvBuffer(DoubleBuffer values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix2dvBuffer(transpose, values);
   }

   public void setUniform3v(int[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3iv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform3iv(this.location, values);
      }
   }

   public ShaderUniform(GlProgram program, String name) {
      this.program = program;
      this.name = name;
      this.location = GL45C.glGetUniformLocation(program.getProgramId(), name);
   }

   public void setMatrix3dvArray(boolean transpose, double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3dv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3dv(this.location, transpose, values);
      }
   }

   public void setMatrix4dvArray(boolean transpose, double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4dv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4dv(this.location, transpose, values);
      }
   }

   public void queueMatrix4dvBuffer(DoubleBuffer values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix4dvBuffer(transpose, values);
   }

   public void setMatrix4Buffer(Matrix4fc matrix) {
      matrix.get(this.matrix4Buffer);
      this.queueMatrix4fvBuffer(this.matrix4Buffer, false);
   }

   public void setUniform1v(float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1fv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform1fv(this.location, values);
      }
   }

   public void queueFloat4(float x, float y, float z, float w) {
      this.pendingSetter = () -> this.setFloat4(x, y, z, w);
   }

   public void queueDouble2(double x, double y) {
      this.pendingSetter = () -> this.setDouble2(x, y);
   }

   public void queueMatrix2dvArray(double[] values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix2dvArray(transpose, values);
   }

   public void setUniform3v(double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3dv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform3dv(this.location, values);
      }
   }

   public void queueDouble(double value) {
      this.pendingSetter = () -> this.setDouble(value);
   }

   @Generated
   public Runnable getPendingSetter() {
      return this.pendingSetter;
   }

   public void setVector2i(Vector2ic vector) {
      this.queueInt2(vector.x(), vector.y());
   }

   public void setMatrix3dvBuffer(boolean transpose, DoubleBuffer values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3dv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3dv(this.location, transpose, values);
      }
   }

   public void queueFloat(float value) {
      this.pendingSetter = () -> this.setFloat(value);
   }

   public void queueMatrix2fvBuffer(FloatBuffer values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix2fvBuffer(transpose, values);
   }

   public void setDouble2(double x, double y) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2d(this.program.getProgramId(), this.location, x, y);
      } else {
         this.program.bind();
         GL45C.glUniform2d(this.location, x, y);
      }
   }

   public void queueInt(int value) {
      this.pendingSetter = () -> this.setInt(value);
   }

   public void setMatrix4fvBuffer(boolean transpose, FloatBuffer values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4fv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4fv(this.location, transpose, values);
      }
   }

   public void queueDouble4(double x, double y, double z, double w) {
      this.pendingSetter = () -> this.setDouble4(x, y, z, w);
   }

   public void queueInt3(int x, int y, int z) {
      this.pendingSetter = () -> this.setInt3(x, y, z);
   }

   public void queueInt4(int x, int y, int z, int w) {
      this.pendingSetter = () -> this.setInt4(x, y, z, w);
   }

   public void setDouble3(double x, double y, double z) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3d(this.program.getProgramId(), this.location, x, y, z);
      } else {
         this.program.bind();
         GL45C.glUniform3d(this.location, x, y, z);
      }
   }

   public void setMatrix3Buffer(Matrix3fc matrix) {
      matrix.get(this.matrix3Buffer);
      this.queueMatrix3fvBuffer(this.matrix3Buffer, false);
   }

   public void setUniform2v(float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2fv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform2fv(this.location, values);
      }
   }

   public boolean useProgramUniforms() {
      return false;
   }

   public void setMatrix2dvBuffer(boolean transpose, DoubleBuffer values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2dv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2dv(this.location, transpose, values);
      }
   }

   public void queueMatrix4fvBuffer(FloatBuffer values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix4fvBuffer(transpose, values);
   }

   public void queueMatrix3fvBuffer(FloatBuffer values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix3fvBuffer(transpose, values);
   }

   public void setVector4i(Vector4ic vector) {
      this.queueInt4(vector.x(), vector.y(), vector.z(), vector.w());
   }

   public void setInt(int value) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1i(this.program.getProgramId(), this.location, value);
      } else {
         this.program.bind();
         GL45C.glUniform1i(this.location, value);
      }
   }

   public void setMatrix3fvBuffer(boolean transpose, FloatBuffer values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3fv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3fv(this.location, transpose, values);
      }
   }

   public void queueFloat1v(float[] values) {
      this.pendingSetter = () -> this.setUniform1v(values);
   }

   public void queueFloat3(float x, float y, float z) {
      this.pendingSetter = () -> this.setFloat3(x, y, z);
   }

   public void queueInt1v(int[] values) {
      this.pendingSetter = () -> this.setUniform1v(values);
   }

   public void setInt2(int x, int y) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2i(this.program.getProgramId(), this.location, x, y);
      } else {
         this.program.bind();
         GL45C.glUniform2i(this.location, x, y);
      }
   }

   public void setUniform1v(int[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1iv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform1iv(this.location, values);
      }
   }

   public void setUniform4v(int[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4iv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform4iv(this.location, values);
      }
   }

   public void queueFloat2v(float[] values) {
      this.pendingSetter = () -> this.setUniform2v(values);
   }

   @Generated
   public FloatBuffer getMatrix4Buffer() {
      return this.matrix4Buffer;
   }

   public void queueMatrix2fvArray(float[] values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix2fvArray(transpose, values);
   }

   public void queueMatrix4dvArray(double[] values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix4dvArray(transpose, values);
   }

   public void queueMatrix4fvArray(float[] values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix4fvArray(transpose, values);
   }

   public void queueFloat2(float x, float y) {
      this.pendingSetter = () -> this.setFloat2(x, y);
   }

   public void setUniform1v(double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform1dv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform1dv(this.location, values);
      }
   }

   public void queueMatrix3dvBuffer(DoubleBuffer values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix3dvBuffer(transpose, values);
   }

   public void setDouble4(double x, double y, double z, double w) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4d(this.program.getProgramId(), this.location, x, y, z, w);
      } else {
         this.program.bind();
         GL45C.glUniform4d(this.location, x, y, z, w);
      }
   }

   public void queueDouble2v(double[] values) {
      this.pendingSetter = () -> this.setUniform2v(values);
   }

   public void setMatrix3fvArray(boolean transpose, float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix3fv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix3fv(this.location, transpose, values);
      }
   }

   public void queueInt3v(int[] values) {
      this.pendingSetter = () -> this.setUniform3v(values);
   }

   public void setFloat4(float x, float y, float z, float w) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4f(this.program.getProgramId(), this.location, x, y, z, w);
      } else {
         this.program.bind();
         GL45C.glUniform4f(this.location, x, y, z, w);
      }
   }

   public void setMatrix4dvBuffer(boolean transpose, DoubleBuffer values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4dv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4dv(this.location, transpose, values);
      }
   }

   public void setUniform4v(double[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4dv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform4dv(this.location, values);
      }
   }

   public void setUniform2v(int[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2iv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform2iv(this.location, values);
      }
   }

   public void flushPending() {
      if (this.pendingSetter != null) {
         this.pendingSetter.run();
         this.pendingSetter = null;
      }
   }

   public void setMatrix4fvArray(boolean transpose, float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix4fv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix4fv(this.location, transpose, values);
      }
   }

   public void setVector2f(Vector2fc vector) {
      this.queueFloat2(vector.x(), vector.y());
   }

   public void setUniform4v(float[] values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4fv(this.program.getProgramId(), this.location, values);
      } else {
         this.program.bind();
         GL45C.glUniform4fv(this.location, values);
      }
   }

   public void setVector3f(Vector3fc vector) {
      this.queueFloat3(vector.x(), vector.y(), vector.z());
   }

   public void queueDouble3(double x, double y, double z) {
      this.pendingSetter = () -> this.setDouble3(x, y, z);
   }

   public void setFloat2(float x, float y) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform2f(this.program.getProgramId(), this.location, x, y);
      } else {
         this.program.bind();
         GL45C.glUniform2f(this.location, x, y);
      }
   }

   public void queueMatrix3dvArray(double[] values, boolean transpose) {
      this.pendingSetter = () -> this.setMatrix3dvArray(transpose, values);
   }

   public void setInt3(int x, int y, int z) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform3i(this.program.getProgramId(), this.location, x, y, z);
      } else {
         this.program.bind();
         GL45C.glUniform3i(this.location, x, y, z);
      }
   }

   public void setInt4(int x, int y, int z, int w) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniform4i(this.program.getProgramId(), this.location, x, y, z, w);
      } else {
         this.program.bind();
         GL45C.glUniform4i(this.location, x, y, z, w);
      }
   }

   public void queueFloat4v(float[] values) {
      this.pendingSetter = () -> this.setUniform4v(values);
   }

   public void queueDouble4v(double[] values) {
      this.pendingSetter = () -> this.setUniform4v(values);
   }

   public void setMatrix2fvBuffer(boolean transpose, FloatBuffer values) {
      if (this.useProgramUniforms()) {
         GL45C.glProgramUniformMatrix2fv(this.program.getProgramId(), this.location, transpose, values);
      } else {
         this.program.bind();
         GL45C.glUniformMatrix2fv(this.location, transpose, values);
      }
   }

   public void queueDouble1v(double[] values) {
      this.pendingSetter = () -> this.setUniform1v(values);
   }

   public void setVector3d(Vector3dc vector) {
      this.queueDouble3(vector.x(), vector.y(), vector.z());
   }

   public void queueFloat3v(float[] values) {
      this.pendingSetter = () -> this.setUniform3v(values);
   }

   public void setMatrix4Transposed(Matrix4fc matrix) {
      matrix.getTransposed(this.matrix4Buffer);
      this.queueMatrix4fvBuffer(this.matrix4Buffer, true);
   }
}
